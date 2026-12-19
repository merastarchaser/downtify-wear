package com.henriquesebastiao.downtify.wear

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.henriquesebastiao.downtify.core.data.offline.OfflineArtwork
import com.henriquesebastiao.downtify.core.data.offline.OfflineRepository
import com.henriquesebastiao.downtify.core.data.sync.SyncCoordinator
import com.henriquesebastiao.downtify.core.network.di.DefaultClient
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import okhttp3.OkHttpClient

@HiltAndroidApp
class WearApplication :
    Application(),
    Configuration.Provider,
    SingletonImageLoader.Factory {
    @Inject lateinit var songs: SongDownloads

    @Inject lateinit var workers: HiltWorkerFactory

    @Inject lateinit var offline: OfflineRepository

    @Inject lateinit var artwork: OfflineArtwork

    @Inject lateinit var sync: SyncCoordinator

    @Inject @DefaultClient
    lateinit var http: Lazy<OkHttpClient>
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workers).build()
    override fun onCreate() {
        super.onCreate()
        offline.start()
        sync.start()
        artwork.start()
        songs.start()
    }
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components { add(OkHttpNetworkFetcherFactory(callFactory = { http.get() })) }
        .memoryCache { MemoryCache.Builder().maxSizeBytes(8L * 1024 * 1024).build() }
        .build()
}
