package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SanctuaryTeal,
    onPrimary = Color.White,
    primaryContainer = SanctuaryTealContainer,
    onPrimaryContainer = OnSanctuaryTealContainer,
    secondary = BurnishedGold,
    onSecondary = Color.White,
    secondaryContainer = BurnishedGoldContainer,
    onSecondaryContainer = OnBurnishedGoldContainer,
    tertiary = SlateIndigo,
    onTertiary = Color.White,
    tertiaryContainer = SlateIndigoContainer,
    onTertiaryContainer = OnSlateIndigoContainer,
    background = WarmAlabaster,
    onBackground = DeepInk,
    surface = WarmCardSurface,
    onSurface = DeepInk,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedStone,
    outline = SoftOutline,
    error = SosCoral,
    onError = Color.White,
    errorContainer = SosCoralContainer,
    onErrorContainer = Color(0xFF5F1414)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = OnDarkPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = OnDarkPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = OnDarkSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = OnDarkSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF0D2042),
    tertiaryContainer = Color(0xFF233659),
    onTertiaryContainer = Color(0xFFDCE4F5),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFF28B82),
    onError = Color(0xFF530F0F),
    errorContainer = Color(0xFF6B1E1E),
    onErrorContainer = Color(0xFFFCE4E4)
)

val SteadfastShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SteadfastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SteadfastTypography,
        shapes = SteadfastShapes,
        content = content
    )
}
