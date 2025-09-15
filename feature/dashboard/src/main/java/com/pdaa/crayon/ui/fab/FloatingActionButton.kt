package com.pdaa.crayon.ui.fab

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.ui.dashboard.R

@Composable
fun FloatingActBut(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LargeFloatingActionButton(
        onClick = { onClick() },
        modifier = modifier.size(96.dp),
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,

        ) {
        Image(
            modifier = Modifier.padding(4.dp),
            painter = painterResource(id = R.drawable.ic_palette),
            contentDescription = stringResource(id = R.string.fab_button_description)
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