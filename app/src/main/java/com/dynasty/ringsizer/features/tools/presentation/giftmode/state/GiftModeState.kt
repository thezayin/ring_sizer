package com.dynasty.ringsizer.features.tools.presentation.giftmode.state

import com.dynasty.ringsizer.core.database.entity.PersonEntity

data class GiftModeState(
    val isInitialized: Boolean = false,
    val people: List<PersonEntity> = emptyList(),
    /** null = "Someone new" */
    val selectedForId: String? = null,
    val showForPicker: Boolean = false
) {
    val selectedForName: String?
        get() = selectedForId?.let { id ->
            people.firstOrNull { it.id == id }?.name
        }

    /** Analytics target: "new" or "existing" — never PII */
    val analyticsTarget: String
        get() = if (selectedForId == null) "new" else "existing"
}