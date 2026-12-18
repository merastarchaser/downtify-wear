package com.henriquesebastiao.downtify.wear

import com.henriquesebastiao.downtify.core.model.RemoteSong
import com.henriquesebastiao.downtify.core.model.Track

/** Prefer stable IDs; never silently choose between different editions with ambiguous tags. */
object SongDownloadMatcher {
    fun find(song: RemoteSong, tracks: List<Track>): Track? {
        tracks.firstOrNull { it.id == song.id }?.let { return it }
        val candidates = tracks.filter {
            it.displayTitle.trim().equals(song.title.trim(), ignoreCase = true) &&
                (song.artist.isBlank() || it.displayArtist.trim().equals(song.artist.trim(), ignoreCase = true))
        }
        val album = candidates.filter { it.album.trim().equals(song.album.trim(), ignoreCase = true) }
        return if (song.album.isNotBlank() && album.isNotEmpty()) album.singleOrNull() else candidates.singleOrNull()
    }
}
