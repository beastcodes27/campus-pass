package com.example.campuspass.ui.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.example.campuspass.CampusPassApp
import com.example.campuspass.R
import com.example.campuspass.data.tickets.TicketEntity
import com.example.campuspass.data.tickets.TicketsRepository
import com.example.campuspass.navigation.TicketRoute
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.events.ScreenBackground
import com.example.campuspass.ui.events.SubtleInk
import com.example.campuspass.ui.login.AuthColors
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Reads the ticket from Room by its code, so it opens without internet. */
class TicketViewModel(savedStateHandle: SavedStateHandle, repository: TicketsRepository) : ViewModel() {
    private val code = savedStateHandle.toRoute<TicketRoute>().code

    val ticket: StateFlow<TicketEntity?> = repository.observeTicket(code)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CampusPassApp).container
                TicketViewModel(createSavedStateHandle(), container.ticketsRepository)
            }
        }
    }
}

/** Placeholder: the QR code comes next. For now it proves the ticket is saved on the phone. */
@Composable
fun TicketScreen(
    onBack: () -> Unit,
    viewModel: TicketViewModel = viewModel(factory = TicketViewModel.Factory),
) {
    val ticket by viewModel.ticket.collectAsStateWithLifecycle()
    StatusBarIcons(darkIcons = true)

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .statusBarsPadding()
    ) {
        IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.details_back),
                tint = AuthColors.Ink,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val t = ticket ?: return@Column
            Text(t.eventTitle, color = AuthColors.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(t.holderName, color = SubtleInk, fontSize = 15.sp)
            Spacer(Modifier.height(24.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.ticket_qr_coming), color = SubtleInk, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text(t.code, color = AuthColors.Ink, fontSize = 18.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
        }
    }
}
