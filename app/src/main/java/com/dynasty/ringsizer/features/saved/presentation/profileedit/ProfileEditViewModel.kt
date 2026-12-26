package com.dynasty.ringsizer.features.saved.presentation.profileedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.features.saved.data.repository.SavedRepositoryImpl
import com.dynasty.ringsizer.features.saved.domain.usecase.CreatePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.DeletePersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.GetPersonUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObserveAllSavedSizesUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UpdatePersonUseCase
import com.dynasty.ringsizer.features.saved.presentation.profileedit.event.ProfileEditEvents
import com.dynasty.ringsizer.features.saved.presentation.profileedit.state.ProfileEditError
import com.dynasty.ringsizer.features.saved.presentation.profileedit.state.ProfileEditState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class ProfileEditViewModel(
    private val getPersonUseCase: GetPersonUseCase,
    private val createPersonUseCase: CreatePersonUseCase,
    private val updatePersonUseCase: UpdatePersonUseCase,
    private val deletePersonUseCase: DeletePersonUseCase,
    private val observeAllSavedSizesUseCase: ObserveAllSavedSizesUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileEditState())
    val uiState = _uiState.asStateFlow()

    private var loadedPerson: PersonEntity? = null

    private fun handleEvent(event: ProfileEditEvents) {
        when (event) {
            is ProfileEditEvents.NameChanged -> _uiState.update {
                it.copy(name = event.text.take(40), nameError = null)
            }
            is ProfileEditEvents.NoteChanged -> _uiState.update {
                it.copy(note = event.text.take(140))
            }
            ProfileEditEvents.SaveClick -> handleSaveClick()
            ProfileEditEvents.DeleteClick -> _uiState.update { it.copy(showDeleteDialog = true) }
            ProfileEditEvents.DeleteDismiss -> _uiState.update { it.copy(showDeleteDialog = false) }
            is ProfileEditEvents.DeleteConfirm -> handleDeleteConfirm(event.moveSizesToMe)
            ProfileEditEvents.ErrorDialogDismiss -> _uiState.update {
                it.copy(showErrorDialog = false)
            }
            ProfileEditEvents.NavigateBackHandled -> _uiState.update {
                it.copy(shouldNavigateBack = false)
            }
        }
    }

    fun onNameChanged(text: String) = handleEvent(ProfileEditEvents.NameChanged(text))
    fun onNoteChanged(text: String) = handleEvent(ProfileEditEvents.NoteChanged(text))
    fun onSaveClick() = handleEvent(ProfileEditEvents.SaveClick)
    fun onDeleteClick() = handleEvent(ProfileEditEvents.DeleteClick)
    fun onDeleteDismiss() = handleEvent(ProfileEditEvents.DeleteDismiss)
    fun onDeleteConfirm(moveSizesToMe: Boolean) =
        handleEvent(ProfileEditEvents.DeleteConfirm(moveSizesToMe))
    fun onErrorDialogDismiss() = handleEvent(ProfileEditEvents.ErrorDialogDismiss)
    fun onNavigateBackHandled() = handleEvent(ProfileEditEvents.NavigateBackHandled)

    // ── Init ─────────────────────────────────────────────────────────────

    fun initialize(personId: String?) {
        if (_uiState.value.isInitialized) return

        analytics.logEvent(AnalyticsEvent.ScreenView("profile_edit"))

        if (personId == null) {
            _uiState.update {
                it.copy(isInitialized = true, isEditMode = false, personId = null)
            }
            return
        }

        _uiState.update {
            it.copy(isInitialized = true, isEditMode = true, personId = personId)
        }

        viewModelScope.launch {
            val person = runCatching { getPersonUseCase(personId) }.getOrNull()
            if (person == null) {
                _uiState.update { it.copy(shouldNavigateBack = true) }
                return@launch
            }
            loadedPerson = person
            _uiState.update {
                it.copy(
                    name = person.name,
                    note = person.note,
                    isMe = person.isMe
                )
            }

            // Observe size count for delete dialog
            observeAllSavedSizesUseCase().collect { sizes ->
                val count = sizes.count { it.personId == personId }
                _uiState.update { it.copy(sizeCount = count) }
            }
        }
    }

    // ── Handlers ─────────────────────────────────────────────────────────

    private fun handleSaveClick() {
        val state = _uiState.value
        if (state.isSaving) return

        val trimmedName = state.name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(nameError = ProfileEditError.EMPTY_NAME) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val result = if (state.isEditMode && loadedPerson != null) {
                updatePersonUseCase(
                    loadedPerson!!.copy(name = trimmedName, note = state.note.trim())
                )
            } else {
                createPersonUseCase(trimmedName, state.note.trim())
            }

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false) }
                    if (state.isEditMode) {
                        analytics.logEvent(
                            AnalyticsEvent.PersonEdited(hasNote = state.note.isNotBlank())
                        )
                    } else {
                        analytics.logEvent(
                            AnalyticsEvent.PersonCreated(hasNote = state.note.isNotBlank())
                        )
                    }
                    _uiState.update { it.copy(shouldNavigateBack = true) }
                },
                onFailure = { e ->
                    Timber.tag("ProfileEditVM").e(e, "Failed to save person")
                    when (e.message) {
                        SavedRepositoryImpl.ERROR_EMPTY_NAME -> _uiState.update {
                            it.copy(isSaving = false, nameError = ProfileEditError.EMPTY_NAME)
                        }
                        SavedRepositoryImpl.ERROR_DUPLICATE_NAME -> _uiState.update {
                            it.copy(isSaving = false, nameError = ProfileEditError.DUPLICATE_NAME)
                        }
                        else -> _uiState.update {
                            it.copy(isSaving = false, showErrorDialog = true)
                        }
                    }
                }
            )
        }
    }

    private fun handleDeleteConfirm(moveSizesToMe: Boolean) {
        val state = _uiState.value
        val personId = state.personId ?: return
        if (state.isDeleting || !state.isEditMode) return

        _uiState.update { it.copy(isDeleting = true, showDeleteDialog = false) }

        viewModelScope.launch {
            try {
                deletePersonUseCase(personId, moveSizesToMe)
                    .onSuccess {
                        analytics.logEvent(
                            AnalyticsEvent.PersonDeleted(
                                action = if (moveSizesToMe) "move_to_me" else "delete_all"
                            )
                        )
                        _uiState.update {
                            it.copy(isDeleting = false, shouldNavigateBack = true)
                        }
                    }
                    .onFailure { e ->
                        Timber.tag("ProfileEditVM").e(e, "Failed to delete person")
                        _uiState.update {
                            it.copy(isDeleting = false, showErrorDialog = true)
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.tag("ProfileEditVM").e(e, "Delete failed unexpectedly")
                _uiState.update { it.copy(isDeleting = false, showErrorDialog = true) }
            }
        }
    }
}