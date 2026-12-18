package com.henriquesebastiao.downtify.wear

import com.henriquesebastiao.downtify.core.model.Track

/** Keep the visible order and duplicates in playlists; an offline queue contains complete copies only. */
object OfflineLibrary {
    fun available(tracks: List<Track>, downloaded: Set<String>, downloadedOnly: Boolean): List<Track> =
        if (downloadedOnly) tracks.filter { it.id in downloaded } else tracks
}
