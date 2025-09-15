package com.pdaa.crayon.canvas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.R
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.utils.Constants
import com.pdaa.crayon.utils.getSerializable
import org.koin.androidx.compose.koinViewModel

class CanvasActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrayonTheme {
                val editorViewModel: EditorViewModel = koinViewModel<EditorViewModel>().apply {
                    drawing = intent.getSerializable(
                        Constants.EXTRA_SELECTED_DRAWING,
                        Drawing::class.java
                    )
                }
                Scaffold(
                    snackbarHost = { SnackbarHost(editorViewModel.canvasActivitySnackBarState.collectAsState().value) },
                    contentWindowInsets = WindowInsets.navigationBars,
                    topBar = {
                        TopAppBar(
                            title = { },
                            navigationIcon = {
                                Icon(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .clickable(
                                            enabled = true,
                                            onClick = {
                                                finish()
                                            }
                                        ),
                                    imageVector = Icons.Filled.ArrowBackIosNew,
                                    contentDescription = stringResource(
                                        id = R.string.go_back_button_description
                                    ),
                                    tint = MaterialTheme.colorScheme.onSurface // Color que contrasta con el fondo
                                )

                            },
                            colors = TopAppBarDefaults.topAppBarColors().copy(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color.Transparent
                            )
                        )
                    }
                ) { paddingValues ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        DrawingDesk()
                    }

                }

            }

        }

    }
}