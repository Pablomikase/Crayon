package com.pdaa.crayon.dashboard.drawings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.R
import com.pdaa.crayon.dashboard.fab.FloatingActBut
import com.pdaa.crayon.dashboard.stateEntities.DrawingListState
import com.pdaa.crayon.ui.models.DrawingUI
import com.pdaa.crayon.ui.models.DrawingsLibrary
import com.pdaa.crayon.ui.models.asUiModel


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
            data =
                DrawingsLibrary.cataloge.map { it.asUiModel() }), {}, 0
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
    DrawingCells(Modifier, DrawingsLibrary.cataloge.map { it.asUiModel() }, {}, 0)
}


@Composable
fun DrawingCell(
    modifier: Modifier,
    drawingUI: DrawingUI,
    onDrawingClicked: (DrawingUI) -> Unit,
    isSelected: Boolean
) {
    val roundedCornersShape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .border(
                width = 8.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                shape = roundedCornersShape
            )
            .clip(shape = roundedCornersShape)
            .background(MaterialTheme.colorScheme.onPrimary)
            .aspectRatio(1f)
            .clickable { onDrawingClicked(drawingUI) }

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
            sourceId = R.drawable.ic_launcher_foreground3,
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
            sourceId = R.drawable.ic_launcher_foreground3,
            name = "prueba",
            isSelected = true
        ),
        onDrawingClicked = {},
        true
    )
}