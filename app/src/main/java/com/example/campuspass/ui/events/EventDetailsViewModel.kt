package com.example.campuspass.ui.events

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.campuspass.CampusPassApp
import com.example.campuspass.data.events.EventDetailsResult
import com.example.campuspass.data.events.EventsRepository
import com.example.campuspass.navigation.EventDetailsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Everything the details screen shows, already formatted. */
data class EventDetailsUi(
    val id: Int,
    val day: String,         // "8"
    val month: String,       // "JAN"
    val title: String,
    val fullDate: String,    // "Friday, 8 January 2027"
    val time: String,        // "09:00"
    val venue: String,
    val description: String, // "" when the event has none
)

sealed interface EventDetailsUiState {
    data object Loading : EventDetailsUiState
    data object NotFound : EventDetailsUiState
    data class Error(val reason: EventsError) : EventDetailsUiState
    data class Content(val event: EventDetailsUi) : EventDetailsUiState
}

class EventDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: EventsRepository,
    private val formatter: EventDateFormatter = EventDateFormatter(),
) : ViewModel() {

    /** The only thing the screen is given: the id from the navigation route. */
    val eventId: Int = savedStateHandle.toRoute<EventDetailsRoute>().eventId

    private val _uiState = MutableStateFlow<EventDetailsUiState>(EventDetailsUiState.Loading)
    val uiState: StateFlow<EventDetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = EventDetailsUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = repository.getEvent(eventId)) {
                is EventDetailsResult.Success -> EventDetailsUiState.Content(formatter.toDetailsUi(result.event))
                EventDetailsResult.NotFound -> EventDetailsUiState.NotFound
                EventDetailsResult.NoInternet -> EventDetailsUiState.Error(EventsError.NoInternet)
                EventDetailsResult.ServerError -> EventDetailsUiState.Error(EventsError.Server)
                // Session already cleared by the interceptor; the nav host is opening Login.
                EventDetailsResult.Unauthorized -> EventDetailsUiState.Loading
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                EventDetailsViewModel(createSavedStateHandle(), container.eventsRepository)
            }
        }
    }
}
