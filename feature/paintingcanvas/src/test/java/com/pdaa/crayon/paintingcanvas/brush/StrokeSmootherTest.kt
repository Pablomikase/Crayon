package com.pdaa.crayon.paintingcanvas.brush

import android.view.MotionEvent
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class StrokeSmootherTest {

    private class RecordingSink : PathSink {
        val calls = mutableListOf<String>()
        override fun moveTo(x: Float, y: Float) {
            calls += "move($x,$y)"
        }
        override fun quadraticTo(x1: Float, y1: Float, x2: Float, y2: Float) {
            calls += "quad($x1,$y1,$x2,$y2)"
        }
        override fun lineTo(x: Float, y: Float) {
            calls += "line($x,$y)"
        }
    }

    private val sink = RecordingSink()
    private val smoother = StrokeSmoother(sink)

    @Test
    fun `first point starts the stroke`() {
        smoother.addPoint(10f, 20f)

        assertEquals(listOf("move(10.0,20.0)"), sink.calls)
    }

    @Test
    fun `next point curves through the previous point to the midpoint`() {
        smoother.addPoint(0f, 0f)
        smoother.addPoint(10f, 20f)

        assertEquals("quad(0.0,0.0,5.0,10.0)", sink.calls.last())
    }

    @Test
    fun `curve control point is always the previous sample`() {
        smoother.addPoint(0f, 0f)
        smoother.addPoint(10f, 0f)
        smoother.addPoint(10f, 10f)

        assertEquals("quad(10.0,0.0,10.0,5.0)", sink.calls.last())
    }

    @Test
    fun `finishing ends the stroke under the last sample`() {
        smoother.addPoint(0f, 0f)
        smoother.addPoint(10f, 20f)
        smoother.finish()

        assertEquals("line(10.0,20.0)", sink.calls.last())
    }

    @Test
    fun `every sample of a batch produces a segment`() {
        smoother.addPoint(0f, 0f)
        val batch = listOf(1f to 1f, 2f to 3f, 4f to 2f, 6f to 5f)

        batch.forEach { (x, y) -> smoother.addPoint(x, y) }

        assertEquals(batch.size, sink.calls.count { it.startsWith("quad") })
    }

    @Test
    fun `touch event feeds batched historical samples before the current one`() {
        val event = mockk<MotionEvent> {
            every { historySize } returns 2
            every { getHistoricalX(0) } returns 1f
            every { getHistoricalY(0) } returns 1f
            every { getHistoricalX(1) } returns 2f
            every { getHistoricalY(1) } returns 2f
            every { x } returns 3f
            every { y } returns 3f
        }

        smoother.addTouchSamples(event)

        assertEquals(
            listOf("move(1.0,1.0)", "quad(1.0,1.0,1.5,1.5)", "quad(2.0,2.0,2.5,2.5)"),
            sink.calls,
        )
    }

    @Test
    fun `finishing without points does nothing`() {
        smoother.finish()

        assertEquals(emptyList<String>(), sink.calls)
    }
}
