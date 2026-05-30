package com.pdaa.crayon.parents

import app.cash.turbine.test
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.DrawingLocalDataSource
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class ParentsViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var paintingDataSource: PaintingDataSource
    private lateinit var drawingDataSource: DrawingLocalDataSource
    private lateinit var analytics: AnalyticsManager

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        paintingDataSource = mockk()
        drawingDataSource = mockk()
        analytics = mockk(relaxed = true)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `emits Success with correct summary when data is available`() = runTest {
        val paintings = listOf(
            createPainting("p1", "Cat", createdAt = 1000L),
            createPainting("p2", "Cat", createdAt = 2000L),
            createPainting("p3", "Dog", createdAt = 3000L),
        )
        val drawings = listOf(
            createDrawing("Cat", "animals"),
            createDrawing("Dog", "animals"),
            createDrawing("Tree", "nature"),
        )

        every { paintingDataSource.getAllPaintings() } returns flowOf(paintings)
        every { drawingDataSource.getAllDrawings() } returns flowOf(drawings)

        val viewModel = ParentsViewModel(paintingDataSource, drawingDataSource, analytics)

        viewModel.state.test {
            val state = expectMostRecentItem()
            assert(state is ParentsState.Success) { "Expected Success, got $state" }

            val summary = (state as ParentsState.Success).summary
            assert(summary.totalPaintings == 3)
            assert(summary.totalDrawingsUsed == 2)
            assert(summary.totalDrawingsAvailable == 3)
            assert(summary.favoriteDrawing == "Cat")
            assert(summary.recentPaintings.size == 3)
            assert(summary.firstPaintingDate == 1000L)
            assert(summary.lastPaintingDate == 3000L)
            assert(summary.paintingsByCategory["animals"] == 3)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits Success with empty summary when no paintings exist`() = runTest {
        every { paintingDataSource.getAllPaintings() } returns flowOf(emptyList())
        every { drawingDataSource.getAllDrawings() } returns flowOf(
            listOf(createDrawing("Cat", "animals")),
        )

        val viewModel = ParentsViewModel(paintingDataSource, drawingDataSource, analytics)

        viewModel.state.test {
            val state = expectMostRecentItem()
            assert(state is ParentsState.Success) { "Expected Success, got $state" }

            val summary = (state as ParentsState.Success).summary
            assert(summary.totalPaintings == 0)
            assert(summary.totalDrawingsUsed == 0)
            assert(summary.favoriteDrawing == null)
            assert(summary.recentPaintings.isEmpty())
            assert(summary.firstPaintingDate == null)
            assert(summary.lastPaintingDate == null)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `logs analytics when summary is loaded`() = runTest {
        every { paintingDataSource.getAllPaintings() } returns flowOf(
            listOf(createPainting("p1", "Cat")),
        )
        every { drawingDataSource.getAllDrawings() } returns flowOf(
            listOf(createDrawing("Cat", "animals")),
        )

        ParentsViewModel(paintingDataSource, drawingDataSource, analytics)

        verify { analytics.logParentsSummaryViewed(1, 1) }
    }

    private fun createPainting(id: String, drawingName: String, createdAt: Long = System.currentTimeMillis()) =
        PaintingUI(
            id = id,
            name = "painting_$id",
            width = 800,
            height = 600,
            isLandscape = true,
            drawingName = drawingName,
            path = "/path/$id.png",
            createdAt = createdAt,
        )

    private fun createDrawing(name: String, category: String) = DrawingUI(
        id = name.lowercase(),
        name = name,
        category = category,
    )
}
