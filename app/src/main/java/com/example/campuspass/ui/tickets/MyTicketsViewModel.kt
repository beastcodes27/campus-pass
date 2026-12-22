package com.example.campuspass.ui.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.campuspass.CampusPassApp
import com.example.campuspass.data.AuthRepository
import com.example.campuspass.data.tickets.TicketEntity
import com.example.campuspass.data.tickets.TicketsRepository
import com.example.campuspass.ui.events.EventDateFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MyTicketsUiState {
    data object Loading : MyTicketsUiState
    data object Empty : MyTicketsUiState
    data class Content(val tickets: List<TicketUi>) : MyTicketsUiState
}

class MyTicketsViewModel(
    private val ticketsRepository: TicketsRepository,
    private val authRepository: AuthRepository,
    private val formatter: EventDateFormatter = EventDateFormatter(),
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(true)

    /** Built ONLY from Room. The network refresh writes to Room and this updates by itself. */
    val uiState: StateFlow<MyTicketsUiState> =
        combine(ticketsRepository.observeTickets(), isRefreshing) { tickets, refreshing ->
            when {
                tickets.isNotEmpty() -> MyTicketsUiState.Content(tickets.map(::toUi))
                // Nothing saved yet: wait for the first sync before saying "No tickets yet".
                refreshing -> MyTicketsUiState.Loading
                else -> MyTicketsUiState.Empty
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyTicketsUiState.Loading)

    init {
        refresh()
    }

    /** Background sync. Offline or failed? Room is unchanged, so saved tickets stay on screen. */
    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            ticketsRepository.refresh()
            isRefreshing.value = false
        }
    }

    /** Clears the token and the saved tickets; the nav host then opens Login. */
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    private fun toUi(ticket: TicketEntity): TicketUi {
        val parts = formatter.cardParts(ticket.startsAt, ticket.venue)
        return TicketUi(ticket.code, parts.day, parts.month, ticket.eventTitle, parts.subtitle)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                MyTicketsViewModel(container.ticketsRepository, container.authRepository)
            }
        }
    }
}
