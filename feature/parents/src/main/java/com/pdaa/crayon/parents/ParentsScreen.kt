package com.pdaa.crayon.parents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pdaa.crayon.common.components.CrayonLoadingIndicator
import com.pdaa.crayon.entity.PaintingUI
import com.pdaa.crayon.parents.components.ActivitySummaryCard
import com.pdaa.crayon.parents.gate.ParentGateOverlay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val HEADER_EMOJI_SIZE = 48
private const val ERROR_EMOJI_SIZE = 64
private const val LOADING_SIZE = 80
private const val THUMBNAIL_SIZE = 100
private const val THUMBNAIL_CORNER = 12
private const val CATEGORY_EMOJI_SIZE = 24

private val categoryEmojis = mapOf(
    "animals" to "🐾",
    "shapes" to "🔷",
    "nature" to "🌱",
    "food" to "🍎",
    "vehicles" to "🚗",
    "characters" to "👤",
    "objects" to "🎨",
    "local" to "📝",
    "unknown" to "❓",
)

@Composable
fun ParentsScreen(
    onGateShow: () -> Unit,
    onGateFail: () -> Unit,
    onGatePassWithAttempts: (Int) -> Unit,
    viewModel: ParentsViewModel,
    modifier: Modifier = Modifier,
) {
    var gateUnlocked by rememberSaveable { mutableStateOf(false) }

    if (!gateUnlocked) {
        ParentGateOverlay(
            onPass = { gateUnlocked = true },
            onShow = onGateShow,
            onFail = onGateFail,
            onPassWithAttempts = onGatePassWithAttempts,
            modifier = modifier,
        )
    } else {
        val state by viewModel.state.collectAsState()
        when (val currentState = state) {
            is ParentsState.Loading -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CrayonLoadingIndicator(modifier = Modifier.size(LOADING_SIZE.dp))
                }
            }
            is ParentsState.Error -> {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "😕", fontSize = ERROR_EMOJI_SIZE.sp)
                }
            }
            is ParentsState.Success -> {
                SummaryContent(summary = currentState.summary, modifier = modifier)
            }
        }
    }
}

@Composable
private fun SummaryContent(summary: ActivitySummary, modifier: Modifier = Modifier) {
    val dateFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { SummaryHeader() }
        item { StatsGrid(summary = summary, dateFormat = dateFormat) }

        if (summary.recentPaintings.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.parents_recent_paintings_header)) }
            item { RecentPaintingsRow(paintings = summary.recentPaintings) }
        }

        if (summary.paintingsByCategory.isNotEmpty()) {
            item { SectionTitle(stringResource(R.string.parents_category_breakdown_header)) }
            items(summary.paintingsByCategory.entries.toList()) { (category, count) ->
                CategoryRow(category = category, count = count)
            }
        }

        if (summary.totalPaintings == 0) {
            item { EmptyState() }
        }
    }
}

@Composable
private fun SummaryHeader() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "👨‍👩‍👧‍👦 📊", fontSize = HEADER_EMOJI_SIZE.sp, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.parents_summary_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun StatsGrid(summary: ActivitySummary, dateFormat: SimpleDateFormat) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActivitySummaryCard(
                emoji = "🎨",
                value = summary.totalPaintings.toString(),
                label = stringResource(R.string.parents_stat_total_paintings),
                modifier = Modifier.weight(1f),
            )
            ActivitySummaryCard(
                emoji = "🖍️",
                value = "${summary.totalDrawingsUsed}/${summary.totalDrawingsAvailable}",
                label = stringResource(R.string.parents_stat_drawings_used),
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActivitySummaryCard(
                emoji = "⭐",
                value = summary.favoriteDrawing ?: "—",
                label = stringResource(R.string.parents_stat_favorite_drawing),
                modifier = Modifier.weight(1f),
            )
            ActivitySummaryCard(
                emoji = "📅",
                value = summary.firstPaintingDate?.let { dateFormat.format(Date(it)) } ?: "—",
                label = stringResource(R.string.parents_stat_active_since),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun RecentPaintingsRow(paintings: List<PaintingUI>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(paintings) { painting ->
            Surface(shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp) {
                AsyncImage(
                    model = painting.thumbnailPath.ifEmpty { painting.path },
                    contentDescription = painting.displayName,
                    modifier = Modifier
                        .size(THUMBNAIL_SIZE.dp)
                        .clip(RoundedCornerShape(THUMBNAIL_CORNER.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(category: String, count: Int) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, tonalElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = categoryEmojis[category] ?: "📂", fontSize = CATEGORY_EMOJI_SIZE.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = category.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "🎨✨", fontSize = HEADER_EMOJI_SIZE.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.parents_no_paintings_yet),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
