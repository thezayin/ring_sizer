package com.dynasty.ringsizer.features.saved.presentation.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.features.saved.domain.usecase.ObserveAllSavedSizesUseCase
import com.dynasty.ringsizer.features.saved.domain.usecase.ObservePeopleUseCase
import com.dynasty.ringsizer.features.saved.presentation.people.state.PeopleState
import com.dynasty.ringsizer.features.saved.presentation.people.state.PersonRowData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class PeopleViewModel(
    private val observePeopleUseCase: ObservePeopleUseCase,
    private val observeAllSavedSizesUseCase: ObserveAllSavedSizesUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(PeopleState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observePeopleUseCase(),
                observeAllSavedSizesUseCase()
            ) { people, sizes ->
                val countsByPerson = sizes.groupingBy { it.personId }.eachCount()
                people.map { person ->
                    PersonRowData(
                        person = person,
                        sizeCount = countsByPerson[person.id] ?: 0
                    )
                }
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("PeopleVM").e(e, "Failed to observe people")
                }
                .collect { rows ->
                    _uiState.update {
                        it.copy(isInitialized = true, people = rows)
                    }
                }
        }
    }

    fun onScreenShown() {
        analytics.logEvent(AnalyticsEvent.ScreenView("people"))
    }
}