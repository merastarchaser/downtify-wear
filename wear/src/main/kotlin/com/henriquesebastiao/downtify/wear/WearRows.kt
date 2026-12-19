
package com.henriquesebastiao.downtify.wear

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.henriquesebastiao.downtify.core.model.PlaybackContext
import com.henriquesebastiao.downtify.core.model.PlaybackContextType
import com.henriquesebastiao.downtify.core.model.Playlist
import com.henriquesebastiao.downtify.core.model.RemoteSong
import com.henriquesebastiao.downtify.core.model.Track
import com.henriquesebastiao.downtify.core.network.ServerUrls
import kotlinx.coroutines.launch

@Composable
internal fun artworkData(vm: WearViewModel, track: Track?, remoteUrl: String? = null): Any? {
    val revision by vm.artwork.changes.collectAsStateWithLifecycle()
    val session by vm.server.session.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val local = remember(track?.id, revision, session) { track?.id?.let(vm.artwork::file) }
    return local ?: if (online) {
        if (track?.hasCover ==
            true
        ) {
            session?.baseUrl?.let { ServerUrls.cover(it, track.id, 600) }
        } else {
            remoteUrl?.takeIf { it.isNotBlank() }
        }
    } else {
        null
    }
}

@Composable
internal fun Artwork(data: Any?, size: Int = 40) {
    val shape = RoundedCornerShape(if (size > 60) 20.dp else 10.dp)
    if (data != null) {
        AsyncImage(
            ImageRequest.Builder(LocalContext.current).data(data).size(if (size > 60) 480 else 100).build(),
            null,
            Modifier.size(size.dp).clip(shape),
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            Modifier.size(size.dp).clip(shape).background(Brush.linearGradient(listOf(Color(0xFF526B31), Surface))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_music_note), null, Modifier.size((size / 2).dp), tint = Lime)
        }
    }
}

@Composable
internal fun MediaRow(
    title: String,
    subtitle: String,
    data: Any?,
    menuLabel: String,
    downloaded: Boolean = false,
    onClick: () -> Unit,
    onMenu: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(
            RoundedCornerShape(22.dp),
        ).background(Surface.copy(alpha = .92f)).padding(start = 9.dp, end = 3.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(data, 36)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (downloaded) "↓ $subtitle" else subtitle,
                    color = if (downloaded) Lime else Muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Button(
            onClick = onMenu,
            modifier = Modifier.size(40.dp),
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.Transparent, contentColor = Muted),
        ) {
            Icon(painterResource(R.drawable.ic_more_vert), menuLabel, Modifier.size(20.dp))
        }
    }
}

@Composable
internal fun TrackRow(vm: WearViewModel, track: Track, play: () -> Unit) {
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    MediaRow(
        track.displayTitle,
        track.displayArtist,
        artworkData(vm, track),
        "Opciones de ${track.displayTitle}",
        track.id in offline?.files.orEmpty(),
        play,
    ) {
        vm.menu.value = WearMenu.Song(track)
    }
}

@Composable
internal fun RemoteRow(vm: WearViewModel, song: RemoteSong, songs: List<RemoteSong>) {
    val snapshot by vm.library.library.collectAsStateWithLifecycle()
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    val pending by vm.songDownloads.pending.collectAsStateWithLifecycle()
    val local = remember(snapshot, song) { SongDownloadMatcher.find(song, snapshot?.tracks.orEmpty()) }
    val request = pending.firstOrNull { it.song.id == song.id }
    val subtitle = when {
        request?.failure != null -> "Error de descarga"
        request != null -> "Descarga pendiente"
        else -> song.artist
    }
    MediaRow(
        title = song.title,
        subtitle = subtitle,
        data = artworkData(vm, local, song.coverUrl),
        menuLabel = "Opciones de ${song.title}",
        downloaded = local?.id in offline?.files.orEmpty(),
        onClick = {
            if (local != null) {
                vm.play(listOf(local), 0, PlaybackContext(PlaybackContextType.Track, local.id, local.displayTitle))
            } else {
                vm.playRemote(song, songs)
            }
        },
        onMenu = { vm.menu.value = WearMenu.Remote(song) },
    )
}

@Composable
internal fun PlaylistRow(vm: WearViewModel, playlist: Playlist, open: () -> Unit) {
    val snapshot by vm.library.library.collectAsStateWithLifecycle()
    val session by vm.server.session.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val track = playlist.trackIds.firstNotNullOfOrNull { snapshot?.byId?.get(it)?.takeIf { t -> t.hasCover } }
    val cover = if (playlist.cover.isNotBlank() &&
        online
    ) {
        session?.baseUrl?.let { ServerUrls.playlistCover(it, playlist.cover) }
    } else {
        artworkData(vm, track)
    }
    MediaRow(
        playlist.title,
        if (playlist.trackIds.size ==
            1
        ) {
            "1 canción"
        } else {
            "${playlist.trackIds.size} canciones"
        },
        cover,
        "Opciones de ${playlist.title}",
        onClick = open,
    ) {
        vm.menu.value =
            WearMenu.ListMenu(playlist)
    }
}

@Composable
internal fun MediaMenuScreen(vm: WearViewModel, menu: WearMenu) {
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    val liked by vm.library.likedIds.collectAsStateWithLifecycle()
    val requests by vm.songDownloads.pending.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    fun close() {
        vm.menu.value = null
    }
    when (menu) {
        is WearMenu.Song -> {
            val track = menu.track
            val kept = offline?.isKept(PlaybackContextType.Track, track.id) == true
            WatchList(track.displayTitle) {
                item { Artwork(artworkData(vm, track), 68) }
                item { Info(track.displayArtist) }
                item {
                    Action(
                        if (kept) "Quitar descarga individual" else "Descargar canción",
                        R.drawable.ic_download,
                        if (kept) "Las colecciones guardadas conservan su copia" else "Solo esta canción en el reloj",
                    ) {
                        vm.keepTrack(track, !kept)
                        close()
                    }
                }
                item {
                    Action(
                        if (track.id in
                            liked
                        ) {
                            "Quitar Me gusta"
                        } else {
                            "Me gusta"
                        },
                        R.drawable.ic_favorite,
                    ) {
                        vm.like(track)
                        close()
                    }
                }
                item {
                    Action("Añadir a cola", R.drawable.ic_queue_music) {
                        vm.player.addToQueue(track)
                        close()
                    }
                }
                item {
                    Action("Buscar canciones similares") {
                        vm.related(track)
                        close()
                    }
                }
                item { Action("Cerrar", R.drawable.ic_arrow_back, onClick = ::close) }
            }
        }

        is WearMenu.Remote -> {
            val song = menu.song
            val request = requests.firstOrNull { it.song.id == song.id }
            WatchList(song.title) {
                item { Artwork(artworkData(vm, null, song.coverUrl), 68) }
                item { Info(song.artist) }
                if (request ==
                    null
                ) {
                    item {
                        Action(
                            "Descargar canción",
                            R.drawable.ic_download,
                            "Se guardará automáticamente en el reloj",
                        ) {
                            vm.download(song)
                            close()
                        }
                    }
                } else {
                    item {
                        Info(
                            request.failure
                                ?: if (request.requested) {
                                    "El servidor está preparando esta canción"
                                } else {
                                    "En espera del servidor de casa"
                                },
                        )
                    }
                    if (request.failure !=
                        null
                    ) {
                        item {
                            Action("Reintentar") {
                                scope.launch { vm.songDownloads.retry(song.id) }
                                close()
                            }
                        }
                    }
                    item {
                        Action("Cancelar solicitud") {
                            scope.launch { vm.songDownloads.cancel(song.id) }
                            close()
                        }
                    }
                }
                item { Action("Cerrar", R.drawable.ic_arrow_back, onClick = ::close) }
            }
        }

        is WearMenu.ListMenu -> {
            val playlist = menu.playlist
            val kept = offline?.isKept(PlaybackContextType.Playlist, playlist.name) == true
            WatchList(playlist.title) {
                item { Info("${playlist.trackIds.size} canciones") }
                item {
                    Action(if (kept) "Quitar descarga de playlist" else "Descargar playlist", R.drawable.ic_download) {
                        vm.keep(PlaybackContextType.Playlist, playlist.name, !kept)
                        close()
                    }
                }
                if (playlist.favoriteSupported) {
                    item {
                        Action(
                            if (playlist.favorite) "Quitar favorito" else "Marcar favorito",
                            R.drawable.ic_favorite,
                        ) {
                            vm.favorite(playlist)
                            close()
                        }
                    }
                }
                item { Action("Cerrar", R.drawable.ic_arrow_back, onClick = ::close) }
            }
        }
    }
}
