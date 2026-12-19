package com.henriquesebastiao.downtify.wear

import android.Manifest
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.henriquesebastiao.downtify.core.data.session.ServerRepository
import com.henriquesebastiao.downtify.core.player.PlayerController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var volume: CrownVolume

    @Inject lateinit var player: PlayerController

    @Inject lateinit var server: ServerRepository
    private val notifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val openPlayer = kotlinx.coroutines.flow.MutableStateFlow(false)
    private val pairing = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        handle(intent)
        if (Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        lifecycleScope.launch {
            server.ensureLoaded()
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    server.session.collectLatest { session ->
                        if (session != null) {
                            while (isActive) {
                                try {
                                    player.connect()
                                    awaitCancellation()
                                } catch (
                                    error: CancellationException,
                                ) {
                                    throw error
                                } catch (_: Exception) {
                                    delay(1_000)
                                }
                            }
                        }
                    }
                } finally {
                    player.release()
                }
            }
        }
        setContent { WearApp(openPlayer, pairing) }
    }
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        volume.dispatch(event) || super.dispatchGenericMotionEvent(event)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }
    private fun handle(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) pairing.value = intent.dataString
        // MediaSession's launch pending intent brings playback back during a workout.
        if (intent.action != Intent.ACTION_VIEW) openPlayer.value = true
        if (intent.action == "android.media.action.MEDIA_PLAY_FROM_SEARCH") {
            lifecycleScope.launch {
                server.ensureLoaded()
                player.playLibrarySearch(intent.getStringExtra("query").orEmpty())
            }
        }
    }
}
