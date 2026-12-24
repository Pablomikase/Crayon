package com.pdaa.crayon.paintingcanvas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.util.Log
import android.view.MotionEvent
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.pdaa.crayon.common.analytics.AnalyticsManager
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.common.utils.CanvasConstants
import com.pdaa.crayon.common.utils.ColorPalettes
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.data.UserPreferencesDataSource
import com.pdaa.crayon.entity.BlankDrawing
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.notifications.NotificationPermissionManager
import com.pdaa.crayon.paintingcanvas.brush.BrushThickness
import com.pdaa.crayon.paintingcanvas.brush.StrokeSmoother
import com.pdaa.crayon.paintingcanvas.brush.addTouchSamples
import com.pdaa.crayon.paintingcanvas.brush.asPathSink
import com.pdaa.crayon.paintingcanvas.data.BrushConfiguration
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import com.pdaa.crayon.paintingcanvas.data.EditorState
import com.pdaa.crayon.paintingcanvas.usecase.CalculateAspectRatioUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID

class EditorViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: PaintingDataSource,
    private val userPreferencesDataSource: UserPreferencesDataSource,
    val drawing: Drawing,
    private val calculateAspectRatioUseCase: CalculateAspectRatioUseCase,
    private val analyticsManager: AnalyticsManager,
    private val notificationPermissionManager: NotificationPermissionManager,
) : ViewModel() {

    // Track session duration for analytics
    private val sessionStartTime = System.currentTimeMillis()

    // Smooths the stroke currently being drawn; null between strokes
    private var strokeSmoother: StrokeSmoother? = null

    val uiState = MutableStateFlow(
        EditorState(
            brushConfiguration = BrushConfiguration(
                color = getRandomBasicColor(),
                thickness = BrushThickness.DEFAULT,
            ),
        ),
    )
    val isSaving = MutableStateFlow(false)

    // Animation trigger states
    val showSuccessAnimation = MutableStateFlow(false)
    val showSaveError = MutableStateFlow(false)

    // Notification permission dialog trigger
    val showNotificationPermissionDialog = MutableStateFlow(false)

    /**
     * Dismisses the notification permission dialog and updates the last prompt save count.
     */
    fun dismissNotificationPermissionDialog() {
        showNotificationPermissionDialog.value = false
        viewModelScope.launch {
            notificationPermissionManager.markNotificationPromptShown()
        }
    }

    init {
        // Track canvas opened — distinguish blank canvas from template-based drawings
        if (drawing.id == BlankDrawing.ID) {
            analyticsManager.logBlankCanvasOpened()
        } else {
            analyticsManager.logCanvasScreenOpened(
                drawingName = drawing.name,
                drawingId = drawing.id,
            )
        }
    }

    fun handleEvent(contentEvent: EditorEvent) {
        when (contentEvent) {
            is EditorEvent.ToolSelected -> {
                val toolName = when (contentEvent.tool) {
                    is com.pdaa.crayon.paintingcanvas.data.EditorTool.Brush -> "brush"
                    is com.pdaa.crayon.paintingcanvas.data.EditorTool.Eraser -> "eraser"
                }
                analyticsManager.logToolSelected(toolName)

                uiState.value = uiState.value.copy(
                    selectedTool = contentEvent.tool,
                )
            }

            is EditorEvent.UnselectTool -> {
                uiState.value = uiState.value.copy(
                    selectedTool = null,
                )
            }

            is EditorEvent.AddText -> {
                // TODO: Implement AddText feature
            }

            is EditorEvent.Undo -> {
                analyticsManager.logUndoPressed()

                val objects = uiState.value.drawingObjects
                if (objects.isNotEmpty()) {
                    val removedObject = objects.last()
                    uiState.value = uiState.value.copy(
                        drawingObjects = objects.dropLast(1),
                        redoStack = uiState.value.redoStack + removedObject,
                    )
                }

                Log.i(TAG, "Undo button pressed, drawing elements: ${uiState.value.drawingObjects}")
            }

            is EditorEvent.CloseEditor -> {
                // Close stories editor
            }

            is EditorEvent.BrushEvent -> {
                when (contentEvent.event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val path = Path()
                        strokeSmoother = StrokeSmoother(path.asPathSink()).apply {
                            addPoint(contentEvent.event.x, contentEvent.event.y)
                        }

                        // Eraser = white color when in eraser mode
                        val effectiveConfiguration = if (uiState.value.isEraserMode) {
                            uiState.value.brushConfiguration.copy(color = CanvasConstants.CANVAS_BACKGROUND_COLOR)
                        } else {
                            uiState.value.brushConfiguration
                        }

                        uiState.value = uiState.value.copy(
                            currentDrawingPath =
                            EditorObject.BrushPath(
                                path,
                                effectiveConfiguration,
                            ),
                            redoStack = listOf(), // Clear redo on new drawing
                        )
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val brushPath = uiState.value.currentDrawingPath
                        brushPath?.let {
                            // Mutate the path directly with every sample, including the
                            // ones the system batched since the previous frame
                            strokeSmoother?.addTouchSamples(contentEvent.event)
                            // Force emission once per event (not per sample)
                            uiState.update { currentState ->
                                currentState.copy(
                                    currentDrawingPath = it,
                                    pathVersion = currentState.pathVersion + 1,
                                )
                            }
                        }
                    }

                    MotionEvent.ACTION_UP -> {
                        strokeSmoother?.let { smoother ->
                            smoother.addTouchSamples(contentEvent.event)
                            smoother.finish()
                        }
                        strokeSmoother = null
                        uiState.value.currentDrawingPath?.let { path ->
                            // Promote to MirroredBrushPath when mirror mode is active so that
                            // undo removes both halves as a single unit. Mirror does not
                            // apply to the eraser (erasing only the right half would feel
                            // arbitrary).
                            val finalized: EditorObject = if (
                                uiState.value.isMirrorMode && !uiState.value.isEraserMode
                            ) {
                                EditorObject.MirroredBrushPath(
                                    path = path.path,
                                    brushConfiguration = path.brushConfiguration,
                                )
                            } else {
                                path
                            }

                            uiState.value = uiState.value.copy(
                                drawingObjects = uiState.value.drawingObjects.toMutableList()
                                    .apply {
                                        add(finalized)
                                    }.toList(),
                                currentDrawingPath = null,
                            )
                        }
                    }
                }
            }

            is EditorEvent.UpdateToolColor -> {
                val expandedPalette = uiState.value.colorPalettes.firstOrNull { it.isExpanded }
                analyticsManager.logColorSelected(
                    colorValue = String.format("#%08X", contentEvent.color.toArgb()),
                    paletteName = expandedPalette?.category?.name ?: "unknown",
                )

                uiState.value = uiState.value.copy(
                    brushConfiguration = uiState.value.brushConfiguration.copy(
                        color = contentEvent.color,
                    ),
                )
            }

            is EditorEvent.UpdateToolThickness -> {
                uiState.value = uiState.value.copy(
                    brushConfiguration = uiState.value.brushConfiguration.copy(
                        thickness = contentEvent.thickness,
                    ),
                )
            }

            is EditorEvent.LogThicknessChange -> {
                analyticsManager.logBrushThicknessChanged(
                    BrushThickness.toSliderPosition(contentEvent.thickness),
                )
            }

            is EditorEvent.ToggleColorCategory -> {
                val palette = uiState.value.colorPalettes[contentEvent.categoryIndex]
                val newExpanded = !palette.isExpanded
                analyticsManager.logColorPaletteToggled(palette.category.name, newExpanded)

                val updatedPalettes = uiState.value.colorPalettes.mapIndexed { index, palette ->
                    if (index == contentEvent.categoryIndex) {
                        // Toggle this category
                        palette.copy(isExpanded = !palette.isExpanded)
                    } else {
                        // Accordion behavior: collapse other categories
                        palette.copy(isExpanded = false)
                    }
                }

                uiState.value = uiState.value.copy(
                    colorPalettes = updatedPalettes,
                )
            }

            is EditorEvent.Redo -> {
                analyticsManager.logRedoPressed()

                val redoStack = uiState.value.redoStack
                if (redoStack.isNotEmpty()) {
                    val objectToRestore = redoStack.last()
                    uiState.value = uiState.value.copy(
                        drawingObjects = uiState.value.drawingObjects + objectToRestore,
                        redoStack = redoStack.dropLast(1),
                    )
                }
            }

            is EditorEvent.ToggleEraser -> {
                analyticsManager.logEraserToggled(contentEvent.isEnabled)

                uiState.value = uiState.value.copy(isEraserMode = contentEvent.isEnabled)
            }

            is EditorEvent.ToggleMirror -> {
                analyticsManager.logMirrorToggled(contentEvent.isEnabled)

                uiState.value = uiState.value.copy(isMirrorMode = contentEvent.isEnabled)
            }
        }
    }

    /**
     * Loads an SVG file and converts it to a Bitmap at the specified dimensions.
     * Uses Coil ImageLoader to decode SVG files.
     *
     * @param file The SVG file to load
     * @param width Target width for the bitmap
     * @param height Target height for the bitmap
     * @return Bitmap representation of the SVG, or null if loading fails
     */
    private suspend fun loadSvgFromFile(file: File, width: Int, height: Int): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(
                    TAG,
                    "loadSvgFromFile: Loading ${file.absolutePath} (exists=${file.exists()}, size=${file.length()})",
                )

                if (!file.exists()) {
                    Log.e(TAG, "loadSvgFromFile: SVG file does not exist: ${file.absolutePath}")
                    return@withContext null
                }

                // Create ImageLoader instance with SVG support
                val imageLoader = ImageLoader.Builder(applicationContext)
                    .components {
                        add(SvgDecoder.Factory())
                    }
                    .build()

                // Build request to load and decode SVG
                val request = ImageRequest.Builder(applicationContext)
                    .data(file)
                    .size(width, height)
                    .build()

                Log.d(TAG, "loadSvgFromFile: Executing Coil request for ${file.name}")

                // Execute request and extract bitmap
                val result = imageLoader.execute(request)
                val bitmap = (result.drawable as? BitmapDrawable)?.bitmap

                if (bitmap != null) {
                    Log.d(TAG, "loadSvgFromFile: Successfully loaded bitmap ${bitmap.width}x${bitmap.height}")
                } else {
                    Log.e(TAG, "loadSvgFromFile: Failed to extract bitmap from drawable (drawable=${result.drawable})")
                }

                bitmap
            } catch (e: Exception) {
                Log.e(TAG, "loadSvgFromFile: Exception loading SVG from ${file.absolutePath}", e)
                null
            }
        }
    }

    private suspend fun renderCanvasToBitmap(
        uiCanvasWidth: Int,
        uiCanvasHeight: Int,
        outputWidth: Int,
        outputHeight: Int,
        drawableId: Int?,
        svgFilePath: String?,
        editorObjects: List<EditorObject>,
    ): Bitmap = withContext(Dispatchers.Default) {
        // Create bitmap with standard output dimensions
        val bitmap = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Calculate scale factors to convert UI canvas coordinates to output bitmap coordinates
        val scaleX = outputWidth.toFloat() / uiCanvasWidth.toFloat()
        val scaleY = outputHeight.toFloat() / uiCanvasHeight.toFloat()

        // 0. Draw white background layer FIRST (prevents transparency)
        val backgroundPaint = Paint().apply {
            color = CanvasConstants.CANVAS_BACKGROUND_COLOR.toArgb()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, outputWidth.toFloat(), outputHeight.toFloat(), backgroundPaint)

        // 1. Draw all paths first (user painting goes behind)
        editorObjects.forEach { obj ->
            when (obj) {
                is EditorObject.BrushPath -> {
                    val paint = Paint().apply {
                        color = obj.brushConfiguration.color.toArgb()
                        // Width in UI canvas space; canvas.scale below maps it to the bitmap
                        strokeWidth = BrushThickness.toPixels(obj.brushConfiguration.thickness, uiCanvasWidth.toFloat())
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        isAntiAlias = true
                    }

                    // Scale and draw the path
                    canvas.save()
                    canvas.scale(scaleX, scaleY)
                    val androidPath = obj.path.asAndroidPath()
                    canvas.drawPath(androidPath, paint)
                    canvas.restore()
                }

                is EditorObject.MirroredBrushPath -> {
                    val paint = Paint().apply {
                        color = obj.brushConfiguration.color.toArgb()
                        strokeWidth = BrushThickness.toPixels(obj.brushConfiguration.thickness, uiCanvasWidth.toFloat())
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        isAntiAlias = true
                    }

                    val androidPath = obj.path.asAndroidPath()

                    // Original half
                    canvas.save()
                    canvas.scale(scaleX, scaleY)
                    canvas.drawPath(androidPath, paint)
                    canvas.restore()

                    // Mirrored half — pivot on the UI canvas centre, then scale to bitmap
                    val pivotX = uiCanvasWidth / 2f
                    canvas.save()
                    canvas.scale(scaleX, scaleY)
                    canvas.scale(-1f, 1f, pivotX, 0f)
                    canvas.drawPath(androidPath, paint)
                    canvas.restore()
                }
            }
        }

        // 2. Draw background on top (drawing template goes on top)
        // Support both local drawings (drawableId) and remote drawings (svgFilePath)
        Log.d(TAG, "renderCanvasToBitmap: drawableId=$drawableId, svgFilePath=$svgFilePath")

        val backgroundBitmap = when {
            drawableId != null && drawableId != 0 -> {
                Log.d(TAG, "renderCanvasToBitmap: Loading local drawable $drawableId")
                // Local drawing - use resource ID
                val drawable = ContextCompat.getDrawable(applicationContext, drawableId)
                drawable?.toBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
            }
            svgFilePath != null -> {
                Log.d(TAG, "renderCanvasToBitmap: Loading remote SVG from $svgFilePath")
                // Remote drawing - load from file path
                val file = File(svgFilePath)
                loadSvgFromFile(file, outputWidth, outputHeight)
            }
            else -> {
                Log.w(TAG, "renderCanvasToBitmap: No background source available (neither drawableId nor svgFilePath)")
                null
            }
        }

        if (backgroundBitmap != null) {
            Log.d(
                TAG,
                "renderCanvasToBitmap: Drawing background bitmap ${backgroundBitmap.width}x${backgroundBitmap.height}",
            )
            canvas.drawBitmap(backgroundBitmap, 0f, 0f, null)
        } else {
            Log.e(TAG, "renderCanvasToBitmap: Failed to load background bitmap")
        }

        return@withContext bitmap
    }

    fun savePaint(canvasWidth: Int, canvasHeight: Int) {
        // Prevent multiple simultaneous saves
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true
            val saveStartTime = System.currentTimeMillis()

            try {
                // Calculate aspect ratio from drawing strokes
                val paths = uiState.value.drawingObjects
                    .filterIsInstance<EditorObject.BrushPath>()
                    .map { it.path }

                val aspectRatio = calculateAspectRatioUseCase.calculate(
                    paths = paths,
                    canvasWidth = canvasWidth,
                    canvasHeight = canvasHeight,
                )

                // Render bitmap with standard 4:5 aspect ratio dimensions (1200×1500)
                // UI canvas dimensions are used to calculate scale factor for paths
                val bitmap = renderCanvasToBitmap(
                    uiCanvasWidth = canvasWidth,
                    uiCanvasHeight = canvasHeight,
                    outputWidth = AspectRatioConstants.CANVAS_WIDTH_STANDARD,
                    outputHeight = AspectRatioConstants.CANVAS_HEIGHT_STANDARD,
                    drawableId = drawing.sourceId,
                    svgFilePath = drawing.svgPath,
                    editorObjects = uiState.value.drawingObjects,
                )

                // Save bitmap in background thread
                val result = withContext(Dispatchers.IO) {
                    saveBitmapImage(bitmap)
                }

                // Process result and update database
                when (result) {
                    is SavingImageResult.Success -> {
                        val paintingPath = File(
                            File(applicationContext.filesDir, "paintings"),
                            result.relativePath,
                        ).absolutePath

                        val paintingId = result.relativePath.substringBeforeLast(".png")
                        val timestamp = System.currentTimeMillis()

                        // Use localized drawing name for display.
                        // Blank canvas uses a fallback string from resources since the
                        // synthetic Drawing carries no name.
                        val localizedDrawingName = if (drawing.id == BlankDrawing.ID) {
                            applicationContext.getString(
                                com.pdaa.crayon.ui.common.R.string.blank_canvas_default_save_name,
                            )
                        } else if (Locale.getDefault().language == "en") {
                            drawing.nameEn
                        } else {
                            drawing.name
                        }

                        crayonDataSource.savePainting(
                            PaintingUI(
                                id = paintingId,
                                name = result.relativePath,
                                displayName = localizedDrawingName,
                                thumbnailPath = "", // TODO: Generate thumbnail in Phase 3
                                width = result.width,
                                height = result.height,
                                isLandscape = result.width >= result.height,
                                drawingName = drawing.name,
                                path = paintingPath,
                                version = 1,
                                createdAt = timestamp,
                                aspectRatio = aspectRatio,
                            ),
                        )

                        // Track successful save
                        val saveDuration = System.currentTimeMillis() - saveStartTime
                        val strokeCount = uiState.value.drawingObjects.size
                        if (drawing.id == BlankDrawing.ID) {
                            analyticsManager.logBlankCanvasSaved(
                                strokeCount = strokeCount,
                                saveDurationMs = saveDuration,
                            )
                        } else {
                            analyticsManager.logPaintingSaved(
                                drawingName = drawing.name,
                                saveDurationMs = saveDuration,
                                strokeCount = strokeCount,
                            )
                        }

                        // Increment drawing save counter
                        val newSaveCount = userPreferencesDataSource.incrementDrawingSaveCount()

                        showSuccessAnimation.value = true
                        viewModelScope.launch {
                            delay(2500) // Animation duration
                            showSuccessAnimation.value = false
                            delay(500) // Brief pause before showing dialog
                            // Check if we should show save reminder (every 10 saves)
                            if (notificationPermissionManager.shouldShowSaveReminderDialog()) {
                                analyticsManager.logNotificationPermissionShown(
                                    trigger = "save_reminder",
                                    saveCount = newSaveCount,
                                )
                                showNotificationPermissionDialog.value = true
                            }
                        }
                    }

                    is SavingImageResult.Error -> {
                        // Track save error
                        analyticsManager.logPaintingSaveError(
                            errorMessage = result.error.message ?: "Unknown error",
                            drawingName = drawing.name,
                        )

                        showSaveError.value = true
                        viewModelScope.launch {
                            delay(CrayonAnimations.AUTO_DISMISS_LONG_MS)
                            showSaveError.value = false
                        }
                    }
                }

                // Recycle bitmap to free memory
                bitmap.recycle()
            } catch (e: Exception) {
                Log.e(TAG, "Error saving paint", e)

                // Track exception
                analyticsManager.logPaintingSaveError(
                    errorMessage = e.message ?: "Exception during save",
                    drawingName = drawing.name,
                )

                showSaveError.value = true
                viewModelScope.launch {
                    delay(CrayonAnimations.AUTO_DISMISS_LONG_MS)
                    showSaveError.value = false
                }
            } finally {
                isSaving.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Track session end
        val sessionDuration = System.currentTimeMillis() - sessionStartTime
        val strokesCount = uiState.value.drawingObjects.size
        if (drawing.id == BlankDrawing.ID) {
            analyticsManager.logBlankCanvasClosed(
                sessionDurationMs = sessionDuration,
                strokesCount = strokesCount,
            )
        } else {
            analyticsManager.logCanvasScreenClosed(
                drawingName = drawing.name,
                sessionDurationMs = sessionDuration,
                strokesCount = strokesCount,
            )
        }
    }

    private fun saveBitmapImage(bitmap: Bitmap): SavingImageResult = try {
        // Create paintings directory if it doesn't exist
        val paintingsDir = File(applicationContext.filesDir, "paintings")
        if (!paintingsDir.exists()) {
            paintingsDir.mkdirs()
        }

        // Generate unique filename
        val paintName = UUID.randomUUID().toString().plus(".png")
        val paintFile = File(paintingsDir, paintName)

        // Compress and write bitmap to file
        val bos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos)
        val bitmapData = bos.toByteArray()

        paintFile.outputStream().use {
            it.write(bitmapData)
        }

        SavingImageResult.Success(
            relativePath = paintName,
            width = bitmap.width,
            height = bitmap.height,
        )
    } catch (e: Exception) {
        SavingImageResult.Error(e)
    }

    companion object {
        // Uses ColorPalettes.basicColors for consistency with the color picker
        // This ensures the initial brush color matches one of the selectable colors
        private fun getRandomBasicColor(): androidx.compose.ui.graphics.Color = ColorPalettes.basicColors.random()
    }
}

private const val TAG = "EditorViewModel"

sealed class SavingImageResult {
    data class Success(val relativePath: String, val width: Int, val height: Int) : SavingImageResult()

    data class Error(val error: Exception) : SavingImageResult()
}
