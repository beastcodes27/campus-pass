package com.example.campuspass.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.campuspass.R
import com.example.campuspass.ui.login.AuthColors

enum class MainTab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    Events(R.string.tab_events, R.drawable.ic_nav_events),
    MyTickets(R.string.tab_my_tickets, R.drawable.ic_nav_tickets),
}

/** Bottom bar shared by the student's main screens. */
@Composable
fun MainBottomBar(selected: MainTab, onSelect: (MainTab) -> Unit) {
    NavigationBar(containerColor = Color.White) {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { if (tab != selected) onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label), fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AuthColors.Blue,
                    selectedTextColor = AuthColors.Blue,
                    indicatorColor = Color(0xFFE3E8FB),
                    unselectedIconColor = Color(0xFF7A8194),
                    unselectedTextColor = Color(0xFF7A8194),
                ),
            )
        }
    }
}
