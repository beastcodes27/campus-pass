package com.example.campuspass.ui.tickets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campuspass.R
import com.example.campuspass.ui.common.FullScreenBrightness
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.login.AuthColors

private val Perforation = Color(0xFFD5D9E6)
private val QrPlaceholderGrey = Color(0xFFE4E7EF)
val QrSize = 264.dp

/** Stateful entry point: reads the ticket (from Room, via the ViewModel) and keeps the screen bright. */
@Composable
fun TicketScreen(
    onBack: () -> Unit,
    viewModel: TicketViewModel = viewModel(factory = TicketViewModel.Factory),
) {
    // Step 5: full brightness while this screen is open, restored when it leaves.
    FullScreenBrightness()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TicketContent(state = state, onBack = onBack)
}

@Composable
fun TicketContent(
    state: TicketUiState,
    onBack: () -> Unit,
    qr: @Composable (code: String) -> Unit = { code -> TicketQrCode(code) },
) {
    StatusBarIcons(darkIcons = false)
    Column(
        Modifier
            .fillMaxSize()
            .background(AuthColors.Blue)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BackToMyTickets(onBack)

        Box(Modifier.fillMaxSize()) {
            when (state) {
                TicketUiState.Loading -> CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center),
                )
                TicketUiState.NotFound -> TicketNotFound(onBack)
                is TicketUiState.Found -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TicketCard(ticket = state.ticket, qr = qr)
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.ticket_gate_note),
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

/** White back arrow + "My tickets": one tap target for both, announced as a button. */
@Composable
private fun BackToMyTickets(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onBack)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_back), contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.tickets_title), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TicketCard(ticket: TicketDetailsUi, qr: @Composable (String) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            // clip() BEFORE the children draw, so the yellow top follows the 24dp corners.
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        // Yellow top: event title and when/where
        Column(
            Modifier
                .fillMaxWidth()
                .background(AuthColors.Yellow)
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Text(ticket.eventTitle, color = AuthColors.Ink, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(ticket.whenWhere, color = AuthColors.Ink.copy(alpha = 0.8f), fontSize = 15.sp)
        }

        DashedDivider()

        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            qr(ticket.code)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.ticket_holder), color = AuthColors.Ink.copy(alpha = 0.6f), fontSize = 13.sp)
            Spacer(Modifier.height(2.dp))
            Text(ticket.holderName, color = AuthColors.Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DashedDivider() {
    Canvas(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 12.dp)
            .height(2.dp)
    ) {
        drawLine(
            color = Perforation,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
        )
    }
}

@Composable
private fun TicketNotFound(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(stringResource(R.string.ticket_not_found_title), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.ticket_not_found_body),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = AuthColors.Blue),
            modifier = Modifier.height(48.dp),
        ) {
            Text(stringResource(R.string.tickets_title), fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Step 1's stand-in for the QR code; previews still use it. */
@Composable
fun QrPlaceholder() {
    Box(
        Modifier
            .size(QrSize)
            .background(QrPlaceholderGrey, RoundedCornerShape(8.dp))
    )
}

private val sampleTicket = TicketDetailsUi(
    code = "A1B2C3D4E5F60718",
    eventTitle = "Freshers' Welcome Fair",
    whenWhere = "Fri 15 Jan 2027, 09:00 · Main Hall",
    holderName = "Amina Juma",
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun TicketStaticPreview() {
    TicketContent(TicketUiState.Found(sampleTicket), onBack = {}, qr = { QrPlaceholder() })
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun TicketWithQrPreview() {
    TicketContent(TicketUiState.Found(sampleTicket), onBack = {})
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun TicketNotFoundPreview() {
    TicketContent(TicketUiState.NotFound, onBack = {})
}
