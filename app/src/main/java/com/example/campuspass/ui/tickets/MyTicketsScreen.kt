package com.example.campuspass.ui.tickets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.ui.common.MainBottomBar
import com.example.campuspass.ui.common.MainTab
import com.example.campuspass.ui.common.MainTopBar
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.events.ScreenBackground
import com.example.campuspass.ui.events.SubtleInk
import com.example.campuspass.ui.login.AuthColors

@Composable
fun MyTicketsScreen(
    onTicketClick: (code: String) -> Unit,
    onTabSelected: (MainTab) -> Unit,
    viewModel: MyTicketsViewModel = viewModel(factory = MyTicketsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MyTicketsContent(
        state = state,
        onTicketClick = onTicketClick,
        onBrowseEvents = { onTabSelected(MainTab.Events) },
        onLogout = viewModel::logout,
        onTabSelected = onTabSelected,
    )
}

@Composable
fun MyTicketsContent(
    state: MyTicketsUiState,
    onTicketClick: (String) -> Unit,
    onBrowseEvents: () -> Unit,
    onLogout: () -> Unit,
    onTabSelected: (MainTab) -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    Scaffold(
        containerColor = ScreenBackground,
        topBar = { MainTopBar(stringResource(R.string.tickets_title), ScreenBackground, onLogout) },
        bottomBar = { MainBottomBar(selected = MainTab.MyTickets, onSelect = onTabSelected) },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                MyTicketsUiState.Loading -> CircularProgressIndicator(
                    color = AuthColors.Blue,
                    modifier = Modifier.align(Alignment.Center),
                )
                MyTicketsUiState.Empty -> EmptyTickets(onBrowseEvents)
                is MyTicketsUiState.Content -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.tickets, key = { it.code }) { ticket ->
                        TicketCard(ticket = ticket, onShowQr = { onTicketClick(ticket.code) })
                    }
                    item(key = "offline-note") {
                        Text(
                            text = stringResource(R.string.tickets_offline_note),
                            color = SubtleInk,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTickets(onBrowseEvents: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.tickets_empty_title),
            color = AuthColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.tickets_empty_body),
            color = SubtleInk,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onBrowseEvents,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AuthColors.Blue, contentColor = Color.White),
            modifier = Modifier.height(48.dp),
        ) {
            Text(stringResource(R.string.tickets_browse_events), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MyTicketsPreview() {
    MyTicketsContent(MyTicketsUiState.Content(sampleTickets), {}, {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MyTicketsEmptyPreview() {
    MyTicketsContent(MyTicketsUiState.Empty, {}, {}, {}, {})
}
