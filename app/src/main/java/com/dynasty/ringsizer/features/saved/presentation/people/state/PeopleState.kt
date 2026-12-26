package com.dynasty.ringsizer.features.saved.presentation.people.state

import com.dynasty.ringsizer.core.database.entity.PersonEntity

data class PeopleState(
    val isInitialized: Boolean = false,
    val people: List<PersonRowData> = emptyList()
)

data class PersonRowData(
    val person: PersonEntity,
    val sizeCount: Int
)