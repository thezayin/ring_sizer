package com.dynasty.ringsizer.features.saved.presentation.savedsizes.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedFilter
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedSizesState

@Composable
fun SavedSizesScreenContent(
    state: SavedSizesState,
    onBackClick: () -> Unit,
    onSizeClick: (String) -> Unit,
    onPeopleClick: () -> Unit,
    onExportClick: (List<String>) -> Unit,
    onMeasureNowClick: () -> Unit,
    onSearchToggle: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onFilterSelected: (SavedFilter) -> Unit,
    onSizeDeleted: (SavedSizeEntity) -> Unit,
    onUndoDelete: () -> Unit,
    onSnackbarShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.saved_sizes_deleted_snackbar)
    val undoLabel = stringResource(R.string.saved_sizes_undo)

    LaunchedEffect(state.showUndoSnackbar, state.undoEntity) {
        if (state.showUndoSnackbar && state.undoEntity != null) {
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long
            )
            onSnackbarShown()
            if (result == SnackbarResult.ActionPerformed) {
                onUndoDelete()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SavedSizesTopBar(
                searchActive = state.searchActive,
                onBackClick = onBackClick,
                onSearchToggle = onSearchToggle,
                onPeopleClick = onPeopleClick
            )

            if (state.searchActive) {
                SavedSizesSearchField(
                    query = state.searchQuery,
                    onQueryChange = onSearchQueryChanged
                )
            }

            if (state.isInitialized && state.people.isNotEmpty()) {
                SavedSizesFilterChips(
                    people = state.people,
                    selectedFilter = state.selectedFilter,
                    onFilterSelected = onFilterSelected
                )
            }

            when {
                !state.isInitialized -> {
                    Spacer(modifier = Modifier.weight(1f))
                }
                state.isTrulyEmpty -> {
                    SavedSizesEmptyState(
                        onMeasureClick = onMeasureNowClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                state.isNoMatches -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(
                                R.string.saved_sizes_no_matches_fmt,
                                state.searchQuery.trim()
                            ),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                state.isFilterEmpty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.saved_sizes_empty_title),
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.saved_sizes_empty_body),
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    SavedSizesList(
                        sizes = state.filteredSizes,
                        defaultSizeSystem = state.defaultSizeSystem,
                        onSizeClick = onSizeClick,
                        onSizeDeleted = onSizeDeleted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.isInitialized && !state.isTrulyEmpty) {
                TextButton(
                    onClick = { onExportClick(state.filteredSizes.map { it.id }) },
                    enabled = state.filteredSizes.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 32.dp)
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.saved_sizes_export),
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}