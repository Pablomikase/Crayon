package com.pdaa.crayon.paintingcanvas.paintcreator.toolbar

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private const val PILL_TAG = "thickness_pill"
private const val TOLERANCE = 0.0001f

class ThicknessPreviewPillTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val emitted = mutableListOf<Float>()
    private val finished = mutableListOf<Float>()

    private fun setPill() {
        composeRule.setContent {
            CrayonTheme {
                ThicknessPreviewPill(
                    modifier = Modifier.testTag(PILL_TAG),
                    thickness = BrushThickness.DEFAULT,
                    brushColor = Color.Black,
                    onThicknessChange = { emitted += it },
                    onThicknessChangeEnd = { finished += it },
                )
            }
        }
    }

    @Test
    fun tapAtTheFarLeftSelectsTheThinnestBrush() {
        setPill()

        composeRule.onNodeWithTag(PILL_TAG).performTouchInput { click(centerLeft) }

        composeRule.runOnIdle {
            assertEquals(BrushThickness.MIN, emitted.last(), TOLERANCE)
            assertEquals(BrushThickness.MIN, finished.single(), TOLERANCE)
        }
    }

    @Test
    fun tapAtTheFarRightSelectsTheThickestBrush() {
        setPill()

        composeRule.onNodeWithTag(PILL_TAG).performTouchInput { click(centerRight) }

        composeRule.runOnIdle {
            assertEquals(BrushThickness.MAX, emitted.last(), TOLERANCE)
        }
    }

    @Test
    fun dragAcrossTheSliderReportsTheFinalThicknessOnce() {
        setPill()

        composeRule.onNodeWithTag(PILL_TAG).performTouchInput { swipeRight(startX = left, endX = right) }

        composeRule.runOnIdle {
            assertTrue(emitted.size > 1)
            assertEquals(BrushThickness.MAX, finished.single(), TOLERANCE)
        }
    }
}
