package org.ligi.passandroid.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView

/**
 * Image view for tickets: pinch-zoom around the fingers, drag to pan, double tap to zoom in on the
 * tapped spot (or back out). The picture always stays on screen.
 */
class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    var maxZoom = 10f
    var doubleTapZoom = 3f

    private val baseMatrix = Matrix()      // fits the image into the view
    private val zoomMatrix = Matrix()      // user zoom and pan on top of it
    private val drawMatrix = Matrix()
    private val values = FloatArray(9)
    private var animator: ValueAnimator? = null
    private var scaledInThisGesture = false

    private val currentZoom: Float
        get() {
            zoomMatrix.getValues(values)
            return values[Matrix.MSCALE_X]
        }

    private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            animator?.cancel()
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            scaledInThisGesture = true
            val target = (currentZoom * detector.scaleFactor).coerceIn(1f, maxZoom)
            val factor = target / currentZoom
            zoomMatrix.postScale(factor, factor, detector.focusX, detector.focusY)
            applyMatrix()
            return true
        }
    })

    private val gestureDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent): Boolean {
            animator?.cancel()
            return true
        }

        override fun onScroll(e1: MotionEvent?, e2: MotionEvent, distanceX: Float, distanceY: Float): Boolean {
            if (scaleDetector.isInProgress || e2.pointerCount > 1) return false
            zoomMatrix.postTranslate(-distanceX, -distanceY)
            applyMatrix()
            return true
        }

        // zoom on the second tap's release, unless that tap turned into a quick-scale drag
        override fun onDoubleTapEvent(e: MotionEvent): Boolean {
            if (e.actionMasked == MotionEvent.ACTION_UP && !scaledInThisGesture) {
                val target = if (currentZoom > 1.05f) 1f else doubleTapZoom
                animateZoomTo(target, e.x, e.y)
            }
            return true
        }

        override fun onSingleTapConfirmed(e: MotionEvent): Boolean = performClick()
    })

    init {
        scaleType = ScaleType.MATRIX
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        resetZoom()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        resetZoom()
    }

    fun resetZoom() {
        animator?.cancel()
        val d = drawable ?: return
        if (width == 0 || height == 0 || d.intrinsicWidth <= 0 || d.intrinsicHeight <= 0) return
        baseMatrix.setRectToRect(
            RectF(0f, 0f, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat()),
            RectF(0f, 0f, width.toFloat(), height.toFloat()),
            Matrix.ScaleToFit.CENTER
        )
        zoomMatrix.reset()
        applyMatrix()
    }

    private fun animateZoomTo(target: Float, focusX: Float, focusY: Float) {
        animator?.cancel()
        if (android.os.Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) {
            val factor = target / currentZoom
            zoomMatrix.postScale(factor, factor, focusX, focusY)
            applyMatrix()
            return
        }
        animator = ValueAnimator.ofFloat(currentZoom, target).apply {
            duration = 220
            addUpdateListener {
                val factor = (it.animatedValue as Float) / currentZoom
                zoomMatrix.postScale(factor, factor, focusX, focusY)
                applyMatrix()
            }
            start()
        }
    }

    /** Keeps the zoomed image covering the view, or centred when it is smaller than the view. */
    private fun applyMatrix() {
        val d = drawable ?: return
        drawMatrix.set(baseMatrix)
        drawMatrix.postConcat(zoomMatrix)

        val rect = RectF(0f, 0f, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat())
        drawMatrix.mapRect(rect)
        val dx = when {
            rect.width() <= width -> (width - rect.width()) / 2 - rect.left
            rect.left > 0 -> -rect.left
            rect.right < width -> width - rect.right
            else -> 0f
        }
        val dy = when {
            rect.height() <= height -> (height - rect.height()) / 2 - rect.top
            rect.top > 0 -> -rect.top
            rect.bottom < height -> height - rect.bottom
            else -> 0f
        }
        if (dx != 0f || dy != 0f) {
            zoomMatrix.postTranslate(dx, dy)
            drawMatrix.postTranslate(dx, dy)
        }
        imageMatrix = drawMatrix
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) scaledInThisGesture = false
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)
        // let a pager or scroll parent have the gesture only when we are not zoomed in
        parent?.requestDisallowInterceptTouchEvent(currentZoom > 1.01f || event.pointerCount > 1)
        return true
    }

    override fun performClick(): Boolean = super.performClick()
}
