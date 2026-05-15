package com.pradeep.jeevabindu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = HealthBlue,
    onPrimary = Color.White,
    secondary = HealthBlueDark,
    tertiary = ReadyGreen,
    error = EmergencyRed,
    background = SurfaceSoft,
    surface = Color.White
)

@Composable
fun JeevaBinduTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
