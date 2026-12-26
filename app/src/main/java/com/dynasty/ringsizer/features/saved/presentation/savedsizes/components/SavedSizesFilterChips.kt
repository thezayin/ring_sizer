package com.dynasty.ringsizer.features.saved.presentation.savedsizes.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedFilter

@Composable
fun SavedSizesFilterChips(
    people: List<PersonEntity>,
    selectedFilter: SavedFilter,
    onFilterSelected: (SavedFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterPill(
            text = stringResource(R.string.saved_sizes_filter_all),
            selected = selectedFilter == SavedFilter.All,
            onClick = { onFilterSelected(SavedFilter.All) }
        )
        people.forEach { person ->
            val filter = SavedFilter.Person(person.id)
            FilterPill(
                text = person.name,
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) }
            )
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extended = MaterialTheme.ringSizerColors
    val bgColor = if (selected) extended.goldSoft else extended.card
    val textColor = if (selected) extended.goldDeep else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) {
        BorderStroke(1.2.dp, extended.gold)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = bgColor,
        border = border
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}