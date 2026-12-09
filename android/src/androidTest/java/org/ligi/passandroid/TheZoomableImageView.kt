package org.ligi.passandroid

import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.test.platform.app.InstrumentationRegistry
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.ligi.passandroid.ui.ZoomableImageView

class TheZoomableImageView {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    private fun createView(): ZoomableImageView {
        lateinit var view: ZoomableImageView
        instrumentation.runOnMainSync {
            view = ZoomableImageView(instrumentation.targetContext)
            view.setImageBitmap(Bitmap.createBitmap(2000, 2800, Bitmap.Config.ARGB_8888))
            view.measure(
                View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1800, View.MeasureSpec.EXACTLY)
            )
            view.layout(0, 0, 1000, 1800)
        }
        return view
    }

    private fun ZoomableImageView.scale(): Float {
        val values = FloatArray(9)
        imageMatrix.getValues(values)
        return values[Matrix.MSCALE_X]
    }

    private fun ZoomableImageView.translation(): Pair<Float, Float> {
        val values = FloatArray(9)
        imageMatrix.getValues(values)
        return values[Matrix.MTRANS_X] to values[Matrix.MTRANS_Y]
    }

    private fun tap(view: View, downTime: Long, x: Float, y: Float) {
        view.onTouchEvent(MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0))
        view.onTouchEvent(MotionEvent.obtain(downTime, downTime + 30, MotionEvent.ACTION_UP, x, y, 0))
    }

    private fun twoFingers(downTime: Long, time: Long, action: Int, a: Pair<Float, Float>, b: Pair<Float, Float>): MotionEvent {
        val props = arrayOf(
            MotionEvent.PointerProperties().apply { id = 0; toolType = MotionEvent.TOOL_TYPE_FINGER },
            MotionEvent.PointerProperties().apply { id = 1; toolType = MotionEvent.TOOL_TYPE_FINGER }
        )
        val coords = arrayOf(
            MotionEvent.PointerCoords().apply { x = a.first; y = a.second; pressure = 1f; size = 1f },
            MotionEvent.PointerCoords().apply { x = b.first; y = b.second; pressure = 1f; size = 1f }
        )
        return MotionEvent.obtain(downTime, time, action, 2, props, coords, 0, 0, 1f, 1f, 0, 0, 0, 0)
    }

    @Test
    fun startsFittedToTheView() {
        val view = createView()
        // 2000x2800 into 1000x1800 -> limited by width: 0.5
        assertThat(view.scale()).isCloseTo(0.5f, org.assertj.core.data.Offset.offset(0.01f))
    }

    @Test
    fun doubleTapZoomsInAndOutAgain() {
        val view = createView()
        val fitted = view.scale()

        instrumentation.runOnMainSync {
            val t = SystemClock.uptimeMillis()
            tap(view, t, 300f, 400f)
            tap(view, t + 120, 300f, 400f)
        }
        Thread.sleep(600) // zoom animation
        instrumentation.waitForIdleSync()
        assertThat(view.scale()).isGreaterThan(fitted * 2.5f)

        instrumentation.runOnMainSync {
            val t = SystemClock.uptimeMillis()
            tap(view, t, 300f, 400f)
            tap(view, t + 120, 300f, 400f)
        }
        Thread.sleep(600)
        instrumentation.waitForIdleSync()
        assertThat(view.scale()).isCloseTo(fitted, org.assertj.core.data.Offset.offset(0.01f))
    }

    @Test
    fun pinchZoomsAroundTheFingersAndDragPans() {
        val view = createView()
        val fitted = view.scale()

        instrumentation.runOnMainSync {
            val t = SystemClock.uptimeMillis()
            view.onTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 300f, 500f, 0))
            view.onTouchEvent(twoFingers(t, t + 10, MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 300f to 500f, 700f to 500f))
            var time = t + 20
            for (step in 1..20) {
                val spread = 200f + step * 40f
                view.onTouchEvent(twoFingers(t, time, MotionEvent.ACTION_MOVE, (500f - spread) to 500f, (500f + spread) to 500f))
                time += 16
            }
            view.onTouchEvent(twoFingers(t, time, MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), (-500f) to 500f, 1500f to 500f))
            view.onTouchEvent(MotionEvent.obtain(t, time + 10, MotionEvent.ACTION_UP, 50f, 500f, 0))
        }
        assertThat(view.scale()).isGreaterThan(fitted * 3f)

        val before = view.translation()
        instrumentation.runOnMainSync {
            val t = SystemClock.uptimeMillis()
            view.onTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 500f, 900f, 0))
            var y = 900f
            var time = t
            repeat(10) {
                y -= 30f
                time += 16
                view.onTouchEvent(MotionEvent.obtain(t, time, MotionEvent.ACTION_MOVE, 500f, y, 0))
            }
            view.onTouchEvent(MotionEvent.obtain(t, time + 10, MotionEvent.ACTION_UP, 500f, y, 0))
        }
        // dragging up moves the image up, i.e. we pan towards its lower part
        assertThat(view.translation().second).isLessThan(before.second)
    }
}
