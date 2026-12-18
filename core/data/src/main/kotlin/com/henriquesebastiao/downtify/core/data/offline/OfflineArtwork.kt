package com.henriquesebastiao.downtify.core.data.offline

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.henriquesebastiao.downtify.core.data.di.ApplicationScope
import com.henriquesebastiao.downtify.core.data.offline.OfflineRepository
import com.henriquesebastiao.downtify.core.data.session.ServerRepository
import com.henriquesebastiao.downtify.core.network.ServerUrls
import com.henriquesebastiao.downtify.core.network.di.DefaultClient
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import okhttp3.OkHttpClient
import okhttp3.Request

/** Persistent 480px artwork for downloaded audio; it is never evicted as a temporary image cache. */
@Singleton
class OfflineArtwork @Inject constructor(
    @ApplicationContext context: Context,
    private val offline: OfflineRepository,
    private val server: ServerRepository,
    @DefaultClient client: OkHttpClient,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private val root = File(context.filesDir, "offline-covers").apply { mkdirs() }
    private val http = client.newBuilder().callTimeout(12, TimeUnit.SECONDS).build()
    private val revision = MutableStateFlow(0)
    val changes = revision.asStateFlow()
    fun file(id: String): File? = target(id).takeIf { it.isFile }
        ?: File(root, target(id).name.replace("-480.jpg", ".jpg")).takeIf { it.isFile }
    private fun target(id: String): File {
        val owner = server.session.value?.let { "${it.serverId}:${it.deviceId}" }.orEmpty()
        val hash = MessageDigest.getInstance("SHA-256").digest("$owner:$id".toByteArray()).joinToString("") {
            "%02x".format(it)
        }
        return File(root, "$hash-480.jpg")
    }
    fun start() {
        scope.launch(Dispatchers.IO) {
            // Never sweep persistent covers before the encrypted pairing is loaded on a cold boot.
            server.ensureLoaded()
            combine(offline.state.filterNotNull(), server.connection, server.session.filterNotNull()) { state, _, _ ->
                state
            }
                .collectLatest { state ->
                    val keep = state.files.keys.flatMap {
                        listOf(target(it).name, target(it).name.replace("-480.jpg", ".jpg"))
                    }.toSet()
                    root.listFiles()?.filter { it.name !in keep }?.forEach { it.delete() }
                    for (id in state.files.keys) {
                        ensure(id)
                        yield()
                    }
                }
        }
    }
    private fun ensure(id: String) {
        val destination = target(id)
        if (destination.exists()) return
        val session = server.session.value ?: return
        try {
            http.newCall(
                Request.Builder().url(ServerUrls.cover(session.baseUrl, id, 600)).build(),
            ).execute().use { response ->
                if (!response.isSuccessful) return
                // Read at most 2MB; decode with sampling even when an older server ignores size.
                val bytes = readBounded(response.body.byteStream())
                if (bytes.size > 2 * 1024 * 1024) return
                saveArtwork(bytes, destination)
            }
        } catch (_: java.io.IOException) { /* Audio remains usable; artwork retries on the next sync. */ }
    }

    private fun readBounded(stream: java.io.InputStream): ByteArray = stream.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (out.size() <= 2 * 1024 * 1024) {
            val count = input.read(buffer)
            if (count < 0) break
            out.write(buffer, 0, count)
        }
        out.toByteArray()
    }

    private fun saveArtwork(bytes: ByteArray, destination: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 600) sample *= 2
        val bitmap =
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply {
                    inSampleSize =
                        sample
                },
            )
                ?: return
        val scale = minOf(1f, 480f / maxOf(bitmap.width, bitmap.height))
        val small = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (
                bitmap.height *
                    scale
                ).toInt().coerceAtLeast(1),
            true,
        )
        val part = File(root, destination.name + ".part")
        try {
            part.outputStream().use { small.compress(Bitmap.CompressFormat.JPEG, 82, it) }
            if (part.renameTo(destination)) revision.value++
        } finally {
            small.recycle()
            if (small !== bitmap) bitmap.recycle()
            part.delete()
        }
    }
}
