package com.pdaa.crayon.paintingcanvas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import android.view.MotionEvent
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.paintingcanvas.R
import com.pdaa.crayon.paintingcanvas.data.EditorEvent
import com.pdaa.crayon.paintingcanvas.data.EditorObject
import com.pdaa.crayon.paintingcanvas.data.EditorState
import com.pdaa.crayon.data.PaintingDataSource
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.PaintingUI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

class EditorViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: PaintingDataSource,
    val drawing: Drawing
) : ViewModel() {

    val uiState = MutableStateFlow(EditorState())
    val bottomBarState = MutableStateFlow(true)
    val canvasActivitySnackBarState = MutableStateFlow(SnackbarHostState())
    val isSaving = MutableStateFlow(false)

    fun handleEvent(contentEvent: EditorEvent) {
        when (contentEvent) {
            is EditorEvent.ToolSelected -> {
                uiState.value = uiState.value.copy(
                    selectedTool = contentEvent.tool
                )
            }

            is EditorEvent.UnselectTool -> {
                uiState.value = uiState.value.copy(
                    selectedTool = null
                )
            }

            is EditorEvent.AddText -> {
                // TODO: Implement AddText feature
            }

            is EditorEvent.Undo -> {
                uiState.update {
                    uiState.value.copy(
                        drawingObjects = uiState.value
                            .drawingObjects.toMutableList().apply {
                                if (this.isNotEmpty()) this.removeAt(this.lastIndex)
                            }.toList()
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
                        val path = Path().apply {
                            moveTo(
                                contentEvent.event.x,
                                contentEvent.event.y
                            )
                        }
                        uiState.value = uiState.value.copy(
                            currentDrawingPath =
                            EditorObject.BrushPath(
                                path,
                                uiState.value
                                    .brushConfiguration
                            )
                        )
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val brushPath = (uiState.value.currentDrawingPath as EditorObject.BrushPath)
                        val updatedPath = Path().apply {
                            addPath(brushPath.path)
                            lineTo(contentEvent.event.x, contentEvent.event.y)
                        }
                        val config = brushPath.brushConfiguration
                        uiState.value = uiState.value.copy(
                            currentDrawingPath = EditorObject.BrushPath(
                                updatedPath,
                                config
                            )
                        )
                    }

                    MotionEvent.ACTION_UP -> {
                        uiState.value.currentDrawingPath?.let { path ->
                            uiState.value = uiState.value.copy(
                                drawingObjects = uiState.value.drawingObjects.toMutableList()
                                    .apply {
                                        add(path)
                                    }.toList(),
                                currentDrawingPath = null
                            )
                        }
                    }
                }
            }

            is EditorEvent.UpdateToolColor -> {
                uiState.value = uiState.value.copy(
                    brushConfiguration = uiState.value.brushConfiguration.copy(
                        color = contentEvent.color
                    )
                )
            }

            is EditorEvent.UpdateToolThickness -> {
                uiState.value = uiState.value.copy(
                    brushConfiguration = uiState.value.brushConfiguration.copy(
                        thickness = contentEvent.thickness
                    )
                )
            }
        }
    }

    private suspend fun renderCanvasToBitmap(
        width: Int,
        height: Int,
        drawableId: Int,
        editorObjects: List<EditorObject>
    ): Bitmap = withContext(Dispatchers.Default) {
        // Create bitmap with canvas dimensions
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Draw all paths first (user painting goes behind)
        editorObjects.forEach { obj ->
            when (obj) {
                is EditorObject.BrushPath -> {
                    val paint = Paint().apply {
                        color = obj.brushConfiguration.color.toArgb()
                        strokeWidth = obj.brushConfiguration.thickness
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        isAntiAlias = true
                    }

                    // Convert Compose Path to Android Path
                    val androidPath = obj.path.asAndroidPath()
                    canvas.drawPath(androidPath, paint)
                }
            }
        }

        // 2. Draw background on top (drawing template goes on top)
        val backgroundDrawable = ContextCompat.getDrawable(applicationContext, drawableId)
        val backgroundBitmap = backgroundDrawable?.toBitmap(width, height, Bitmap.Config.ARGB_8888)

        if (backgroundBitmap != null) {
            canvas.drawBitmap(backgroundBitmap, 0f, 0f, null)
        }

        return@withContext bitmap
    }

    fun savePaint(canvasWidth: Int, canvasHeight: Int) {
        // Prevent multiple simultaneous saves
        if (isSaving.value) return

        viewModelScope.launch {
            isSaving.value = true

            try {
                // Render bitmap programmatically from canvas data
                val bitmap = renderCanvasToBitmap(
                    width = canvasWidth,
                    height = canvasHeight,
                    drawableId = drawing.sourceId,
                    editorObjects = uiState.value.drawingObjects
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
                            result.relativePath
                        ).absolutePath

                        val paintingId = result.relativePath.substringBeforeLast(".png")
                        val timestamp = System.currentTimeMillis()

                        crayonDataSource.savePainting(
                            PaintingUI(
                                id = paintingId,
                                name = result.relativePath,
                                displayName = drawing.name,
                                thumbnailPath = "", // TODO: Generate thumbnail in Phase 3
                                width = result.width,
                                height = result.height,
                                isLandscape = result.width >= result.height,
                                drawingName = drawing.name,
                                path = paintingPath,
                                version = 1,
                                createdAt = timestamp
                            )
                        )
                        canvasActivitySnackBarState.value.showSnackbar(
                            applicationContext.getString(R.string.feedback_successful_saved_paint)
                        )
                    }

                    is SavingImageResult.Error -> {
                        canvasActivitySnackBarState.value.showSnackbar(
                            applicationContext.getString(R.string.feedback_error_when_saving_paint)
                        )
                    }
                }

                // Recycle bitmap to free memory
                bitmap.recycle()

            } catch (e: Exception) {
                Log.e(TAG, "Error saving paint", e)
                canvasActivitySnackBarState.value.showSnackbar(
                    applicationContext.getString(R.string.feedback_error_when_saving_paint)
                )
            } finally {
                isSaving.value = false
            }
        }
    }


    private fun saveBitmapImage(bitmap: Bitmap): SavingImageResult {

        return try {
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
                height = bitmap.height
            )
        } catch (e: Exception) {
            SavingImageResult.Error(e)
        }
    }

}

private const val TAG = "EditorViewModel"

sealed class SavingImageResult {
    data class Success(
        val relativePath: String,
        val width: Int,
        val height: Int
    ) : SavingImageResult()

    data class Error(val error: Exception) : SavingImageResult()
}