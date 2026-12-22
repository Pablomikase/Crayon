package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import com.pdaa.crayon.common.components.StateIcon
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonIconSizes
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.common.theme.bounceClickable
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.asUiModel
import com.pdaa.crayon.ui.dashboard.R
import com.pdaa.crayon.ui.fab.FloatingActBut
import com.pdaa.crayon.ui.stateEntities.DrawingListState
import java.io.File

// Sample catalog for preview purposes only
private val previewCatalog = listOf(
    Drawing(
        id = "local_ardilla",
        name = "Ardilla",
        sourceId = R.drawable.drawing_animals_ardilla,
        category = "animals",
        isLocal = true,
    ),
    Drawing(
        id = "local_buho",
        name = "Buho",
        sourceId = R.drawable.drawing_animals_buho,
        category = "animals",
        isLocal = true,
    ),
    Drawing(
        id = "local_elefante",
        name = "Elefante",
        sourceId = R.drawable.drawing_animals_elefante,
        category = "animals",
        isLocal = true,
    ),
    Drawing(
        id = "local_jirafa",
        name = "Jirafa",
        sourceId = R.drawable.drawing_animals_jirafa,
        category = "animals",
        isLocal = true,
    ),
    Drawing(
        id = "local_leon",
        name = "Leon",
        sourceId = R.drawable.drawing_animals_leon,
        category = "animals",
        isLocal = true,
    ),
)

@Composable
fun DrawingsCatalog(
    modifier: Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    drawingsList: DrawingListState,
    onDrawingClicked: (DrawingUI) -> Unit,
    onCategoryToggle: (String) -> Unit,
    onCategoryFilterToggle: ((String) -> Unit)? = null,
    selectedDrawingId: String,
    onFabPressedWithoutSelection: (() -> Unit)? = null,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActBut(
                onClick = {
                    if (selectedDrawingId.isEmpty()) {
                        onFabPressedWithoutSelection?.invoke()
                    }
                    onNavigateToDrawingDesk()
                },
            )
        },
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            when {
                drawingsList.isLoading -> {
                    LoadingState(modifier = Modifier.padding(paddingValues))
                }
                drawingsList.error.isNotEmpty() -> {
                    ErrorState(
                        modifier = Modifier.padding(paddingValues),
                        errorMessage = drawingsList.error,
                    )
                }
                drawingsList.drawings.isEmpty() && drawingsList.selectedCategories.isEmpty() -> {
                    // No drawings available
                    EmptyState(modifier = Modifier.padding(paddingValues))
                }
                drawingsList.drawings.isEmpty() && drawingsList.selectedCategories.isNotEmpty() -> {
                    // Filters applied but no results
                    DrawingsEmptyFilterState(modifier = Modifier.padding(paddingValues))
                }
                else -> {
                    // Use new filtered view if callback provided, otherwise use old expandable view
                    if (onCategoryFilterToggle != null) {
                        FilteredDrawingsCatalog(
                            drawings = drawingsList.drawings,
                            categories = drawingsList.categories,
                            selectedCategories = drawingsList.selectedCategories,
                            onDrawingClicked = onDrawingClicked,
                            onCategoryFilterToggle = onCategoryFilterToggle,
                            selectedDrawingId = selectedDrawingId,
                            modifier = Modifier,
                        )
                    } else {
                        // Fallback to old expandable view for backward compatibility
                        ExpandableDrawingsCatalog(
                            categories = groupDrawingsIntoCategories(drawingsList.data),
                            onDrawingClicked = onDrawingClicked,
                            onCategoryToggle = onCategoryToggle,
                            selectedDrawingId = selectedDrawingId,
                            modifier = Modifier,
                        )
                    }
                }
            }
        }
    }
}

// Helper to convert flat list to categories (for backward compatibility)
private fun groupDrawingsIntoCategories(
    drawings: List<DrawingUI>,
): List<com.pdaa.crayon.ui.drawings.data.DrawingCategory> {
    // Simplified grouping - just return empty for now, caller will handle
    return emptyList()
}

/**
 * Filtered drawings catalog with category chips and unified grid
 */
@Composable
fun FilteredDrawingsCatalog(
    drawings: List<DrawingUI>,
    categories: List<com.pdaa.crayon.domain.sync.entity.DrawingCategory>,
    selectedCategories: Set<String>,
    onDrawingClicked: (DrawingUI) -> Unit,
    onCategoryFilterToggle: (String) -> Unit,
    selectedDrawingId: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Get system bar insets
    val systemBarsPadding = WindowInsets.systemBars.asPaddingValues()

    Column(modifier = modifier.fillMaxSize()) {
        // Title with top system bar padding
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.drawings_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = systemBarsPadding.calculateTopPadding() + CrayonSpacing.md,
                    start = CrayonSpacing.md,
                    end = CrayonSpacing.md,
                    bottom = CrayonSpacing.xs,
                ),
        )

        // Filter chips row (horizontal scroll)
        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = CrayonSpacing.md, vertical = CrayonSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
        ) {
            items(
                count = categories.size,
                key = { index -> categories[index].id },
            ) { index ->
                val category = categories[index]
                CategoryFilterChip(
                    emoji = com.pdaa.crayon.common.utils.CategoryUtils.getCategoryEmojiById(category.id),
                    categoryName = com.pdaa.crayon.common.utils.LocalizationUtils.getLocalizedCategoryName(
                        context = context,
                        categoryId = category.id,
                        backendCategory = category,
                    ),
                    isSelected = category.id in selectedCategories,
                    onClick = { onCategoryFilterToggle(category.id) },
                )
            }
        }

        // Drawings grid with bottom padding for FAB + bottom navigation bar
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = systemBarsPadding.calculateBottomPadding() + 160.dp, // Bottom nav + FAB + extra space
                start = 8.dp,
                end = 8.dp,
            ),
        ) {
            items(
                items = drawings,
                key = { it.id },
            ) { drawing ->
                DrawingCell(
                    modifier = Modifier
                        .padding(12.dp)
                        .animateItem(
                            fadeInSpec = androidx.compose.animation.core.tween(CrayonAnimations.TWEEN_STANDARD_MS),
                            fadeOutSpec = androidx.compose.animation.core.tween(CrayonAnimations.TWEEN_STANDARD_MS),
                            placementSpec = androidx.compose.animation.core.spring(
                                dampingRatio = 0.5f,
                                stiffness = 180f,
                            ),
                        ),
                    drawingUI = drawing,
                    onDrawingClicked = onDrawingClicked,
                    isSelected = drawing.id == selectedDrawingId,
                )
            }
        }
    }
}

@Preview
@Composable
private fun DrawingsCatalogPreview() {
    DrawingsCatalog(
        modifier = Modifier,
        onNavigateToDrawingDesk = {},
        drawingsList = DrawingListState(
            data = previewCatalog.map { it.asUiModel() },
        ),
        onDrawingClicked = {},
        onCategoryToggle = {},
        selectedDrawingId = "",
    )
}

@Composable
fun DrawingCells(
    modifier: Modifier,
    drawingList: List<DrawingUI>,
    onDrawingClicked: (DrawingUI) -> Unit,
    selectedDrawingIndex: Int,
) {
    // Separate local and remote drawings
    val localDrawings = drawingList.filter { it.isLocal }
    val remoteDrawings = drawingList.filter { !it.isLocal }

    // Group remote drawings by category
    val drawingsByCategory = remoteDrawings.groupBy { it.category }

    // Category display names and emojis
    val categoryInfo = mapOf(
        "animals" to ("Animales" to "\uD83D\uDC3E"),
        "nature" to ("Naturaleza" to "\uD83C\uDF31"),
        "food" to ("Comida" to "\uD83C\uDF4E"),
        "vehicles" to ("Vehículos" to "\uD83D\uDE97"),
        "characters" to ("Personajes" to "\uD83D\uDC64"),
        "objects" to ("Objetos" to "\uD83C\uDFA8"),
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(
            top = WindowInsets.systemBars.asPaddingValues().calculateTopPadding() + 8.dp,
            bottom = 80.dp,
            start = 8.dp,
            end = 8.dp,
        ),
    ) {
        // Show local drawings section if available
        if (localDrawings.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CategoryHeader(
                    emoji = "\uD83D\uDCDD",
                    title = "Mis Dibujos Locales",
                    count = localDrawings.size,
                )
            }

            items(localDrawings.size) { index ->
                val globalIndex = drawingList.indexOf(localDrawings[index])
                DrawingCell(
                    Modifier.padding(12.dp),
                    localDrawings[index],
                    onDrawingClicked = onDrawingClicked,
                    isSelected = globalIndex == selectedDrawingIndex,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Show remote drawings grouped by category
        categoryInfo.forEach { (categoryKey, categoryData) ->
            val (categoryName, emoji) = categoryData
            val categoryDrawings = drawingsByCategory[categoryKey] ?: emptyList()

            if (categoryDrawings.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    CategoryHeader(
                        emoji = emoji,
                        title = categoryName,
                        count = categoryDrawings.size,
                    )
                }

                items(categoryDrawings.size) { index ->
                    val globalIndex = drawingList.indexOf(categoryDrawings[index])
                    DrawingCell(
                        Modifier.padding(12.dp),
                        categoryDrawings[index],
                        onDrawingClicked = onDrawingClicked,
                        isSelected = globalIndex == selectedDrawingIndex,
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CategoryHeader(emoji: String, title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CrayonSpacing.sm, vertical = CrayonSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.width(CrayonSpacing.sm))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$count dibujos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun DrawingCellsPreview() {
    DrawingCells(Modifier, previewCatalog.map { it.asUiModel() }, {}, 0)
}

@Composable
fun DrawingCell(modifier: Modifier, drawingUI: DrawingUI, onDrawingClicked: (DrawingUI) -> Unit, isSelected: Boolean) {
    // Estado para trackear error de carga de imagen
    var imageLoadError by remember { mutableStateOf(false) }

    // Scale animation for selection
    val targetScale = if (isSelected) 1.05f else 1.0f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CrayonAnimations.scaleSpring,
        label = "drawing_cell_scale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .border(
                width = 8.dp,
                color =
                if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                shape = MaterialTheme.shapes.medium,
            )
            .clip(shape = MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.onPrimary)
            .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
            .bounceClickable { onDrawingClicked(drawingUI) },

    ) {
        // Display image with fallback chain:
        // 1. Local sourceId (R.drawable) for local drawings
        // 2. Downloaded thumbnailPath when the file exists on disk
        // 3. Remote thumbnailUrl (covers first launch + any missing cache)
        // 4. Placeholder if nothing available

        val sourceId = drawingUI.sourceId
        val thumbnailUrl = drawingUI.thumbnailUrl
        val thumbnailPath = drawingUI.thumbnailPath

        // Only use the cached file if it actually exists. On first launch the DB
        // may already carry a thumbnailPath while the file is still downloading;
        // in that window AsyncImage(File(...)) fails silently and the cell goes
        // blank. Falling through to thumbnailUrl keeps the cell rendering.
        val localThumbnailFile = remember(thumbnailPath) {
            thumbnailPath?.let { File(it).takeIf(File::exists) }
        }

        when {
            sourceId != null -> {
                // Local drawing with R.drawable resource
                Image(
                    modifier = Modifier.align(Alignment.Center),
                    painter = painterResource(id = sourceId),
                    contentDescription = drawingUI.name,
                )
            }
            localThumbnailFile != null -> {
                // Downloaded thumbnail file (local cache, instant load)
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(localThumbnailFile)
                        .listener(
                            onError = { _, _ -> imageLoadError = true },
                            onSuccess = { _, _ -> imageLoadError = false },
                        )
                        .build(),
                    contentDescription = drawingUI.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
            thumbnailUrl != null -> {
                // Remote URL — first-launch path and fallback when the local
                // file isn't ready yet. A placeholder icon shows while Coil loads.
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    // Placeholder icon shown while image loads
                    StateIcon(
                        imageVector = Icons.Default.Brush,
                        modifier = Modifier.align(Alignment.Center),
                    )

                    // Actual image overlays placeholder when loaded
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(thumbnailUrl)
                            .crossfade(true)
                            .listener(
                                onError = { _, _ -> imageLoadError = true },
                                onSuccess = { _, _ -> imageLoadError = false },
                            )
                            .build(),
                        contentDescription = drawingUI.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
            else -> {
                // Placeholder for drawings with no image available
                StateIcon(
                    imageVector = Icons.Default.Brush,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }

        // Overlay de error discreto (solo para imágenes remotas que fallen al cargar)
        if (imageLoadError && !drawingUI.isLocal) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
                    .background(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = CircleShape,
                    )
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.error,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(CrayonIconSizes.warningIcon),
                )
            }
        }
    }
}

@Preview
@Composable
private fun DrawingCellPreview() {
    DrawingCell(
        Modifier,
        DrawingUI(
            id = "preview_1",
            sourceId = R.drawable.ic_drawings,
            name = "prueba",
            category = "animals",
            isSelected = false,
        ),
        onDrawingClicked = {},
        false,

    )
}

@Preview
@Composable
private fun DrawingCellPreviewSelected() {
    DrawingCell(
        Modifier,
        DrawingUI(
            id = "preview_2",
            sourceId = R.drawable.drawing_animals_zorro,
            name = "prueba",
            category = "animals",
            isSelected = true,
        ),
        onDrawingClicked = {},
        true,
    )
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(CrayonSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        CrayonLoadingIndicator(size = 64.dp)
    }
}

@Composable
private fun ErrorState(modifier: Modifier = Modifier, errorMessage: String) {
    Box(
        modifier = modifier.fillMaxWidth().padding(CrayonSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CrayonSpacing.md),
        ) {
            StateIcon(imageVector = Icons.Default.ErrorOutline, tint = MaterialTheme.colorScheme.error)
            Text(
                text = "Oops!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = "No pudimos cargar los dibujos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(CrayonSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CrayonSpacing.md),
        ) {
            StateIcon(imageVector = Icons.Default.Brush)
            Text(
                text = "No hay dibujos",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Todavía no hay dibujos disponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
