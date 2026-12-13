package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RingBookerDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = ChampionshipGoldDark,
    primaryContainer = ChampionshipGoldContainer,
    onPrimaryContainer = ChampionshipGold,
    secondary = RingCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = RingCrimsonContainer,
    onSecondaryContainer = RingCrimsonLight,
    tertiary = FaceCyan,
    onTertiary = ArenaObsidian,
    tertiaryContainer = FaceCyanContainer,
    onTertiaryContainer = FaceCyan,
    background = ArenaObsidian,
    onBackground = TextPrimary,
    surface = ArenaSlate,
    onSurface = TextPrimary,
    surfaceVariant = ArenaCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ArenaObsidian,
    surfaceContainerLow = ArenaSlate,
    surfaceContainer = ArenaCard,
    surfaceContainerHigh = ArenaElevated,
    surfaceContainerHighest = Color(0xFF283047),
    outline = ArenaOutline,
    outlineVariant = Color(0xFF242B3E),
    error = RingCrimsonLight,
    onError = ArenaObsidian,
    errorContainer = RingCrimsonContainer,
    onErrorContainer = RingCrimsonLight
)

private val RingBookerShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RingBookerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RingBookerDarkColorScheme,
        typography = RingBookerTypography,
        shapes = RingBookerShapes,
        content = content
    )
}
