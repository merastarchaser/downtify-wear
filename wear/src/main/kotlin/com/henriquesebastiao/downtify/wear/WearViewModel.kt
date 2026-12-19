package com.henriquesebastiao.downtify.wear

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.henriquesebastiao.downtify.core.data.NetworkMonitor
import com.henriquesebastiao.downtify.core.data.ServerResult
import com.henriquesebastiao.downtify.core.data.catalog.CatalogRepository
import com.henriquesebastiao.downtify.core.data.catalog.CatalogSearch
import com.henriquesebastiao.downtify.core.data.catalog.ServerQueueRepository
import com.henriquesebastiao.downtify.core.data.discover.DiscoverRepository
import com.henriquesebastiao.downtify.core.data.library.LibraryRepository
import com.henriquesebastiao.downtify.core.data.library.LibraryTrashRepository
import com.henriquesebastiao.downtify.core.data.library.TrashFailure
import com.henriquesebastiao.downtify.core.data.offline.OfflineArtwork
import com.henriquesebastiao.downtify.core.data.offline.OfflineRepository
import com.henriquesebastiao.downtify.core.data.podcasts.PodcastsRepository
import com.henriquesebastiao.downtify.core.data.session.ConnectionState
import com.henriquesebastiao.downtify.core.data.session.ServerRepository
import com.henriquesebastiao.downtify.core.data.settings.SettingsRepository
import com.henriquesebastiao.downtify.core.data.similar.SimilarRepository
import com.henriquesebastiao.downtify.core.data.sync.SyncCoordinator
import com.henriquesebastiao.downtify.core.model.CatalogLinks
import com.henriquesebastiao.downtify.core.model.DiscoverCollections
import com.henriquesebastiao.downtify.core.model.PlaybackContext
import com.henriquesebastiao.downtify.core.model.PlaybackContextType
import com.henriquesebastiao.downtify.core.model.Playlist
import com.henriquesebastiao.downtify.core.model.PodcastEpisode
import com.henriquesebastiao.downtify.core.model.PodcastShow
import com.henriquesebastiao.downtify.core.model.RemoteAlbum
import com.henriquesebastiao.downtify.core.model.RemoteSong
import com.henriquesebastiao.downtify.core.model.ResolvedLink
import com.henriquesebastiao.downtify.core.model.Track
import com.henriquesebastiao.downtify.core.model.TrashItem
import com.henriquesebastiao.downtify.core.model.TrashPreview
import com.henriquesebastiao.downtify.core.player.PlayerController
import com.henriquesebastiao.downtify.core.player.RemotePlayback
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// This facade binds the watch's compact routes to the existing shared repositories.
@Suppress("LongParameterList", "TooManyFunctions")
@HiltViewModel
class WearViewModel @Inject constructor(
    val volume: CrownVolume,
    val songDownloads: SongDownloads,
    val network: NetworkMonitor,
    val artwork: OfflineArtwork,
    val trash: LibraryTrashRepository,
    val server: ServerRepository,
    val library: LibraryRepository,
    val offline: OfflineRepository,
    val player: PlayerController,
    val settings: SettingsRepository,
    val queue: ServerQueueRepository,
    private val catalog: CatalogRepository,
    private val remote: RemotePlayback,
    val podcasts: PodcastsRepository,
    private val discover: DiscoverRepository,
    private val similar: SimilarRepository,
    private val sync: SyncCoordinator,
) : ViewModel() {
    val menu = MutableStateFlow<WearMenu?>(null)
    val online = MutableStateFlow(false)
    val ready = MutableStateFlow(false)
    val message = MutableStateFlow("")
    var queryText by mutableStateOf("")
        private set
    val query = MutableStateFlow("")
    val searching = MutableStateFlow(false)
    val results = MutableStateFlow(CatalogSearch(emptyList(), emptyList()))
    val link = MutableStateFlow<ResolvedLink?>(null)
    val suggestions = MutableStateFlow<DiscoverCollections?>(null)
    val shows = MutableStateFlow<List<PodcastShow>>(emptyList())
    val showEpisodes = MutableStateFlow<List<PodcastEpisode>>(emptyList())
    val related = MutableStateFlow<List<RemoteSong>>(emptyList())
    val trashItems = MutableStateFlow<List<TrashItem>>(emptyList())
    val exclusions = MutableStateFlow<List<TrashItem>>(emptyList())
    val trashTotal = MutableStateFlow(0)
    val trashPreview = MutableStateFlow<TrashPreview?>(null)
    val trashBusy = MutableStateFlow(false)
    private var searchJob: Job? = null
    init {
        viewModelScope.launch {
            server.ensureLoaded()
            ready.value = true
            combine(server.session, network.status, ProcessLifecycleOwner.get().lifecycle.currentStateFlow) {
                    session,
                    status,
                    lifecycle,
                ->
                session != null && status.online && lifecycle.isAtLeast(Lifecycle.State.STARTED)
            }.collectLatest { canReach ->
                online.value = false
                if (canReach) {
                    while (isActive) {
                        online.value = server.refresh() == ConnectionState.Connected
                        delay(20_000)
                    }
                }
            }
        }
    }
    fun refresh() {
        sync.requestSync()
        offline.retryDownloads()
        viewModelScope.launch {
            online.value =
                server.refresh() == ConnectionState.Connected
        }
    }
    fun search(text: String) {
        // Keep the IME value in synchronous snapshot state; a flow round-trip can discard Wear's final commit.
        queryText = text
        query.value = text
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            results.value = CatalogSearch(emptyList(), emptyList())
            link.value = null
            if (text.trim().length < 2) {
                searching.value = false
                return@launch
            }
            searching.value = true
            try {
                delay(600)
                if (CatalogLinks.isLink(text)) {
                    withResult(catalog.resolve(text)) { link.value = it }
                } else {
                    withResult(catalog.search(text)) { results.value = it }
                }
            } finally {
                searching.value = false
            }
        }
    }
    fun play(tracks: List<Track>, index: Int, from: PlaybackContext, shuffle: Boolean = false) =
        player.play(tracks, index, from, shuffle)
    fun keep(type: PlaybackContextType, id: String, enabled: Boolean) = viewModelScope.launch {
        offline.setKept(type, id, enabled)
    }
    fun like(track: Track) = viewModelScope.launch {
        if (!library.setLiked(track.id, track.id !in library.likedIds.value)) {
            message.value =
                "No se pudo guardar en el servidor"
        }
    }
    fun favorite(playlist: Playlist) = viewModelScope.launch {
        if (!library.setPlaylistFavorite(playlist.name, !playlist.favorite)) {
            message.value =
                "No se pudo guardar el favorito"
        }
    }
    fun playRemote(song: RemoteSong, songs: List<RemoteSong>) = viewModelScope.launch {
        if (!remote.play(
                songs,
                songs.indexOf(song).coerceAtLeast(0),
                PlaybackContext(PlaybackContextType.Songs, "", "Search"),
            )
        ) {
            message.value = "No se pudo iniciar el streaming"
        }
    }
    fun download(song: RemoteSong) = viewModelScope.launch { songDownloads.enqueue(song) }
    fun keepTrack(track: Track, enabled: Boolean) = keep(PlaybackContextType.Track, track.id, enabled)
    fun downloadAlbum(album: RemoteAlbum) = viewModelScope.launch {
        withResult(catalog.downloadAlbum(album)) {
            message.value =
                "Álbum solicitado al servidor. Después guárdalo en el reloj desde Library."
        }
    }
    fun downloadLink(value: ResolvedLink) = viewModelScope.launch {
        withResult(catalog.download(value.tracks, value.url.takeIf(CatalogLinks::isPlaylist))) {
            message.value =
                "Solicitud enviada al servidor"
        }
    }
    fun discover() = viewModelScope.launch {
        message.value = "Cargando recomendaciones…"
        withResult(discover.collections()) {
            suggestions.value = it
            message.value = ""
        }
    }
    fun related(track: Track) = viewModelScope.launch {
        withResult(similar.similar(track.artist, track.displayTitle)) { related.value = it }
    }
    fun loadShows() = viewModelScope.launch { withResult(podcasts.shows()) { shows.value = it } }
    fun loadEpisodes(show: PodcastShow) = viewModelScope.launch {
        showEpisodes.value = emptyList()
        withResult(podcasts.episodes(show.id)) { showEpisodes.value = it.episodes }
    }
    fun playEpisode(episode: PodcastEpisode, show: PodcastShow) = viewModelScope.launch {
        if (episode.filename != null) {
            player.playEpisode(episode, show)
        } else {
            withResult(podcasts.download(episode.id)) {
                player.playEpisode(it, show)
                loadEpisodes(show)
            }
        }
    }
    fun markPlayed(episode: PodcastEpisode, show: PodcastShow) = viewModelScope.launch {
        withResult(podcasts.setPlayed(episode.id, !episode.played)) { loadEpisodes(show) }
    }
    fun loadTrash(more: Boolean = false) = trashAction {
        trash.refreshCapability()
        val page = trash.page(if (more) trashItems.value.size else 0, "")
        trashItems.value = if (more) trashItems.value + page.items else page.items
        trashTotal.value = page.total
        exclusions.value = trash.exclusions()
    }
    fun previewTrash(tracks: List<Track>) = trashAction { trashPreview.value = trash.preview(tracks.map { it.id }) }
    fun confirmTrash() = trashAction {
        trashPreview.value?.let {
            trash.confirm(it.confirmation)
            trashPreview.value = null
            sync.requestSync()
            message.value =
                "Moviendo a la papelera del servidor"
        }
    }
    fun restoreTrash(item: TrashItem) = trashAction {
        trash.restore(listOf(item.id))
        loadTrash()
        sync.requestSync()
    }
    fun retryTrash(item: TrashItem) = trashAction {
        trash.retry(listOf(item.id))
        loadTrash()
    }
    fun allowDownload(item: TrashItem) = trashAction {
        trash.allowDownload(listOf(item.id))
        loadTrash()
    }
    private fun trashAction(block: suspend () -> Unit) = viewModelScope.launch {
        trashBusy.value = true
        try {
            block()
        } catch (
            e: CancellationException,
        ) {
            throw e
        } catch (
            e: TrashFailure,
        ) {
            message.value = "No se pudo completar la operación: ${e.code}"
        } finally {
            trashBusy.value = false
        }
    }
    private inline fun <T> withResult(result: ServerResult<T>, block: (T) -> Unit) {
        when (result) {
            is ServerResult.Ok -> block(result.value)

            ServerResult.Unreachable ->
                message.value =
                    "Servidor no disponible. Tus descargas siguen en Library y Downloads."

            is ServerResult.Failed ->
                message.value =
                    "El servidor respondió con error ${result.status ?: "desconocido"}"
        }
    }
}
