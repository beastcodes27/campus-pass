package com.example.campuspass.ui.organiser

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.organiser.OrganiserEventsResult
import com.example.campuspass.data.organiser.OrganiserRepository
import com.example.campuspass.ui.events.EventDateFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class OrganiserError(@StringRes val titleRes: Int, @StringRes val messageRes: Int) {
    NoInternet(R.string.organiser_error_title, R.string.login_error_no_internet),
    Server(R.string.organiser_error_title, R.string.login_error_server),
    /** 403: Retry can't help, so the screen offers Log out instead. */
    OrganisersOnly(R.string.organiser_forbidden_title, R.string.organiser_forbidden_body),
}

sealed interface OrganiserUiState {
    data object Loading : OrganiserUiState
    data object Empty : OrganiserUiState
    data class Error(val reason: OrganiserError) : OrganiserUiState
    data class Content(val events: List<OrganiserEventUi>) : OrganiserUiState
}

class OrganiserViewModel(
    private val repository: OrganiserRepository,
    private val authRepository: AuthRepository,
    private val formatter: EventDateFormatter = EventDateFormatter(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrganiserUiState>(OrganiserUiState.Loading)
    val uiState: StateFlow<OrganiserUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /**
     * Called every time the screen is resumed (first open, back from the Scanner, app back
     * in the foreground) and by Retry. The spinner only shows when there is no list yet;
     * otherwise the counts update in place.
     */
    fun load() {
        loadJob?.cancel() // a resume and a Retry close together: keep only the newest request
        if (_uiState.value !is OrganiserUiState.Content) {
            _uiState.value = OrganiserUiState.Loading
        }
        loadJob = viewModelScope.launch {
            val result = repository.getEvents()
            val current = _uiState.value
            _uiState.value = when (result) {
                is OrganiserEventsResult.Success ->
                    if (result.events.isEmpty()) OrganiserUiState.Empty
                    else OrganiserUiState.Content(
                        result.events.map {
                            OrganiserEventUi(
                                id = it.id,
                                title = it.title,
                                subtitle = formatter.dateTimeVenue(it.startsAt, it.venue),
                                issued = it.issued,
                                scanned = it.scanned,
                            )
                        }
                    )
                OrganiserEventsResult.Forbidden -> OrganiserUiState.Error(OrganiserError.OrganisersOnly)
                // A background reload that fails offline keeps the last counts rather than
                // replacing the list with an error.
                OrganiserEventsResult.NoInternet ->
                    if (current is OrganiserUiState.Content) current
                    else OrganiserUiState.Error(OrganiserError.NoInternet)
                OrganiserEventsResult.ServerError ->
                    if (current is OrganiserUiState.Content) current
                    else OrganiserUiState.Error(OrganiserError.Server)
                // The interceptor cleared the session; the nav host is opening Login.
                OrganiserEventsResult.Unauthorized -> current
            }
        }
    }

    /** Clears the token (and any saved tickets); the nav host then opens Login. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                OrganiserViewModel(container.organiserRepository, container.authRepository)
            }
        }
    }
}
