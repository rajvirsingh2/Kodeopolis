package org.example.kodeopolis.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CyberpunkColors{
    val Background = Color(0xFF050505)
    val Surface = Color(0xFF121212)
    val Grid = Color(0xFF222222)

    val NeonBlue = Color(0xFF00F0FF)
    val NeonPink = Color(0xFFFF003C)
    val NeonGreen = Color(0xFF4AF626)
    val NeonGold = Color(0xFFF7D51D)

    val BuildingBlueTop = Color(0xFF2D5AF5)
    val BuildingBlueBot = Color(0xFF0B1842)

    val BuildingRedTop = Color(0xFFF52D5A)
    val BuildingRedBot = Color(0xFF420B18)

    val SelectionGlow = Color(0xFFFFFFFF)
}

private val DarkColorScheme = darkColorScheme(
    primary = CyberpunkColors.NeonBlue,
    secondary = CyberpunkColors.NeonPink,
    background = CyberpunkColors.Background,
    surface = CyberpunkColors.Surface
)

@Composable
fun KodeopolisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}