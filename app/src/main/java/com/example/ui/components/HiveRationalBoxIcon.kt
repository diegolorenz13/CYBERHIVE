package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun HiveRationalBoxIcon(
    colorHex: String,
    status: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 80.dp
) {
    val bodyCustomColor = try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        CyberTealPrimary
    }

    val statusDotColor = when (status.uppercase()) {
        "OK" -> StatusOkGreen
        "WARNING", "ATTENZIONE" -> StatusWarningYellow
        else -> StatusAlertRed
    }

    Box(modifier = modifier.size(sizeDp)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // 1. Wood Roof (Tetto in lamiera zincata / legno a spiovente)
            val roofPath = Path().apply {
                moveTo(w * 0.10f, h * 0.22f)
                lineTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.90f, h * 0.22f)
                lineTo(w * 0.85f, h * 0.28f)
                lineTo(w * 0.15f, h * 0.28f)
                close()
            }
            drawPath(roofPath, color = HiveWoodRoof)
            drawPath(roofPath, color = Color(0xFF451A03), style = Stroke(width = 2f))

            // 2. Coprifavo / Tettuccio rimovibile
            drawRoundRect(
                color = HiveWoodBody,
                topLeft = Offset(w * 0.18f, h * 0.26f),
                size = Size(w * 0.64f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // 3. Melario Super Box (Corpo superiore opzionale con colore personalizzato)
            drawRoundRect(
                color = bodyCustomColor.copy(alpha = 0.9f),
                topLeft = Offset(w * 0.20f, h * 0.35f),
                size = Size(w * 0.60f, h * 0.18f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Melario wood line handle
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.2f),
                topLeft = Offset(w * 0.38f, h * 0.41f),
                size = Size(w * 0.24f, h * 0.04f),
                cornerRadius = CornerRadius(2f, 2f)
            )

            // 4. Nido Brood Box (Corpo nido principale)
            drawRoundRect(
                color = bodyCustomColor,
                topLeft = Offset(w * 0.18f, h * 0.54f),
                size = Size(w * 0.64f, h * 0.28f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Nido handle grip
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.36f, h * 0.63f),
                size = Size(w * 0.28f, h * 0.05f),
                cornerRadius = CornerRadius(3f, 3f)
            )

            // 5. Predellino di volo & Ingresso api (Landing board + Entrance)
            // Fondo antivarroa / base
            drawRoundRect(
                color = HiveWoodEntry,
                topLeft = Offset(w * 0.12f, h * 0.82f),
                size = Size(w * 0.76f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Ingresso / feritoia fessura api
            drawRoundRect(
                color = Color(0xFF1C1917),
                topLeft = Offset(w * 0.26f, h * 0.77f),
                size = Size(w * 0.48f, h * 0.05f),
                cornerRadius = CornerRadius(2f, 2f)
            )

            // Piedini arnia
            drawRect(
                color = Color(0xFF451A03),
                topLeft = Offset(w * 0.18f, h * 0.89f),
                size = Size(w * 0.10f, h * 0.07f)
            )
            drawRect(
                color = Color(0xFF451A03),
                topLeft = Offset(w * 0.72f, h * 0.89f),
                size = Size(w * 0.10f, h * 0.07f)
            )

            // 6. Status Dot Beacon (Top-Left Badge)
            drawCircle(
                color = Color.White,
                radius = w * 0.09f,
                center = Offset(w * 0.20f, h * 0.24f)
            )
            drawCircle(
                color = statusDotColor,
                radius = w * 0.07f,
                center = Offset(w * 0.20f, h * 0.24f)
            )
        }
    }
}
