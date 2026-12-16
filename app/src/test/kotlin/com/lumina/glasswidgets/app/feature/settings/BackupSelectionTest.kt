package com.lumina.glasswidgets.app.feature.settings

import com.lumina.glasswidgets.app.domain.backup.BackupContent
import com.lumina.glasswidgets.app.domain.backup.BackupInventory
import com.lumina.glasswidgets.app.feature.settings.presentation.BackupSelection
import com.lumina.glasswidgets.app.feature.settings.presentation.selection
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSelectionTest {
    private val inventory = BackupInventory(2, 1, 0, setOf("a", "b"), setOf("b", "c"), 2, 1)

    @Test fun photosFollowTheChosenDesignsAndAnEmptyChoiceIsBlocked() {
        assertEquals(BackupSelection(3, 3, false), inventory.selection(BackupContent.entries.toSet()))
        assertEquals(BackupSelection(2, 1, false), inventory.selection(setOf(BackupContent.DRAFTS)))
        assertEquals(BackupSelection(0, 0, true), inventory.selection(setOf(BackupContent.PHOTOS, BackupContent.FAVOURITES)))
        assertEquals(BackupSelection(0, 0, false), inventory.selection(setOf(BackupContent.PREFERENCES)))
    }
}
