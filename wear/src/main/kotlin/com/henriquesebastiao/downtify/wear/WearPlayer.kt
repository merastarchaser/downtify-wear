package com.henriquesebastiao.downtify.wear

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun CrownSurface(volume: CrownVolume, content: @Composable () -> Unit) {
    val focus = remember { FocusRequester() }
    DisposableEffect(volume) {
        volume.activate()
        onDispose { volume.deactivate() }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(
        Modifier.fillMaxSize().onPreRotaryScrollEvent {
            volume.rotate(it.verticalScrollPixels)
        }.focusRequester(focus).focusable(),
    ) { content() }
}

@Composable
internal fun PlayerScreen(vm: WearViewModel, queue: () -> Unit, volume: () -> Unit, more: () -> Unit) {
    val state by vm.player.state.collectAsStateWithLifecycle()
    val offline by vm.offline.state.collectAsStateWithLifecycle()
    val data = artworkData(vm, state.track, state.stream?.coverUrl ?: state.episode?.artworkUrl)
    val progress by animateFloatAsState(state.progress, tween(480, easing = LinearEasing), label = "playback-progress")
    val phase = if (state.isPlaying) {
        val transition = rememberInfiniteTransition(label = "wave")
        val animated by transition.animateFloat(
            0f,
            (2 * PI).toFloat(),
            infiniteRepeatable(tween(8000, easing = LinearEasing)),
            label = "wave-phase",
        )
        animated
    } else {
        0f
    }
    CrownSurface(vm.volume) {
        BoxWithConstraints(Modifier.fillMaxSize().clip(CircleShape).background(Color.Black)) {
            if (data !=
                null
            ) {
                AsyncImage(
                    ImageRequest.Builder(LocalContext.current).data(data).size(480).build(),
                    "Carátula de fondo",
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.linearGradient(listOf(Color(0xFF567B37), Color(0xFF142922), Color.Black)),
                    ),
                )
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = .48f),
                            Color.Black.copy(alpha = .24f),
                            Color.Black.copy(alpha = .75f),
                        ),
                    ),
                ),
            )
            TimeText()
            val compact = maxHeight < 210.dp
            Column(
                Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, top = 31.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        state.track?.displayTitle ?: state.stream?.title ?: state.episode?.title ?: "Elige tu música",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 14.sp else 16.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        state.track?.displayArtist ?: state.stream?.artist ?: state.episode?.showName ?: "",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color.White.copy(alpha = .78f),
                        fontSize = 11.sp,
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButton(R.drawable.ic_skip_previous, "Anterior", 43) { vm.player.previous() }
                    Box(Modifier.size(if (compact) 74.dp else 84.dp), contentAlignment = Alignment.Center) {
                        Canvas(
                            Modifier.fillMaxSize().semantics {
                                contentDescription =
                                    "Progreso ondulado ${(progress * 100).toInt()} por ciento"
                            },
                        ) {
                            val radius = size.minDimension / 2 - 4.dp.toPx()
                            fun wave(fraction: Float, base: Float, amplitude: Float): Path {
                                val path = Path()
                                val segments = (360 * fraction).toInt().coerceAtLeast(1)
                                for (i in 0..segments) {
                                    val angle = -PI / 2 + (2 * PI * fraction * i / segments)
                                    val r = base + amplitude * sin(10 * angle + phase)
                                    val x = center.x + (r * cos(angle)).toFloat()
                                    val y = center.y + (r * sin(angle)).toFloat()
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                return path
                            }
                            drawPath(
                                wave(1f, radius, 1.8.dp.toPx()),
                                Color.White.copy(alpha = .32f),
                                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                            )
                            if (progress >
                                0f
                            ) {
                                drawPath(
                                    wave(progress, radius, 1.8.dp.toPx()),
                                    Lime,
                                    style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }
                        Button(
                            onClick = vm.player::togglePlayPause,
                            enabled = state.hasMedia,
                            modifier = Modifier.size(if (compact) 56.dp else 64.dp),
                            colors = ButtonDefaults.primaryButtonColors(
                                backgroundColor = Lime,
                                contentColor = Color(0xFF14230A),
                            ),
                        ) {
                            Icon(
                                painterResource(if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow),
                                if (state.isPlaying) "Pausar" else "Reproducir",
                                Modifier.size(31.dp),
                            )
                        }
                    }
                    GlassButton(R.drawable.ic_skip_next, "Siguiente", 43) { vm.player.next() }
                }
                Text(
                    when {
                        state.error != null -> "Error · abre Opciones"
                        state.isBuffering -> "Preparando…"
                        state.fromPhone -> "EN EL RELOJ · OFFLINE"
                        !state.isPlaying && state.track?.id in offline?.files.orEmpty() -> "LISTO EN EL RELOJ"
                        !state.isPlaying -> "LISTO PARA REPRODUCIR"
                        else -> "STREAMING"
                    },
                    fontSize = 8.sp,
                    color = Lime,
                )
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 19.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassButton(R.drawable.ic_queue_music, "Cola de reproducción", 39, queue)
                    GlassButton(R.drawable.ic_volume, "Volumen", 39, volume)
                    GlassButton(R.drawable.ic_more_vert, "Opciones del reproductor", 39, more)
                }
            }
        }
    }
}

@Composable
internal fun GlassButton(icon: Int, label: String, size: Int = 44, click: () -> Unit) {
    Button(
        onClick = click,
        modifier = Modifier.size(size.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Color.White.copy(alpha = .20f),
            contentColor = Color.White,
        ),
        shape = RoundedCornerShape(18.dp),
    ) {
        Icon(painterResource(icon), label, Modifier.size(21.dp))
    }
}

@Composable
internal fun VolumeScreen(vm: WearViewModel) {
    val level by vm.volume.level.collectAsStateWithLifecycle()
    val player by vm.player.state.collectAsStateWithLifecycle()
    val data = artworkData(vm, player.track, player.stream?.coverUrl ?: player.episode?.artworkUrl)
    CrownSurface(vm.volume) {
        Box(Modifier.fillMaxSize().clip(CircleShape).background(Color.Black), contentAlignment = Alignment.Center) {
            if (data !=
                null
            ) {
                AsyncImage(
                    ImageRequest.Builder(LocalContext.current).data(data).size(480).build(),
                    null,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .7f)))
            TimeText()
            Row(
                Modifier.padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_volume), "Volumen de música", Modifier.size(24.dp), tint = Lime)
                    Text("${level.percent}%", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("Gira la corona", fontSize = 12.sp, color = Muted)
                }
                Column(
                    Modifier.clip(RoundedCornerShape(28.dp)).background(Color.White.copy(alpha = .16f)).padding(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            vm.volume.adjust(1)
                        },
                        modifier = Modifier.size(
                            44.dp,
                        ),
                        colors = ButtonDefaults.primaryButtonColors(
                            backgroundColor = Lime,
                            contentColor = Color.Black,
                        ),
                    ) {
                        Icon(painterResource(R.drawable.ic_add), "Subir volumen", Modifier.size(22.dp))
                    }
                    Box(
                        Modifier.width(5.dp).height(40.dp).clip(CircleShape).background(Color.White.copy(alpha = .2f)),
                    ) {
                        Box(
                            Modifier.fillMaxWidth().fillMaxHeight(
                                level.fraction,
                            ).align(Alignment.BottomCenter).background(Lime),
                        )
                    }
                    Button(
                        onClick = {
                            vm.volume.adjust(-1)
                        },
                        modifier = Modifier.size(
                            44.dp,
                        ),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Color.White.copy(alpha = .14f),
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(painterResource(R.drawable.ic_remove), "Bajar volumen", Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}
