package com.lumina.glasswidgets.app

import com.lumina.glasswidgets.app.core.ads.Ads
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.ui.GlassyApp
import dagger.hilt.android.AndroidEntryPoint

/** The single activity. Hosts the Compose UI; contains no feature logic. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Same midnight background and mark as the Compose splash; drop the system exit
        // animation so the hand-off is not a second splash experience.
        installSplashScreen().setOnExitAnimationListener { it.remove() }
        // The splash is always dark: light bar icons whatever the device appearance.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val reduceMotion = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        viewModel.beginStartup(reduceMotion)
        Ads.initialize(this)

        setContent {
            val appearance by viewModel.appearance.collectAsStateWithLifecycle()
            val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()
            val darkTheme = appearance.themeMode.isDark()

            // Keep system bar icon contrast in sync with the in-app theme,
            // which may differ from the device setting.
            // While the splash is up (destination unresolved) keep light icons on its dark background.
            val onSplash = startDestination == null
            DisposableEffect(darkTheme, onSplash) {
                val icons = darkTheme || onSplash
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { icons },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { icons },
                )
                onDispose {}
            }

            androidx.compose.runtime.CompositionLocalProvider(
                com.lumina.glasswidgets.app.core.designsystem.glass.art.LocalTemplateArt provides { t, m -> com.lumina.glasswidgets.app.ui.TemplateArt(t, m) },
            ) {
            GlassyTheme(darkTheme = darkTheme, amoled = appearance.themeMode == ThemeMode.AMOLED, accent = appearance.accent) {
                // The system setting always wins; the app toggle can only remove more motion.
                GlassyApp(startDestination, reduceMotion || !appearance.animations, viewModel::completeOnboarding)
            }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Ads.onAppStarted(this)
    }

    override fun onResume() {
        super.onResume()
        Ads.leftByOwnLaunch = false
    }

    override fun onStop() {
        Ads.onAppStopped(this)
        super.onStop()
    }

    /** Every screen this app opens (pickers, Android settings) passes here. */
    @Deprecated("Deprecated in Java")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        Ads.leftByOwnLaunch = true
        @Suppress("DEPRECATION")
        super.startActivityForResult(intent, requestCode, options)
    }
}

@Composable
internal fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK, ThemeMode.AMOLED -> true
}
