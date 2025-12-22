package com.pdaa.crayon.ui.drawings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.bounceClickable
import com.pdaa.crayon.common.utils.AspectRatioConstants
import com.pdaa.crayon.entity.Drawing
import com.pdaa.crayon.entity.DrawingUI
import com.pdaa.crayon.entity.asUiModel
import com.pdaa.crayon.ui.dashboard.R

import com.pdaa.crayon.ui.fab.FloatingActBut
import com.pdaa.crayon.ui.stateEntities.DrawingListState

// Sample catalog for preview purposes only
private val previewCatalog = listOf(
    Drawing(name = "Ardilla", sourceId = R.drawable.drawing_animals_ardilla),
    Drawing(name = "Buho", sourceId = R.drawable.drawing_animals_buho),
    Drawing(name = "Elefante", sourceId = R.drawable.drawing_animals_elefante),
    Drawing(name = "Jirafa", sourceId = R.drawable.drawing_animals_jirafa),
    Drawing(name = "Leon", sourceId = R.drawable.drawing_animals_leon),
)


@Composable
fun DrawingsCatalog(
    modifier: Modifier,
    onNavigateToDrawingDesk: () -> Unit,
    drawingsList: DrawingListState,
    onDrawingClicked: (DrawingUI) -> Unit,
    selectedDrawingIndex: Int
) {
    Scaffold(
        floatingActionButton = {
            FloatingActBut(
                modifier = Modifier,
                onClick = { onNavigateToDrawingDesk() }
            )
        },
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
    ) { paddingValues ->
        Surface(modifier = Modifier.padding(paddingValues)) {
            DrawingCells(
                modifier = Modifier,
                drawingList = drawingsList.data,
                onDrawingClicked = onDrawingClicked,
                selectedDrawingIndex = selectedDrawingIndex
            )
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
            data = previewCatalog.map { it.asUiModel() }
        ),
        onDrawingClicked = {},
        selectedDrawingIndex = 0
    )
}


@Composable
fun DrawingCells(
    modifier: Modifier,
    drawingList: List<DrawingUI>,
    onDrawingClicked: (DrawingUI) -> Unit,
    selectedDrawingIndex: Int
) {

    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(
            top = WindowInsets.systemBars.asPaddingValues().calculateTopPadding() + 8.dp,
            bottom = 8.dp,
            start = 8.dp,
            end = 8.dp
        ),
    ) {
        items(drawingList.size) {
            DrawingCell(
                Modifier.padding(12.dp),
                drawingList[it],
                onDrawingClicked = onDrawingClicked,
                isSelected = it == selectedDrawingIndex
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
fun DrawingCell(
    modifier: Modifier,
    drawingUI: DrawingUI,
    onDrawingClicked: (DrawingUI) -> Unit,
    isSelected: Boolean
) {
    // Scale animation for selection
    val targetScale = if (isSelected) 1.05f else 1.0f
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = CrayonAnimations.scaleSpring,
        label = "drawing_cell_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .border(
                width = 8.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            )
            .clip(shape = MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.onPrimary)
            .aspectRatio(AspectRatioConstants.PORTRAIT_4_5)
            .bounceClickable { onDrawingClicked(drawingUI) }

    ) {
        Image(
            modifier = Modifier.align(Alignment.Center),
            painter = painterResource(id = drawingUI.sourceId),
            contentDescription = drawingUI.name
        )
    }
}


@Preview
@Composable
private fun DrawingCellPreview() {
    DrawingCell(
        Modifier,
        DrawingUI(
            sourceId = R.drawable.ic_drawings,
            name = "prueba",
            isSelected = false
        ),
        onDrawingClicked = {},
        false

    )
}

@Preview
@Composable
private fun DrawingCellPreviewSelected() {
    DrawingCell(
        Modifier,
        DrawingUI(
            sourceId = R.drawable.drawing_animals_zorro,
            name = "prueba",
            isSelected = true
        ),
        onDrawingClicked = {},
        true
    )
}