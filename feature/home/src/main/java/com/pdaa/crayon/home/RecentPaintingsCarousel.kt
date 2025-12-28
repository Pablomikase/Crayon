package com.pdaa.crayon.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.PaintingUI

/**
 * Carousel displaying recent paintings with Material 3 Expressive animations.
 */
@Composable
fun RecentPaintingsCarousel(
    paintings: List<PaintingUI>,
    allDrawings: List<DrawingUI>,
    onPaintingClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section header
        Text(
            text = "Recent Paintings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal scrollable carousel
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(paintings) { painting ->
                PaintingCard(
                    painting = painting,
                    allDrawings = allDrawings,
                    onClick = { onPaintingClick(painting.id) }
                )
            }
        }
    }
}

@Composable
private fun PaintingCard(
    painting: PaintingUI,
    allDrawings: List<DrawingUI>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
        label = "painting_card_scale"
    )

    Card(
        modifier = modifier
            .size(width = 160.dp, height = 200.dp)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Painting image
            AsyncImage(
                model = painting.path,
                contentDescription = "Painting: ${painting.displayName}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop
            )

            // Painting info
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Get localized painting display name using app translations
                val context = LocalContext.current
                val drawing = allDrawings.find { it.name == painting.drawingName }
                val displayName = remember(painting.id, drawing?.id) {
                    drawing?.let {
                        LocalizationUtils.getLocalizedDrawingName(context, it)
                    } ?: painting.displayName.ifBlank { painting.name }
                }

                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
