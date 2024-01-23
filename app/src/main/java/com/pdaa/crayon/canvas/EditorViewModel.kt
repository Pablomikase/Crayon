package com.pdaa.crayon.canvas

import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.view.MotionEvent
import android.view.PixelCopy
import android.view.View
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel
import com.pdaa.crayon.canvas.data.EditorEvent
import com.pdaa.crayon.canvas.data.EditorObject
import com.pdaa.crayon.canvas.data.EditorState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class EditorViewModel : ViewModel() {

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

    fun savePaint(imageResult: ImageResult, contentResolver: ContentResolver) {

        when(imageResult){
            is ImageResult.Success ->{
                val imageToSave = imageResult.data
                saveBitmapImage(imageToSave, contentResolver)
            }
            is ImageResult.Error -> {
                //todo, gestionar cuando hay un error al tomar captura de la pantalla
            }
        }
    }
}

private const val TAG = "EditorViewModel"

sealed class ImageResult {
    data class Error(val exception: Exception) : ImageResult()
    data class Success(val data: Bitmap) : ImageResult()
}

private fun saveBitmapImage(bitmap: Bitmap, contentResolver: ContentResolver) {
    val timestamp = System.currentTimeMillis()

    //Tell the media scanner about the new file so that it is immediately available to the user.
    val values = ContentValues()
    values.put(MediaStore.Images.Media.MIME_TYPE, "image/png")
    values.put(MediaStore.Images.Media.DATE_ADDED, timestamp)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        values.put(MediaStore.Images.Media.DATE_TAKEN, timestamp)
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/" + "Pablo Avila")
        values.put(MediaStore.Images.Media.IS_PENDING, true)
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri != null) {
            try {
                val outputStream = contentResolver.openOutputStream(uri)
                if (outputStream != null) {
                    try {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                        outputStream.close()
                    } catch (e: Exception) {
                        Log.e(TAG, "saveBitmapImage: ", e)
                    }
                }
                values.put(MediaStore.Images.Media.IS_PENDING, false)
                contentResolver.update(uri, values, null, null)

                Log.i(TAG, "Saved...")
            } catch (e: Exception) {
                Log.e(TAG, "saveBitmapImage: ", e)
            }
        }
    } else {
        val imageFileFolder = File(Environment.getExternalStorageDirectory().toString() + '/' + "PabloAvila")
        if (!imageFileFolder.exists()) {
            imageFileFolder.mkdirs()
        }
        val mImageName = "$timestamp.png"
        val imageFile = File(imageFileFolder, mImageName)
        try {
            val outputStream: OutputStream = FileOutputStream(imageFile)
            try {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.close()
            } catch (e: Exception) {
                Log.e(TAG, "saveBitmapImage: ", e)
            }
            values.put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)

            Log.i(TAG, "Saved....")
        } catch (e: Exception) {
            Log.e(TAG, "saveBitmapImage: ", e)
        }
    }
}

fun View.screenshot(
    bounds: Rect
): ImageResult {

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
        return ImageResult.Success(bitmap)
    } catch (e: Exception) {
        return ImageResult.Error(e)
    }
}