package com.pdaa.crayon.dashboard.fab

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.pdaa.crayon.R

@Composable
fun FloatingActBut(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LargeFloatingActionButton(
        onClick = { onClick() },
        modifier = modifier.size(96.dp),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ) {
        //Icon(imageVector = Icons.Default.Create, contentDescription = stringResource(id = R.string.fab_button_description))
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.drawing))
        val progress by animateLottieCompositionAsState(composition)
        LottieAnimation(
            modifier = Modifier.fillMaxSize(),
            composition = composition,
            progress = { progress },
        )

    }
}


@Preview
@Composable
fun FloatingActButPreview() {
    FloatingActBut(
        onClick = {}
    )
}