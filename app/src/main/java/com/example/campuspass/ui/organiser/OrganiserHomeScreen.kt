package com.example.campuspass.ui.organiser

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.ui.common.MainTopBar
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.events.ScreenBackground
import com.example.campuspass.ui.events.SubtleInk
import com.example.campuspass.ui.login.AuthColors

@Composable
fun OrganiserHomeScreen(
    onScan: (eventId: Int) -> Unit,
    viewModel: OrganiserViewModel = viewModel(factory = OrganiserViewModel.Factory),
) {
    // Fires on first open AND every time this screen comes back into view (e.g. after
    // scanning, or returning to the app), so the Issued/Scanned counts are always fresh.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrganiserHomeContent(
        state = state,
        onScan = onScan,
        onRetry = viewModel::load,
        onLogout = viewModel::logout,
    )
}

@Composable
fun OrganiserHomeContent(
    state: OrganiserUiState,
    onScan: (Int) -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
) {
    StatusBarIcons(darkIcons = true)
    Scaffold(
        containerColor = ScreenBackground,
        topBar = { MainTopBar(stringResource(R.string.organiser_title), ScreenBackground, onLogout) },
        // No bottom bar for organisers.
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                OrganiserUiState.Loading -> CircularProgressIndicator(
                    color = AuthColors.Blue,
                    modifier = Modifier.align(Alignment.Center),
                )
                OrganiserUiState.Empty -> Message(
                    title = stringResource(R.string.organiser_empty_title),
                    body = stringResource(R.string.organiser_empty_body),
                    action = stringResource(R.string.events_retry),
                    onAction = onRetry,
                )
                is OrganiserUiState.Error -> {
                    val forbidden = state.reason == OrganiserError.OrganisersOnly
                    Message(
                        title = stringResource(state.reason.titleRes),
                        body = stringResource(state.reason.messageRes),
                        action = stringResource(if (forbidden) R.string.events_logout else R.string.events_retry),
                        onAction = if (forbidden) onLogout else onRetry,
                    )
                }
                is OrganiserUiState.Content -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.events, key = { it.id }) { event ->
                        OrganiserEventCard(event = event, onScan = { onScan(event.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Message(title: String, body: String, action: String, onAction: () -> Unit) {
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

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun OrganiserHomePreview() {
    OrganiserHomeContent(OrganiserUiState.Content(sampleOrganiserEvents), {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun OrganiserForbiddenPreview() {
    OrganiserHomeContent(OrganiserUiState.Error(OrganiserError.OrganisersOnly), {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun OrganiserEmptyPreview() {
    OrganiserHomeContent(OrganiserUiState.Empty, {}, {}, {})
}
