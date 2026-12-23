package com.example.campuspass.ui.tickets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.campuspass.CampusPassApp
import com.example.campuspass.data.tickets.TicketsRepository
import com.example.campuspass.navigation.TicketRoute
import com.example.campuspass.ui.events.EventDateFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** What the Ticket screen shows, already formatted. */
data class TicketDetailsUi(
    val code: String,       // the only thing inside the QR code
    val eventTitle: String,
    val whenWhere: String,  // "Fri 15 Jan 2027, 09:00 · Main Hall"
    val holderName: String,
)

sealed interface TicketUiState {
    data object Loading : TicketUiState
    data object NotFound : TicketUiState
    data class Found(val ticket: TicketDetailsUi) : TicketUiState
}

/**
 * Loads the ticket from Room ONLY, never from the API, so it opens with no internet
 * (e.g. at a gate with bad signal).
 */
class TicketViewModel(
    savedStateHandle: SavedStateHandle,
    repository: TicketsRepository,
    formatter: EventDateFormatter = EventDateFormatter(),
) : ViewModel() {

    /** The ticket code travels in the navigation route: TicketRoute(code). */
    private val code: String = savedStateHandle.toRoute<TicketRoute>().code

    val uiState: StateFlow<TicketUiState> = repository.observeTicket(code)
        .map { ticket ->
            if (ticket == null) {
                TicketUiState.NotFound
            } else {
                TicketUiState.Found(
                    TicketDetailsUi(
                        code = ticket.code,
                        eventTitle = ticket.eventTitle,
                        whenWhere = formatter.fullDateTimeVenue(ticket.startsAt, ticket.venue),
                        holderName = ticket.holderName,
                    )
                )
            }
        }
        // Loading until Room's first answer; then it stays live (e.g. NotFound if a refresh removes it).
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TicketUiState.Loading)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                TicketViewModel(createSavedStateHandle(), container.ticketsRepository)
            }
        }
    }
}
