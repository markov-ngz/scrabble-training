package scrabble.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/** Light color scheme mapping the design palette onto Material 3 roles. */
private val ScrabbleLightColorScheme =
    lightColorScheme(
        primary = ScrabblePalette.deepForestGreen,
        onPrimary = ScrabblePalette.warmOffWhite,
        secondary = ScrabblePalette.mutedGreen,
        onSecondary = ScrabblePalette.darkCharcoal,
        secondaryContainer = ScrabblePalette.lightSage,
        onSecondaryContainer = ScrabblePalette.darkCharcoal,
        background = ScrabblePalette.warmOffWhite,
        onBackground = ScrabblePalette.darkCharcoal,
        surface = ScrabblePalette.warmOffWhite,
        onSurface = ScrabblePalette.darkCharcoal,
        surfaceVariant = ScrabblePalette.lightSage,
        onSurfaceVariant = ScrabblePalette.grey,
        outline = ScrabblePalette.mutedGreen,
    )

/** Shape scale applied to cards, inputs and buttons. */
private val ScrabbleShapes =
    Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
    )

/** Application theme applying the Scrabble palette, typography and shapes. */
@Composable
fun ScrabbleTrainingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ScrabbleLightColorScheme,
        typography = ScrabbleTypography,
        shapes = ScrabbleShapes,
        content = content,
    )
}
