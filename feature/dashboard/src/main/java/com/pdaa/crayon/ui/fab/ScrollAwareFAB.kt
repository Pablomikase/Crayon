package com.pdaa.crayon.ui.fab

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pdaa.crayon.ui.dashboard.R

/**
 * FAB que responde al scroll con animación suave
 * - En top → FAB grande (96dp)
 * - Con scroll → FAB estándar (56dp)
 */
@Composable
fun ScrollAwareFAB(
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isExpanded) {
        // Large FAB when expanded
        LargeFloatingActionButton(
            onClick = onClick,
            modifier = modifier.size(96.dp),
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp,
                pressedElevation = 12.dp
            )
        ) {
            Image(
                modifier = Modifier.padding(4.dp),
                painter = painterResource(id = R.drawable.ic_palette),
                contentDescription = stringResource(id = R.string.fab_button_description)
            )
        }
    } else {
        // Standard FAB when collapsed
        FloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp,
                pressedElevation = 12.dp
            )
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_palette),
                contentDescription = stringResource(id = R.string.fab_button_description)
            )
        }
    }
}
