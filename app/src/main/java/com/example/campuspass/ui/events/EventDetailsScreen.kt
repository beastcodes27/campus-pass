package com.example.campuspass.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campuspass.R
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.login.AuthColors

/**
 * Receives only the event id. The real screen will load the event itself
 * (e.g. GET event.php?id=…) so the data is always fresh and survives process death.
 */
@Composable
fun EventDetailsScreen(eventId: Int, onBack: () -> Unit) {
    StatusBarIcons(darkIcons = true)
    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .statusBarsPadding()
    ) {
        TextButton(onClick = onBack, modifier = Modifier.padding(start = 8.dp, top = 8.dp)) {
            Text(stringResource(R.string.details_back), color = AuthColors.Blue, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.details_placeholder, eventId),
                color = AuthColors.Ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
