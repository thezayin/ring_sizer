package com.dynasty.ringsizer.features.saved.presentation.sizedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.features.saved.domain.usecase.CreatePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.DeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObserveAllSavedSizesUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UndoDeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UpdateSizeUseCase
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.event.SizeDetailEvents
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.state.EditSheetState
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.state.SizeDetailState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class SizeDetailViewModel(
    private val observeAllSavedSizesUseCase: ObserveAllSavedSizesUseCase,
    private val observePeopleUseCase: ObservePeopleUseCase,
    private val updateSizeUseCase: UpdateSizeUseCase,
    private val deleteSizeUseCase: DeleteSizeUseCase,
    private val undoDeleteSizeUseCase: UndoDeleteSizeUseCase,
    private val createPersonUseCase: CreatePersonUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(SizeDetailState())
    val uiState = _uiState.asStateFlow()

    private fun handleEvent(event: SizeDetailEvents) {
        when (event) {
            is SizeDetailEvents.SystemSelected ->
                _uiState.update { it.copy(selectedSystem = event.system) }

            SizeDetailEvents.EditClick -> handleEditClick()
            SizeDetailEvents.EditDismiss -> _uiState.update { it.copy(showEditSheet = false) }
            is SizeDetailEvents.EditNameChanged -> _uiState.update { state ->
                state.copy(
                    editSheet = state.editSheet.copy(name = event.name.take(40))
                )
            }
            is SizeDetailEvents.EditPersonChanged -> handleEditPersonChanged(event.personId)
            is SizeDetailEvents.EditHandChanged -> _uiState.update { state ->
                state.copy(editSheet = state.editSheet.copy(hand = event.hand))
            }
            is SizeDetailEvents.EditFingerChanged -> _uiState.update { state ->
                state.copy(editSheet = state.editSheet.copy(finger = event.finger))
            }
            is SizeDetailEvents.EditBandWidthChanged -> _uiState.update { state ->
                state.copy(editSheet = state.editSheet.copy(bandWidth = event.bandWidth))
            }
            is SizeDetailEvents.EditNoteChanged -> _uiState.update { state ->
                state.copy(editSheet = state.editSheet.copy(note = event.note.take(140)))
            }
            SizeDetailEvents.EditSave -> handleEditSave()

            SizeDetailEvents.NewPersonDialogDismiss -> _uiState.update { state ->
                state.copy(
                    editSheet = state.editSheet.copy(
                        showNewPersonDialog = false,
                        newPersonName = "",
                        newPersonError = null
                    )
                )
            }
            is SizeDetailEvents.NewPersonNameChanged -> _uiState.update { state ->
                state.copy(
                    editSheet = state.editSheet.copy(
                        newPersonName = event.name.take(40),
                        newPersonError = null
                    )
                )
            }
            SizeDetailEvents.NewPersonConfirm -> handleNewPersonConfirm()

            SizeDetailEvents.DeleteClick -> _uiState.update { it.copy(showDeleteDialog = true) }
            SizeDetailEvents.DeleteDismiss -> _uiState.update { it.copy(showDeleteDialog = false) }
            SizeDetailEvents.DeleteConfirm -> handleDeleteConfirm()
            is SizeDetailEvents.DeleteCompleted -> _uiState.update {
                it.copy(
                    isDeleting = false,
                    showDeleteDialog = false,
                    showUndoSnackbar = true,
                    deletedEntity = event.entity
                )
            }
            SizeDetailEvents.UndoDelete -> handleUndoDelete()
            SizeDetailEvents.UndoSnackbarShown -> _uiState.update {
                it.copy(
                    showUndoSnackbar = false,
                    shouldNavigateBack = it.deletedEntity != null && !it.isDeleting
                )
            }

            SizeDetailEvents.ErrorDialogDismiss -> _uiState.update {
                it.copy(showErrorDialog = false)
            }
            SizeDetailEvents.NavigateBackHandled -> _uiState.update {
                it.copy(shouldNavigateBack = false)
            }
        }
    }

    fun onSystemSelected(system: SizeSystem) =
        handleEvent(SizeDetailEvents.SystemSelected(system))

    fun onEditClick() = handleEvent(SizeDetailEvents.EditClick)
    fun onEditDismiss() = handleEvent(SizeDetailEvents.EditDismiss)
    fun onEditNameChanged(name: String) = handleEvent(SizeDetailEvents.EditNameChanged(name))
    fun onEditPersonChanged(personId: String) = handleEvent(SizeDetailEvents.EditPersonChanged(personId))
    fun onEditHandChanged(hand: Hand) = handleEvent(SizeDetailEvents.EditHandChanged(hand))
    fun onEditFingerChanged(finger: Finger) = handleEvent(SizeDetailEvents.EditFingerChanged(finger))
    fun onEditBandWidthChanged(bandWidth: BandWidth) =
        handleEvent(SizeDetailEvents.EditBandWidthChanged(bandWidth))
    fun onEditNoteChanged(note: String) = handleEvent(SizeDetailEvents.EditNoteChanged(note))
    fun onEditSave() = handleEvent(SizeDetailEvents.EditSave)

    fun onNewPersonDialogDismiss() = handleEvent(SizeDetailEvents.NewPersonDialogDismiss)
    fun onNewPersonNameChanged(name: String) =
        handleEvent(SizeDetailEvents.NewPersonNameChanged(name))
    fun onNewPersonConfirm() = handleEvent(SizeDetailEvents.NewPersonConfirm)

    fun onDeleteClick() = handleEvent(SizeDetailEvents.DeleteClick)
    fun onDeleteDismiss() = handleEvent(SizeDetailEvents.DeleteDismiss)
    fun onDeleteConfirm() = handleEvent(SizeDetailEvents.DeleteConfirm)
    fun onUndoDelete() = handleEvent(SizeDetailEvents.UndoDelete)
    fun onSnackbarShown() = handleEvent(SizeDetailEvents.UndoSnackbarShown)

    fun onErrorDialogDismiss() = handleEvent(SizeDetailEvents.ErrorDialogDismiss)
    fun onNavigateBackHandled() = handleEvent(SizeDetailEvents.NavigateBackHandled)

    // ── Init ─────────────────────────────────────────────────────────────

    fun initialize(sizeId: String) {
        if (_uiState.value.isInitialized) return
        _uiState.update { it.copy(sizeId = sizeId) }

        viewModelScope.launch {
            combine(
                observeAllSavedSizesUseCase(),
                observePeopleUseCase()
            ) { sizes, people ->
                sizes.firstOrNull { it.id == sizeId } to people
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("SizeDetailVM").e(e, "Failed to observe")
                }
                .collect { (size, people) ->
                    if (size == null) {
                        // Was already loaded, now deleted externally
                        if (_uiState.value.isInitialized &&
                            _uiState.value.deletedEntity == null &&
                            !_uiState.value.isDeleting
                        ) {
                            _uiState.update { it.copy(shouldNavigateBack = true) }
                        } else if (!_uiState.value.isInitialized) {
                            // Never existed
                            _uiState.update {
                                it.copy(isInitialized = true, shouldNavigateBack = true)
                            }
                        }
                    } else {
                        val firstLoad = !_uiState.value.isInitialized
                        val personName = people.firstOrNull { it.id == size.personId }?.name
                        val conversion = RingSizingMath.convertFromDiameter(size.diameterMm)
                        _uiState.update {
                            it.copy(
                                isInitialized = true,
                                size = size,
                                personName = personName,
                                people = people,
                                conversion = conversion,
                                shouldNavigateBack = false
                            )
                        }
                        if (firstLoad) {
                            analytics.logEvent(AnalyticsEvent.ScreenView("size_detail"))
                            analytics.logEvent(
                                AnalyticsEvent.SavedSizeViewed(
                                    method = size.method.lowercase(),
                                    isCalibrated = size.isCalibrated
                                )
                            )
                        }
                    }
                }
        }
    }

    // ── Handlers ──────────────────────────────────────────────────────────

    private fun handleEditClick() {
        val size = _uiState.value.size ?: return
        _uiState.update { state ->
            state.copy(
                showEditSheet = true,
                editSheet = EditSheetState(
                    name = size.name,
                    personId = size.personId,
                    hand = state.hand,
                    finger = state.finger,
                    bandWidth = state.bandWidth,
                    note = size.note
                )
            )
        }
    }

    private fun handleEditPersonChanged(personId: String) {
        if (personId == EditSheetState.NEW_PERSON_SENTINEL) {
            _uiState.update { state ->
                state.copy(
                    editSheet = state.editSheet.copy(
                        showNewPersonDialog = true,
                        newPersonName = "",
                        newPersonError = null
                    )
                )
            }
            return
        }
        _uiState.update { state ->
            state.copy(editSheet = state.editSheet.copy(personId = personId))
        }
    }

    private fun handleEditSave() {
        val state = _uiState.value
        val size = state.size ?: return
        if (state.editSheet.isSaving) return

        val trimmedName = state.editSheet.name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(showErrorDialog = true) }
            return
        }

        val changedFields = buildChangedFieldsList(size, state)
        if (changedFields.isEmpty()) {
            _uiState.update { it.copy(showEditSheet = false) }
            return
        }

        _uiState.update { it.copy(editSheet = it.editSheet.copy(isSaving = true)) }

        viewModelScope.launch {
            val updated = size.copy(
                name = trimmedName,
                personId = state.editSheet.personId,
                hand = state.editSheet.hand.name,
                finger = state.editSheet.finger.name,
                bandWidth = state.editSheet.bandWidth.name,
                note = state.editSheet.note.trim(),
                updatedAt = System.currentTimeMillis()
            )
            runCatching { updateSizeUseCase(updated) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showEditSheet = false,
                            editSheet = it.editSheet.copy(isSaving = false)
                        )
                    }
                    analytics.logEvent(
                        AnalyticsEvent.SavedSizeEdited(changedFields = changedFields.joinToString(","))
                    )
                }
                .onFailure { e ->
                    Timber.tag("SizeDetailVM").e(e, "Failed to update size")
                    _uiState.update {
                        it.copy(
                            editSheet = it.editSheet.copy(isSaving = false),
                            showErrorDialog = true
                        )
                    }
                }
        }
    }

    private fun buildChangedFieldsList(old: SavedSizeEntity, state: SizeDetailState): List<String> {
        val out = mutableListOf<String>()
        if (old.name != state.editSheet.name.trim()) out += "name"
        if (old.personId != state.editSheet.personId) out += "person"
        if (old.hand != state.editSheet.hand.name) out += "hand"
        if (old.finger != state.editSheet.finger.name) out += "finger"
        if (old.bandWidth != state.editSheet.bandWidth.name) out += "band_width"
        if (old.note != state.editSheet.note.trim()) out += "note"
        return out
    }

    private fun handleNewPersonConfirm() {
        val sheet = _uiState.value.editSheet
        val name = sheet.newPersonName.trim()

        if (name.isEmpty()) {
            _uiState.update { state ->
                state.copy(
                    editSheet = state.editSheet.copy(newPersonError = "Name cannot be empty")
                )
            }
            return
        }

        viewModelScope.launch {
            val result = createPersonUseCase(name, "")
            result.fold(
                onSuccess = { person ->
                    _uiState.update { state ->
                        state.copy(
                            editSheet = state.editSheet.copy(
                                personId = person.id,
                                showNewPersonDialog = false,
                                newPersonName = "",
                                newPersonError = null
                            )
                        )
                    }
                },
                onFailure = { e ->
                    Timber.tag("SizeDetailVM").e(e, "Failed to create person")
                    val errorMsg = when {
                        e.message?.contains("empty", ignoreCase = true) == true ->
                            "Name cannot be empty"
                        else -> "A person with that name already exists"
                    }
                    _uiState.update { state ->
                        state.copy(
                            editSheet = state.editSheet.copy(newPersonError = errorMsg)
                        )
                    }
                }
            )
        }
    }

    private fun handleDeleteConfirm() {
        val state = _uiState.value
        val size = state.size ?: return
        if (state.isDeleting) return

        _uiState.update { it.copy(isDeleting = true) }

        viewModelScope.launch {
            runCatching { deleteSizeUseCase(size.id) }
                .onSuccess {
                    analytics.logEvent(
                        AnalyticsEvent.SavedSizeDeleted(source = "detail_dialog")
                    )
                    handleEvent(SizeDetailEvents.DeleteCompleted(size))
                }
                .onFailure { e ->
                    Timber.tag("SizeDetailVM").e(e, "Failed to delete size")
                    _uiState.update {
                        it.copy(isDeleting = false, showDeleteDialog = false, showErrorDialog = true)
                    }
                }
        }
    }

    private fun handleUndoDelete() {
        val entity = _uiState.value.deletedEntity ?: return
        viewModelScope.launch {
            runCatching { undoDeleteSizeUseCase(entity) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showUndoSnackbar = false,
                            deletedEntity = null,
                            shouldNavigateBack = false
                        )
                    }
                    analytics.logEvent(AnalyticsEvent.SavedSizeDeleteUndone)
                }
                .onFailure { e ->
                    Timber.tag("SizeDetailVM").e(e, "Failed to undo delete")
                }
        }
    }
}