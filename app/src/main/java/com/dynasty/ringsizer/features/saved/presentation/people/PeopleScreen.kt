package com.dynasty.ringsizer.features.saved.presentation.people

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.saved.presentation.people.components.PeopleScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun PeopleScreen(
    onBackClick: () -> Unit,
    onPersonClick: (String) -> Unit,
    onAddPersonClick: () -> Unit
) {
    val viewModel: PeopleViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    PeopleScreenContent(
        people = state.people.map { it.person },
        sizeCountsByPerson = state.people.associate { it.person.id to it.sizeCount },
        onBackClick = onBackClick,
        onPersonClick = onPersonClick,
        onAddPersonClick = onAddPersonClick
    )
}