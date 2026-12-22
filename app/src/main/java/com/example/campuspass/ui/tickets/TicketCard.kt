package com.example.campuspass.ui.tickets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campuspass.R
import com.example.campuspass.ui.events.SubtleInk
import com.example.campuspass.ui.login.AuthColors

/** What a ticket card shows, already formatted. */
data class TicketUi(
    val code: String,
    val day: String,      // "8"
    val month: String,    // "JAN"
    val title: String,
    val subtitle: String, // "Fri 09:00 · Main Hall"
)

private val Perforation = Color(0xFFD5D9E6)

@Composable
fun TicketCard(ticket: TicketUi, onShowQr: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onShowQr,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        // IntrinsicSize.Min lets the strip and the dashed line stretch to the card's height.
        Row(Modifier.height(IntrinsicSize.Min)) {
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .fillMaxHeight()
                    .background(AuthColors.Yellow)
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(ticket.day, color = AuthColors.Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                Text(ticket.month, color = AuthColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            }

            Canvas(
                Modifier
                    .padding(start = 14.dp)
                    .width(2.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp)
            ) {
                drawLine(
                    color = Perforation,
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = size.width,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
            }

            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)
            ) {
                Text(
                    text = ticket.title,
                    color = AuthColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ticket.subtitle,
                    color = SubtleInk,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.tickets_show_qr),
                    color = AuthColors.Blue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

internal val sampleTickets = listOf(
    TicketUi("A1B2C3D4E5F60718", "8", "JAN", "Freshers' Welcome Fair", "Fri 09:00 · Main Hall"),
    TicketUi("0F1E2D3C4B5A6978", "13", "JAN", "Career Talk: Your First Tech Job", "Wed 14:30 · Lecture Theatre 2"),
)

@Preview(widthDp = 390, backgroundColor = 0xFFF3F5FB, showBackground = true)
@Composable
private fun TicketCardPreview() {
    TicketCard(sampleTickets[0], onShowQr = {}, modifier = Modifier.padding(16.dp))
}
