package com.lumina.glasswidgets.app.domain.design

/** One launchable app the user may pin to an App Shortcuts widget. */
data class AppEntry(val packageName: String, val label: String)

interface InstalledApps {
    /** Launchable apps, sorted by label. Only apps with a launcher activity are visible (see <queries> in the manifest). */
    suspend fun launchable(): List<AppEntry>
}

/** App-private storage for Photo widget images. Nothing outside the app's own directory is ever read after import. */
interface PhotoAssets {
    /** Copies and downsamples the picked image; returns the stored file name, or null when it cannot be decoded. */
    suspend fun import(uri: String): String?

    /** Deletes stored photos that no saved design or draft references. */
    suspend fun cleanup()
}
