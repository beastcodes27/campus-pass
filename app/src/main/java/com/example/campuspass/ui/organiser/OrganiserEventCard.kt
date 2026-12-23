package com.example.campuspass.ui.organiser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campuspass.R
import com.example.campuspass.ui.events.SubtleInk
import com.example.campuspass.ui.login.AuthColors

/** What an organiser's event card shows, already formatted. */
data class OrganiserEventUi(
    val id: Int,
    val title: String,
    val subtitle: String, // "Fri 15 Jan 09:00 · Main Hall"
    val issued: Int,
    val scanned: Int,
) {
    /** 0f..1f for the progress bar; 0 when nothing has been issued yet. */
    val scannedFraction: Float
        get() = if (issued <= 0) 0f else (scanned.toFloat() / issued).coerceIn(0f, 1f)
}

private val ProgressTrack = Color(0xFFE3E8FB)

@Composable
fun OrganiserEventCard(event: OrganiserEventUi, onScan: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = event.title,
                color = AuthColors.Ink,
                fontSize = 17.sp,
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

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Stat(value = event.issued, label = stringResource(R.string.organiser_issued))
                Spacer(Modifier.width(28.dp))
                Stat(value = event.scanned, label = stringResource(R.string.organiser_scanned))
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onScan,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AuthColors.Blue, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    modifier = Modifier.height(46.dp),
                ) {
                    Icon(painterResource(R.drawable.ic_qr_scan), contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.organiser_scan), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(14.dp))

            val progressDescription = stringResource(R.string.organiser_progress, event.scanned, event.issued)
            LinearProgressIndicator(
                progress = { event.scannedFraction },
                color = AuthColors.Blue,
                trackColor = ProgressTrack,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .semantics { contentDescription = progressDescription },
            )
        }
    }
}

@Composable
private fun Stat(value: Int, label: String) {
    Column {
        Text(value.toString(), color = AuthColors.Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
        Text(label, color = SubtleInk, fontSize = 13.sp)
    }
}

internal val sampleOrganiserEvents = listOf(
    OrganiserEventUi(1, "Freshers' Welcome Fair", "Fri 15 Jan 09:00 · Main Hall", issued = 240, scanned = 96),
    OrganiserEventUi(2, "Career Talk: Your First Tech Job", "Wed 20 Jan 14:30 · Lecture Theatre 2", issued = 80, scanned = 0),
    OrganiserEventUi(3, "Campus Cup Football Final", "Sat 23 Jan 16:00 · Sports Ground", issued = 0, scanned = 0),
)

@Preview(widthDp = 390, backgroundColor = 0xFFF3F5FB, showBackground = true)
@Composable
private fun OrganiserEventCardPreview() {
    OrganiserEventCard(sampleOrganiserEvents[0], onScan = {}, modifier = Modifier.padding(16.dp))
}
