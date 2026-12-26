package com.dynasty.ringsizer.features.calibration.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.navigation.CalibrationSource
import com.dynasty.ringsizer.features.calibration.domain.usecase.ObserveCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.domain.usecase.ResetCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.domain.usecase.SaveCalibrationUseCase
import com.dynasty.ringsizer.features.calibration.presentation.event.CalibrationEvents
import com.dynasty.ringsizer.features.calibration.presentation.state.CalibrationState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Locale

class CalibrationViewModel(
    private val observeCalibrationUseCase: ObserveCalibrationUseCase,
    private val saveCalibrationUseCase: SaveCalibrationUseCase,
    private val resetCalibrationUseCase: ResetCalibrationUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalibrationState())
    val uiState = _uiState.asStateFlow()

    private var dragLogged = false
    private var stepperLogged = false

    private fun handleEvent(event: CalibrationEvents) {
        when (event) {
            is CalibrationEvents.Initialized -> _uiState.update {
                it.copy(
                    isInitialized = true,
                    isCalibrated = event.isCalibrated,
                    selectedReference = event.referenceType,
                    customWidthInput = if (event.referenceType == CalibrationReference.KNOWN_OBJECT) {
                        event.referenceSizeMm.toString()
                    } else {
                        it.customWidthInput
                    },
                    isCustomWidthInInches = if (event.referenceType == CalibrationReference.KNOWN_OBJECT) {
                        false
                    } else {
                        it.isCustomWidthInInches
                    },
                    objectWidthPx = event.currentWidthPx,
                    initialObjectWidthPx = event.currentWidthPx,
                    screenWidthPx = event.screenWidthPx,
                    screenDensityDpi = event.screenDensityDpi,
                    fallbackXdpi = event.fallbackXdpi,
                    initialPxPerMm = event.initialPxPerMm
                )
            }

            is CalibrationEvents.ReferenceSelected -> _uiState.update { state ->
                val currentPxPerMm = state.pxPerMm.takeIf { it > 0.0 } ?: state.initialPxPerMm
                val normalizedCustomInput = if (
                    event.reference == CalibrationReference.KNOWN_OBJECT &&
                    state.isCustomWidthInInches &&
                    state.selectedReference != CalibrationReference.KNOWN_OBJECT
                ) {
                    val mmValue = state.customWidthInput.toDoubleOrNull()?.takeIf { it > 0.0 }
                        ?: CalibrationReference.PAYMENT_CARD.widthMm
                    String.format(Locale.US, "%.2f", mmValue / 25.4)
                } else {
                    state.customWidthInput
                }
                val newRefMm = if (event.reference == CalibrationReference.KNOWN_OBJECT) {
                    normalizedCustomInput.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                        if (state.isCustomWidthInInches) it * 25.4 else it
                    } ?: CalibrationReference.PAYMENT_CARD.widthMm
                } else {
                    event.reference.widthMm
                }
                val newWidthPx = clampWidthPx(
                    widthPx = (currentPxPerMm * newRefMm).toFloat(),
                    screenWidthPx = state.screenWidthPx
                )
                state.copy(
                    selectedReference = event.reference,
                    customWidthInput = normalizedCustomInput,
                    objectWidthPx = newWidthPx
                )
            }

            is CalibrationEvents.CustomWidthChanged -> _uiState.update { state ->
                val sanitized = event.text.filter { it.isDigit() || it == '.' }
                val typedValue = sanitized.toDoubleOrNull()?.takeIf { it > 0.0 }
                val newWidthMm = typedValue?.let {
                    if (state.isCustomWidthInInches) it * 25.4 else it
                }
                val currentPxPerMm = state.pxPerMm.takeIf { it > 0.0 } ?: state.initialPxPerMm
                val newObjectWidthPx = if (newWidthMm != null && currentPxPerMm > 0.0) {
                    clampWidthPx(
                        widthPx = (currentPxPerMm * newWidthMm).toFloat(),
                        screenWidthPx = state.screenWidthPx
                    )
                } else {
                    state.objectWidthPx
                }
                state.copy(
                    customWidthInput = sanitized,
                    objectWidthPx = newObjectWidthPx,
                    hasAdjusted = newWidthMm != null
                )
            }

            CalibrationEvents.ObjectWidthUnitToggled -> _uiState.update { state ->
                val typed = state.customWidthInput.toDoubleOrNull() ?: 0.0
                val newInput = if (typed > 0.0) {
                    if (state.isCustomWidthInInches) {
                        String.format(Locale.US, "%.1f", typed * 25.4)
                    } else {
                        String.format(Locale.US, "%.2f", typed / 25.4)
                    }
                } else {
                    state.customWidthInput
                }
                state.copy(
                    isCustomWidthInInches = !state.isCustomWidthInInches,
                    customWidthInput = newInput
                )
            }

            is CalibrationEvents.ObjectWidthPxChanged -> _uiState.update { state ->
                state.copy(
                    objectWidthPx = clampWidthPx(
                        widthPx = event.widthPx,
                        screenWidthPx = state.screenWidthPx
                    ),
                    hasAdjusted = true
                )
            }

            CalibrationEvents.ResetAdjustment -> _uiState.update { state ->
                val target = if (state.initialPxPerMm > 0.0 && state.activeReferenceMm > 0.0) {
                    clampWidthPx(
                        widthPx = (state.initialPxPerMm * state.activeReferenceMm).toFloat(),
                        screenWidthPx = state.screenWidthPx
                    )
                } else {
                    state.initialObjectWidthPx
                }
                state.copy(
                    objectWidthPx = target,
                    hasAdjusted = false
                )
            }

            CalibrationEvents.ShowSaving -> _uiState.update { it.copy(isSaving = true) }
            CalibrationEvents.HideSaving -> _uiState.update { it.copy(isSaving = false) }
            CalibrationEvents.ShowError -> _uiState.update { it.copy(isError = true) }
            CalibrationEvents.HideError -> _uiState.update { it.copy(isError = false) }
            CalibrationEvents.ShowScaleWarningDialog -> _uiState.update {
                it.copy(showScaleWarningDialog = true)
            }
            CalibrationEvents.HideScaleWarningDialog -> _uiState.update {
                it.copy(showScaleWarningDialog = false)
            }
        }
    }

    fun initialize(
        fallbackXdpi: Float,
        screenWidthPx: Int,
        screenDensityDpi: Int,
        source: CalibrationSource
    ) {
        analytics.logEvent(AnalyticsEvent.ScreenView("calibrate"))
        analytics.logEvent(AnalyticsEvent.CalibrationStarted(source = source.name.lowercase()))

        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            val saved = runCatching { observeCalibrationUseCase().first() }
                .getOrDefault(CalibrationData())

            val fallbackPxPerMm = (fallbackXdpi / 25.4f).toDouble().coerceAtLeast(1.0)
            val startingPxPerMm = saved.pxPerMm?.takeIf { it > 0.0 } ?: fallbackPxPerMm
            val reference = saved.referenceType
            val refMm = if (reference == CalibrationReference.KNOWN_OBJECT) {
                if (saved.referenceSizeMm > 0.0) saved.referenceSizeMm
                else CalibrationReference.PAYMENT_CARD.widthMm
            } else {
                reference.widthMm
            }

            val initialWidthPx = clampWidthPx(
                widthPx = (startingPxPerMm * refMm).toFloat(),
                screenWidthPx = screenWidthPx
            )

            handleEvent(
                CalibrationEvents.Initialized(
                    referenceType = reference,
                    referenceSizeMm = refMm,
                    currentWidthPx = initialWidthPx,
                    screenWidthPx = screenWidthPx,
                    screenDensityDpi = screenDensityDpi,
                    fallbackXdpi = fallbackXdpi,
                    initialPxPerMm = startingPxPerMm,
                    isCalibrated = saved.isCalibrated
                )
            )
        }
    }

    fun onReferenceSelected(reference: CalibrationReference) {
        analytics.logEvent(
            AnalyticsEvent.CalibrationReferenceSelected(
                referenceType = reference.name.lowercase(),
                coinId = if (reference != CalibrationReference.PAYMENT_CARD &&
                    reference != CalibrationReference.KNOWN_OBJECT
                ) reference.name.lowercase() else null
            )
        )
        handleEvent(CalibrationEvents.ReferenceSelected(reference))
    }

    fun onCustomWidthChanged(text: String) {
        handleEvent(CalibrationEvents.CustomWidthChanged(text))
    }

    fun onObjectWidthUnitToggled() {
        handleEvent(CalibrationEvents.ObjectWidthUnitToggled)
    }

    fun onObjectWidthPxChanged(widthPx: Float) {
        if (!dragLogged) {
            dragLogged = true
            analytics.logEvent(
                AnalyticsEvent.CalibrationOutlineAdjusted(
                    referenceType = _uiState.value.selectedReference.name.lowercase(),
                    adjustMethod = "drag"
                )
            )
        }
        handleEvent(CalibrationEvents.ObjectWidthPxChanged(widthPx))
    }

    fun onNudgePx(deltaPx: Float) {
        if (!stepperLogged) {
            stepperLogged = true
            analytics.logEvent(
                AnalyticsEvent.CalibrationOutlineAdjusted(
                    referenceType = _uiState.value.selectedReference.name.lowercase(),
                    adjustMethod = "stepper"
                )
            )
        }
        handleEvent(
            CalibrationEvents.ObjectWidthPxChanged(_uiState.value.objectWidthPx + deltaPx)
        )
    }

    fun onResetAdjustment() {
        handleEvent(CalibrationEvents.ResetAdjustment)
    }

    fun onSaveClick(onSaved: (CalibrationReference, Double) -> Unit) {
        val state = _uiState.value
        if (!state.canSave) return

        if (state.isScaleUnusual) {
            val fallback = state.fallbackXdpi / 25.4f
            val ratioOff = if (fallback > 0f) state.pxPerMm / fallback else 0.0
            analytics.logEvent(
                AnalyticsEvent.CalibrationScaleWarningShown(
                    referenceType = state.selectedReference.name.lowercase(),
                    ratioOff = ratioOff
                )
            )
            handleEvent(CalibrationEvents.ShowScaleWarningDialog)
            return
        }
        performSave(onSaved)
    }

    fun onConfirmScaleWarningSave(onSaved: (CalibrationReference, Double) -> Unit) {
        handleEvent(CalibrationEvents.HideScaleWarningDialog)
        performSave(onSaved)
    }

    fun onDismissScaleWarning() {
        handleEvent(CalibrationEvents.HideScaleWarningDialog)
    }

    private fun performSave(onSaved: (CalibrationReference, Double) -> Unit) {
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            handleEvent(CalibrationEvents.ShowSaving)
            val state = _uiState.value
            val data = CalibrationData(
                pxPerMm = state.pxPerMm,
                referenceType = state.selectedReference,
                referenceSizeMm = state.activeReferenceMm,
                calibratedAtMillis = System.currentTimeMillis(),
                screenWidthPx = state.screenWidthPx,
                screenDensityDpi = state.screenDensityDpi
            )
            try {
                saveCalibrationUseCase(data)
                analytics.logEvent(
                    AnalyticsEvent.CalibrationCompleted(
                        referenceType = state.selectedReference.name.lowercase(),
                        pxPerMm = state.pxPerMm
                    )
                )
                handleEvent(CalibrationEvents.HideSaving)
                onSaved(state.selectedReference, state.pxPerMm)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag("CalibrationViewModel").e(e, "Failed to save calibration")
                handleEvent(CalibrationEvents.HideSaving)
                handleEvent(CalibrationEvents.ShowError)
            }
        }
    }

    fun onResetClick() {
        viewModelScope.launch {
            try {
                resetCalibrationUseCase()
                val state = _uiState.value
                val fallbackPxPerMm = (state.fallbackXdpi / 25.4f).toDouble().coerceAtLeast(1.0)
                val refMm = state.activeReferenceMm.takeIf { it > 0.0 }
                    ?: CalibrationReference.PAYMENT_CARD.widthMm
                val newWidth = clampWidthPx(
                    widthPx = (fallbackPxPerMm * refMm).toFloat(),
                    screenWidthPx = state.screenWidthPx
                )
                _uiState.update {
                    it.copy(
                        isCalibrated = false,
                        objectWidthPx = newWidth,
                        initialObjectWidthPx = newWidth,
                        initialPxPerMm = fallbackPxPerMm,
                        hasAdjusted = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag("CalibrationViewModel").e(e, "Failed to reset calibration")
                handleEvent(CalibrationEvents.ShowError)
            }
        }
    }

    fun hideErrorDialog() {
        handleEvent(CalibrationEvents.HideError)
    }

    private fun clampWidthPx(widthPx: Float, screenWidthPx: Int): Float {
        val maxPx = if (screenWidthPx > 0) (screenWidthPx * 0.94f) else 1000f
        return widthPx.coerceIn(120f, maxPx)
    }
}