package com.jrozmus.scalehelper.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.jrozmus.scalehelper.music.DegreeRole

private val Indigo = Color(0xFF5B6CFF)
private val IndigoDark = Color(0xFF9AA4FF)

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    secondary = Color(0xFF4E5A7E),
    background = Color(0xFFF7F7FA),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE6E7EE),
)

private val DarkColors = darkColorScheme(
    primary = IndigoDark,
    onPrimary = Color(0xFF13183A),
    secondary = Color(0xFFBCC4E0),
    background = Color(0xFF101014),
    surface = Color(0xFF191920),
    surfaceVariant = Color(0xFF2A2A34),
)

/**
 * Colours for the degrees that matter. These are deliberately fixed rather than derived from the
 * Material scheme: the point of the fretboard is that the root is always the same red whatever
 * theme you are in, so the shapes stay recognisable between sessions.
 */
object DegreeColors {
    val root = Color(0xFFE23D4C)
    val third = Color(0xFFF0922B)
    val fifth = Color(0xFF2E8FEA)
    val seventh = Color(0xFF9A5CF0)
    val other = Color(0xFF78808F)

    fun forRole(role: DegreeRole): Color = when (role) {
        DegreeRole.ROOT -> root
        DegreeRole.THIRD -> third
        DegreeRole.FIFTH -> fifth
        DegreeRole.SEVENTH -> seventh
        DegreeRole.OTHER -> other
    }

    /** Black or white, whichever stays readable on [background]. */
    fun contentFor(background: Color): Color =
        if (background.luminance() > 0.52f) Color(0xFF14161A) else Color.White

    private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
}

/** Colours of the neck itself, which shift with the theme so the board does not glare at night. */
data class BoardColors(
    val wood: Color,
    val fret: Color,
    val nut: Color,
    val string: Color,
    val inlay: Color,
    val fretNumber: Color,
    val mutedNote: Color,
)

val LightBoardColors = BoardColors(
    wood = Color(0xFF3B2A21),
    fret = Color(0xFF9C9C9C),
    nut = Color(0xFFEDE6DA),
    string = Color(0xFFCBB89A),
    inlay = Color(0x33FFFFFF),
    fretNumber = Color(0xFF5E5E68),
    mutedNote = Color(0x1AFFFFFF),
)

val DarkBoardColors = BoardColors(
    wood = Color(0xFF241A14),
    fret = Color(0xFF6E6E74),
    nut = Color(0xFFCFC6B8),
    string = Color(0xFF9D8C73),
    inlay = Color(0x26FFFFFF),
    fretNumber = Color(0xFF9A9AA4),
    mutedNote = Color(0x14FFFFFF),
)

@Composable
fun ScaleHelperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
