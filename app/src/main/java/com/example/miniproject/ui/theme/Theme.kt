package com.example.miniproject.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueBackground,
    onPrimaryContainer = RoyalBlueDark,
    secondary = RoyalBlueDark,
    onSecondary = Color.White,
    tertiary = SunnyYellow,
    onTertiary = OnSunnyYellow,
    background = BackgroundLight,
    onBackground = Color(0xFF1E293B),
    surface = SurfaceWhite,
    onSurface = Color(0xFF1E293B),
    outline = CardBorderGrey,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569)
)

@Composable
fun SunnyHotelTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MiniProjectTheme(
    content: @Composable () -> Unit
) {
    SunnyHotelTheme(content = content)
}
