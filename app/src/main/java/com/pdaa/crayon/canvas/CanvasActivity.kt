package com.pdaa.crayon.canvas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.pdaa.crayon.ui.models.Drawing
import com.pdaa.crayon.ui.theme.CrayonTheme
import com.pdaa.crayon.utils.Constants
import com.pdaa.crayon.utils.getSerializable
import kotlinx.coroutines.flow.collect
import org.koin.androidx.compose.getViewModel

class CanvasActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {
            CrayonTheme {
                val editorViewModel:EditorViewModel = getViewModel<EditorViewModel>().apply {
                    drawing = intent.getSerializable(Constants.EXTRA_SELECTED_DRAWING, Drawing::class.java)
                }
                Scaffold(
                    snackbarHost = { SnackbarHost(editorViewModel.canvasActivitySnackBarState.collectAsState().value)}
                ) {paddingValues ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        color = MaterialTheme.colorScheme.background
                    ){
                        DrawingDesk()
                    }

                }

            }

        }

    }
}