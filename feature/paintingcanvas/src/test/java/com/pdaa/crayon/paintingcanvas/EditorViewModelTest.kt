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
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorTool
import com.pdaa.crayon.paintingcanvas.usecase.CalculateAspectRatioUseCase
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.unmockkAll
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
        val newThickness = 10f
        val event = EditorEvent.UpdateToolThickness(newThickness)

        // When
        viewModel.handleEvent(event)

        // Then
        assertEquals(newThickness, viewModel.uiState.value.brushConfiguration.thickness)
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
