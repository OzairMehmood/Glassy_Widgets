package com.lumina.glasswidgets.app.data.music

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import androidx.core.app.NotificationManagerCompat
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicArtwork
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max

/**
 * Media sessions through MediaSessionManager, which Android opens to apps holding notification access. [listener] is
 * the component that access is granted to. Nothing read here is persisted or sent anywhere.
 */
class AndroidMusicRepository(private val context: Context, private val listener: ComponentName) : MusicRepository {
    private val manager by lazy { context.getSystemService(MediaSessionManager::class.java) }
    private val handler by lazy { Handler(HandlerThread("glassy-music").apply { start() }.looper) }
    private val _state = MutableStateFlow(MusicState())
    override val state: StateFlow<MusicState> = _state.asStateFlow()

    private val watched = HashMap<MediaSession.Token, Pair<MediaController, MediaController.Callback>>()
    private var controllers: List<MediaController> = emptyList()
    private var sessionsListener: MediaSessionManager.OnActiveSessionsChangedListener? = null
    private var connected = true
    /** Current sessions only, so nothing like a listening history builds up. */
    private val art = HashMap<String, MusicArtwork>()
    private val staleArt = HashSet<String>()

    @Synchronized
    override fun refresh(): MusicState {
        if (context.packageName !in NotificationManagerCompat.getEnabledListenerPackages(context)) return drop(MusicAccess.DENIED)
        if (!connected) return drop(MusicAccess.DISCONNECTED)
        val active = try {
            if (sessionsListener == null) {
                val l = MediaSessionManager.OnActiveSessionsChangedListener { list -> onSessions(list.orEmpty()) }
                manager.addOnActiveSessionsChangedListener(l, listener, handler)
                sessionsListener = l
            }
            manager.getActiveSessions(listener)
        } catch (_: SecurityException) {
            // Revoked between the check and the call.
            return drop(MusicAccess.DENIED)
        }
        watch(active)
        return publish()
    }

    @Synchronized
    override fun setListenerConnected(connected: Boolean) {
        this.connected = connected
        refresh()
    }

    @Synchronized
    override fun send(packageName: String, command: MusicCommand): Boolean {
        val c = controllers.filter { it.packageName == packageName }.minByOrNull { playbackOf(it.playbackState?.state).ordinal } ?: return false
        if (command !in commandsOf(c.playbackState?.actions ?: 0L)) return false
        return runCatching {
            when (command) {
                MusicCommand.PLAY -> c.transportControls.play()
                MusicCommand.PAUSE -> c.transportControls.pause()
                MusicCommand.NEXT -> c.transportControls.skipToNext()
                MusicCommand.PREVIOUS -> c.transportControls.skipToPrevious()
            }
        }.isSuccess
    }

    @Synchronized
    private fun onSessions(list: List<MediaController>) {
        if (sessionsListener == null) return
        watch(list)
        publish()
    }

    private fun watch(list: List<MediaController>) {
        controllers = list
        val tokens = list.mapTo(HashSet()) { it.sessionToken }
        watched.keys.filter { it !in tokens }.forEach { t -> watched.remove(t)?.let { (c, cb) -> c.unregisterCallback(cb) } }
        list.filter { it.sessionToken !in watched }.forEach { c ->
            val cb = object : MediaController.Callback() {
                override fun onPlaybackStateChanged(state: PlaybackState?) { synchronized(this@AndroidMusicRepository) { publish() } }
                override fun onMetadataChanged(metadata: MediaMetadata?) {
                    synchronized(this@AndroidMusicRepository) { staleArt += c.packageName; publish() }
                }
                override fun onSessionDestroyed() { refresh() }
            }
            c.registerCallback(cb, handler)
            watched[c.sessionToken] = c to cb
        }
    }

    private fun drop(access: MusicAccess): MusicState {
        sessionsListener?.let { runCatching { manager.removeOnActiveSessionsChangedListener(it) } }
        sessionsListener = null
        watch(emptyList())
        art.clear()
        staleArt.clear()
        return MusicState(access).also { _state.value = it }
    }

    private fun publish(): MusicState {
        val sessions = controllers.mapNotNull { c ->
            runCatching {
                val m = c.metadata
                val p = c.playbackState
                sessionOf(
                    c.packageName, appName(c.packageName), { m?.getString(it) }, m?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L,
                    p?.state, p?.position ?: -1L, p?.lastPositionUpdateTime ?: 0L, p?.playbackSpeed ?: 1f, p?.actions ?: 0L, artwork(c.packageName, m),
                )
            }.getOrNull()
        }
        val present = controllers.mapTo(HashSet()) { it.packageName }
        art.keys.retainAll(present)
        staleArt.clear()
        return MusicState(MusicAccess.GRANTED, sessions).also { _state.value = it }
    }

    private fun appName(pkg: String): String = runCatching {
        context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
    }.getOrDefault(pkg)

    private fun artwork(pkg: String, m: MediaMetadata?): MusicArtwork? {
        val cached = art[pkg]
        if (cached != null && pkg !in staleArt) return cached
        val fresh = m?.let { runCatching { load(it) }.getOrNull() }
        if (fresh == null) art.remove(pkg)
        // Keeping the old instance for identical pixels stops repeated metadata callbacks redrawing widgets.
        else if (cached == null || !cached.pixels.contentEquals(fresh.pixels)) art[pkg] = fresh
        return art[pkg]
    }

    private fun load(m: MediaMetadata): MusicArtwork? {
        val direct = listOf(MediaMetadata.METADATA_KEY_ALBUM_ART, MediaMetadata.METADATA_KEY_ART, MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            .firstNotNullOfOrNull { m.getBitmap(it) }
        val bitmap = direct ?: listOf(MediaMetadata.METADATA_KEY_ALBUM_ART_URI, MediaMetadata.METADATA_KEY_ART_URI, MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            .firstNotNullOfOrNull { key -> m.getString(key)?.let(Uri::parse)?.takeIf { it.scheme in LOCAL_SCHEMES }?.let(::decode) }
        return bitmap?.let(::downsample)
    }

    /** Local URIs only: a web address from another app is never fetched. */
    private fun decode(uri: Uri): Bitmap? = runCatching {
        fun open() = context.contentResolver.openInputStream(uri)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= ART_SIDE_PX) sample *= 2
        open()?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }.getOrNull()

    private fun downsample(source: Bitmap): MusicArtwork {
        val soft = if (source.config == Bitmap.Config.HARDWARE) source.copy(Bitmap.Config.ARGB_8888, false) else source
        val k = minOf(1f, ART_SIDE_PX.toFloat() / max(soft.width, soft.height))
        val w = max(1, (soft.width * k).toInt())
        val h = max(1, (soft.height * k).toInt())
        val small = Bitmap.createScaledBitmap(soft, w, h, true)
        val pixels = IntArray(w * h)
        small.getPixels(pixels, 0, w, 0, 0, w, h)
        return MusicArtwork(pixels, w, h)
    }

    private companion object {
        const val ART_SIDE_PX = 256
        val LOCAL_SCHEMES = setOf("content", "android.resource")
    }
}
