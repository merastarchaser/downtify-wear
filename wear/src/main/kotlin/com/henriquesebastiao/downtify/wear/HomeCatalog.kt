package com.henriquesebastiao.downtify.wear

import com.henriquesebastiao.downtify.core.model.Playlist
import com.henriquesebastiao.downtify.core.model.Track

data class HomeCatalog(val playlists: List<Playlist>, val singles: List<Track>) {
    companion object {
        fun from(tracks: List<Track>, playlists: List<Playlist>, online: Boolean): HomeCatalog {
            if (!online) return HomeCatalog(emptyList(), emptyList())
            val lists = playlists.filterNot { it.liked }
            val listedIds = lists.flatMapTo(mutableSetOf()) { it.trackIds }
            return HomeCatalog(lists, tracks.filterNot { it.id in listedIds }.sortedByDescending { it.added })
        }
    }
}

sealed interface WearMenu {
    data class Song(val track: Track) : WearMenu
    data class Remote(val song: com.henriquesebastiao.downtify.core.model.RemoteSong) : WearMenu
    data class ListMenu(val playlist: Playlist) : WearMenu
}
