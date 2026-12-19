package com.henriquesebastiao.downtify.wear

import com.henriquesebastiao.downtify.core.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLibraryTest {
    private fun track(id: String) = Track(
        id, "$id.mp3", id, "Artist", emptyList(), "Album", "Artist", "album", "artist",
        1, "2026", 180.0, "mp3", 128, 44100, 2, 1000, 0, false, emptyList(),
    )

    @Test fun offlineQueueExcludesPendingFilesAndPreservesPlaylistOrder() {
        val tracks = listOf(track("b"), track("pending"), track("a"), track("b"))
        assertEquals(listOf("b", "a", "b"), OfflineLibrary.available(tracks, setOf("a", "b"), true).map { it.id })
    }

    @Test fun noCompletedDownloadsNeverFallsBackToStreaming() {
        assertTrue(OfflineLibrary.available(listOf(track("a")), emptySet(), true).isEmpty())
    }

    @Test fun onlineModeKeepsTheWholeCollection() {
        val tracks = listOf(track("b"), track("a"))
        assertEquals(tracks, OfflineLibrary.available(tracks, emptySet(), false))
    }
}
