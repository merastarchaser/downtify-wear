package com.henriquesebastiao.downtify.wear

import com.henriquesebastiao.downtify.core.model.Album
import com.henriquesebastiao.downtify.core.model.Artist
import com.henriquesebastiao.downtify.core.model.CatalogSource
import com.henriquesebastiao.downtify.core.model.Playlist
import com.henriquesebastiao.downtify.core.model.RemoteSong
import com.henriquesebastiao.downtify.core.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WearChangesTest {
    private fun track(id: String, title: String = id, album: String = "Album") = Track(
        id, "$id.mp3", title, "Artist",
        listOf(
            "Artist",
        ),
        album, "Artist", "album", "artist", 1, "2026", 180.0, "mp3", 128, 44100, 2, 1000, 0, true, emptyList(),
    )
    private fun song(id: String, title: String, album: String = "Album") =
        RemoteSong(id, title, listOf("Artist"), album, "", 180, "", CatalogSource.YouTube, "", "", "{}")

    @Test fun smallCrownEventsAccumulateIntoOneVolumeStep() {
        val crown = CrownSteps()
        assertEquals(0, crown.consume(10f))
        assertEquals(0, crown.consume(10f))
        assertEquals(1, crown.consume(4f))
        assertEquals(-1, crown.consume(-24f))
    }

    @Test fun reversingCrownDoesNotRequireUnwindingPreviousDirection() {
        val crown = CrownSteps()
        crown.consume(23f)
        assertEquals(-1, crown.consume(-24f))
    }

    @Test fun invalidRotaryValuesAreIgnored() {
        val crown = CrownSteps()
        assertEquals(0, crown.consume(Float.NaN))
        assertEquals(0, crown.consume(Float.POSITIVE_INFINITY))
        assertEquals(1, crown.consume(24f))
    }

    @Test fun crownResetDoesNotCarryTicksAcrossScreens() {
        val crown = CrownSteps()
        crown.consume(23f)
        crown.reset()
        assertEquals(0, crown.consume(1f))
    }

    @Test fun homeHidesEveryServerOnlyItemWhenOffline() {
        val home = HomeCatalog.from(listOf(track("a")), listOf(Playlist("Mix", false, "", listOf("a"))), false)
        assertTrue(home.playlists.isEmpty())
        assertTrue(home.singles.isEmpty())
    }

    @Test fun homeShowsOnlySongsOutsideNormalPlaylists() {
        val tracks = listOf(track("a"), track("b"), track("c"))
        val home = HomeCatalog.from(
            tracks,
            listOf(Playlist("Mix", false, "", listOf("a", "b")), Playlist("Liked", true, "", listOf("c"))),
            true,
        )
        assertEquals(listOf("Mix"), home.playlists.map { it.name })
        assertEquals(listOf("c"), home.singles.map { it.id })
    }

    @Test fun matchingPrefersStableIdEvenIfTagsChanged() {
        val tracks = listOf(track("a", "Renamed"))
        assertEquals("a", SongDownloadMatcher.find(song("a", "Original"), tracks)?.id)
    }

    @Test fun searchDownloadSelectsTheRequestedEdition() {
        val tracks = listOf(track("a", "Song", "Live"), track("b", "Song", "Studio"))
        assertEquals("b", SongDownloadMatcher.find(song("remote", "Song", "Studio"), tracks)?.id)
    }

    @Test fun ambiguousRemoteMatchDoesNotDownloadAnArbitraryEdition() {
        val tracks = listOf(track("a", "Song"), track("b", "Song"))
        assertNull(SongDownloadMatcher.find(song("remote", "Song"), tracks))
    }
}
