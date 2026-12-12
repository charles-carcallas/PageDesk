package io.github.artcraftandroid.wordcraft

import io.github.artcraftandroid.wordcraft.engine.RecentFile
import io.github.artcraftandroid.wordcraft.engine.RecentFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentFilesTest {
    @Test
    fun toggleFavoriteFlipsStarAndPreservesOrder() {
        var list = emptyList<RecentFile>()
        list = RecentFiles.applyTouch(list, RecentFile("content://doc/1", "Essay.docx", 1000L, "Downloads"))
        list = RecentFiles.applyTouch(list, RecentFile("content://doc/2", "Notes.docx", 2000L, "This device"))

        assertEquals(listOf("content://doc/2", "content://doc/1"), list.map { it.uri })
        assertFalse(list.first { it.uri == "content://doc/1" }.favorite)

        list = RecentFiles.applyToggleFavorite(list, "content://doc/1")
        assertTrue(list.first { it.uri == "content://doc/1" }.favorite)
        assertFalse(list.first { it.uri == "content://doc/2" }.favorite)
        assertEquals(listOf("content://doc/2", "content://doc/1"), list.map { it.uri })

        list = RecentFiles.applyToggleFavorite(list, "content://doc/1")
        assertFalse(list.first { it.uri == "content://doc/1" }.favorite)
    }

    @Test
    fun touchingStarredDocumentMovesItToTopAndKeepsFavoriteFlag() {
        var list = listOf(
            RecentFile("content://doc/2", "Notes.docx", 2000L, "This device", favorite = false),
            RecentFile("content://doc/1", "Essay.docx", 1000L, "Downloads", favorite = true),
        )
        list = RecentFiles.applyTouch(list, RecentFile("content://doc/1", "Essay.docx", 3000L, "Downloads", favorite = false))

        assertEquals(listOf("content://doc/1", "content://doc/2"), list.map { it.uri })
        assertTrue(list.first().favorite)
        assertEquals(3000L, list.first().opened)
    }
}
