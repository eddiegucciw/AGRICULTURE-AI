package com.agricultureai.app.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Forest = Color(0xFF07140D)
val SurfaceGreen = Color(0xFF0D2116)
val ElevatedGreen = Color(0xFF143321)
val NeonGreen = Color(0xFF72F542)
val Gold = Color(0xFFFFC83D)
val PrimaryText = Color(0xFFF3F8F3)
val SecondaryText = Color(0xFFADC2B2)
val GreenBorder = Color(0xFF286B43)

@Composable
fun AgricultureTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NeonGreen, onPrimary = Forest, secondary = Gold,
            background = Forest, onBackground = PrimaryText,
            surface = SurfaceGreen, onSurface = PrimaryText,
            surfaceVariant = ElevatedGreen, onSurfaceVariant = SecondaryText,
            outline = GreenBorder
        ),
        content = content
    )
}
