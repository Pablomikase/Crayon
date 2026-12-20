package com.pdaa.crayon.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.toSize
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private const val FRAME_MS = 16L
private const val SETTLE_MS = 3_000L
private const val MAX_FALL_PX = 25f
private const val MAX_OVERSHOOT_PX = 6f
private const val CATEGORY_COUNT = 5

class HomeContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var categoryClicks = 0

    private val tags = listOf(
        HomeTestTags.HERO,
        HomeTestTags.RECENT,
        HomeTestTags.NEW,
        HomeTestTags.SUGGESTED,
        HomeTestTags.CATEGORIES,
    )

    // Bounds are unclipped, so a section drawn outside its slot is still measured whole.
    // Density 1 makes every section fit on screen, so the lazy list composes all of them.
    @Composable
    private fun TestHome(fontScale: Float = 1f) {
        CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
            CrayonTheme {
                HomeContent(
                    state = sampleState(),
                    onPlayModeSelect = {},
                    onPaintingClick = {},
                    onNewDrawingClick = {},
                    onSuggestedDrawingClick = {},
                    onCategoryClick = { categoryClicks++ },
                )
            }
        }
    }

    private fun boundsOf(tag: String): Rect? = composeRule.onAllNodesWithTag(tag)
        .fetchSemanticsNodes()
        .singleOrNull()
        ?.let { Rect(it.positionInRoot, it.size.toSize()) }

    private fun visibleBounds(): Map<String, Rect> = tags.mapNotNull { tag -> boundsOf(tag)?.let { tag to it } }.toMap()

    private fun recordFrames(): List<Map<String, Rect>> = List((SETTLE_MS / FRAME_MS).toInt()) {
        composeRule.mainClock.advanceTimeBy(FRAME_MS)
        composeRule.waitForIdle()
        visibleBounds()
    }

    @Test
    fun sectionsNeverOverlapWhileEntering() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { TestHome() }

        recordFrames().forEach { frame ->
            tags.mapNotNull { frame[it] }.zipWithNext { upper, lower ->
                assertTrue("Sections overlap: $upper and $lower", upper.bottom <= lower.top)
            }
        }
    }

    @Test
    fun sectionsStayCloseToTheirRestingPosition() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { TestHome() }

        val frames = recordFrames()
        val resting = frames.last()
        assertEquals(tags.size, resting.size)
        frames.forEach { frame ->
            frame.forEach { (tag, bounds) ->
                val distance = bounds.top - resting.getValue(tag).top
                assertTrue("$tag moved $distance", distance in -MAX_FALL_PX..MAX_OVERSHOOT_PX)
            }
        }
    }

    @Test
    fun hiddenSectionIgnoresTaps() {
        composeRule.mainClock.autoAdvance = false
        val generation = mutableStateOf(0)
        composeRule.setContent { key(generation.value) { TestHome() } }
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeRule.waitForIdle()
        val target = composeRule.onAllNodesWithTag(HomeTestTags.CATEGORY_CARD)
            .fetchSemanticsNodes()
            .first()
            .boundsInRoot
            .center

        composeRule.onRoot().performTouchInput { click(target) }
        composeRule.mainClock.advanceTimeBy(FRAME_MS)
        assertEquals("A visible section reacts", 1, categoryClicks)
        categoryClicks = 0

        composeRule.runOnUiThread { generation.value++ }
        composeRule.mainClock.advanceTimeBy(FRAME_MS * 3)
        composeRule.onRoot().performTouchInput { click(target) }
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)

        assertEquals(0, categoryClicks)
    }

    @Test
    fun sectionsDoNotReplayAfterStateRestoration() {
        val restorationTester = StateRestorationTester(composeRule)
        composeRule.mainClock.autoAdvance = false
        restorationTester.setContent { TestHome() }
        composeRule.mainClock.advanceTimeBy(SETTLE_MS)
        composeRule.waitForIdle()
        val resting = visibleBounds()

        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.mainClock.advanceTimeBy(FRAME_MS)
        composeRule.waitForIdle()

        assertEquals(resting, visibleBounds())
    }

    @Test
    fun cardsKeepTheSameWidthInAnIncompleteLastRow() {
        composeRule.setContent { TestHome() }
        composeRule.waitForIdle()

        val widths = composeRule.onAllNodesWithTag(HomeTestTags.CATEGORY_CARD)
            .fetchSemanticsNodes()
            .map { it.size.width }

        assertEquals(CATEGORY_COUNT, widths.size)
        assertTrue("Widths differ: $widths", widths.max() - widths.min() <= 1)
    }

    @Test
    fun categoryEmojisFitTheirBoxWithLargeSystemFonts() {
        composeRule.setContent { TestHome(fontScale = 2f) }
        composeRule.waitForIdle()

        val emojis = composeRule.onAllNodesWithTag(HomeTestTags.CATEGORY_EMOJI, useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertEquals(CATEGORY_COUNT, emojis.size)
        emojis.forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            composeRule.runOnUiThread {
                node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            }
            val layout = layouts.single()
            val glyphWidth = layout.multiParagraph.intrinsics.maxIntrinsicWidth
            assertTrue(
                "Emoji is wider than its box: $glyphWidth",
                glyphWidth <= layout.layoutInput.constraints.maxWidth,
            )
            assertFalse("Emoji is taller than its box", layout.didOverflowHeight)
        }
    }

    private fun sampleState() = HomeState(
        recentPaintings = List(3) { index ->
            PaintingUI(
                id = "painting$index",
                name = "painting$index",
                width = 800,
                height = 1000,
                isLandscape = false,
                drawingName = "cat",
                path = "",
            )
        },
        newDrawings = sampleDrawings("new"),
        suggestedDrawings = sampleDrawings("suggested"),
        categories = listOf("animals", "shapes", "nature", "food", "vehicles").map {
            DrawingCategory(id = it, name = it, nameEn = it, iconUrl = "")
        },
        isLoading = false,
    )

    private fun sampleDrawings(prefix: String) = List(3) { index ->
        DrawingUI(
            id = "$prefix$index",
            name = "cat",
            nameEn = "Cat",
            category = "animals",
            svgPath = null,
            thumbnailPath = null,
            svgUrl = null,
            thumbnailUrl = null,
            aspectRatio = "4:5",
            syncStatus = SyncStatus.SYNCED,
        )
    }
}
