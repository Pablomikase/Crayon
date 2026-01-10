package com.pdaa.crayon.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.domain.sync.entity.SyncStatus
import com.pdaa.crayon.entity.DrawingUI

/**
 * Carousel displaying new remote drawings with NEW badge and Material 3 Expressive animations.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewDrawingsCarousel(
    drawings: List<DrawingUI>,
    allDrawings: List<DrawingUI>,
    onDrawingClick: (DrawingUI) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section header
        Text(
            text = "🎨 New Drawings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Material 3 Multi-Browse Carousel
        HorizontalMultiBrowseCarousel(
            state = rememberCarouselState { drawings.count() },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 4.dp),
            preferredItemWidth = 186.dp,
            itemSpacing = 12.dp,
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) { index ->
            DrawingCarouselCard(
                drawing = drawings[index],
                onClick = { onDrawingClick(drawings[index]) },
                showBadge = true,
                containerColor = MaterialTheme.colorScheme.secondaryContainer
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
    containerColor: Color
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Material 3 Expressive spring animation
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "drawing_card_scale"
    )

    val cardShape = RoundedCornerShape(16.dp)

    Image(
        modifier = Modifier
            .height(205.dp)
            .maskClip(MaterialTheme.shapes.extraLarge)

            .background(Color.Red),
        painter = painterResource(id = R.drawable.ic_monalisa),
        contentDescription = "Test",
        contentScale = ContentScale.Crop
    )


//    Card(
//        modifier = modifier
//            .height(205.dp)
//            .clip(MaterialTheme.shapes.extraLarge)
//            //.fillMaxWidth()
//            //.aspectRatio(0.78f)
//            //.scale(scale)
//                //.border(
//                //width = 2.dp,
//                //color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
//        //shape = cardShape
//            //)
//            .background(Color.Red)
//            .clickable(
//                interactionSource = interactionSource,
//                indication = null,
//                onClick = onClick
//            ),
//        shape = cardShape,
//        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
//        colors = CardDefaults.cardColors(containerColor = containerColor)
//    ) {
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .border(
//                    width = 2.dp,
//                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
//                )
//                .clip(cardShape)
//        ) {
//            // Drawing thumbnail as full background
//
////            Box(
////                modifier = Modifier
////                    .fillMaxSize()
////                    .background(MaterialTheme.colorScheme.surface),
////                contentAlignment = Alignment.Center
////            ) {
////                DrawingThumbnail(
////                    drawing = drawing,
////                    modifier = Modifier
////                        .fillMaxSize()
////                        .clip(cardShape)
////                )
////            }
//
//            // Text at bottom with stroke for readability
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .align(Alignment.BottomCenter)
//                    .padding(12.dp)
//                    .background(Color.Blue)
//            ) {
//                // Drawing name with localized app translation
//                val context = LocalContext.current
//                val drawingName = remember(drawing.id) {
//                    LocalizationUtils.getLocalizedDrawingName(context, drawing)
//                }
//
//                // Text with stroke effect (shadow in multiple directions)
//                Text(
//                    text = drawingName,
//                    style = MaterialTheme.typography.bodyMedium.copy(
//                        shadow = Shadow(
//                            color = Color.Black,
//                            offset = Offset(0f, 0f),
//                            blurRadius = 8f
//                        ),
//                        fontWeight = FontWeight.Medium
//                    ),
//                    color = Color.White,
//                    maxLines = 2,
//                    overflow = TextOverflow.Ellipsis
//                )
//            }
//
//            // NEW badge (conditional)
//            if (showBadge) {
//                Box(
//                    modifier = Modifier
//                        .align(Alignment.TopEnd)
//                        .padding(8.dp)
//                        .background(
//                            color = MaterialTheme.colorScheme.primary,
//                            shape = RoundedCornerShape(8.dp)
//                        )
//                        .padding(horizontal = 8.dp, vertical = 4.dp)
//                ) {
//                    Text(
//                        text = "NEW",
//                        style = MaterialTheme.typography.labelSmall,
//                        color = MaterialTheme.colorScheme.onPrimary,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }
//    }
}

@Preview(showBackground = true)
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
            syncStatus = SyncStatus.SYNCED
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
            syncStatus = SyncStatus.SYNCED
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
            syncStatus = SyncStatus.SYNCED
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
            syncStatus = SyncStatus.SYNCED
        )
    )

    MaterialTheme {
        NewDrawingsCarousel(
            drawings = sampleDrawings,
            allDrawings = sampleDrawings,
            onDrawingClick = { /* Preview - no action */ }
        )
    }
}
