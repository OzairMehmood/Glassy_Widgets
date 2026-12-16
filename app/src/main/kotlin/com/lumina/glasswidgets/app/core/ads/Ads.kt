package com.lumina.glasswidgets.app.core.ads

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import com.lumina.glasswidgets.app.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonObject

private const val TAG = "Ads"
private const val STARTUP_WAIT_MS = 2_000L
private const val LOAD_WAIT_MS = 3_500L
// Rewarded ads are video and the user asked for this one, so it gets much longer.
private const val REWARDED_WAIT_MS = 15_000L
private const val INTER_EXPIRY_MS = 55 * 60_000L
private const val APP_OPEN_EXPIRY_MS = 4 * 60 * 60_000L
private const val CLICKS_PER_INTERSTITIAL = 3

/** Ad SDK start-up, Remote Config, and the three full-screen formats. Main thread only. */
object Ads {
    val config = MutableStateFlow(JsonObject(emptyMap()))
    /** True once the SDK is up and Remote Config answered (or took too long); no ad is requested earlier. */
    val ready = MutableStateFlow(false)
    /** True while a full-screen ad is being waited for; the UI shows a loading dialog. */
    val preparing = MutableStateFlow(false)

    private val configLoaded = MutableStateFlow(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val main = Handler(Looper.getMainLooper())
    private var started = false

    private var showing = false
    private var interstitial: InterstitialAd? = null
    private var interstitialAt = 0L
    private var interstitialLoading = false
    private var waiting: Activity? = null
    private var onDone: (() -> Unit)? = null
    private var clicks = 0

    private var rewarded: RewardedAd? = null
    private var rewardedAt = 0L
    private var rewardedLoading = false
    /** Set while the user waits for the video; called with null when it cannot be had. */
    private var rewardedWaiter: ((RewardedAd?) -> Unit)? = null
    private val rewardedTimeout = Runnable { deliverRewarded(null) }
    private var adFree = false

    private var appOpen: AppOpenAd? = null
    private var appOpenAt = 0L
    private var appOpenLoading = false
    private var backgrounded = false

    /** Set when this app itself opens another screen (picker, Android settings): coming back shows no ad. */
    var leftByOwnLaunch = false

    private val timeout = Runnable {
        if (waiting != null) {
            waiting = null
            preparing.value = false
            finish()
        }
    }

    fun isOn(key: String) = AdsConfig.isOn(config.value, key)

    /** Call from Application. Without google-services.json there is no Firebase and every ad is a test ad. */
    fun fetchConfig(context: Context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            configLoaded.value = true
            return
        }
        val remote = FirebaseRemoteConfig.getInstance()
        val debug = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        remote.setConfigSettingsAsync(
            FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(if (debug) 0 else 3_600).build(),
        ).addOnCompleteListener {
            apply(remote) // last fetched values, usable while offline
            remote.fetchAndActivate().addOnCompleteListener {
                apply(remote)
                configLoaded.value = true
            }
        }
        remote.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                remote.activate().addOnCompleteListener { apply(remote) }
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Log.w(TAG, "Remote Config updates unavailable", error)
            }
        })
    }

    private fun apply(remote: FirebaseRemoteConfig) {
        val raw = remote.getString(AdsConfig.REMOTE_KEY)
        if (raw.isBlank()) return
        val parsed = AdsConfig.parse(raw)
        if (parsed != null) {
            // A cached ad belongs to the unit ID it was loaded with; drop it when that ID changes.
            if (AdsConfig.interId(parsed) != AdsConfig.interId(config.value)) interstitial = null
            if (AdsConfig.appOpenId(parsed) != AdsConfig.appOpenId(config.value)) appOpen = null
            if (AdsConfig.rewardedId(parsed) != AdsConfig.rewardedId(config.value)) rewarded = null
            config.value = parsed
        } else {
            FirebaseCrashlytics.getInstance().recordException(IllegalStateException("${AdsConfig.REMOTE_KEY} is not a JSON object"))
        }
    }

    fun initialize(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        scope.launch {
            val sdk = CompletableDeferred<Unit>()
            withContext(Dispatchers.IO) { MobileAds.initialize(app) { sdk.complete(Unit) } }
            sdk.await()
            withTimeoutOrNull(STARTUP_WAIT_MS) { configLoaded.first { it } }
            ready.value = true
            preloadInterstitial(app)
        }
    }

    suspend fun awaitReady() {
        withTimeoutOrNull(STARTUP_WAIT_MS + 500) { ready.first { it } }
    }

    /** Runs [action] so that the click behind it neither shows nor counts towards an interstitial. */
    fun withoutAd(action: () -> Unit) {
        adFree = true
        try {
            action()
        } finally {
            adFree = false
        }
    }

    /**
     * Runs [done] after the ad, or at once when there is none to show. [everyClick] shows only every third time.
     * A second call while one is pending only replaces [done], so a recreated screen still moves on.
     */
    fun showInterstitial(activity: Activity?, key: String, everyClick: Boolean = false, done: () -> Unit) {
        if (showing || waiting != null) {
            onDone = done
            if (waiting != null) waiting = activity
            return
        }
        if (adFree || activity == null || !ready.value || !isOn(key)) return done()
        if (everyClick && ++clicks % CLICKS_PER_INTERSTITIAL != 0) {
            if (clicks % CLICKS_PER_INTERSTITIAL == CLICKS_PER_INTERSTITIAL - 1) preloadInterstitial(activity)
            return done()
        }
        onDone = done
        val cached = interstitial?.takeIf { SystemClock.elapsedRealtime() - interstitialAt < INTER_EXPIRY_MS }
        interstitial = null
        if (cached != null) return present(activity, cached)
        waiting = activity
        preparing.value = true
        main.postDelayed(timeout, LOAD_WAIT_MS)
        preloadInterstitial(activity)
    }

    private fun preloadInterstitial(context: Context) {
        val fresh = interstitial != null && SystemClock.elapsedRealtime() - interstitialAt < INTER_EXPIRY_MS
        if (!ready.value || !isOn(AdsConfig.ALL) || fresh || interstitialLoading) return
        interstitialLoading = true
        InterstitialAd.load(
            context.applicationContext, AdsConfig.interId(config.value), AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialLoading = false
                    val activity = waiting
                    waiting = null
                    preparing.value = false
                    if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
                        present(activity, ad)
                    } else {
                        interstitial = ad
                        interstitialAt = SystemClock.elapsedRealtime()
                        if (activity != null) finish()
                    }
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial failed: ${error.message}")
                    interstitialLoading = false
                    timeout.run()
                }
            },
        )
    }

    private fun present(activity: Activity, ad: InterstitialAd) {
        showing = true
        main.removeCallbacks(timeout)
        val app = activity.applicationContext
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = closed()
            override fun onAdFailedToShowFullScreenContent(error: AdError) = closed()
            private fun closed() {
                showing = false
                preloadInterstitial(app)
                finish()
            }
        }
        ad.show(activity)
    }

    private fun finish() {
        main.removeCallbacks(timeout)
        val next = onDone
        onDone = null
        next?.invoke()
    }

    fun preloadRewarded(context: Context) {
        if (!isOn(AdsConfig.MATERIAL_REWARDED) || rewardedLoading || freshRewarded() != null) return
        rewardedLoading = true
        RewardedAd.load(
            context.applicationContext, AdsConfig.rewardedId(config.value), AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedLoading = false
                    rewarded = ad
                    rewardedAt = SystemClock.elapsedRealtime()
                    deliverRewarded(ad)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Rewarded failed: ${error.code} ${error.message}")
                    rewardedLoading = false
                    deliverRewarded(null)
                }
            },
        )
    }

    /**
     * Runs [reward] once the user has watched the whole ad; closing it early earns nothing, and no ad
     * (offline, no fill) earns nothing either. Only the Remote Config switch gives it away for free.
     */
    fun showRewarded(activity: Activity?, reward: () -> Unit) {
        if (showing || preparing.value || activity == null) return
        if (!isOn(AdsConfig.MATERIAL_REWARDED)) return reward()
        rewardedWaiter = { ad ->
            if (!activity.isFinishing && !activity.isDestroyed) {
                if (ad == null) unavailable(activity) else presentRewarded(activity, ad, reward)
            }
        }
        freshRewarded()?.let { return deliverRewarded(it) }
        preparing.value = true
        main.postDelayed(rewardedTimeout, REWARDED_WAIT_MS)
        preloadRewarded(activity)
    }

    private fun freshRewarded() = rewarded?.takeIf { SystemClock.elapsedRealtime() - rewardedAt < INTER_EXPIRY_MS }

    private fun deliverRewarded(ad: RewardedAd?) {
        val waiter = rewardedWaiter ?: return
        rewardedWaiter = null
        main.removeCallbacks(rewardedTimeout)
        preparing.value = false
        waiter(ad)
    }

    private fun presentRewarded(activity: Activity, ad: RewardedAd, reward: () -> Unit) {
        rewarded = null
        showing = true
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showing = false
                // No interstitial straight after a rewarded ad.
                if (earned) withoutAd(reward)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showing = false
                unavailable(activity)
            }
        }
        ad.show(activity) { earned = true }
    }

    private fun unavailable(context: Context) =
        Toast.makeText(context, R.string.ad_unlock_failed, Toast.LENGTH_LONG).show()

    /** From Activity.onStop. An app-open ad is only requested once the user has really left. */
    fun onAppStopped(activity: Activity) {
        if (activity.isChangingConfigurations || showing || leftByOwnLaunch) return
        backgrounded = true
        val fresh = appOpen != null && SystemClock.elapsedRealtime() - appOpenAt < APP_OPEN_EXPIRY_MS
        if (!ready.value || !isOn(AdsConfig.APP_OPEN) || fresh || appOpenLoading) return
        appOpenLoading = true
        AppOpenAd.load(
            activity.applicationContext, AdsConfig.appOpenId(config.value), AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenLoading = false
                    appOpen = ad
                    appOpenAt = SystemClock.elapsedRealtime()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "App open failed: ${error.message}")
                    appOpenLoading = false
                }
            },
        )
    }

    /** From Activity.onStart. Never on a cold start, because nothing was backgrounded yet. */
    fun onAppStarted(activity: Activity) {
        if (!backgrounded) return
        backgrounded = false
        val ad = appOpen?.takeIf { SystemClock.elapsedRealtime() - appOpenAt < APP_OPEN_EXPIRY_MS } ?: return
        if (showing || waiting != null || !isOn(AdsConfig.APP_OPEN)) return
        appOpen = null
        showing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showing = false
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                showing = false
            }
        }
        ad.show(activity)
    }
}
