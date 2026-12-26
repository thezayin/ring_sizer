package com.dynasty.ringsizer.features.saved.presentation.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.designsystem.components.AppTopBar
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton

@Composable
fun PeopleScreenContent(
    people: List<PersonEntity>,
    sizeCountsByPerson: Map<String, Int>,
    onBackClick: () -> Unit,
    onPersonClick: (String) -> Unit,
    onAddPersonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
        ) {
            AppTopBar(
                title = stringResource(R.string.people_title),
                onBackClick = onBackClick
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = people,
                    key = { it.id }
                ) { person ->
                    PeopleRow(
                        person = person,
                        sizeCount = sizeCountsByPerson[person.id] ?: 0,
                        onClick = { onPersonClick(person.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PrimaryButton(
                text = stringResource(R.string.people_add),
                onClick = onAddPersonClick,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}