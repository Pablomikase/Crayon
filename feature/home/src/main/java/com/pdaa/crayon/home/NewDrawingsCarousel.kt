package com.pdaa.crayon.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.common.utils.AspectRatioConstants.PORTRAIT_4_5
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.common.R

/**
 * Carousel displaying new remote drawings with NEW badge and Material 3 Expressive animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewDrawingsCarousel(
    drawings: List<DrawingUI>,
    allDrawings: List<DrawingUI>,
    onDrawingClick: (DrawingUI) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section header
        Text(
            text = stringResource(R.string.carousel_header_new_drawings),
            style = MaterialTheme.typography.headlineMedium, // Increased from titleLarge for more prominence
            modifier = Modifier.padding(horizontal = CrayonSpacing.md),
        )

        Spacer(modifier = Modifier.height(CrayonSpacing.sm))

        // Material 3 Multi-Browse Carousel
        HorizontalMultiBrowseCarousel(
            state = rememberCarouselState { drawings.count() },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = CrayonSpacing.xxs),
            preferredItemWidth = adaptiveCarouselWidth(),
            itemSpacing = CrayonSpacing.sm,
            contentPadding = PaddingValues(horizontal = CrayonSpacing.md),
        ) { index ->
            DrawingCarouselCard(
                drawing = drawings[index],
                onClick = { onDrawingClick(drawings[index]) },
                showBadge = true,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarouselItemScope.DrawingCarouselCard(
    modifier: Modifier = Modifier,
    drawing: DrawingUI,
    onClick: () -> Unit,
    showBadge: Boolean = false,
    containerColor: Color,
) {
    Card(
        modifier = modifier
            .aspectRatio(PORTRAIT_4_5)
            .maskClip(MaterialTheme.shapes.extraLarge)
            .clickable(
                enabled = true,
                onClick = onClick,
            ),

        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Drawing thumbnail as full background

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                DrawingThumbnail(
                    drawing = drawing,
                    modifier = Modifier
                        .fillMaxSize(),
                )
            }

            // Text at bottom with stroke for readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(CrayonSpacing.sm),
            ) {
                // Drawing name with localized app translation
                val context = LocalContext.current
                val drawingName = remember(drawing.id) {
                    LocalizationUtils.getLocalizedDrawingName(context, drawing)
                }

                // Text with stroke effect (shadow in multiple directions)
                Text(
                    text = drawingName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(0f, 0f),
                            blurRadius = 8f,
                        ),
                        fontWeight = FontWeight.Medium,
                    ),
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // NEW badge (conditional)
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(CrayonSpacing.md)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.extraLarge,
                        )
                        .padding(horizontal = CrayonSpacing.xs, vertical = CrayonSpacing.xxs),
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, device = "id:pixel_5")
@Composable
private fun NewDrawingsCarouselPreview() {
    // Sample drawings for preview
    val sampleDrawings = listOf(
        DrawingUI(
            id = "1",
            name = "cat",
            nameEn = "Cat",
            category = "animals",
            svgPath = null,
            thumbnailPath = null,
            svgUrl = null,
            thumbnailUrl = null,
            aspectRatio = "4:5",
            syncStatus = SyncStatus.SYNCED,
        ),
        DrawingUI(
            id = "2",
            name = "dog",
            nameEn = "Dog",
            category = "animals",
            svgPath = null,
            thumbnailPath = null,
            svgUrl = null,
            thumbnailUrl = null,
            aspectRatio = "4:5",
            syncStatus = SyncStatus.SYNCED,
        ),
        DrawingUI(
            id = "3",
            name = "flower",
            nameEn = "Flower",
            category = "nature",
            svgPath = null,
            thumbnailPath = null,
            svgUrl = null,
            thumbnailUrl = null,
            aspectRatio = "4:5",
            syncStatus = SyncStatus.SYNCED,
        ),
        DrawingUI(
            id = "4",
            name = "tree",
            nameEn = "Tree",
            category = "nature",
            svgPath = null,
            thumbnailPath = null,
            svgUrl = null,
            thumbnailUrl = null,
            aspectRatio = "4:5",
            syncStatus = SyncStatus.SYNCED,
        ),
    )

    MaterialTheme {
        NewDrawingsCarousel(
            drawings = sampleDrawings,
            allDrawings = sampleDrawings,
            onDrawingClick = { /* Preview - no action */ },
        )
    }
}
