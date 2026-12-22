package com.example.campuspass.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.login.AuthColors

val ScreenBackground = Color(0xFFF3F5FB)

@Composable
fun EventsScreen(
    onEventClick: (eventId: Int) -> Unit,
    onTabSelected: (MainTab) -> Unit,
    viewModel: EventsViewModel = viewModel(factory = EventsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    EventsContent(
        state = state,
        onEventClick = onEventClick,
        onRetry = viewModel::load,
        onLogout = viewModel::logout,
        onTabSelected = onTabSelected,
    )
}

@Composable
fun EventsContent(
    state: EventsUiState,
    onEventClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    onTabSelected: (MainTab) -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    Scaffold(
        containerColor = ScreenBackground,
        topBar = { EventsTopBar(onLogout) },
        bottomBar = { MainBottomBar(selected = MainTab.Events, onSelect = onTabSelected) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                EventsUiState.Loading -> CircularProgressIndicator(
                    color = AuthColors.Blue,
                    modifier = Modifier.align(Alignment.Center),
                )
                EventsUiState.Empty -> CenteredMessage(
                    title = stringResource(R.string.events_empty_title),
                    body = stringResource(R.string.events_empty_body),
                )
                is EventsUiState.Error -> CenteredMessage(
                    title = stringResource(R.string.events_error_title),
                    body = stringResource(state.reason.messageRes),
                    action = stringResource(R.string.events_retry),
                    onAction = onRetry,
                )
                is EventsUiState.Content -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.events, key = { it.id }) { event ->
                        EventCard(event = event, onClick = { onEventClick(event.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsTopBar(onLogout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ScreenBackground)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.events_title),
            color = AuthColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onLogout) {
            Text(
                text = stringResource(R.string.events_logout),
                color = AuthColors.Blue,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun CenteredMessage(
    title: String,
    body: String,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, color = AuthColors.Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, color = SubtleInk, fontSize = 15.sp, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AuthColors.Blue, contentColor = Color.White),
                modifier = Modifier.height(48.dp),
            ) {
                Text(action, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventsListPreview() {
    EventsContent(EventsUiState.Content(sampleEvents), {}, {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventsErrorPreview() {
    EventsContent(EventsUiState.Error(EventsError.NoInternet), {}, {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventsEmptyPreview() {
    EventsContent(EventsUiState.Empty, {}, {}, {}, {})
}
