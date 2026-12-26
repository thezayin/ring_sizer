package com.dynasty.ringsizer.features.result.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.result.data.repository.ResultRepositoryImpl
import com.dynasty.ringsizer.features.result.domain.usecase.CreatePersonUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.GetLastResultTabUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.GetPeopleUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.SaveSizeUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.SetLastResultTabUseCase
import com.dynasty.ringsizer.features.result.presentation.event.ResultEvents
import com.dynasty.ringsizer.features.result.presentation.state.NewPersonError
import com.dynasty.ringsizer.features.result.presentation.state.ResultState
import com.dynasty.ringsizer.features.result.presentation.state.SaveSheetState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class ResultViewModel(
    private val getPeopleUseCase: GetPeopleUseCase,
    private val createPersonUseCase: CreatePersonUseCase,
    private val saveSizeUseCase: SaveSizeUseCase,
    private val getLastResultTabUseCase: GetLastResultTabUseCase,
    private val setLastResultTabUseCase: SetLastResultTabUseCase,
    private val remoteConfig: RemoteConfig,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultState())
    val uiState = _uiState.asStateFlow()

    private fun handleEvent(event: ResultEvents) {
        when (event) {
            is ResultEvents.SystemSelected -> handleSystemSelected(event.system)
            is ResultEvents.BandWidthSelected -> handleBandWidthSelected(event.bandWidth)
            ResultEvents.SaveClick -> handleSaveClick()
            ResultEvents.SaveSheetDismiss -> _uiState.update {
                it.copy(showSaveSheet = false)
            }
            is ResultEvents.SaveSheetNameChanged -> _uiState.update { state ->
                state.copy(saveSheet = state.saveSheet.copy(name = event.name.take(40)))
            }
            is ResultEvents.SaveSheetPersonChanged -> handlePersonChanged(event.personId)
            is ResultEvents.SaveSheetHandChanged -> _uiState.update { state ->
                state.copy(saveSheet = state.saveSheet.copy(hand = event.hand))
            }
            is ResultEvents.SaveSheetFingerChanged -> _uiState.update { state ->
                state.copy(saveSheet = state.saveSheet.copy(finger = event.finger))
            }
            is ResultEvents.SaveSheetNoteChanged -> _uiState.update { state ->
                state.copy(saveSheet = state.saveSheet.copy(note = event.note.take(140)))
            }
            ResultEvents.SaveSheetConfirm -> handleSaveSheetConfirm()
            ResultEvents.NewPersonDialogDismiss -> _uiState.update {
                it.copy(
                    showNewPersonDialog = false,
                    newPersonName = "",
                    newPersonError = null
                )
            }
            is ResultEvents.NewPersonNameChanged -> _uiState.update {
                it.copy(
                    newPersonName = event.name.take(40),
                    newPersonError = null
                )
            }
            ResultEvents.NewPersonConfirm -> handleNewPersonConfirm()
            ResultEvents.SavedSnackbarShown -> _uiState.update {
                it.copy(showSavedSnackbar = false)
            }
            ResultEvents.ErrorDialogDismiss -> _uiState.update {
                it.copy(showErrorDialog = false)
            }
        }
    }

    fun initialize(
        diameterMm: Double,
        isCalibrated: Boolean,
        method: MeasureMethod
    ) {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            val config = remoteConfig.sizingConfig.value
            val lastTab = runCatching { getLastResultTabUseCase() }
                .getOrDefault(SizeSystem.US)
            val people = runCatching { getPeopleUseCase() }
                .getOrDefault(emptyList())
            val conversion = RingSizingMath.convertFromDiameter(diameterMm, config)

            _uiState.update {
                it.copy(
                    isInitialized = true,
                    diameterMm = diameterMm,
                    isCalibrated = isCalibrated,
                    method = method,
                    conversion = conversion,
                    selectedSystem = lastTab,
                    sizingConfig = config,
                    people = people
                )
            }

            analytics.logEvent(AnalyticsEvent.ScreenView("result"))
            analytics.logEvent(
                AnalyticsEvent.ResultViewed(
                    usSize = conversion.usLabel,
                    system = lastTab.name.lowercase(),
                    method = method.name.lowercase(),
                    isCalibrated = isCalibrated
                )
            )
        }
    }

    fun onSystemSelected(system: SizeSystem) = handleEvent(ResultEvents.SystemSelected(system))

    fun onBandWidthSelected(bandWidth: BandWidth) =
        handleEvent(ResultEvents.BandWidthSelected(bandWidth))

    fun onSaveClick() = handleEvent(ResultEvents.SaveClick)

    fun onSaveSheetDismiss() = handleEvent(ResultEvents.SaveSheetDismiss)

    fun onSaveSheetNameChanged(name: String) =
        handleEvent(ResultEvents.SaveSheetNameChanged(name))

    fun onSaveSheetPersonChanged(personId: String) =
        handleEvent(ResultEvents.SaveSheetPersonChanged(personId))

    fun onSaveSheetHandChanged(hand: com.dynasty.ringsizer.core.common.sizing.Hand) =
        handleEvent(ResultEvents.SaveSheetHandChanged(hand))

    fun onSaveSheetFingerChanged(finger: com.dynasty.ringsizer.core.common.sizing.Finger) =
        handleEvent(ResultEvents.SaveSheetFingerChanged(finger))

    fun onSaveSheetNoteChanged(note: String) =
        handleEvent(ResultEvents.SaveSheetNoteChanged(note))

    fun onSaveSheetConfirm() = handleEvent(ResultEvents.SaveSheetConfirm)

    fun onNewPersonDialogDismiss() = handleEvent(ResultEvents.NewPersonDialogDismiss)

    fun onNewPersonNameChanged(name: String) =
        handleEvent(ResultEvents.NewPersonNameChanged(name))

    fun onNewPersonConfirm() = handleEvent(ResultEvents.NewPersonConfirm)

    fun onSavedSnackbarShown() = handleEvent(ResultEvents.SavedSnackbarShown)

    fun onErrorDialogDismiss() = handleEvent(ResultEvents.ErrorDialogDismiss)

    // ── Handlers ──────────────────────────────────────────────────────────

    private fun handleSystemSelected(system: SizeSystem) {
        val current = _uiState.value.selectedSystem
        if (current == system) return

        analytics.logEvent(
            AnalyticsEvent.ResultSystemSwitched(
                fromSystem = current.name.lowercase(),
                toSystem = system.name.lowercase()
            )
        )

        _uiState.update { it.copy(selectedSystem = system) }

        viewModelScope.launch {
            runCatching { setLastResultTabUseCase(system) }
                .onFailure { e ->
                    Timber.tag("ResultViewModel").w(e, "Failed to persist last result tab")
                }
        }
    }

    private fun handleBandWidthSelected(bandWidth: BandWidth) {
        analytics.logEvent(
            AnalyticsEvent.ResultBandWidthSelected(bandWidth = bandWidth.name.lowercase())
        )
        _uiState.update { it.copy(bandWidth = bandWidth) }
    }

    private fun handleSaveClick() {
        if (_uiState.value.isSaved) return
        _uiState.update { it.copy(showSaveSheet = true) }
    }

    private fun handlePersonChanged(personId: String) {
        if (personId == SaveSheetState.NEW_PERSON_SENTINEL) {
            _uiState.update {
                it.copy(
                    showNewPersonDialog = true,
                    newPersonName = "",
                    newPersonError = null
                )
            }
            return
        }
        _uiState.update { state ->
            state.copy(saveSheet = state.saveSheet.copy(personId = personId))
        }
    }

    private fun handleSaveSheetConfirm() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return

        _uiState.update { it.copy(isSaving = true) }
        val sheet = state.saveSheet

        viewModelScope.launch {
            val result = saveSizeUseCase(
                name = sheet.name,
                personId = sheet.personId,
                diameterMm = state.diameterMm,
                method = state.method,
                bandWidth = state.bandWidth,
                isCalibrated = state.isCalibrated,
                accuracyValueMm = state.accuracyMm,
                hand = sheet.hand,
                finger = sheet.finger,
                note = sheet.note
            )

            result.fold(
                onSuccess = { savedEntity ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true,
                            savedSizeId = savedEntity.id,
                            showSaveSheet = false,
                            showSavedSnackbar = true
                        )
                    }
                    analytics.logEvent(
                        AnalyticsEvent.SizeSaved(
                            isReplace = false,
                            method = state.method.name.lowercase(),
                            hand = sheet.hand.name.lowercase(),
                            finger = sheet.finger.name.lowercase(),
                            bandWidth = state.bandWidth.name.lowercase(),
                            hasNote = sheet.note.isNotBlank(),
                            isGiftMode = false
                        )
                    )
                },
                onFailure = { e ->
                    Timber.tag("ResultViewModel").e(e, "Failed to save size")
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            showErrorDialog = true
                        )
                    }
                }
            )
        }
    }

    private fun handleNewPersonConfirm() {
        val state = _uiState.value
        val name = state.newPersonName.trim()

        if (name.isEmpty()) {
            _uiState.update { it.copy(newPersonError = NewPersonError.EMPTY_NAME) }
            return
        }

        viewModelScope.launch {
            val result = createPersonUseCase(name)
            result.fold(
                onSuccess = { person ->
                    val updatedPeople = (state.people + person).sortedWith(
                        compareByDescending<PersonEntity> { it.isMe }
                            .thenBy { it.name.lowercase() }
                    )
                    _uiState.update {
                        it.copy(
                            people = updatedPeople,
                            saveSheet = it.saveSheet.copy(personId = person.id),
                            showNewPersonDialog = false,
                            newPersonName = "",
                            newPersonError = null
                        )
                    }
                },
                onFailure = { e ->
                    Timber.tag("ResultViewModel").e(e, "Failed to create person")
                    when (e.message) {
                        ResultRepositoryImpl.ERROR_EMPTY_NAME -> _uiState.update {
                            it.copy(newPersonError = NewPersonError.EMPTY_NAME)
                        }
                        ResultRepositoryImpl.ERROR_DUPLICATE_NAME -> _uiState.update {
                            it.copy(newPersonError = NewPersonError.DUPLICATE_NAME)
                        }
                        else -> _uiState.update {
                            it.copy(
                                showNewPersonDialog = false,
                                newPersonName = "",
                                newPersonError = null,
                                showErrorDialog = true
                            )
                        }
                    }
                }
            )
        }
    }
}