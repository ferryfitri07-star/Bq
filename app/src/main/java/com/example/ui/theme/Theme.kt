package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BaitulQuranLightScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = ObsidianBlack,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFE7ECE9),
    onSecondaryContainer = ObsidianBlack,
    tertiary = GoldAccent,
    onTertiary = ObsidianBlack,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = Color(0xFF2B2100),
    background = SoftMintSurface,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = SoftMintSurface,
    onSurfaceVariant = MutedText,
    outline = CardOutline,
    outlineVariant = Color(0xFFE8EEEC),
    error = StatusAlpaColor,
    onError = PureWhite
)

private val BaitulQuranDarkScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = OnEmeraldContainer,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = PureWhite,
    secondary = Color(0xFFE2E8E4),
    onSecondary = ObsidianBlack,
    background = Color(0xFF0E1411),
    onBackground = PureWhite,
    surface = Color(0xFF161E1A),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF1E2823),
    onSurfaceVariant = Color(0xFFB5C2BB),
    outline = Color(0xFF2E3A34),
    error = Color(0xFFF87171),
    onError = ObsidianBlack
)

val BaitulQuranShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BaitulQuranTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BaitulQuranDarkScheme else BaitulQuranLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BaitulQuranShapes,
        content = content
    )
}
