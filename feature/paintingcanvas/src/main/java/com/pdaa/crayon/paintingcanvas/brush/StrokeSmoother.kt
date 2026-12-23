package com.pdaa.crayon.paintingcanvas.brush

import android.view.MotionEvent
import androidx.compose.ui.graphics.Path

/** Minimal path operations the [StrokeSmoother] needs, so it can be tested without Android. */
interface PathSink {
    fun moveTo(x: Float, y: Float)
    fun quadraticTo(x1: Float, y1: Float, x2: Float, y2: Float)
    fun lineTo(x: Float, y: Float)
}

/** Adapts a Compose [Path] to [PathSink]. */
fun Path.asPathSink(): PathSink = object : PathSink {
    override fun moveTo(x: Float, y: Float) = this@asPathSink.moveTo(x, y)
    override fun quadraticTo(x1: Float, y1: Float, x2: Float, y2: Float) = this@asPathSink.quadraticTo(x1, y1, x2, y2)
    override fun lineTo(x: Float, y: Float) = this@asPathSink.lineTo(x, y)
}

/**
 * Builds a smooth stroke from touch samples using midpoint quadratic curves.
 *
 * Each new sample draws a curve whose control point is the previous sample and whose
 * end is the midpoint between both. The curve stays very close to every sample, needs
 * no look-ahead (so the live stroke never lags the finger) and avoids the visible
 * corners that straight segments produce on thin strokes.
 */
class StrokeSmoother(private val sink: PathSink) {
    private var hasPoints = false
    private var lastX = 0f
    private var lastY = 0f

    fun addPoint(x: Float, y: Float) {
        if (!hasPoints) {
            sink.moveTo(x, y)
            hasPoints = true
        } else {
            sink.quadraticTo(lastX, lastY, (lastX + x) / 2f, (lastY + y) / 2f)
        }
        lastX = x
        lastY = y
    }

    /** Ends the stroke exactly under the last sample. */
    fun finish() {
        if (hasPoints) sink.lineTo(lastX, lastY)
    }
}

/**
 * Feeds every position in [event] to the smoother: first the historical samples the
 * system batched since the previous event, then the current position.
 */
fun StrokeSmoother.addTouchSamples(event: MotionEvent) {
    for (i in 0 until event.historySize) {
        addPoint(event.getHistoricalX(i), event.getHistoricalY(i))
    }
    addPoint(event.x, event.y)
}
