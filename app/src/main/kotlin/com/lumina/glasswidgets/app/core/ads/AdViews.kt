package com.lumina.glasswidgets.app.core.ads

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyRadius
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.serialization.json.JsonObject

/** The unit ID to use for this placement, or null while ads are not ready or it is switched off. */
@Composable
private fun unitFor(key: String, id: (JsonObject) -> String): String? {
    if (LocalInspectionMode.current) return null
    val ready by Ads.ready.collectAsStateWithLifecycle()
    val config by Ads.config.collectAsStateWithLifecycle()
    return if (ready && AdsConfig.isOn(config, key)) id(config) else null
}

/** Anchored adaptive banner; takes no space until an ad has loaded. */
@Composable
fun AdBanner(placement: String, modifier: Modifier = Modifier) {
    val unit = unitFor(placement, AdsConfig::bannerId) ?: return
    val width = LocalConfiguration.current.screenWidthDp
    val context = LocalContext.current
    val colors = homeColors()
    key(unit, width) {
        var loaded by remember { mutableStateOf(false) }
        val banner = remember {
            AdView(context).apply {
                adUnitId = unit
                @Suppress("DEPRECATION") // the newer "large" sizes take far more of the screen
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width))
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        loaded = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }
        DisposableEffect(Unit) { onDispose { banner.destroy() } }
        if (loaded) {
            Column(modifier.fillMaxWidth().background(colors.card), horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalDivider(color = colors.cardBorder)
                AndroidView(factory = { banner })
            }
        }
    }
}

/** A banner for the bottom edge of a screen without bottom navigation; keeps the system inset even while empty. */
@Composable
fun BottomBanner(placement: String) {
    Box(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
        AdBanner(placement)
    }
}

/** One loaded native ad per placement, reused while scrolling and navigating. */
private object NativeAds {
    private const val EXPIRY_MS = 55 * 60_000L
    val ads = mutableStateMapOf<String, NativeAd>()
    private val loadedAt = HashMap<String, Long>()
    private val loading = HashSet<String>()

    fun load(context: Context, slot: String, unit: String) {
        val fresh = ads[slot] != null && SystemClock.elapsedRealtime() - (loadedAt[slot] ?: 0) < EXPIRY_MS
        if (fresh || !loading.add(slot)) return
        AdLoader.Builder(context.applicationContext, unit)
            .forNativeAd { ad ->
                loading.remove(slot)
                ads.put(slot, ad)?.destroy()
                loadedAt[slot] = SystemClock.elapsedRealtime()
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading.remove(slot)
                }
            })
            .build()
            .loadAd(AdRequest.Builder().build())
    }
}

/** Native ad drawn as one of the app's glass cards; takes no space until an ad has loaded. [small] has no media. */
@Composable
fun AdNative(placement: String, modifier: Modifier = Modifier, small: Boolean = false) {
    val unit = unitFor(placement, AdsConfig::nativeId) ?: return
    val context = LocalContext.current
    val slot = "$placement|$unit"
    LaunchedEffect(slot) { NativeAds.load(context, slot, unit) }
    val ad = NativeAds.ads[slot] ?: return

    val colors = homeColors()
    val accent = MaterialTheme.colorScheme.primary.toArgb()
    val onAccent = MaterialTheme.colorScheme.onPrimary.toArgb()
    AndroidView(
        factory = { LayoutInflater.from(it).inflate(if (small) R.layout.ad_native_small else R.layout.ad_native, null) as NativeAdView },
        modifier = modifier.fillMaxWidth(),
        update = { view ->
            val density = view.resources.displayMetrics.density
            fun rounded(color: Int, radius: Float) = GradientDrawable().apply {
                setColor(color)
                cornerRadius = radius * density
            }
            view.findViewById<View>(R.id.ad_card).background =
                rounded(colors.card.toArgb(), GlassyRadius.Card.value).apply { setStroke(density.toInt(), colors.cardBorder.toArgb()) }

            val badge = view.findViewById<TextView>(R.id.ad_badge)
            badge.background = rounded(accent, 6f)
            badge.setTextColor(onAccent)

            val headline = view.findViewById<TextView>(R.id.ad_headline)
            headline.text = ad.headline
            headline.setTextColor(colors.textPrimary.toArgb())
            view.headlineView = headline

            val body = view.findViewById<TextView>(R.id.ad_body)
            body.text = ad.body
            body.setTextColor(colors.textSecondary.toArgb())
            body.visibility = if (ad.body == null) View.GONE else View.VISIBLE
            view.bodyView = body

            val icon = view.findViewById<ImageView>(R.id.ad_icon)
            icon.setImageDrawable(ad.icon?.drawable)
            icon.visibility = if (ad.icon == null) View.GONE else View.VISIBLE
            view.iconView = icon

            val action = view.findViewById<TextView>(R.id.ad_action)
            action.text = ad.callToAction
            action.background = rounded(accent, GlassyRadius.Button.value)
            action.setTextColor(onAccent)
            action.visibility = if (ad.callToAction == null) View.GONE else View.VISIBLE
            view.callToActionView = action

            view.findViewById<MediaView>(R.id.ad_media)?.let { view.mediaView = it }
            view.setNativeAd(ad)
        },
    )
}

/** Shown while a full-screen ad is on its way, so taps do not land on the screen behind it. */
@Composable
fun AdLoadingDialog() {
    val preparing by Ads.preparing.collectAsStateWithLifecycle()
    if (!preparing) return
    val colors = homeColors()
    Dialog(onDismissRequest = {}) {
        Box(Modifier.clip(RoundedCornerShape(GlassyRadius.Card)).background(colors.card)) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), color = colors.accent, strokeWidth = 2.dp)
                Text(stringResource(R.string.ad_loading), Modifier.padding(start = 16.dp), color = colors.textPrimary)
            }
        }
    }
}
