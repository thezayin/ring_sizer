package com.dynasty.ringsizer.features.saved.presentation.savedsizes.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun SavedSizesList(
    sizes: List<SavedSizeEntity>,
    defaultSizeSystem: SizeSystem,
    onSizeClick: (String) -> Unit,
    onSizeDeleted: (SavedSizeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 6.dp)
    ) {
        items(
            items = sizes,
            key = { it.id }
        ) { size ->
            SwipeableSizeRow(
                size = size,
                defaultSizeSystem = defaultSizeSystem,
                onClick = { onSizeClick(size.id) },
                onDelete = { onSizeDeleted(size) }
            )
        }
    }
}

@Composable
private fun SwipeableSizeRow(
    size: SavedSizeEntity,
    defaultSizeSystem: SizeSystem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val extended = MaterialTheme.ringSizerColors
    val currentOnDelete by rememberUpdatedState(onDelete)
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            currentOnDelete()
            dismissState.reset()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(extended.coralSoft)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = stringResource(R.string.size_detail_delete),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = extended.coral
                )
            }
        }
    ) {
        SavedSizeRow(
            size = size,
            defaultSizeSystem = defaultSizeSystem,
            onClick = onClick
        )
    }
}