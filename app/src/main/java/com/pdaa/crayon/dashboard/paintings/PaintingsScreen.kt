package com.pdaa.crayon.dashboard.paintings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.pdaa.crayon.R
import com.pdaa.crayon.databinding.PaintingsScreenBinding
import com.pdaa.crayon.ui.models.PaintingUI

@Composable
fun PaintingsScreen(
    modifier: Modifier,
    filteredList: List<List<PaintingUI>>
) {

    if (filteredList.all { it.isEmpty() }){
        PaintingsEmptyState()

    }else{
        LazyColumn(modifier) {

            items(filteredList) {currentList ->
                if (currentList.isNotEmpty()) PaintingSection(
                    modifier = Modifier,
                    sectionTitle = currentList.first().drawingName,
                    paintingsList = currentList
                )
            }

        }
    }


}

@Composable
fun PaintingsEmptyState() {
    //val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.empty_box))

    /*LottieAnimation(
        modifier = Modifier,
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )*/
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = R.drawable.ic_box_empty),
            contentDescription = stringResource(
                id = R.string.empty_box_state
            )
        )
    }

}

@Preview
@Composable
private fun PaintingsEmptyStatePreview() {
    PaintingsEmptyState()
}