package com.henriquesebastiao.downtify.wear

import android.content.Context
import android.media.AudioManager
import android.view.InputDevice
import android.view.MotionEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Accumulate small events instead of discarding slow rotations or amplifying noisy ticks. */
class CrownSteps(private val pixelsPerStep: Float = 24f) {
    private var pending = 0f
    fun consume(pixels: Float): Int {
        if (!pixels.isFinite()) return 0
        if (pending != 0f && pixels != 0f && pending * pixels < 0f) pending = 0f
        pending += pixels
        val steps = (pending / pixelsPerStep).toInt().coerceIn(-4, 4)
        pending -= steps * pixelsPerStep
        return steps
    }
    fun reset() {
        pending = 0f
    }
}

data class MusicVolume(val current: Int, val maximum: Int) {
    val fraction: Float get() = if (maximum > 0) current.toFloat() / maximum else 0f
    val percent: Int get() = (fraction * 100).toInt()
}

/** Activity-level rotary dispatch also works after a child button takes focus. */
@Singleton
class CrownVolume @Inject constructor(@ApplicationContext context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private val steps = CrownSteps()
    private var owners = 0
    private val mutableLevel = MutableStateFlow(read())
    val level = mutableLevel.asStateFlow()
    fun activate() {
        owners++
        steps.reset()
        refresh()
    }
    fun deactivate() {
        owners = (owners - 1).coerceAtLeast(0)
        steps.reset()
    }
    fun refresh() {
        mutableLevel.value = read()
    }
    fun adjust(direction: Int) {
        audio.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (direction >
                0
            ) {
                AudioManager.ADJUST_RAISE
            } else {
                AudioManager.ADJUST_LOWER
            },
            0,
        )
        refresh()
    }
    fun rotate(pixels: Float): Boolean {
        val count = steps.consume(pixels)
        repeat(abs(count)) { adjust(count) }
        return true
    }
    fun dispatch(event: MotionEvent): Boolean {
        if (owners == 0 || event.action != MotionEvent.ACTION_SCROLL ||
            !event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)
        ) {
            return false
        }
        return rotate(-event.getAxisValue(MotionEvent.AXIS_SCROLL) * 24f)
    }
    private fun read() = MusicVolume(
        audio.getStreamVolume(AudioManager.STREAM_MUSIC),
        audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
    )
}
