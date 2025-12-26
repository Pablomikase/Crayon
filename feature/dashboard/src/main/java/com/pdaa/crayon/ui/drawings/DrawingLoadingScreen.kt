package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.data.DrawingDownloadManager
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingDownloadState
import kotlinx.coroutines.delay

/**
 * Full-screen loading screen for downloading remote drawing SVG files.
 *
 * Features:
 * - Kid-friendly emoji + rotating animation
 * - Auto-dismisses on success (navigates to canvas)
 * - Shows error with emoji (auto-dismisses after 3s)
 * - Material 3 Expressive animations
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
    onNavigateBack: () -> Unit
) {
    val downloadState by downloadManager.downloadState.collectAsState()

    // Start download when screen appears
    LaunchedEffect(drawing.id) {
        downloadManager.downloadDrawingSVG(drawing)
    }

    // Handle state changes
    LaunchedEffect(downloadState) {
        when (val state = downloadState) {
            is DrawingDownloadState.Success -> {
                // Wait 500ms for visual feedback, then navigate
                delay(500)
                downloadManager.resetState()
                onDownloadSuccess(state.drawing)
            }

            is DrawingDownloadState.Error -> {
                // Show error for 3 seconds, then navigate back
                delay(3000)
                downloadManager.resetState()
                onDownloadError()
            }

            else -> { /* Loading or Idle - do nothing */ }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            when (downloadState) {
                is DrawingDownloadState.Downloading -> {
                    LoadingContent()
                }

                is DrawingDownloadState.Success -> {
                    SuccessContent()
                }

                is DrawingDownloadState.Error -> {
                    ErrorContent(
                        emoji = (downloadState as DrawingDownloadState.Error).emoji
                    )
                }

                else -> {
                    LoadingContent() // Idle state shows loading
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    // Infinite rotation animation
    val infiniteTransition = rememberInfiniteTransition(label = "loading_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Rotating emoji
        Box(
            modifier = Modifier
                .size(120.dp)
                .rotate(rotation)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🎨",
                style = MaterialTheme.typography.displayLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Preparando...",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SuccessContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "✅",
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¡Listo!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ErrorContent(emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Oops!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
    }
}
