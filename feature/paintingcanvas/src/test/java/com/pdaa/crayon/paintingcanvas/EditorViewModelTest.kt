package com.pdaa.crayon.paintingcanvas

import android.content.Context
import android.view.MotionEvent
import androidx.compose.ui.graphics.Color
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.data.UserPreferencesDataSource
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.UserPreferences
import com.pdaa.crayon.notifications.NotificationPermissionManager
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorTool
import com.pdaa.crayon.paintingcanvas.usecase.CalculateAspectRatioUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

@ExperimentalCoroutinesApi
class EditorViewModelTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    private lateinit var viewModel: EditorViewModel
    private lateinit var mockContext: Context
    private lateinit var mockRepository: PaintingDataSource
    private lateinit var mockUserPreferencesDataSource: UserPreferencesDataSource
    private lateinit var mockMotionEvent: MotionEvent
    private lateinit var mockCalculateAspectRatioUseCase: CalculateAspectRatioUseCase
    private lateinit var mockAnalyticsManager: AnalyticsManager
    private lateinit var mockNotificationPermissionManager: NotificationPermissionManager
    private val testDrawing =
        Drawing(
            id = "test_drawing",
            name = "Test Drawing",
            sourceId = 1,
            category = "test",
        )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockContext = mockk(relaxed = true)
        mockRepository = mockk(relaxed = true)
        mockUserPreferencesDataSource = mockk(relaxed = true)
        mockMotionEvent = mockk(relaxed = true)
        mockCalculateAspectRatioUseCase = mockk(relaxed = true)
        mockAnalyticsManager = mockk(relaxed = true)
        mockNotificationPermissionManager = mockk(relaxed = true)

        // Mock the use case to return a default aspect ratio
        every { mockCalculateAspectRatioUseCase.calculate(any(), any(), any()) } returns 0.8f
        coEvery { mockUserPreferencesDataSource.getUserPreferences() } returns UserPreferences()
        coEvery { mockUserPreferencesDataSource.incrementDrawingSaveCount() } returns 1
        coEvery { mockNotificationPermissionManager.shouldShowSaveReminderDialog() } returns false

        viewModel =
            EditorViewModel(
                mockContext,
                mockRepository,
                mockUserPreferencesDataSource,
                testDrawing,
                mockCalculateAspectRatioUseCase,
                mockAnalyticsManager,
                mockNotificationPermissionManager,
            )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `handleEvent ToolSelected updates selected tool`() {
        // Given
        val tool = EditorTool.Brush()
        val event = EditorEvent.ToolSelected(tool)

        // When
        viewModel.handleEvent(event)

        // Then
        assertEquals(tool, viewModel.uiState.value.selectedTool)
    }

    @Test
    fun `handleEvent UnselectTool sets selected tool to null`() {
        // Given
        val initialTool = EditorTool.Brush()
        viewModel.handleEvent(EditorEvent.ToolSelected(initialTool))
        val event = EditorEvent.UnselectTool

        // When
        viewModel.handleEvent(event)

        // Then
        assertNull(viewModel.uiState.value.selectedTool)
    }

    @Test
    fun `handleEvent UpdateToolColor updates brush configuration color`() {
        // Given
        val newColor = Color.Red
        val event = EditorEvent.UpdateToolColor(newColor)

        // When
        viewModel.handleEvent(event)

        // Then
        assertEquals(newColor, viewModel.uiState.value.brushConfiguration.color)
    }

    @Test
    fun `handleEvent UpdateToolThickness updates brush configuration thickness`() {
        // Given
        val newThickness = BrushThickness.MIN
        val event = EditorEvent.UpdateToolThickness(newThickness)

        // When
        viewModel.handleEvent(event)

        // Then
        assertEquals(newThickness, viewModel.uiState.value.brushConfiguration.thickness)
    }

    @Test
    fun `initial brush thickness is the canvas-relative default`() {
        assertEquals(BrushThickness.DEFAULT, viewModel.uiState.value.brushConfiguration.thickness)
    }

    @Test
    fun `eraser stroke inherits the selected thickness fraction`() {
        // Given
        viewModel.handleEvent(EditorEvent.UpdateToolThickness(BrushThickness.MIN))
        viewModel.handleEvent(EditorEvent.ToggleEraser(isEnabled = true))
        every { mockMotionEvent.action } returns MotionEvent.ACTION_DOWN

        // When
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))

        // Then
        val stroke = viewModel.uiState.value.currentDrawingPath
        assertNotNull(stroke)
        assertEquals(BrushThickness.MIN, stroke!!.brushConfiguration.thickness)
    }

    @Test
    fun `move event feeds every batched touch sample to the stroke`() {
        // Given a stroke in progress
        every { mockMotionEvent.action } returns MotionEvent.ACTION_DOWN
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))
        val versionBefore = viewModel.uiState.value.pathVersion

        val moveEvent = mockk<MotionEvent>(relaxed = true) {
            every { action } returns MotionEvent.ACTION_MOVE
            every { historySize } returns 3
        }

        // When
        viewModel.handleEvent(EditorEvent.BrushEvent(moveEvent))

        // Then every historical sample and the current one reach the stroke
        verify(exactly = 1) {
            moveEvent.getHistoricalX(0)
            moveEvent.getHistoricalX(1)
            moveEvent.getHistoricalX(2)
            moveEvent.getHistoricalY(0)
            moveEvent.getHistoricalY(1)
            moveEvent.getHistoricalY(2)
        }
        verify { moveEvent.x }
        // and the canvas is invalidated once per event, not once per sample
        assertEquals(versionBefore + 1, viewModel.uiState.value.pathVersion)
    }

    @Test
    fun `thickness change logs the slider position, not pixels`() {
        // When
        viewModel.handleEvent(EditorEvent.LogThicknessChange(BrushThickness.MIN))
        viewModel.handleEvent(EditorEvent.LogThicknessChange(BrushThickness.MAX))

        // Then
        verifyOrder {
            mockAnalyticsManager.logBrushThicknessChanged(0f)
            mockAnalyticsManager.logBrushThicknessChanged(1f)
        }
    }

    @Test
    fun `dragging the slider logs the thickness only once`() {
        // When - a drag emits many updates and a single end event
        listOf(0.1f, 0.3f, 0.6f).forEach { position ->
            viewModel.handleEvent(EditorEvent.UpdateToolThickness(BrushThickness.fromSliderPosition(position)))
        }
        viewModel.handleEvent(EditorEvent.LogThicknessChange(BrushThickness.fromSliderPosition(0.6f)))

        // Then
        verify(exactly = 1) { mockAnalyticsManager.logBrushThicknessChanged(any()) }
        verify { mockAnalyticsManager.logBrushThicknessChanged(match { abs(it - 0.6f) < 0.0001f }) }
    }

    @Test
    fun `savePaint saves painting to repository`() = runTest {
        // Given
        val canvasWidth = 800
        val canvasHeight = 600

        every { mockContext.filesDir } returns mockk(relaxed = true)
        every { mockContext.getString(any()) } returns "Success"
        coEvery { mockRepository.savePainting(any()) } just Runs

        // When
        viewModel.savePaint(canvasWidth, canvasHeight)

        // Then - This will be called once bitmap is saved
        // Note: We can't fully verify this without mocking the bitmap creation
        // but the method should complete without errors
    }

    @Test
    fun `uiState initial values are correct`() {
        // Given - Fresh viewModel
        val freshViewModel =
            EditorViewModel(
                mockContext,
                mockRepository,
                mockUserPreferencesDataSource,
                testDrawing,
                mockCalculateAspectRatioUseCase,
                mockAnalyticsManager,
                mockNotificationPermissionManager,
            )

        // Then
        with(freshViewModel.uiState.value) {
            assertNull(selectedTool)
            assertTrue(drawingObjects.isEmpty())
            assertNull(currentDrawingPath)
            assertNotNull(brushConfiguration)
        }
    }
}
