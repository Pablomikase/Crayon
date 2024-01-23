package com.pdaa.crayon.canvas.paintCreator.ColorPicker

import android.content.res.Resources.Theme
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.ui.theme.CrayonTheme

@Composable
fun ColorPicker(
    modifier: Modifier = Modifier,
    onColorSelected: (color: Color) -> Unit,
) {
    val colors = listOf(
        Color.Black,
        Color.Blue,
        Color.White,
        Color.Gray,
        Color.DarkGray,
        Color.Yellow,
        Color.Red,
        Color.Cyan,
        Color.Green,
        Color.Magenta,
        Color.LightGray
    )

    Box(modifier = modifier
        .fillMaxWidth()
        .fillMaxHeight(0.5f)

    ){
        LazyHorizontalStaggeredGrid(rows = StaggeredGridCells.Fixed(3)){
            items(colors){
                SingleColor(modifier = Modifier, color = it, onColorSelected = onColorSelected)
            }
        }
    }


    
}

@Composable
fun SingleColor(
    modifier: Modifier,
    color:Color,
    onColorSelected: (color: Color) -> Unit
) {
    val colorsShape = RoundedCornerShape(8.dp)
    Box(modifier = modifier
        .padding(8.dp)
        .background(
            color = color,
            shape = colorsShape
        )
        .size(100.dp)
        .border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSurface,
            shape = colorsShape
        )
        .clickable(
            onClick = {
                onColorSelected(color)
                Log.i(TAG, "Color $color seleccionado")
            }
        )
    )
}


@Preview
@Composable
fun ColorPickerPreview() {
    ColorPicker(
        modifier = Modifier,
        onColorSelected = {}
    )
}

private const val TAG = "Color Picker"