package com.pdaa.crayon.common.forceupdate

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pdaa.crayon.common.theme.CrayonAnimations
import com.pdaa.crayon.common.theme.CrayonIconSizes
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.common.theme.CrayonTheme
import com.pdaa.crayon.ui.common.R

@Composable
fun ForceUpdateDialog(onUpdate: () -> Unit) {
    Dialog(
        onDismissRequest = { /* non-dismissible */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true,
        ),
    ) {
        Card(
            shape = CrayonShapes.dialogCard,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(CrayonSpacing.lg)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "🚀✨",
                    fontSize = CrayonIconSizes.dialog,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(CrayonSpacing.sm))

                Text(
                    text = stringResource(R.string.force_update_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(CrayonSpacing.sm))

                Text(
                    text = stringResource(R.string.force_update_body),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(CrayonSpacing.lg))

                ExpressiveUpdateButton(onClick = onUpdate)
            }
        }
    }
}

@Composable
private fun ExpressiveUpdateButton(onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = CrayonAnimations.playfulSpring,
        label = "force-update-button-scale",
    )

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "force-update-button-color",
    )

    val contentColor by animateColorAsState(
        targetValue = if (isPressed) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimary
        },
        label = "force-update-button-content-color",
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .scale(pressedScale),
        shape = CrayonShapes.expressiveButton,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        interactionSource = interactionSource,
        contentPadding = PaddingValues(
            horizontal = CrayonSpacing.lg,
            vertical = CrayonSpacing.md,
        ),
    ) {
        Text(
            text = stringResource(R.string.force_update_cta),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(name = "ForceUpdate ES", locale = "es", showBackground = true)
@Composable
private fun ForceUpdateDialogPreviewEs() {
    CrayonTheme {
        ForceUpdateDialog(onUpdate = {})
    }
}

@Preview(name = "ForceUpdate EN", locale = "en", showBackground = true)
@Composable
private fun ForceUpdateDialogPreviewEn() {
    CrayonTheme {
        ForceUpdateDialog(onUpdate = {})
    }
}

@Preview(name = "ForceUpdate Dark", uiMode = UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun ForceUpdateDialogPreviewDark() {
    CrayonTheme {
        ForceUpdateDialog(onUpdate = {})
    }
}
