package com.pdaa.crayon.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pdaa.crayon.common.utils.LocalizationUtils
import com.pdaa.crayon.domain.sync.entity.DrawingCategory
import com.pdaa.crayon.ui.common.R

/**
 * Grid displaying drawing categories with remote icons and Material 3 Expressive animations.
 * Categories are loaded dynamically from the database (synced from manifest).
 */
@Composable
fun CategoriesGrid(
    categories: List<DrawingCategory>,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Section header
        Text(
            text = stringResource(R.string.home_section_categories),
            style = MaterialTheme.typography.headlineMedium, // Increased from titleLarge for more prominence
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Adaptive column count: 2 in compact, 3 in medium, 4 in expanded.
        val widthClass = currentWindowAdaptiveInfo().windowSizeClass
        val columns = when {
            widthClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> 4
            widthClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> 3
            else -> 2
        }
        val rows = (categories.size + columns - 1) / columns
        val cardHeight = 180.dp
        val verticalSpacing = 16.dp
        val gridHeight = (cardHeight * rows) + (verticalSpacing * (rows - 1).coerceAtLeast(0))

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            modifier = Modifier.height(gridHeight),
        ) {
            items(categories) { category ->
                CategoryCard(
                    category = category,
                    onClick = { onCategoryClick(category.id) },
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(category: DrawingCategory, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Get dynamic style for this category
    val style = CategoryStyles.getCategoryStyle(category.id)

    // Material 3 Expressive spring animations: scale + rotation
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "category_card_scale",
    )

    val rotation by animateFloatAsState(
        targetValue = if (isPressed) 2f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "category_card_rotation",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .scale(scale)
            .graphicsLayer { rotationZ = rotation }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = style.shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = style.gradientBrush),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Category icon (remote iconUrl with emoji fallback)
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Emoji fallback while loading
                    Text(
                        text = getCategoryEmojiById(category.id),
                        fontSize = 72.sp,
                    )

                    // Remote icon overlay (if available)
                    if (category.iconUrl.isNotEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(category.iconUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = category.name,
                            modifier = Modifier.size(72.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category name with localized app translation
                val context = LocalContext.current
                val categoryName = remember(category.id) {
                    LocalizationUtils.getLocalizedCategoryName(
                        context = context,
                        categoryId = category.id,
                        backendCategory = category,
                    )
                }

                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    color = style.contentColor,
                )
            }
        }
    }
}

/**
 * Returns emoji fallback for category by ID.
 * Used while remote iconUrl loads or if icon is unavailable.
 */
private fun getCategoryEmojiById(id: String): String = when (id.lowercase()) {
    "animals" -> "🐾"
    "shapes" -> "🔷"
    "nature" -> "🌱"
    "food" -> "🍎"
    "vehicles" -> "🚗"
    "characters" -> "👤"
    "objects" -> "🎨"
    else -> "✏️"
}
