package com.example.campuspass.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.campuspass.ui.common.StatusBarIcons

/** Stand-in until the real Events / Organiser home / Register screens exist. */
@Composable
fun PlaceholderScreen(@StringRes title: Int) {
    StatusBarIcons(darkIcons = false)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2340C8)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(title),
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
