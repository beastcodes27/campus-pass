package com.example.campuspass.ui.events

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.login.AuthColors
import com.example.campuspass.ui.login.AuthErrorText

/** Opened with only the event id (in the route); the ViewModel loads the rest. */
@Composable
fun EventDetailsScreen(
    onBack: () -> Unit,
    onTicketBooked: (code: String) -> Unit,
    viewModel: EventDetailsViewModel = viewModel(factory = EventDetailsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val booking by viewModel.booking.collectAsStateWithLifecycle()

    // One-shot: the ticket is saved in Room, now open it.
    LaunchedEffect(booking.bookedCode) {
        booking.bookedCode?.let { code ->
            onTicketBooked(code)
            viewModel.onTicketOpened()
        }
    }

    EventDetailsContent(
        state = state,
        booking = booking,
        onBack = onBack,
        onRetry = viewModel::load,
        onBook = viewModel::book,
    )
}

@Composable
fun EventDetailsContent(
    state: EventDetailsUiState,
    booking: BookingUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onBook: () -> Unit,
) {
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

        Box(Modifier.fillMaxSize()) {
            when (state) {
                EventDetailsUiState.Loading -> CircularProgressIndicator(
                    color = AuthColors.Blue,
                    modifier = Modifier.align(Alignment.Center),
                )
                EventDetailsUiState.NotFound -> DetailsMessage(
                    title = stringResource(R.string.details_not_found_title),
                    body = stringResource(R.string.details_not_found_body),
                    action = stringResource(R.string.details_back_to_events),
                    onAction = onBack,
                )
                is EventDetailsUiState.Error -> DetailsMessage(
                    title = stringResource(R.string.details_error_title),
                    body = stringResource(state.reason.messageRes),
                    action = stringResource(R.string.events_retry),
                    onAction = onRetry,
                )
                is EventDetailsUiState.Content -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) { EventDetailsBody(state.event) }
                    BookBar(booking = booking, onBook = onBook)
                }
            }
        }
    }
}

@Composable
private fun EventDetailsBody(event: EventDetailsUi) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
    ) {
        // Date block + title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .size(width = 72.dp, height = 78.dp)
                    .background(AuthColors.Yellow, RoundedCornerShape(16.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(event.day, color = AuthColors.Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
                Text(event.month, color = AuthColors.Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.width(16.dp))
            Text(
                text = event.title,
                color = AuthColors.Ink,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(24.dp))

        // When and where
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            InfoRow(R.drawable.ic_nav_events, stringResource(R.string.details_date), event.fullDate)
            HorizontalDivider(color = ScreenBackground)
            InfoRow(R.drawable.ic_clock, stringResource(R.string.details_time), event.time)
            HorizontalDivider(color = ScreenBackground)
            InfoRow(R.drawable.ic_place, stringResource(R.string.details_venue), event.venue)
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.details_about),
            color = AuthColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = event.description.ifEmpty { stringResource(R.string.details_no_description) },
            color = if (event.description.isEmpty()) SubtleInk.copy(alpha = 0.7f) else SubtleInk,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )
    }
}

/** Pinned at the bottom: "Book ticket", a spinner while booking, or a disabled "Sold out". */
@Composable
private fun BookBar(booking: BookingUiState, onBook: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        booking.error?.let {
            AuthErrorText(stringResource(it.messageRes))
            Spacer(Modifier.height(10.dp))
        }
        Button(
            onClick = onBook,
            enabled = !booking.isBooking && !booking.isSoldOut,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthColors.Blue,
                contentColor = Color.White,
                disabledContainerColor = if (booking.isSoldOut) Color(0xFFE4E7EF) else AuthColors.Blue.copy(alpha = 0.5f),
                disabledContentColor = if (booking.isSoldOut) SubtleInk else Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            when {
                booking.isBooking -> {
                    val description = stringResource(R.string.auth_loading)
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier
                            .size(22.dp)
                            .semantics { contentDescription = description },
                    )
                }
                booking.isSoldOut -> Text(stringResource(R.string.details_sold_out), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                else -> Text(stringResource(R.string.details_book), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InfoRow(@DrawableRes icon: Int, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(Color(0xFFE3E8FB), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = AuthColors.Blue, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, color = SubtleInk, fontSize = 13.sp)
            Text(value, color = AuthColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DetailsMessage(title: String, body: String, action: String, onAction: () -> Unit) {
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

private val sampleDetails = EventDetailsUi(
    id = 1,
    day = "8",
    month = "JAN",
    title = "Freshers' Welcome Fair",
    fullDate = "Friday, 8 January 2027",
    time = "09:00",
    venue = "Main Hall",
    description = "Meet every student club and society, pick up free goodies, and find your people. " +
        "Bring your student ID: your CampusPass ticket is scanned at the door.",
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventDetailsPreview() {
    EventDetailsContent(EventDetailsUiState.Content(sampleDetails), BookingUiState(), {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventDetailsSoldOutPreview() {
    EventDetailsContent(EventDetailsUiState.Content(sampleDetails), BookingUiState(isSoldOut = true), {}, {}, {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EventDetailsNotFoundPreview() {
    EventDetailsContent(EventDetailsUiState.NotFound, BookingUiState(), {}, {}, {})
}
