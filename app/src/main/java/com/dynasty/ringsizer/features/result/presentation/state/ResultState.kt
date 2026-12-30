package com.dynasty.ringsizer.features.result.presentation.state

import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.common.sizing.SizingConfig
import com.dynasty.ringsizer.core.database.entity.PersonEntity

data class ResultState(
    val isInitialized: Boolean = false,
    val diameterMm: Double = 0.0,
    val isCalibrated: Boolean = false,
    val method: MeasureMethod = MeasureMethod.MATCH_RING,
    val conversion: RingSizeConversion? = null,
    val selectedSystem: SizeSystem = SizeSystem.US,
    val bandWidth: BandWidth = BandWidth.NARROW,
    val sizingConfig: SizingConfig = SizingConfig.DEFAULT,
    val people: List<PersonEntity> = emptyList(),
    val isSaved: Boolean = false,
    val savedSizeId: String? = null,
    val isSaving: Boolean = false,
    val showSaveSheet: Boolean = false,
    val saveSheet: SaveSheetState = SaveSheetState(),
    val showNewPersonDialog: Boolean = false,
    val newPersonName: String = "",
    val newPersonError: NewPersonError? = null,
    val showReplaceDialog: Boolean = false,
    val replaceExistingId: String? = null,
    val replacePersonName: String = "",
    val replaceHandLabel: String = "",
    val replaceFingerLabel: String = "",
    val replaceExistingLabel: String = "",
    val showSavedSnackbar: Boolean = false,
    val showErrorDialog: Boolean = false
) {
    val accuracyMm: Double
        get() = if (isCalibrated) sizingConfig.calibratedErrorMm
        else sizingConfig.estimatedErrorMm

    val likelyRange: Pair<String, String>?
        get() = if (conversion != null)
            RingSizingMath.likelyUsRange(diameterMm, isCalibrated, sizingConfig)
        else null

    val bandWidthAdviceUs: String?
        get() = if (bandWidth != BandWidth.NARROW && conversion != null)
            RingSizingMath.suggestedUsForBandWidth(conversion.usSize, bandWidth)
        else null
}

enum class NewPersonError {
    EMPTY_NAME,
    DUPLICATE_NAME
}

data class SaveSheetState(
    val name: String = DEFAULT_NAME,
    val personId: String = PersonEntity.ME_ID,
    val hand: Hand = Hand.RIGHT,
    val finger: Finger = Finger.RING,
    val note: String = ""
) {
    companion object {
        const val DEFAULT_NAME = "My ring"
        const val NEW_PERSON_SENTINEL = "__new_person__"
    }
}