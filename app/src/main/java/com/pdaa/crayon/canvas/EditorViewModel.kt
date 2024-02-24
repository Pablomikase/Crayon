package com.pdaa.crayon.canvas

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.PixelCopy
import android.view.View
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.data.EditorObject
import com.pdaa.crayon.canvas.data.EditorState
import com.pdaa.crayon.database.CrayonDataSource
import com.pdaa.crayon.ui.models.PaintingUI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class EditorViewModel(
    private val applicationContext: Context,
    private val crayonDataSource: CrayonDataSource
) : ViewModel() {

    val uiState = MutableStateFlow(EditorState())
    val bottomBarState = MutableStateFlow(true)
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
                /*val text = EditorObject.Text(
                    textId = UUID.randomUUID().toString(),
                    offset = Offset(
                        (contentEvent.x +
                                (contentEvent.width / 2)),
                        (contentEvent.y +
                                (contentEvent.height / 2))
                    ),
                    text = contentEvent.text,
                    color = contentEvent.color ?:
                    Color.Unspecified
                )*/
            }

            is EditorEvent.Undo -> {
                /*uiState.value = uiState.value.copy(
                    drawingObjects = uiState.value
                        .drawingObjects.toMutableList().apply {
                            if (this.isNotEmpty()) removeLast()
                        }.toList()
                )*/
                uiState.update {
                    uiState.value.copy(
                        drawingObjects = uiState.value
                            .drawingObjects.toMutableList().apply {
                                if (this.isNotEmpty()) removeLast()
                            }.toList()
                    )
                }
                /*if (!uiState.value.drawingObjects.empty()){
                    uiState.value.copy(
                        drawingObjects = uiState.value.run {
                        val modifiedState = this.drawingObjects.apply { pop() }
                        modifiedState
                    })
                }*/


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
                                mutableStateOf(path),
                                uiState.value
                                    .brushConfiguration
                            )
                        )
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val brushPath = (uiState.value.currentDrawingPath as EditorObject.BrushPath)
                        val updatedPath = brushPath.path.value.apply {
                            lineTo(contentEvent.event.x, contentEvent.event.y)
                        }
                        val config = brushPath.brushConfiguration
                        uiState.value = uiState.value.copy(
                            currentDrawingPath = EditorObject.BrushPath(
                                mutableStateOf(updatedPath),
                                config
                            )
                        )
                    }

                    MotionEvent.ACTION_UP -> {
                        uiState.value.currentDrawingPath?.let { path ->
                            /*uiState.value.drawingObjects.push(path)
                            Log.i(TAG, "Up gesture executed, drawing objects: ${uiState.value.drawingObjects}")*/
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

    fun savePaint(imageResult: ScreenshotImageResult) {

        when (imageResult) {
            is ScreenshotImageResult.Success -> {
                val imageToSave = imageResult.data
                when (val savingImageResult = saveBitmapImage(imageToSave)) {
                    is SavingImageResult.Error -> {
                        //todo - gestionar cuando no puede guardar
                    }

                    is SavingImageResult.Success -> {
                        Log.i(
                            TAG,
                            "Imagen guardada en directorio -> ${savingImageResult.relativePath}")
                        viewModelScope.launch {
                            crayonDataSource.savePainting(
                                PaintingUI("ImagenPrueba", 23,23)
                            )
                        }

                    }
                }
            }

            is ScreenshotImageResult.Error -> {
                //todo - gestionar cuando hay un error al tomar captura de la pantalla
            }
        }
    }

    private fun saveBitmapImage(bitmap: Bitmap): SavingImageResult {

        return try {
            //Setting up variables
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos)
            val bitmapData = bos.toByteArray()

            //Setting up path
            val imagePath = "imagenPrueba2.png"


            val myFile = File(applicationContext.filesDir, imagePath)
            val fos = FileOutputStream(myFile)
            fos.write(bitmapData)
            fos.flush()
            fos.close()

            SavingImageResult.Success(imagePath)
        } catch (e: Exception) {
            SavingImageResult.Error(e)
        }
    }

}

private const val TAG = "EditorViewModel"

sealed class ScreenshotImageResult {
    data class Error(val exception: Exception) : ScreenshotImageResult()
    data class Success(val data: Bitmap) : ScreenshotImageResult()
}

sealed class SavingImageResult {
    data class Success(val relativePath: String) : SavingImageResult()
    data class Error(val error: Exception) : SavingImageResult()
}


/**
 * @param bitmap la imagen que se va a guardar
 * @param contentResolver parámetro necesario para resolver los path
 * @return el path relativo donde se ha guardado dicha imagen
 */


fun View.screenshot(
    bounds: Rect
): ScreenshotImageResult {

    try {

        val bitmap = Bitmap.createBitmap(
            bounds.width.toInt(),
            bounds.height.toInt(),
            Bitmap.Config.ARGB_8888,
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            // Above Android O not using PixelCopy throws exception
            // https://stackoverflow.com/questions/58314397/java-lang-illegalstateexception-software-rendering-doesnt-support-hardware-bit
            PixelCopy.request(
                (this.context as Activity).window,
                android.graphics.Rect(
                    bounds.left.toInt(),
                    bounds.top.toInt(),
                    bounds.right.toInt(),
                    bounds.bottom.toInt()
                ),
                bitmap,
                {},
                Handler(Looper.getMainLooper())
            )
        } else {
            val canvas = Canvas(bitmap)
                .apply {
                    translate(-bounds.left, -bounds.top)
                }
            this.draw(canvas)
            canvas.setBitmap(null)
        }
        return ScreenshotImageResult.Success(bitmap)
    } catch (e: Exception) {
        return ScreenshotImageResult.Error(e)
    }
}