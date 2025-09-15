package com.pdaa.crayon.ui.paintings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.entity.PaintingUI

@Composable
fun PaintingSection(
    modifier: Modifier,
    sectionTitle: String,
    paintingsList: List<PaintingUI>
) {
    Column (modifier.padding(8.dp)){
        Text(
            textAlign = TextAlign.Start,
            text = sectionTitle)
        //PaintingsReel(paintingList = paintingsList)
    }
}

@Preview
@Composable
private fun PaintingSectionPreview() {
    PaintingSection(Modifier, "titulo", listOf())
}