package com.example.campuspass.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campuspass.ui.login.AuthColors

/** What a card shows: already formatted, so the UI does no date work. */
data class EventUi(
    val id: Int,
    val day: String,      // "9"
    val month: String,    // "JAN"
    val title: String,
    val subtitle: String, // "Fri 09:00 · Main Hall"
)

internal val SubtleInk = Color(0xFF5B6275)

@Composable
fun EventCard(event: EventUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .size(width = 56.dp, height = 60.dp)
                    .background(AuthColors.Yellow, RoundedCornerShape(12.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(event.day, color = AuthColors.Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                Text(event.month, color = AuthColors.Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    color = AuthColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = event.subtitle,
                    color = SubtleInk,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

internal val sampleEvents = listOf(
    EventUi(1, "9", "JAN", "Freshers' Welcome Fair", "Fri 09:00 · Main Hall"),
    EventUi(2, "14", "JAN", "Career Talk: Getting Your First Tech Job", "Wed 14:30 · Lecture Theatre 2"),
    EventUi(3, "21", "JAN", "Campus Cup Football Final", "Wed 16:00 · Sports Ground"),
)

@Preview(widthDp = 390, backgroundColor = 0xFFF3F5FB, showBackground = true)
@Composable
private fun EventCardPreview() {
    EventCard(sampleEvents[0], onClick = {}, modifier = Modifier.padding(16.dp))
}
