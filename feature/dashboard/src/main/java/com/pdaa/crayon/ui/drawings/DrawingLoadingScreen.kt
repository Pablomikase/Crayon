package com.pdaa.crayon.ui.drawings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import com.pdaa.crayon.common.components.StateIcon
import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadResult
import kotlinx.coroutines.delay

/**
 * Full-screen loading screen for downloading remote drawing SVG files.
 *
 * Features:
 * - Kid-friendly loading animation (CrayonLoadingIndicator)
 * - Auto-navigates to canvas on success (immediate)
 * - Shows an error icon (auto-dismisses after 3s)
 * - Material 3 Expressive animations
 *
 * Each screen instance awaits its own [DrawingDownloadManager.downloadDrawingSVG]
 * call and reads the result directly. The manager's shared progress flow is
 * intentionally NOT used to drive navigation here — that flow was leaking
 * Success(previousDrawing) into a freshly mounted loading screen, so the
 * canvas opened on the wrong template.
 *
 * @param drawing Remote drawing to download
 * @param downloadManager Download orchestrator
 * @param onDownloadSuccess Called when download completes successfully
 * @param onDownloadError Called when download fails
 * @param onNavigateBack Called when user presses back button
 */
@Composable
fun DrawingLoadingScreen(
    drawing: Drawing,
    downloadManager: DrawingDownloadManager,
    onDownloadSuccess: (Drawing) -> Unit,
    onDownloadError: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    var hasError by remember(drawing.id) { mutableStateOf(false) }

    LaunchedEffect(drawing.id) {
        when (val result = downloadManager.downloadDrawingSVG(drawing)) {
            is DrawingDownloadResult.Success -> {
                if (result.drawing.id == drawing.id) {
                    onDownloadSuccess(result.drawing)
                }
                // A Success for a different id shouldn't be possible here
                // (each call returns its own drawing), but guarding keeps
                // the screen honest if the manager grows pre-fetch behavior.
            }
            is DrawingDownloadResult.Error -> {
                hasError = true
                delay(ERROR_DISPLAY_MS)
                onDownloadError()
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (hasError) {
                ErrorContent()
            } else {
                LoadingContent()
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CrayonLoadingIndicator(size = 96.dp)
    }
}

@Composable
private fun ErrorContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        StateIcon(imageVector = Icons.Default.ErrorOutline, tint = MaterialTheme.colorScheme.error)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Oops!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

private const val ERROR_DISPLAY_MS = 3000L
