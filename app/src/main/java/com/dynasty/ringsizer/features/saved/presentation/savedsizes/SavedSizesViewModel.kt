package com.dynasty.ringsizer.features.saved.presentation.savedsizes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.database.entity.PersonEntity
import com.dynasty.ringsizer.core.database.entity.SavedSizeEntity
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.saved.domain.usecase.DeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObserveAllSavedSizesUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.UndoDeleteSizeUseCase
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.event.SavedSizesEvents
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedFilter
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.state.SavedSizesState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class SavedSizesViewModel(
    private val observeAllSavedSizesUseCase: ObserveAllSavedSizesUseCase,
    private val observePeopleUseCase: ObservePeopleUseCase,
    private val deleteSizeUseCase: DeleteSizeUseCase,
    private val undoDeleteSizeUseCase: UndoDeleteSizeUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedSizesState())
    val uiState = _uiState.asStateFlow()

    private var searchDebounceJob: Job? = null

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                observeAllSavedSizesUseCase(),
                observePeopleUseCase(),
                preferencesRepository.settings
            ) { sizes, people, settings ->
                Triple(sizes, people, settings.defaultSizeSystem)
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("SavedSizesVM").e(e, "Failed to observe data")
                }
                .collect { (sizes, people, system) ->
                    _uiState.update {
                        it.copy(
                            isInitialized = true,
                            allSizes = sizes,
                            people = people,
                            defaultSizeSystem = system
                        )
                    }
                }
        }
    }

    private fun handleEvent(event: SavedSizesEvents) {
        when (event) {
            SavedSizesEvents.SearchToggle -> handleSearchToggle()
            is SavedSizesEvents.SearchQueryChanged -> handleSearchQuery(event.query)
            is SavedSizesEvents.FilterSelected -> handleFilterSelected(event.filter)
            is SavedSizesEvents.SizeDeleted -> handleSizeDeleted(event.entity)
            SavedSizesEvents.UndoDelete -> handleUndoDelete()
            SavedSizesEvents.UndoSnackbarShown -> _uiState.update {
                it.copy(showUndoSnackbar = false)
            }
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("saved_sizes"))
    }

    fun onSearchToggle() = handleEvent(SavedSizesEvents.SearchToggle)

    fun onSearchQueryChanged(query: String) =
        handleEvent(SavedSizesEvents.SearchQueryChanged(query))

    fun onFilterSelected(filter: SavedFilter) =
        handleEvent(SavedSizesEvents.FilterSelected(filter))

    fun onSizeDeleted(entity: SavedSizeEntity) =
        handleEvent(SavedSizesEvents.SizeDeleted(entity))

    fun onUndoDelete() = handleEvent(SavedSizesEvents.UndoDelete)

    fun onSnackbarShown() = handleEvent(SavedSizesEvents.UndoSnackbarShown)

    // ── Handlers ──────────────────────────────────────────────────────────

    private fun handleSearchToggle() {
        _uiState.update { state ->
            if (state.searchActive) {
                // Closing search — clear query
                state.copy(searchActive = false, searchQuery = "")
            } else {
                state.copy(searchActive = true)
            }
        }
    }

    private fun handleSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query.take(60)) }

        searchDebounceJob?.cancel()
        if (query.isNotBlank()) {
            searchDebounceJob = viewModelScope.launch {
                delay(SEARCH_DEBOUNCE_MS)
                val count = _uiState.value.filteredSizes.size
                analytics.logEvent(AnalyticsEvent.SavedSizesSearched(resultCount = count))
            }
        }
    }

    private fun handleFilterSelected(filter: SavedFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }

        val filterType = when (filter) {
            SavedFilter.All -> "all"
            is SavedFilter.Person ->
                if (filter.personId == PersonEntity.ME_ID) "me" else "other"
        }
        analytics.logEvent(AnalyticsEvent.SavedSizesFiltered(filterType = filterType))
    }

    private fun handleSizeDeleted(entity: SavedSizeEntity) {
        viewModelScope.launch {
            runCatching { deleteSizeUseCase(entity.id) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showUndoSnackbar = true,
                            undoEntity = entity
                        )
                    }
                    analytics.logEvent(AnalyticsEvent.SavedSizeDeleted(source = "swipe"))
                }
                .onFailure { e ->
                    Timber.tag("SavedSizesVM").e(e, "Failed to delete size")
                }
        }
    }

    private fun handleUndoDelete() {
        val entity = _uiState.value.undoEntity ?: return
        viewModelScope.launch {
            runCatching { undoDeleteSizeUseCase(entity) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            showUndoSnackbar = false,
                            undoEntity = null
                        )
                    }
                    analytics.logEvent(AnalyticsEvent.SavedSizeDeleteUndone)
                }
                .onFailure { e ->
                    Timber.tag("SavedSizesVM").e(e, "Failed to undo delete")
                }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 500L
    }
}