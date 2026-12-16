package com.lumina.glasswidgets.app.core.designsystem.theme

import androidx.compose.material3.Typography

/**
 * Material 3 type scale in `sp`, so it honours the user's font-scale setting.
 *
 * Uses the platform default typeface as a fallback until approved font assets
 * are bundled. Plus Jakarta Sans (proposed) must be licence-checked first.
 */
internal val GlassyTypography: Typography = Typography()
