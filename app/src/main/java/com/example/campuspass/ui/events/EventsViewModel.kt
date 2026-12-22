package com.example.campuspass.ui.events

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.events.EventsRepository
import com.example.campuspass.data.events.EventsResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EventsError(@StringRes val messageRes: Int) {
    NoInternet(R.string.login_error_no_internet),
    Server(R.string.login_error_server),
}

sealed interface EventsUiState {
    data object Loading : EventsUiState
    data object Empty : EventsUiState
    data class Error(val reason: EventsError) : EventsUiState
    data class Content(val events: List<EventUi>) : EventsUiState
}

class EventsViewModel(
    private val eventsRepository: EventsRepository,
    private val authRepository: AuthRepository,
    private val formatter: EventDateFormatter = EventDateFormatter(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventsUiState>(EventsUiState.Loading)
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = EventsUiState.Loading
        viewModelScope.launch {
            _uiState.value = when (val result = eventsRepository.getEvents()) {
                is EventsResult.Success ->
                    if (result.events.isEmpty()) EventsUiState.Empty
                    else EventsUiState.Content(result.events.map(formatter::toUi))
                EventsResult.NoInternet -> EventsUiState.Error(EventsError.NoInternet)
                EventsResult.ServerError -> EventsUiState.Error(EventsError.Server)
                // The token interceptor already cleared the session; the nav host is opening Login.
                EventsResult.Unauthorized -> EventsUiState.Loading
            }
        }
    }

    /** Clearing the session is enough: the nav host sees it and opens Login. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                EventsViewModel(container.eventsRepository, container.authRepository)
            }
        }
    }
}
