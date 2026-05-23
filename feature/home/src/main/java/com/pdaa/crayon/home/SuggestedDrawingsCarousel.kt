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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.ui.common.R

/**
 * Carousel displaying suggested drawings with Material 3 Expressive animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuggestedDrawingsCarousel(
    drawings: List<DrawingUI>,
    allDrawings: List<DrawingUI>,
    onDrawingClick: (DrawingUI) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section header
        Text(
            text = stringResource(R.string.carousel_header_suggested_drawings),
            style = MaterialTheme.typography.headlineMedium, // Increased from titleLarge for more prominence
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Material 3 Multi-Browse Carousel
        HorizontalMultiBrowseCarousel(
            state = rememberCarouselState { drawings.count() },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 4.dp),
            preferredItemWidth = adaptiveCarouselWidth(),
            itemSpacing = 12.dp,
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) { index ->
            DrawingCarouselCard(
                drawing = drawings[index],
                onClick = { onDrawingClick(drawings[index]) },
                showBadge = false,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarouselItemScope.DrawingCarouselCard(
    drawing: DrawingUI,
    onClick: () -> Unit,
    showBadge: Boolean = false,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
            .maskClip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            // Drawing thumbnail as full background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                DrawingThumbnail(
                    drawing = drawing,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Text at bottom with stroke for readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(12.dp),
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
                        .padding(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.badge_new),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
