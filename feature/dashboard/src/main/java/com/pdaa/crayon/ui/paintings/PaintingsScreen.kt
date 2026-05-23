package com.pdaa.crayon.ui.paintings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.ui.dashboard.R

@Composable
fun PaintingsScreen(modifier: Modifier, filteredList: List<List<PaintingUI>>) {
    if (filteredList.all { it.isEmpty() }) {
        PaintingsEmptyState()
    } else {
        LazyColumn(modifier) {
            items(filteredList) { currentList ->
                if (currentList.isNotEmpty()) {
                    PaintingSection(
                        modifier = Modifier,
                        sectionTitle = currentList.first().drawingName,
                        paintingsList = currentList,
                    )
                }
            }
        }
    }
}

@Composable
fun PaintingsEmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.ic_box_empty),
            contentDescription = stringResource(
                id = R.string.empty_box_state,
            ),
        )
    }
}

@Preview
@Composable
private fun PaintingsEmptyStatePreview() {
    PaintingsEmptyState()
}
