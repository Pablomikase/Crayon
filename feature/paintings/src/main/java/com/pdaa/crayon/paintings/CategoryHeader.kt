package com.pdaa.crayon.paintings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.pdaa.crayon.common.theme.CrayonShapes
import com.pdaa.crayon.common.theme.CrayonSpacing

/**
 * Header component for painting categories with expand/collapse functionality
 *
 * @param categoryNameResId String resource ID for the category name to display
 * @param paintingCount Number of paintings in the category
 * @param isExpanded Whether the category is currently expanded
 * @param onToggle Callback when the header is clicked to toggle expansion
 */
@Composable
fun CategoryHeader(
    @StringRes categoryNameResId: Int,
    paintingCount: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CrayonShapes.toolButton,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CrayonSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Category name and count
            Row(
                horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(categoryNameResId),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = LocalContext.current.resources.getQuantityString(
                        R.plurals.category_painting_count,
                        paintingCount,
                        paintingCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Expand/collapse icon
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) {
                    stringResource(com.pdaa.crayon.ui.common.R.string.collapse_category)
                } else {
                    stringResource(com.pdaa.crayon.ui.common.R.string.expand_category)
                },
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Non-expandible header component for painting categories
 * Used in staggered grid layout where categories are always visible
 *
 * @param categoryName Name of the category to display
 * @param paintingCount Number of paintings in the category
 */
@Composable
fun CategoryHeaderNonExpandible(categoryName: String, paintingCount: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = CrayonSpacing.xs),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CrayonShapes.toolButton,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CrayonSpacing.md, vertical = CrayonSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(CrayonSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = categoryName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "($paintingCount)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
