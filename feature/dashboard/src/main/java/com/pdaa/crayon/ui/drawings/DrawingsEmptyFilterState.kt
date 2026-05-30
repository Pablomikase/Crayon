package com.pdaa.crayon.ui.drawings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.pdaa.crayon.common.theme.CrayonIconSizes
import com.pdaa.crayon.common.theme.CrayonSpacing
import com.pdaa.crayon.ui.dashboard.R

/**
 * Empty state composable shown when filter selections return no drawings.
 *
 * Displays a search emoji (🔍) and localized message encouraging the user
 * to try different category selections.
 *
 * @param modifier Optional modifier for the container
 */
@Composable
fun DrawingsEmptyFilterState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CrayonSpacing.md),
            modifier = Modifier.padding(CrayonSpacing.xl),
        ) {
            // Search emoji icon
            Text(
                text = "🔍",
                style = MaterialTheme.typography.displayLarge,
                fontSize = CrayonIconSizes.heroEmoji,
                modifier = Modifier.padding(bottom = CrayonSpacing.xs),
            )

            Text(
                text = stringResource(R.string.drawings_empty_filter_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.drawings_empty_filter_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
