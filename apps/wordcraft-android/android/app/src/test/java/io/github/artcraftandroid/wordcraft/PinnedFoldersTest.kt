package io.github.artcraftandroid.wordcraft

import io.github.artcraftandroid.wordcraft.engine.FolderEntry
import io.github.artcraftandroid.wordcraft.engine.PinnedFolder
import io.github.artcraftandroid.wordcraft.engine.PinnedFolders
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinnedFoldersTest {
    @Test
    fun pinDeduplicatesAndMovesFolderToFront() {
        val initial = listOf(
            PinnedFolder("content://tree/a", "School", "This device", 10L),
            PinnedFolder("content://tree/b", "Thesis", "This device", 20L),
        )
        val updated = PinnedFolders.applyPin(initial, PinnedFolder("content://tree/b", "Thesis", "This device", 30L))
        assertEquals(2, updated.size)
        assertEquals("content://tree/b", updated[0].treeUri)
        assertEquals(30L, updated[0].added)
    }

    @Test
    fun unpinRemovesOnlyMatchingFolder() {
        val initial = listOf(
            PinnedFolder("content://tree/a", "School", "This device", 10L),
            PinnedFolder("content://tree/b", "Thesis", "This device", 20L),
        )
        val updated = PinnedFolders.applyUnpin(initial, "content://tree/a")
        assertEquals(listOf("content://tree/b"), updated.map { it.treeUri })
    }

    @Test
    fun supportedDocumentFilteringRejectsHiddenAndNonDocFiles() {
        assertTrue(PinnedFolders.isSupportedDocument("Chapter1.docx", null))
        assertTrue(PinnedFolders.isSupportedDocument("notes.odt", null))
        assertTrue(PinnedFolders.isSupportedDocument("readme.txt", "text/plain"))
        assertFalse(PinnedFolders.isSupportedDocument(".hidden.docx", null))
        assertFalse(PinnedFolders.isSupportedDocument("photo.png", "image/png"))
        assertFalse(PinnedFolders.isSupportedDocument("slides.pptx", "application/vnd.ms-powerpoint"))
    }

    @Test
    fun sortEntriesPlacesSubfoldersAlphaFirstThenNewestDocs() {
        val entries = listOf(
            FolderEntry("1", "u1", "OldReport.docx", false, 100L, 1024L),
            FolderEntry("2", "u2", "Zebra", true, 50L, 0L),
            FolderEntry("3", "u3", "NewEssay.docx", false, 500L, 2048L),
            FolderEntry("4", "u4", "Assignments", true, 10L, 0L),
        )
        val sorted = PinnedFolders.sortEntries(entries)
        assertEquals(listOf("Assignments", "Zebra", "NewEssay.docx", "OldReport.docx"), sorted.map { it.name })
    }
}
