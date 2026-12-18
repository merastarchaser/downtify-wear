package com.henriquesebastiao.downtify.wear

import android.content.Intent
import android.media.AudioManager
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real framework rotary events pass through Activity dispatch, independent of child-button focus. */
@RunWith(AndroidJUnit4::class)
class CrownVolumeDeviceTest {
    @Test fun rotaryEncoderAdjustsMusicInBothDirections() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        ) as MainActivity
        instrumentation.waitForIdleSync()
        val audio = context.getSystemService(AudioManager::class.java)
        val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        assumeTrue("A music output route must be available", maximum >= 3)
        val old = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        instrumentation.runOnMainSync {
            activity.volume.activate()
            try {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, maximum / 2, 0)
                val initial = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                fun rotate(axis: Float) {
                    val properties = MotionEvent.PointerProperties().apply { id = 0 }
                    val coordinates = MotionEvent.PointerCoords().apply { setAxisValue(MotionEvent.AXIS_SCROLL, axis) }
                    val now = SystemClock.uptimeMillis()
                    val event = MotionEvent.obtain(
                        now, now, MotionEvent.ACTION_SCROLL, 1,
                        arrayOf(
                            properties,
                        ),
                        arrayOf(coordinates), 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_ROTARY_ENCODER, 0,
                    )
                    assertTrue(activity.dispatchGenericMotionEvent(event))
                    event.recycle()
                }
                rotate(-1f)
                assertEquals(initial + 1, audio.getStreamVolume(AudioManager.STREAM_MUSIC))
                rotate(1f)
                assertEquals(initial, audio.getStreamVolume(AudioManager.STREAM_MUSIC))
            } finally {
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, old, 0)
                activity.volume.deactivate()
            }
        }
    }
}
