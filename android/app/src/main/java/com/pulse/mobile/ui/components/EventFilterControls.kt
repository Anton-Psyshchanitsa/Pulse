package com.pulse.mobile.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pulse.mobile.R
import com.pulse.mobile.domain.model.EventCategory
import com.pulse.mobile.domain.model.TimeRange

@Composable
fun EventFilterControls(
    category: EventCategory,
    timeRange: TimeRange,
    query: String,
    searchVisible: Boolean,
    onCategorySelected: (EventCategory) -> Unit,
    onTimeRangeSelected: (TimeRange) -> Unit,
    onQueryChanged: (String) -> Unit,
    onSearchVisibilityChanged: (Boolean) -> Unit
) {
    AnimatedVisibility(
        visible = searchVisible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = {
                    onQueryChanged("")
                    onSearchVisibilityChanged(false)
                }) {
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.close_search)
                    )
                }
            },
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors()
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EventCategory.entries.forEach { item ->
            FilterChip(
                selected = category == item,
                onClick = { onCategorySelected(item) },
                label = { Text(categoryLabel(item)) }
            )
        }
        Spacer(Modifier.width(4.dp))
        listOf(TimeRange.DAY, TimeRange.WEEK, TimeRange.TWO_WEEKS, TimeRange.TWO_MONTHS).forEach { item ->
            FilterChip(
                selected = timeRange == item,
                onClick = { onTimeRangeSelected(item) },
                label = { Text(timeRangeLabel(item)) }
            )
        }
    }
}

@Composable
private fun categoryLabel(category: EventCategory): String = when (category) {
    EventCategory.ALL -> stringResource(R.string.filter_all)
    EventCategory.HAZARDS -> stringResource(R.string.filter_hazards)
    EventCategory.CONFLICTS -> stringResource(R.string.filter_conflicts)
    EventCategory.HUMANITARIAN -> stringResource(R.string.filter_humanitarian)
}

@Composable
private fun timeRangeLabel(timeRange: TimeRange): String = when (timeRange) {
    TimeRange.DAY -> stringResource(R.string.range_24h)
    TimeRange.WEEK -> stringResource(R.string.range_7d)
    TimeRange.TWO_WEEKS -> stringResource(R.string.range_14d)
    TimeRange.TWO_MONTHS -> stringResource(R.string.range_2m)
}
