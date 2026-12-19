package com.henriquesebastiao.downtify.wear

import android.content.Context
import com.henriquesebastiao.downtify.core.data.ServerResult
import com.henriquesebastiao.downtify.core.data.catalog.CatalogRepository
import com.henriquesebastiao.downtify.core.data.di.ApplicationScope
import com.henriquesebastiao.downtify.core.data.library.LibraryRepository
import com.henriquesebastiao.downtify.core.data.library.LibrarySnapshot
import com.henriquesebastiao.downtify.core.data.offline.OfflineRepository
import com.henriquesebastiao.downtify.core.data.session.ConnectionState
import com.henriquesebastiao.downtify.core.data.session.ServerRepository
import com.henriquesebastiao.downtify.core.model.PlaybackContextType
import com.henriquesebastiao.downtify.core.model.RemoteSong
import com.henriquesebastiao.downtify.core.network.CatalogJson
import com.henriquesebastiao.downtify.core.network.NetworkJson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonObject
import org.json.JSONArray
import org.json.JSONObject

data class PendingSong(val song: RemoteSong, val requested: Boolean = false, val failure: String? = null)

/** Durable Search → server download → local sync → individual offline pin, scoped to this pairing. */
@Singleton
class SongDownloads @Inject constructor(
    @ApplicationContext context: Context,
    private val server: ServerRepository,
    private val library: LibraryRepository,
    private val catalog: CatalogRepository,
    private val offline: OfflineRepository,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val prefs = context.getSharedPreferences("wear-song-downloads", Context.MODE_PRIVATE)
    private val mutex = Mutex()
    private var owner = ""
    private var started = false
    private val mutablePending = MutableStateFlow<List<PendingSong>>(emptyList())
    val pending = mutablePending.asStateFlow()

    fun start() {
        if (started) return
        started = true
        scope.launch {
            server.ensureLoaded()
            server.session.map { it?.let { s -> "${s.serverId}:${s.deviceId}" }.orEmpty() }
                .distinctUntilChanged().collectLatest { key ->
                    mutex.withLock {
                        owner = key
                        mutablePending.value = read(key)
                    }
                    if (key.isEmpty()) return@collectLatest
                    coroutineScope {
                        launch {
                            combine(library.library.filterNotNull(), pending, server.connection) {
                                    snapshot,
                                    requests,
                                    connection,
                                ->
                                Triple(snapshot, requests, connection)
                            }
                                .collectLatest { (snapshot, requests, connection) ->
                                    reconcile(key, snapshot, requests, connection)
                                }
                        }
                        // Also works with servers that cannot maintain a WebSocket. Only polls while a song is pending.
                        launch {
                            combine(pending, server.connection) { requests, connection ->
                                requests.any { it.requested } &&
                                    connection == ConnectionState.Connected
                            }
                                .distinctUntilChanged().collectLatest { active ->
                                    if (active) {
                                        while (isActive) {
                                            delay(10_000)
                                            if (!library.sync()) {
                                                server.markUnreachable()
                                                break
                                            }
                                        }
                                    }
                                }
                        }
                    }
                }
        }
    }

    private suspend fun reconcile(
        key: String,
        snapshot: LibrarySnapshot,
        requests: List<PendingSong>,
        connection: ConnectionState,
    ) {
        for (request in requests) {
            if (owner != key) break
            val track = SongDownloadMatcher.find(request.song, snapshot.tracks)
            if (track != null) {
                offline.setKept(PlaybackContextType.Track, track.id, true)
                update(key) { list -> list.filterNot { it.song.id == request.song.id } }
            } else if (shouldRequest(request, connection)) {
                requestRemote(key, request)
            }
        }
    }

    private fun shouldRequest(request: PendingSong, connection: ConnectionState): Boolean =
        !request.requested && request.failure == null && connection == ConnectionState.Connected

    private suspend fun requestRemote(key: String, request: PendingSong) {
        when (val result = catalog.download(listOf(request.song))) {
            is ServerResult.Ok -> updateRequest(key, request.song.id) { it.copy(requested = true) }

            ServerResult.Unreachable -> server.markUnreachable()

            is ServerResult.Failed -> updateRequest(key, request.song.id) {
                it.copy(failure = "Error ${result.status}")
            }
        }
    }

    private suspend fun updateRequest(key: String, id: String, change: (PendingSong) -> PendingSong) =
        update(key) { list -> list.map { if (it.song.id == id) change(it) else it } }

    suspend fun enqueue(song: RemoteSong) {
        val key = owner
        if (key.isEmpty()) return
        update(key) { list -> list.filterNot { it.song.id == song.id } + PendingSong(song) }
    }
    suspend fun cancel(id: String) = update(owner) { list -> list.filterNot { it.song.id == id } }
    suspend fun retry(id: String) = update(owner) { list ->
        list.map {
            if (it.song.id ==
                id
            ) {
                it.copy(requested = false, failure = null)
            } else {
                it
            }
        }
    }

    private suspend fun update(key: String, change: (List<PendingSong>) -> List<PendingSong>) = mutex.withLock {
        if (owner != key || key.isEmpty()) return@withLock
        val next = change(mutablePending.value)
        val json = JSONArray()
        next.forEach {
            json.put(JSONObject().put("raw", it.song.raw).put("requested", it.requested).put("failure", it.failure))
        }
        // Persist acknowledgement before publishing it: cancellation must not lose a completed server request.
        withContext(NonCancellable + Dispatchers.IO) { check(prefs.edit().putString(key, json.toString()).commit()) }
        mutablePending.value = next
    }
    private fun read(key: String): List<PendingSong> = runCatching {
        val json = JSONArray(prefs.getString(key, "[]"))
        (0 until json.length()).mapNotNull { index ->
            val item = json.getJSONObject(index)
            CatalogJson.song(NetworkJson.parseToJsonElement(item.getString("raw")).jsonObject)?.let {
                PendingSong(
                    it,
                    item.optBoolean("requested"),
                    item.optString("failure").takeIf { text ->
                        text.isNotEmpty() &&
                            text != "null"
                    },
                )
            }
        }
    }.getOrDefault(emptyList())
}
