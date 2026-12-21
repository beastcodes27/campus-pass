package com.example.campuspass.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Rounded rectangle with a semicircle notch cut out of each side: a ticket stub. */
private object TicketShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val corner = with(density) { 6.dp.toPx() }
        val notch = size.height * 0.18f
        val body = Path().apply {
            addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(corner)))
        }
        val notches = Path().apply {
            addOval(Rect(Offset(0f, size.height / 2), notch))
            addOval(Rect(Offset(size.width, size.height / 2), notch))
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, body, notches))
    }
}

@Composable
fun TicketLogo(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFFFD23F),
    perforationColor: Color = Color(0xFF2340C8),
) {
    Box(
        modifier = modifier
            .size(width = 64.dp, height = 44.dp)
            .background(color, TicketShape),
        contentAlignment = Alignment.Center,
    ) {
        // Dashed perforation line down the middle.
        Canvas(
            Modifier
                .width(2.dp)
                .fillMaxHeight()
                .padding(vertical = 8.dp)
        ) {
            drawLine(
                color = perforationColor,
                start = Offset(size.width / 2, 0f),
                end = Offset(size.width / 2, size.height),
                strokeWidth = size.width,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
            )
        }
    }
}
