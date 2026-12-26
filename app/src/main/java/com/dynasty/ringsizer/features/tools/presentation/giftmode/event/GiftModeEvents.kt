package com.dynasty.ringsizer.features.tools.presentation.giftmode.event

sealed interface GiftModeEvents {
    data object ShowForPicker : GiftModeEvents
    data object HideForPicker : GiftModeEvents
    data class ForSelected(val personId: String?) : GiftModeEvents
}