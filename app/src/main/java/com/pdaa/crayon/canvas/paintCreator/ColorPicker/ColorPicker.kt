package com.pdaa.crayon.canvas.paintCreator.ColorPicker

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.R
import com.pdaa.crayon.utils.Constants
import com.pdaa.crayon.utils.DefaultColors.colors

@Composable
fun ColorPicker(
    modifier: Modifier = Modifier,
    onColorSelected: (color: Color) -> Unit,
) {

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