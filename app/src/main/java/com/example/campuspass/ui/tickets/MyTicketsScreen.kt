package com.example.campuspass.ui.tickets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.campuspass.R
import com.example.campuspass.ui.common.MainBottomBar
import com.example.campuspass.ui.common.MainTab
import com.example.campuspass.ui.common.StatusBarIcons
import com.example.campuspass.ui.events.ScreenBackground
import com.example.campuspass.ui.login.AuthColors

/** Placeholder until tickets are built; it exists so the bottom bar has somewhere to go. */
@Composable
fun MyTicketsScreen(onTabSelected: (MainTab) -> Unit) {
    StatusBarIcons(darkIcons = true)
    Scaffold(
        containerColor = ScreenBackground,
        bottomBar = { MainBottomBar(selected = MainTab.MyTickets, onSelect = onTabSelected) },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.tab_my_tickets),
                color = AuthColors.Ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
