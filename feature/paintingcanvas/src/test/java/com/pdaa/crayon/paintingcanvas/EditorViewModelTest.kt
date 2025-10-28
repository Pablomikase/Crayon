package com.pdaa.crayon.paintingcanvas

import android.content.Context
import android.graphics.Bitmap
import android.view.MotionEvent
import androidx.compose.ui.graphics.Color
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import com.pdaa.crayon.paintingcanvas.data.EditorTool
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.PaintingUI
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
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
    private lateinit var mockMotionEvent: MotionEvent
    private val testDrawing = Drawing(name = "Test Drawing", sourceId = 1)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        mockContext = mockk(relaxed = true)
        mockRepository = mockk(relaxed = true)
        mockMotionEvent = mockk(relaxed = true)

        viewModel = EditorViewModel(mockContext, mockRepository, testDrawing)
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

    //@Test
    fun `handleEvent Undo removes last drawing object`() {
        // Given
        val mockPath1 = mockk<EditorObject.BrushPath>()
        val mockPath2 = mockk<EditorObject.BrushPath>()
        val initialObjects = listOf(mockPath1, mockPath2)

        // Simulate having drawing objects
        viewModel.uiState.value = viewModel.uiState.value.copy(
            drawingObjects = initialObjects
        )

        // When
        viewModel.handleEvent(EditorEvent.Undo)

        // Then
        assertEquals(1, viewModel.uiState.value.drawingObjects.size)
        assertEquals(mockPath1, viewModel.uiState.value.drawingObjects[0])
    }

    //@Test
    fun `handleEvent Undo on empty list does nothing`() {
        // Given
        viewModel.uiState.value = viewModel.uiState.value.copy(
            drawingObjects = emptyList()
        )

        // When
        viewModel.handleEvent(EditorEvent.Undo)

        // Then
        assertTrue(viewModel.uiState.value.drawingObjects.isEmpty())
    }

   // @Test
    fun `handleEvent BrushEvent ACTION_DOWN creates new path`() {
        // Given
        every { mockMotionEvent.action } returns MotionEvent.ACTION_DOWN
        every { mockMotionEvent.x } returns 100f
        every { mockMotionEvent.y } returns 200f
        val event = EditorEvent.BrushEvent(mockMotionEvent)

        // When
        viewModel.handleEvent(event)

        // Then
        assertNotNull(viewModel.uiState.value.currentDrawingPath)
        assertTrue(viewModel.uiState.value.currentDrawingPath is EditorObject.BrushPath)
    }

    //@Test
    fun `handleEvent BrushEvent ACTION_MOVE updates current path`() {
        // Given - First create a path with ACTION_DOWN
        every { mockMotionEvent.action } returns MotionEvent.ACTION_DOWN
        every { mockMotionEvent.x } returns 100f
        every { mockMotionEvent.y } returns 200f
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))

        // When - Then move the brush
        every { mockMotionEvent.action } returns MotionEvent.ACTION_MOVE
        every { mockMotionEvent.x } returns 150f
        every { mockMotionEvent.y } returns 250f
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))

        // Then
        assertNotNull(viewModel.uiState.value.currentDrawingPath)
        assertTrue(viewModel.uiState.value.currentDrawingPath is EditorObject.BrushPath)
    }

    //@Test
    fun `handleEvent BrushEvent ACTION_UP adds path to drawing objects`() {
        // Given - Create a current drawing path first
        every { mockMotionEvent.action } returns MotionEvent.ACTION_DOWN
        every { mockMotionEvent.x } returns 100f
        every { mockMotionEvent.y } returns 200f
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))

        val initialObjectsCount = viewModel.uiState.value.drawingObjects.size

        // When - Finish the drawing with ACTION_UP
        every { mockMotionEvent.action } returns MotionEvent.ACTION_UP
        viewModel.handleEvent(EditorEvent.BrushEvent(mockMotionEvent))

        // Then
        assertEquals(initialObjectsCount + 1, viewModel.uiState.value.drawingObjects.size)
        assertNull(viewModel.uiState.value.currentDrawingPath)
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

    //@Test
    fun `savePaint with Success result saves painting to repository`() = runTest {
        // Given
        val mockBitmap = mockk<Bitmap> {
            every { width } returns 100
            every { height } returns 200
        }
        val successResult = ScreenshotImageResult.Success(mockBitmap)

        every { mockContext.filesDir } returns mockk {
            every { toString() } returns "/test/files"
        }
        every { mockContext.openFileOutput(any(), any()) } returns mockk(relaxed = true)

        coEvery { mockRepository.savePainting(any()) } just Runs

        // When
        viewModel.savePaint(successResult)

        // Then
        coVerify { mockRepository.savePainting(any<PaintingUI>()) }
    }

    @Test
    fun `savePaint with Error result does not save to repository`() = runTest {
        // Given
        val errorResult = ScreenshotImageResult.Error(Exception("Test exception"))

        // When
        viewModel.savePaint(errorResult)

        // Then
        coVerify(exactly = 0) { mockRepository.savePainting(any()) }
    }

    @Test
    fun `bottomBarState initial value is true`() {
        // Then
        assertTrue(viewModel.bottomBarState.value)
    }

    @Test
    fun `uiState initial values are correct`() {
        // Given - Fresh viewModel
        val freshViewModel = EditorViewModel(mockContext, mockRepository, testDrawing)

        // Then
        with(freshViewModel.uiState.value) {
            assertNull(selectedTool)
            assertTrue(drawingObjects.isEmpty())
            assertNull(currentDrawingPath)
            assertNotNull(brushConfiguration)
        }
    }

    @Test
    fun `canvasActivitySnackBarState is initialized`() {
        // Then
        assertNotNull(viewModel.canvasActivitySnackBarState.value)
    }
}
