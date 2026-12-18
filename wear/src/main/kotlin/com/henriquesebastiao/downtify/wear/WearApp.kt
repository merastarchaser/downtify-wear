@file:OptIn(androidx.wear.compose.material.ExperimentalWearMaterialApi::class)

package com.henriquesebastiao.downtify.wear

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.SwipeToDismissBox
import androidx.wear.compose.material.SwipeToDismissValue
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.rememberSwipeToDismissBoxState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.henriquesebastiao.downtify.core.data.catalog.CatalogSearch
import com.henriquesebastiao.downtify.core.data.library.LibrarySnapshot
import com.henriquesebastiao.downtify.core.data.offline.DownloadProgress
import com.henriquesebastiao.downtify.core.data.offline.OfflineState
import com.henriquesebastiao.downtify.core.data.session.ConnectionState
import com.henriquesebastiao.downtify.core.data.settings.UserSettings
import com.henriquesebastiao.downtify.core.model.Album
import com.henriquesebastiao.downtify.core.model.Artist
import com.henriquesebastiao.downtify.core.model.OfflineCollection
import com.henriquesebastiao.downtify.core.model.PlaybackContext
import com.henriquesebastiao.downtify.core.model.PlaybackContextType
import com.henriquesebastiao.downtify.core.model.Playlist
import com.henriquesebastiao.downtify.core.model.PodcastShow
import com.henriquesebastiao.downtify.core.model.ResolvedLink
import com.henriquesebastiao.downtify.core.model.ServerJob
import com.henriquesebastiao.downtify.core.model.ServerJobStatus
import com.henriquesebastiao.downtify.core.model.StreamFormat
import com.henriquesebastiao.downtify.core.model.StreamQuality
import com.henriquesebastiao.downtify.core.model.TextSearch
import com.henriquesebastiao.downtify.core.model.Track
import com.henriquesebastiao.downtify.core.model.TrashState
import com.henriquesebastiao.downtify.core.network.ServerUrls
import com.henriquesebastiao.downtify.core.player.RepeatMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal val Lime = Color(0xFFB1F561)
internal val Muted = Color(0xFFA8B0A3)
internal val Surface = Color(0xFF182018)

@Composable
fun WearApp(
    openPlayer: MutableStateFlow<Boolean>,
    pairing: MutableStateFlow<String?>,
    vm: WearViewModel = hiltViewModel(),
    connect: ConnectViewModel = hiltViewModel(),
) {
    val ready by vm.ready.collectAsStateWithLifecycle()
    val session by vm.server.session.collectAsStateWithLifecycle()
    val hasMedia by vm.player.hasMedia.collectAsStateWithLifecycle()
    val menu by vm.menu.collectAsStateWithLifecycle()
    val requested by openPlayer.collectAsStateWithLifecycle()
    val pair by pairing.collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf("") }
    var history by rememberSaveable { mutableStateOf(listOf<String>()) }
    var ref by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    val holder = rememberSaveableStateHolder()
    val message by vm.message.collectAsStateWithLifecycle()
    MaterialTheme(
        colors = Colors(
            primary = Lime,
            primaryVariant = Lime,
            secondary = Lime,
            background = Color.Black,
            surface = Surface,
            onPrimary = Color.Black,
            onSurface = Color.White,
        ),
    ) {
        LaunchedEffect(pair) {
            pair?.let {
                connect.onScannedText(it)
                pairing.value = null
            }
        }
        LaunchedEffect(requested, hasMedia) {
            if (requested &&
                hasMedia
            ) {
                route = "player"
                openPlayer.value = false
            }
        }
        fun navigate(next: String, id: String = "", label: String = "") {
            history = history + listOf(route, ref, title).joinToString("|") { android.net.Uri.encode(it) }
            ref = id
            title = label
            route = next
        }
        fun back() {
            if (menu != null) {
                vm.menu.value = null
                return
            }
            val previous = history.lastOrNull()?.split("|")?.map(android.net.Uri::decode)
            history = history.dropLast(1)
            route = previous?.getOrNull(0).orEmpty()
            ref = previous?.getOrNull(1).orEmpty()
            title =
                previous?.getOrNull(2).orEmpty()
        }
        BackHandler(route.isNotEmpty() || menu != null, onBack = ::back)
        if (!ready) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@MaterialTheme
        }
        if (session == null) {
            ConnectScreen(connect)
            return@MaterialTheme
        }
        val dismiss = rememberSwipeToDismissBoxState()
        LaunchedEffect(dismiss.currentValue) {
            if (dismiss.currentValue ==
                SwipeToDismissValue.Dismissed
            ) {
                back()
                dismiss.snapTo(SwipeToDismissValue.Default)
            }
        }
        SwipeToDismissBox(state = dismiss, hasBackground = route.isNotEmpty() || menu != null) { background ->
            if (background) {
                Box(Modifier.fillMaxSize().background(Color.Black))
            } else if (menu != null) {
                MediaMenuScreen(vm, checkNotNull(menu))
            } else if (message.isNotBlank()) {
                WatchList("Downtify") {
                    item { Info(message) }
                    item {
                        Action("Entendido", R.drawable.ic_check_circle_fallback) {
                            vm.message.value =
                                ""
                        }
                    }
                }
            } else {
                holder.SaveableStateProvider(route) {
                    when (route) {
                        "player" -> PlayerScreen(vm, {
                            navigate("queue")
                        }, { navigate("volume") }, { navigate("player_options") })

                        "volume" -> VolumeScreen(vm)

                        "player_options" -> PlayerOptionsScreen(vm) { navigate("queue") }

                        "queue" -> QueueScreen(vm)

                        "settings" -> SettingsScreen(vm)

                        "trash" -> TrashScreen(vm)

                        "trash_preview" -> TrashPreviewScreen(vm)

                        "remote" -> RemoteResultsScreen(vm) { navigate("player") }

                        "discover" -> DiscoverScreen(vm) { navigate("remote") }

                        "similar" -> RelatedScreen(vm)

                        "podcasts" -> PodcastsScreen(vm) { show ->
                            navigate("show", show.id.toString(), show.name)
                            vm.loadEpisodes(show)
                        }

                        "show" -> ShowScreen(vm, ref.toLongOrNull() ?: 0)

                        "album", "playlist", "artist", "songs", "liked", "track" -> CollectionScreen(
                            vm,
                            route,
                            ref,
                            title,
                            { navigate("player") },
                            { navigate("trash_preview") },
                        )

                        else -> Tabs(vm, onNavigate = ::navigate)
                    }
                }
            }
        }
    }
}

@Composable
internal fun WatchList(title: String, content: ScalingLazyListScope.() -> Unit) {
    val state = rememberScalingLazyListState()
    val showTime by remember(state) { derivedStateOf { state.centerItemIndex <= 1 } }
    Scaffold(timeText = { if (showTime) TimeText() }, positionIndicator = { PositionIndicator(state) }) {
        ScalingLazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = state,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(
                    title,
                    color = Lime,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            content()
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
internal fun Action(
    label: String,
    icon: Int? = null,
    subtitle: String = "",
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Chip(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        colors = ChipDefaults.secondaryChipColors(backgroundColor = Surface),
        label = { Text(label, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        secondaryLabel = if (subtitle.isBlank()) {
            null
        } else {
            { Text(subtitle, maxLines = 2, color = Muted) }
        },
        icon = if (icon == null) {
            null
        } else {
            { Icon(painterResource(icon), contentDescription = null, tint = Lime, modifier = Modifier.size(22.dp)) }
        },
    )
}

@Composable
internal fun Info(text: String) {
    Text(
        text,
        color = Muted,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(6.dp),
    )
}

@Composable
private fun Entry(value: String, label: String, password: Boolean = false, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface).padding(14.dp)) {
        Text(label, color = Lime, fontSize = 11.sp)
        BasicTextField(
            value,
            onChange,
            Modifier.fillMaxWidth().padding(top = 5.dp),
            singleLine = true,
            textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
            cursorBrush = SolidColor(Lime),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (password) KeyboardType.Password else KeyboardType.Text,
            ),
        )
    }
}

@Composable
private fun ConnectScreen(vm: ConnectViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.startDiscovery() }
    WatchList("DOWNTIFY") {
        when (val step = state.step) {
            ConnectStep.Address -> {
                item { Info("Conecta el reloj al Wi-Fi de casa e introduce la dirección del servidor.") }
                item { Entry(vm.address, "http://192.168.1.10:8000", onChange = vm::onAddressChange) }
                item {
                    Action(
                        "Continuar",
                        R.drawable.ic_wifi,
                        enabled = vm.address.isNotBlank() && !state.busy,
                        onClick = vm::connect,
                    )
                }
                items(state.discovered) { found ->
                    Action(found.name, subtitle = found.baseUrl) {
                        vm.onPickDiscovered(found)
                        vm.connect()
                    }
                }
            }

            is ConnectStep.SignIn -> {
                item { Info(step.info.name) }
                item { Entry(vm.username, "Usuario", onChange = vm::onUsernameChange) }
                item { Entry(vm.password, "Contraseña", password = true, onChange = vm::onPasswordChange) }
                item {
                    Action(
                        "Iniciar sesión",
                        enabled =
                            vm.username.isNotBlank() && vm.password.isNotEmpty() && !state.busy &&
                                state.error !is ConnectError.TooManyAttempts,
                        onClick = vm::signIn,
                    )
                }
                item { Action("Usar código de enlace", onClick = vm::usePairingCode) }
                item { Action("Cambiar servidor", onClick = vm::backToAddress) }
            }

            is ConnectStep.Pair -> {
                item { Info("En la web de Downtify: Ajustes → Apps → Enlazar app. Escribe el código de 8 caracteres.") }
                item { Entry(vm.code, "Código de enlace", onChange = vm::onCodeChange) }
                item {
                    Action(
                        "Enlazar reloj",
                        enabled =
                            vm.code.count { it.isLetterOrDigit() } >= 8 && !state.busy &&
                                state.error !is ConnectError.TooManyAttempts,
                        onClick = vm::pair,
                    )
                }
                if (step.info.capabilities.passwordSignIn) item { Action("Usar contraseña", onClick = vm::usePassword) }
                item { Action("Cambiar servidor", onClick = vm::backToAddress) }
            }
        }
        if (state.busy) item { CircularProgressIndicator(Modifier.size(24.dp)) }
        state.error?.let { error -> item { Info(connectError(error)) } }
        if (state.revoked) item { Info("El servidor revocó el enlace. Vuelve a enlazar el reloj.") }
    }
}

private fun connectError(error: ConnectError): String = when (error) {
    ConnectError.Unreachable -> "Servidor inaccesible. Revisa Wi-Fi, IP y puerto."
    ConnectError.InvalidAddress -> "Escribe una dirección HTTP o HTTPS válida."
    ConnectError.WrongPassword -> "Usuario o contraseña incorrectos."
    ConnectError.WrongCode -> "Código incorrecto o caducado. Genera otro en el servidor."
    is ConnectError.TooManyAttempts -> "Espera ${error.secondsLeft} segundos antes de reintentar."
    ConnectError.NotDowntify -> "La dirección no corresponde a un servidor Downtify."
    is ConnectError.TooNew -> "Esta versión del servidor requiere actualizar la app."
    else -> "No se pudo enlazar el reloj. Revisa el servidor e inténtalo otra vez."
}

@Composable
private fun Tabs(vm: WearViewModel, onNavigate: (String, String, String) -> Unit) {
    val pager = rememberPagerState(pageCount = { 4 })
    val hasMedia by vm.player.hasMedia.collectAsStateWithLifecycle()
    val headerOffset = with(LocalDensity.current) { 30.dp.roundToPx() }
    val scope = rememberCoroutineScope()
    val snapshot by vm.library.library.collectAsStateWithLifecycle()
    val online by vm.online.collectAsStateWithLifecycle()
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    val playlists by vm.library.playlists.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val link by vm.link.collectAsStateWithLifecycle()
    val progress by vm.offline.progress.collectAsStateWithLifecycle()
    val jobs by vm.queue.jobs.collectAsStateWithLifecycle()
    val pending by vm.songDownloads.pending.collectAsStateWithLifecycle()
    var only by rememberSaveable { mutableStateOf(true) }
    val localResults =
        remember(snapshot, query) {
            if (query.isBlank()) {
                emptyList()
            } else {
                snapshot?.tracks?.filter {
                    TextSearch.matches(query, it.displayTitle, it.artist, it.album)
                }?.take(50).orEmpty()
            }
        }
    val labels = listOf("Home", "Search", "Library", "Downloads")
    val icons = listOf(R.drawable.ic_home, R.drawable.ic_search, R.drawable.ic_library_music, R.drawable.ic_download)
    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
        val state =
            rememberScalingLazyListState(initialCenterItemIndex = 1, initialCenterItemScrollOffset = headerOffset)
        val showTime by remember(state) { derivedStateOf { state.centerItemIndex <= 1 } }
        Scaffold(timeText = { if (showTime) TimeText() }, positionIndicator = { PositionIndicator(state) }) {
            ScalingLazyColumn(
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 40.dp),
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        labels.forEachIndexed { index, label ->
                            Button(
                                onClick = {
                                    scope.launch { pager.animateScrollToPage(index) }
                                },
                                modifier = Modifier.size(38.dp),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = if (page ==
                                        index
                                    ) {
                                        Lime
                                    } else {
                                        Surface
                                    },
                                    contentColor = if (page ==
                                        index
                                    ) {
                                        Color.Black
                                    } else {
                                        Muted
                                    },
                                ),
                            ) { Icon(painterResource(icons[index]), label, Modifier.size(19.dp)) }
                        }
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            labels[page],
                            fontWeight = FontWeight.Bold,
                            color = Lime,
                            modifier = Modifier.padding(6.dp),
                        )
                        if (hasMedia) {
                            Button(
                                onClick = {
                                    onNavigate("player", "", "")
                                },
                                modifier = Modifier.size(
                                    40.dp,
                                ),
                                colors = ButtonDefaults.buttonColors(backgroundColor = Surface, contentColor = Lime),
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_play_arrow),
                                    "Volver al reproductor",
                                    Modifier.size(21.dp),
                                )
                            }
                        }
                    }
                }
                when (page) {
                    0 -> home(vm, snapshot, playlists, online, onNavigate)
                    1 -> search(vm, localResults, results, link, onNavigate)
                    2 -> library(vm, snapshot, playlists, offline, only, { only = !only }, onNavigate)
                    3 -> downloads(vm, offline, progress, jobs.values.toList(), pending, onNavigate)
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun NowPlayingChip(vm: WearViewModel, onClick: () -> Unit) {
    val playing by vm.player.nowPlaying.collectAsStateWithLifecycle()
    val hasMedia by vm.player.hasMedia.collectAsStateWithLifecycle()
    if (hasMedia) {
        Action(
            if (playing.isPlaying) "Reproduciendo" else "Volver al reproductor",
            R.drawable.ic_music_note,
            onClick = onClick,
        )
    }
}

private fun ScalingLazyListScope.home(
    vm: WearViewModel,
    snapshot: LibrarySnapshot?,
    playlists: List<Playlist>,
    online: Boolean,
    nav: (String, String, String) -> Unit,
) {
    val catalog = HomeCatalog.from(snapshot?.tracks.orEmpty(), playlists, online)
    if (online) {
        item { Info("Playlists · En casa") }
        items(catalog.playlists, key = {
            "home-list:${it.name}"
        }) { playlist -> PlaylistRow(vm, playlist) { nav("playlist", playlist.name, playlist.title) } }
        if (catalog.playlists.isEmpty()) item { Info("No hay playlists en el servidor") }
        item { Info("Canciones sin playlist") }
        itemsIndexed(catalog.singles, key = { _, t -> "home-song:${t.id}" }) { index, track ->
            TrackRow(vm, track) {
                vm.play(catalog.singles, index, PlaybackContext(PlaybackContextType.Songs, "", "Home"))
                nav("player", "", "")
            }
        }
        if (catalog.singles.isEmpty()) item { Info("Todas tus canciones están en playlists") }
        item { Info("Álbumes recientes") }
        items(
            snapshot?.albums?.sortedByDescending {
                it.added
            }?.take(8).orEmpty(),
            key = {
                "home-album:${it.id}"
            },
        ) { album -> Action(album.title, R.drawable.ic_album, album.artist) { nav("album", album.id, album.title) } }
        item {
            Action("Descubrir música") {
                vm.discover()
                nav("discover", "", "")
            }
        }
        item {
            Action("Podcasts") {
                vm.loadShows()
                nav("podcasts", "", "")
            }
        }
    } else {
        item { Info("Servidor sin conexión") }
        item { Info("Tu música descargada sigue en Library y Downloads") }
        item { Action("Abrir biblioteca", R.drawable.ic_library_music) { nav("songs", "", "Descargadas") } }
    }
    item { Action("Actualizar", R.drawable.ic_wifi) { vm.refresh() } }
    item {
        val related by vm.related.collectAsStateWithLifecycle()
        if (related.isNotEmpty()) Action("Canciones similares") { nav("similar", "", "") }
    }
    item {
        val capability by vm.trash.capability.collectAsStateWithLifecycle()
        if (capability.canManage &&
            online
        ) {
            Action("Papelera del servidor") {
                vm.loadTrash()
                nav("trash", "", "")
            }
        }
    }
    item { Action("Ajustes", R.drawable.ic_settings) { nav("settings", "", "") } }
}

private fun ScalingLazyListScope.search(
    vm: WearViewModel,
    local: List<Track>,
    results: CatalogSearch,
    link: ResolvedLink?,
    nav: (String, String, String) -> Unit,
) {
    item { SearchEntry(vm) }
    item {
        val busy by vm.searching.collectAsStateWithLifecycle()
        if (busy) Info("Buscando en el servidor…")
    }
    itemsIndexed(local, key = { i, t -> "local:$i:${t.id}" }) { index, track ->
        TrackRow(vm, track) {
            vm.play(local, index, PlaybackContext(PlaybackContextType.Songs, "", "Search"))
            nav("player", "", "")
        }
    }
    link?.let { resolved ->
        item { Info(resolved.name) }
        item { Action("Solicitar al servidor") { vm.downloadLink(resolved) } }
        items(resolved.tracks) { RemoteRow(vm, it, resolved.tracks) }
    }
    items(results.albums) { album ->
        Action(album.title, R.drawable.ic_album, "${album.artist} · Descargar al servidor") { vm.downloadAlbum(album) }
    }
    items(results.songs.filter { SongDownloadMatcher.find(it, local) == null }) { RemoteRow(vm, it, results.songs) }
}

private fun ScalingLazyListScope.library(
    vm: WearViewModel,
    snapshot: LibrarySnapshot?,
    playlists: List<Playlist>,
    offline: OfflineState?,
    only: Boolean,
    toggle: () -> Unit,
    nav: (String, String, String) -> Unit,
) {
    val ids = offline?.files?.keys.orEmpty()
    item { Action("Canciones", R.drawable.ic_music_note) { nav("songs", "", "Canciones") } }
    item { Action("Me gusta", R.drawable.ic_favorite) { nav("liked", "", "Me gusta") } }
    item { Action(if (only) "Solo descargado ✓" else "Toda la biblioteca", R.drawable.ic_download, onClick = toggle) }
    item { Info("Álbumes") }
    items(
        snapshot?.albums?.filter {
            !only || it.tracks.any { t -> t.id in ids }
        }.orEmpty(),
        key = {
            "album:${it.id}"
        },
    ) { album ->
        Action(
            album.title,
            R.drawable.ic_album,
            "${album.artist} · ${album.tracks.count {
                it.id in ids
            }}/${album.trackCount} en reloj",
        ) { nav("album", album.id, album.title) }
    }
    item { Info("Playlists") }
    items(
        playlists.filter {
            !it.liked && (!only || it.trackIds.any { id -> id in ids })
        },
        key = {
            "playlist:${it.name}"
        },
    ) { playlist -> PlaylistRow(vm, playlist) { nav("playlist", playlist.name, playlist.title) } }
    item { Info("Artistas") }
    items(
        snapshot?.artists?.filter {
            !only || it.tracks.any { t -> t.id in ids }
        }.orEmpty(),
        key = {
            "artist:${it.id}"
        },
    ) { artist -> Action(artist.name) { nav("artist", artist.id, artist.name) } }
    if (only &&
        ids.isEmpty()
    ) {
        item { Info("No hay descargas completas. Desactiva el filtro para elegir álbumes y playlists.") }
    }
}

private fun ScalingLazyListScope.downloads(
    vm: WearViewModel,
    state: OfflineState?,
    progress: DownloadProgress?,
    jobs: List<ServerJob>,
    pending: List<PendingSong>,
    nav: (String, String, String) -> Unit,
) {
    item { Info("${state?.files?.size ?: 0} canciones completas · ${formatBytes(state?.usedBytes ?: 0)}") }
    progress?.let { item { Info("Descargando ${formatBytes(it.bytes)} / ${formatBytes(it.total)}") } }
    state?.let { s ->
        if (s.plan.toDownload.isNotEmpty()) {
            item {
                Info("${s.plan.toDownload.size} pendientes. Necesitan acceso al servidor de casa.")
            }
        }
        if (s.plan.overLimit.isNotEmpty()) {
            item {
                Info("${s.plan.overLimit.size} no caben en el límite. Amplíalo en Ajustes.")
            }
        }
        items(
            s.collections.filter {
                it.collection.type != PlaybackContextType.Track
            },
            key = {
                it.collection.key
            },
        ) { kept ->
            Action(
                kept.title.ifBlank {
                    "Me gusta"
                },
                R.drawable.ic_download,
                "${kept.progress.downloaded}/${kept.progress.total} completas",
            ) {
                nav(
                    when (kept.collection.type) {
                        PlaybackContextType.Album -> "album"
                        PlaybackContextType.Playlist -> "playlist"
                        PlaybackContextType.Track -> "track"
                        else -> "liked"
                    },
                    kept.collection.refId,
                    kept.title,
                )
            }
        }
    }
    val singles = state?.collections.orEmpty().filter { it.collection.type == PlaybackContextType.Track }
    if (singles.isNotEmpty()) item { Info("Canciones individuales") }
    items(singles, key = { "single:${it.collection.refId}" }) { kept ->
        kept.tracks.firstOrNull()?.let { track ->
            TrackRow(vm, track) {
                vm.play(listOf(track), 0, PlaybackContext(PlaybackContextType.Track, track.id, track.displayTitle))
                nav("player", "", "")
            }
        }
    }
    if (pending.isNotEmpty()) item { Info("Preparándose en el servidor") }
    items(pending, key = {
        "pending:${it.song.id}"
    }) { request -> RemoteRow(vm, request.song, pending.map { it.song }) }
    item { Action("Reintentar descargas", R.drawable.ic_wifi) { vm.refresh() } }
    item { Action("Reproducir descargadas", R.drawable.ic_play_arrow) { nav("songs", "", "Descargas") } }
    items(
        jobs.filter {
            it.status.isActive || it.status == ServerJobStatus.Error
        },
    ) { Info("Servidor: ${it.title} · ${it.progress.toInt()}% · ${it.status}") }
}

@Composable
private fun CollectionScreen(
    vm: WearViewModel,
    kind: String,
    id: String,
    label: String,
    showPlayer: () -> Unit,
    previewTrash: () -> Unit,
) {
    val capability by vm.trash.capability.collectAsStateWithLifecycle()
    val snapshot by vm.library.library.collectAsStateWithLifecycle()
    val playlists by vm.library.playlists.collectAsStateWithLifecycle()
    val liked by vm.library.likedIds.collectAsStateWithLifecycle()
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    var only by rememberSaveable(kind, id) { mutableStateOf(true) }
    val type = when (kind) {
        "track" -> PlaybackContextType.Track
        "album" -> PlaybackContextType.Album
        "playlist" -> PlaybackContextType.Playlist
        "liked" -> PlaybackContextType.Liked
        "artist" -> PlaybackContextType.Artist
        else -> PlaybackContextType.Songs
    }
    val all = remember(snapshot, playlists, liked, kind, id) {
        when (kind) {
            "track" -> listOfNotNull(snapshot?.byId?.get(id))
            "album" -> snapshot?.albumsById?.get(id)?.tracks
            "artist" -> snapshot?.artistsById?.get(id)?.tracks
            "playlist" -> playlists.firstOrNull { it.name == id }?.let { snapshot?.tracks(it.trackIds) }
            "liked" -> snapshot?.tracks(liked)
            else -> snapshot?.tracks
        }.orEmpty()
    }
    val tracks = remember(all, offline, only) { OfflineLibrary.available(all, offline?.files?.keys.orEmpty(), only) }
    val context = PlaybackContext(type, id, label)
    WatchList(label.ifBlank { "Me gusta" }) {
        item {
            Info("${tracks.size} canciones · ${all.count { it.id in offline?.files.orEmpty() }}/${all.size} en reloj")
        }
        item { Action(if (only) "Solo descargado ✓" else "Todas · streaming", R.drawable.ic_download) { only = !only } }
        if (tracks.isNotEmpty()) {
            item {
                Action("Reproducir", R.drawable.ic_play_arrow) {
                    vm.play(tracks, 0, context)
                    showPlayer()
                }
            }
            item {
                Action("Aleatorio", R.drawable.ic_shuffle) {
                    vm.play(tracks, 0, context, true)
                    showPlayer()
                }
            }
        }
        if (type in OfflineCollection.KEEPABLE) {
            item {
                val kept = offline?.isKept(type, id) == true
                Action(
                    if (kept) "Quitar descarga del reloj" else "Guardar en el reloj",
                    R.drawable.ic_download,
                    if (kept) "Elimina las copias que solo usa esta colección" else "Descarga la colección completa",
                ) {
                    vm.keep(type, id, !kept)
                }
            }
        }
        if (kind ==
            "playlist"
        ) {
            playlists.firstOrNull {
                it.name == id
            }?.takeIf {
                it.favoriteSupported
            }?.let { playlist ->
                item {
                    Action(
                        if (playlist.favorite) "Quitar favorito" else "Marcar favorito",
                        R.drawable.ic_favorite,
                    ) {
                        vm.favorite(playlist)
                    }
                }
            }
        }
        if (capability.canManage &&
            all.isNotEmpty()
        ) {
            item {
                Action("Mover colección a la papelera del servidor") {
                    vm.previewTrash(all)
                    previewTrash()
                }
            }
        }
        if (only &&
            tracks.isEmpty()
        ) {
            item {
                Info(
                    "No hay copias completas todavía. " +
                        "Guarda esta colección o cambia el filtro para escuchar desde casa.",
                )
            }
        }
        itemsIndexed(tracks, key = { index, track -> "$index:${track.id}" }) { index, track ->
            TrackRow(vm, track) {
                vm.play(tracks, index, context)
                showPlayer()
            }
        }
    }
}

@Composable
private fun Cover(vm: WearViewModel, track: Track?, size: Int) {
    Artwork(artworkData(vm, track), size)
}

@Composable
private fun PlayerOptionsScreen(vm: WearViewModel, queue: () -> Unit) {
    val state by vm.player.state.collectAsStateWithLifecycle()
    val liked by vm.library.likedIds.collectAsStateWithLifecycle()
    WatchList("Ahora suena") {
        item { Cover(vm, state.track, 96) }
        item {
            Text(
                state.track?.displayTitle ?: state.stream?.title ?: state.episode?.title ?: "Elige tu música",
                maxLines = 2,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            Text(
                state.track?.displayArtist ?: state.stream?.artist ?: state.episode?.showName ?: "",
                maxLines = 1,
                color = Muted,
                fontSize = 12.sp,
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                RoundButton(R.drawable.ic_skip_previous, "Anterior", 44) { vm.player.previous() }
                Button(
                    onClick = vm.player::togglePlayPause,
                    modifier = Modifier.size(58.dp),
                    enabled = state.hasMedia,
                    colors = ButtonDefaults.primaryButtonColors(backgroundColor = Lime, contentColor = Color.Black),
                ) {
                    Icon(
                        painterResource(if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                        if (state.isPlaying) "Pausar" else "Reproducir",
                        Modifier.size(30.dp),
                    )
                }
                RoundButton(R.drawable.ic_skip_next, "Siguiente", 44) { vm.player.next() }
            }
        }
        item {
            Info(
                if (state.isBuffering) {
                    "Preparando audio…"
                } else if (state.fromPhone) {
                    "Reproducción sin conexión · En el reloj"
                } else {
                    "Streaming desde servidor"
                },
            )
        }
        if (state.durationMs > 0) {
            item {
                Box(Modifier.fillMaxWidth().height(4.dp).background(Surface).progressSemantics(state.progress)) {
                    Box(Modifier.fillMaxWidth(state.progress).fillMaxHeight().background(Lime))
                }
            }
            item { Info("${clock(state.positionMs)} / ${clock(state.durationMs)}") }
            item {
                Row {
                    ActionSmall("−10 s") { vm.player.seekTo((state.positionMs - 10_000).coerceAtLeast(0)) }
                    ActionSmall("+30 s") {
                        vm.player.seekTo(
                            (
                                state.positionMs +
                                    30_000
                                ).coerceAtMost(state.durationMs),
                        )
                    }
                }
            }
        }
        state.error?.let {
            item { Info("No se pudo reproducir: $it. Si estás fuera de casa, elige una canción descargada.") }
            item {
                Action("Reintentar") {
                    vm.player.dismissError()
                    vm.player.resume()
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RoundButton(R.drawable.ic_shuffle, "Aleatorio", 44, state.shuffle) { vm.player.toggleShuffle() }
                RoundButton(
                    if (state.repeat ==
                        RepeatMode.One
                    ) {
                        R.drawable.ic_repeat_one
                    } else {
                        R.drawable.ic_repeat
                    },
                    "Repetir: ${state.repeat}",
                    44,
                    state.repeat != RepeatMode.Off,
                ) { vm.player.cycleRepeat() }
                state.track?.let { track ->
                    RoundButton(
                        if (track.id in
                            liked
                        ) {
                            R.drawable.ic_favorite_filled
                        } else {
                            R.drawable.ic_favorite
                        },
                        "Me gusta",
                        44,
                        track.id in liked,
                    ) { vm.like(track) }
                }
            }
        }
        item { Action("Cola de reproducción", R.drawable.ic_queue_music, onClick = queue) }

        if (state.episode !=
            null
        ) {
            item {
                Action("Velocidad ${state.speed}×") {
                    vm.player.setSpeed(
                        if (state.speed >=
                            2f
                        ) {
                            1f
                        } else {
                            state.speed + .25f
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundButton(icon: Int, label: String, size: Int, active: Boolean = false, click: () -> Unit) {
    Button(
        onClick = click,
        modifier = Modifier.size(size.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = if (active) Lime else Surface,
            contentColor = if (active) Color.Black else Color.White,
        ),
    ) {
        Icon(painterResource(icon), label, Modifier.size(23.dp))
    }
}

@Composable
private fun ActionSmall(label: String, click: () -> Unit) {
    CompactChip(onClick = click, label = { Text(label) }, modifier = Modifier.width(80.dp))
}

@Composable
private fun QueueScreen(vm: WearViewModel) {
    val state by vm.player.state.collectAsStateWithLifecycle()
    WatchList("A continuación") {
        item { Action("Vaciar añadidas a la cola") { vm.player.clearQueued() } }
        items(state.upNext, key = { it.index }) { entry ->
            Column {
                Action(entry.title, R.drawable.ic_play_arrow, entry.artist) { vm.player.skipTo(entry.index) }
                Action("Quitar de la cola") { vm.player.removeFromQueue(entry.index) }
            }
        }
    }
}

@Composable
private fun SettingsScreen(vm: WearViewModel) {
    val settings by vm.settings.settings.collectAsStateWithLifecycle(UserSettings())
    val session by vm.server.session.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf("") }
    WatchList("Ajustes") {
        item { Info("${session?.serverName}\n${session?.baseUrl}") }
        item {
            Action(if (settings.downloadWifiOnly) "Solo Wi-Fi ✓" else "Cualquier red") {
                scope.launch { vm.settings.setDownloadWifiOnly(!settings.downloadWifiOnly) }
            }
        }
        item {
            Info(
                "Límite de descargas: ${formatBytes(
                    settings.offlineLimitBytes,
                )}. Cambiarlo puede eliminar las copias que excedan el límite.",
            )
        }
        items(listOf(1L, 2L, 4L, 8L, 16L)) { gb ->
            Action("$gb GB${if (settings.offlineLimitBytes == gb * 1_000_000_000L) " ✓" else ""}") {
                scope.launch { vm.settings.setOfflineLimit(gb * 1_000_000_000L) }
            }
        }
        item {
            Action(if (settings.normalizeVolume) "Normalizar volumen ✓" else "Normalizar volumen") {
                scope.launch { vm.settings.setNormalizeVolume(!settings.normalizeVolume) }
            }
        }
        item {
            Action("Calidad online: ${settings.wifiQuality.encode()}") {
                scope.launch {
                    vm.settings.setWifiQuality(
                        if (settings.wifiQuality.isOriginal) {
                            StreamQuality(
                                StreamFormat.Opus,
                                128,
                            )
                        } else {
                            StreamQuality.Original
                        },
                    )
                }
            }
        }
        item {
            Action("Auriculares Bluetooth") {
                vm.message.value =
                    "En el reloj: Ajustes → Bluetooth → Añadir dispositivo. " +
                    "Conecta tus auriculares directamente al reloj."
            }
        }
        item { Action("Borrar descargas del reloj") { confirm = "downloads" } }
        item { Action("Desvincular servidor") { confirm = "server" } }
        if (confirm.isNotEmpty()) {
            item {
                Info(
                    if (confirm ==
                        "downloads"
                    ) {
                        "¿Eliminar todas las copias locales? Necesitarás volver a descargarlas."
                    } else {
                        "¿Desvincular? Necesitarás enlazar de nuevo para usar la app."
                    },
                )
            }
            item {
                Action("Confirmar") {
                    scope.launch {
                        if (confirm ==
                            "downloads"
                        ) {
                            vm.offline.removeAll()
                        } else {
                            vm.server.unpair()
                        }
                        confirm = ""
                    }
                }
            }
            item { Action("Cancelar") { confirm = "" } }
        }
        item {
            Info(
                "Downtify Wear 0.3.0-wear.2\nBasado en Downtify Android · GPL-3.0\n" +
                    "Sin letras. Audio descargado en calidad original.",
            )
        }
    }
}

@Composable
private fun DiscoverScreen(vm: WearViewModel, openResults: () -> Unit) {
    val suggestions by vm.suggestions.collectAsStateWithLifecycle()
    WatchList("Descubrir") {
        item { Action("Actualizar") { vm.discover() } }
        items(
            (
                suggestions?.albums.orEmpty() +
                    suggestions?.moreAlbums.orEmpty()
                ),
        ) { album ->
            Action(album.name, R.drawable.ic_album, album.artist) {
                vm.search(album.url)
                openResults()
            }
        }
        items(suggestions?.playlists.orEmpty()) { playlist ->
            Action(playlist.name) {
                vm.search(playlist.url)
                openResults()
            }
        }
    }
}

@Composable
private fun RelatedScreen(vm: WearViewModel) {
    val songs by vm.related.collectAsStateWithLifecycle()
    WatchList("Similares") { items(songs) { RemoteRow(vm, it, songs) } }
}

@Composable
private fun PodcastsScreen(vm: WearViewModel, onShow: (PodcastShow) -> Unit) {
    val shows by vm.shows.collectAsStateWithLifecycle()
    WatchList("Podcasts") {
        item {
            Info("Los episodios se reproducen desde el servidor. Las descargas offline de música están en Library.")
        }
        items(shows) { Action(it.name) { onShow(it) } }
    }
}

@Composable
private fun ShowScreen(vm: WearViewModel, id: Long) {
    val shows by vm.shows.collectAsStateWithLifecycle()
    val episodes by vm.showEpisodes.collectAsStateWithLifecycle()
    val show = shows.firstOrNull {
        it.id ==
            id
    }
    WatchList(show?.name ?: "Podcast") {
        items(episodes) { episode ->
            Column {
                Action(episode.title, R.drawable.ic_play_arrow, if (episode.played) "Escuchado" else "Escuchar") {
                    show?.let { vm.playEpisode(episode, it) }
                }
                Action(if (episode.played) "Marcar pendiente" else "Marcar escuchado") {
                    show?.let { vm.markPlayed(episode, it) }
                }
            }
        }
    }
}
private fun formatBytes(bytes: Long): String = if (bytes >=
    1_000_000_000
) {
    "%.1f GB".format(bytes / 1_000_000_000.0)
} else {
    "${bytes / 1_000_000} MB"
}
private fun clock(ms: Long): String = "%d:%02d".format(ms / 60_000, ms / 1000 % 60)

@Composable
private fun RemoteResultsScreen(vm: WearViewModel, player: () -> Unit) {
    val link by vm.link.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val busy by vm.searching.collectAsStateWithLifecycle()
    WatchList(link?.name ?: "Resultados") {
        item { NowPlayingChip(vm, player) }
        if (busy) item { Info("Resolviendo enlace…") }
        link?.let { resolved ->
            item { Action("Solicitar al servidor") { vm.downloadLink(resolved) } }
            items(resolved.tracks) { RemoteRow(vm, it, resolved.tracks) }
            items(resolved.albums) { album ->
                Action(album.title, R.drawable.ic_album, album.artist) { vm.downloadAlbum(album) }
            }
        }
        items(results.songs) { RemoteRow(vm, it, results.songs) }
    }
}

@Composable
private fun TrashScreen(vm: WearViewModel) {
    val items by vm.trashItems.collectAsStateWithLifecycle()
    val exclusions by vm.exclusions.collectAsStateWithLifecycle()
    val total by vm.trashTotal.collectAsStateWithLifecycle()
    val busy by vm.trashBusy.collectAsStateWithLifecycle()
    WatchList("Papelera del servidor") {
        item { Info("$total elementos. Estas operaciones modifican el servidor.") }
        item { Action("Actualizar", enabled = !busy) { vm.loadTrash() } }
        items(items, key = { it.id }) { item ->
            Column {
                Info("${item.displayTitle} · ${item.state}")
                if (item.restorable(System.currentTimeMillis())) {
                    Action("Restaurar", enabled = !busy) {
                        vm.restoreTrash(item)
                    }
                }
                if (item.state == TrashState.Error) Action("Reintentar", enabled = !busy) { vm.retryTrash(item) }
            }
        }
        if (items.size < total) item { Action("Cargar más", enabled = !busy) { vm.loadTrash(true) } }
        item { Info("Exclusiones de descarga") }
        items(exclusions, key = {
            "excluded:${it.id}"
        }) { item ->
            Action("Permitir descargar de nuevo", subtitle = item.displayTitle, enabled = !busy) {
                vm.allowDownload(item)
            }
        }
    }
}

@Composable
private fun TrashPreviewScreen(vm: WearViewModel) {
    val preview by vm.trashPreview.collectAsStateWithLifecycle()
    val busy by vm.trashBusy.collectAsStateWithLifecycle()
    WatchList("Revisar movimiento") {
        if (busy && preview == null) item { Info("El servidor está calculando qué archivos se moverán…") }
        preview?.let { p ->
            item {
                Info(
                    "Se moverán ${p.items.size} canciones a la papelera del servidor. " +
                        "Sus copias offline también pueden desaparecer tras sincronizar.",
                )
            }
            items(p.items) { Info(it.displayTitle) }
            item { Action("Confirmar movimiento", enabled = !busy) { vm.confirmTrash() } }
            item { Action("Cancelar") { vm.trashPreview.value = null } }
        }
    }
}
