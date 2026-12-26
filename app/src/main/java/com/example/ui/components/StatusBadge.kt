package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier,
    isLarge: Boolean = false
) {
    val (bgColor, textColor, borderColor, iconSymbol, labelText) = when (status.uppercase()) {
        "OK" -> Quintuple(StatusOkBg, StatusOkGreen, StatusOkGreen.copy(alpha = 0.5f), "🟢 ✓", "OK")
        "WARNING", "ATTENZIONE" -> Quintuple(StatusWarningBg, StatusWarningYellow, StatusWarningYellow.copy(alpha = 0.5f), "🟡 !", "Attenzione")
        else -> Quintuple(StatusAlertBg, StatusAlertRed, StatusAlertRed.copy(alpha = 0.5f), "🔴 ✕", "Problema")
    }

    Row(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(if (isLarge) 12.dp else 8.dp))
            .border(1.dp, borderColor, RoundedCornerShape(if (isLarge) 12.dp else 8.dp))
            .padding(
                horizontal = if (isLarge) 12.dp else 8.dp,
                vertical = if (isLarge) 6.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = iconSymbol,
            fontSize = if (isLarge) 14.sp else 12.sp
        )
        Text(
            text = labelText,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = if (isLarge) 15.sp else 13.sp
        )
    }
}

private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
