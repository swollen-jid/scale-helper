package com.jrozmus.scalehelper.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import com.jrozmus.scalehelper.music.FretNote
import com.jrozmus.scalehelper.music.NoteName
import com.jrozmus.scalehelper.music.Tuning
import com.jrozmus.scalehelper.music.inlayDotCount
import com.jrozmus.scalehelper.ui.theme.BoardColors
import com.jrozmus.scalehelper.ui.theme.DegreeColors

/** What to print inside each note marker. */
enum class LabelMode(val displayName: String) {
    NOTE("Notes"),
    DEGREE("Degrees"),
}

private object Metrics {
    val stringGap = 32.dp
    // Narrow enough that a whole playing position plus its neighbours fits on a phone screen
    // without scrolling, wide enough that a two-character note name still fits in the marker.
    val fretWidth = 46.dp
    val openColumnWidth = 40.dp
    val tuningColumnWidth = 28.dp
    val boardPaddingVertical = 14.dp
    val fretNumberRowHeight = 20.dp
    val nutWidth = 6.dp
}

/**
 * The neck, drawn left to right from the nut. Scrolls horizontally when the fret count
 * outruns the screen; [leftHanded] mirrors the whole thing including the fret numbers.
 */
@OptIn(ExperimentalTextApi::class)
@Composable
fun FretboardView(
    notes: List<FretNote>,
    tuning: Tuning,
    fretCount: Int,
    labelMode: LabelMode,
    leftHanded: Boolean,
    boardColors: BoardColors,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()

    // The nut is the natural place to start reading from, and left-handed mode puts it on the
    // right-hand end of the board, so park the scroll there instead of at the high frets.
    LaunchedEffect(leftHanded, fretCount, tuning.id) {
        val target = if (leftHanded) {
            snapshotFlow { scrollState.maxValue }.first { it != Int.MAX_VALUE }
        } else {
            0
        }
        scrollState.scrollTo(target)
    }

    val stringCount = tuning.stringCount
    val boardHeight = Metrics.stringGap * (stringCount - 1) + Metrics.boardPaddingVertical * 2
    val totalHeight = boardHeight + Metrics.fretNumberRowHeight
    val totalWidth = Metrics.tuningColumnWidth + Metrics.openColumnWidth +
        Metrics.fretWidth * fretCount

    // Grouped so the draw pass is a lookup rather than a scan of the whole list per cell.
    val notesByCell = remember(notes) {
        notes.associateBy { it.stringIndex * 1_000 + it.fret }
    }

    Box(modifier = modifier.horizontalScroll(scrollState)) {
        Canvas(modifier = Modifier.size(width = totalWidth, height = totalHeight)) {
            val geometry = BoardGeometry(
                drawScope = this,
                stringCount = stringCount,
                fretCount = fretCount,
                leftHanded = leftHanded,
            )

            drawNeck(geometry, boardColors)
            drawInlays(geometry, boardColors)
            drawFrets(geometry, boardColors)
            drawStrings(geometry, boardColors, stringCount)
            drawTuningLabels(geometry, textMeasurer, tuning, boardColors)
            drawFretNumbers(geometry, textMeasurer, fretCount, boardColors)

            for (stringIndex in 0 until stringCount) {
                for (fret in 0..fretCount) {
                    val note = notesByCell[stringIndex * 1_000 + fret] ?: continue
                    drawNoteMarker(geometry, textMeasurer, note, labelMode)
                }
            }
        }
    }
}

/**
 * Converts (string, fret) into pixels. The lowest-pitched string is index 0 and is drawn at the
 * bottom, matching how a guitar looks when you glance down at it.
 */
private class BoardGeometry(
    drawScope: DrawScope,
    val stringCount: Int,
    val fretCount: Int,
    val leftHanded: Boolean,
) {
    val canvasWidth = drawScope.size.width
    val stringGap = with(drawScope) { Metrics.stringGap.toPx() }
    val fretWidth = with(drawScope) { Metrics.fretWidth.toPx() }
    val openColumnWidth = with(drawScope) { Metrics.openColumnWidth.toPx() }
    val tuningColumnWidth = with(drawScope) { Metrics.tuningColumnWidth.toPx() }
    val verticalPadding = with(drawScope) { Metrics.boardPaddingVertical.toPx() }
    val fretNumberRowHeight = with(drawScope) { Metrics.fretNumberRowHeight.toPx() }
    val nutWidth = with(drawScope) { Metrics.nutWidth.toPx() }

    val boardHeight = stringGap * (stringCount - 1) + verticalPadding * 2

    /** Left edge of the wood, in unmirrored coordinates. */
    val neckStart = tuningColumnWidth + openColumnWidth

    val markerRadius = minOf(stringGap, fretWidth) * 0.37f

    /** Mirrors an x coordinate for left-handed players. */
    fun mirror(x: Float): Float = if (leftHanded) canvasWidth - x else x

    fun stringY(stringIndex: Int): Float {
        // index 0 is the lowest string, drawn last (bottom).
        val fromTop = stringCount - 1 - stringIndex
        return verticalPadding + fromTop * stringGap
    }

    /** Centre of the fret's playing area; fret 0 sits in the open-string column before the nut. */
    fun fretCenterX(fret: Int): Float = if (fret == 0) {
        mirror(tuningColumnWidth + openColumnWidth / 2f)
    } else {
        mirror(neckStart + (fret - 0.5f) * fretWidth)
    }

    /** The wire at the far end of [fret]. */
    fun fretLineX(fret: Int): Float = mirror(neckStart + fret * fretWidth)
}

private fun DrawScope.drawNeck(g: BoardGeometry, colors: BoardColors) {
    val left = minOf(g.mirror(g.neckStart), g.mirror(g.neckStart + g.fretWidth * g.fretCount))
    drawRect(
        color = colors.wood,
        topLeft = Offset(left, 0f),
        size = Size(g.fretWidth * g.fretCount, g.boardHeight),
    )
}

private fun DrawScope.drawInlays(g: BoardGeometry, colors: BoardColors) {
    for (fret in 1..g.fretCount) {
        val dots = inlayDotCount(fret)
        if (dots == 0) continue
        val x = g.fretCenterX(fret)
        val centerY = g.boardHeight / 2f
        val radius = g.stringGap * 0.26f
        if (dots == 1) {
            drawCircle(colors.inlay, radius, Offset(x, centerY))
        } else {
            val spread = g.stringGap * 0.95f
            drawCircle(colors.inlay, radius, Offset(x, centerY - spread))
            drawCircle(colors.inlay, radius, Offset(x, centerY + spread))
        }
    }
}

private fun DrawScope.drawFrets(g: BoardGeometry, colors: BoardColors) {
    for (fret in 1..g.fretCount) {
        val x = g.fretLineX(fret)
        drawLine(colors.fret, Offset(x, 0f), Offset(x, g.boardHeight), strokeWidth = 2.5f)
    }
    // The nut, thicker and lighter than the frets.
    val nutX = g.fretLineX(0)
    drawLine(colors.nut, Offset(nutX, 0f), Offset(nutX, g.boardHeight), strokeWidth = g.nutWidth)
}

private fun DrawScope.drawStrings(g: BoardGeometry, colors: BoardColors, stringCount: Int) {
    // Run the strings back past the nut so the open-string markers read as being on a string
    // rather than floating next to the neck.
    val boardLeft = g.mirror(g.tuningColumnWidth)
    val boardRight = g.fretLineX(g.fretCount)
    for (stringIndex in 0 until stringCount) {
        val y = g.stringY(stringIndex)
        // Lower strings are visibly fatter, which helps you find your place at a glance.
        val thickness = 1.2f + 2.4f * (stringCount - 1 - stringIndex) / (stringCount - 1).coerceAtLeast(1)
        drawLine(colors.string, Offset(boardLeft, y), Offset(boardRight, y), strokeWidth = thickness)
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawTuningLabels(
    g: BoardGeometry,
    textMeasurer: TextMeasurer,
    tuning: Tuning,
    colors: BoardColors,
) {
    val style = TextStyle(color = colors.fretNumber, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    for (stringIndex in tuning.strings.indices) {
        val label = tuning.strings[stringIndex].toString()
        drawCenteredText(
            textMeasurer = textMeasurer,
            text = label,
            center = Offset(g.mirror(g.tuningColumnWidth / 2f), g.stringY(stringIndex)),
            style = style,
        )
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawFretNumbers(
    g: BoardGeometry,
    textMeasurer: TextMeasurer,
    fretCount: Int,
    colors: BoardColors,
) {
    val y = g.boardHeight + g.fretNumberRowHeight / 2f
    val style = TextStyle(color = colors.fretNumber, fontSize = 11.sp)
    for (fret in 0..fretCount) {
        if (fret != 0 && inlayDotCount(fret) == 0) continue
        drawCenteredText(
            textMeasurer = textMeasurer,
            text = fret.toString(),
            center = Offset(g.fretCenterX(fret), y),
            style = style,
        )
    }
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawNoteMarker(
    g: BoardGeometry,
    textMeasurer: TextMeasurer,
    note: FretNote,
    labelMode: LabelMode,
) {
    val fill = DegreeColors.forRole(note.role)
    val center = Offset(g.fretCenterX(note.fret), g.stringY(note.stringIndex))

    drawCircle(Color(0x59000000), g.markerRadius + 1.5f, center.copy(y = center.y + 1.5f))
    drawCircle(fill, g.markerRadius, center)

    val text = when (labelMode) {
        LabelMode.NOTE -> note.note.toString()
        LabelMode.DEGREE -> note.degree.label
    }
    drawCenteredText(
        textMeasurer = textMeasurer,
        text = text,
        center = center,
        style = TextStyle(
            color = DegreeColors.contentFor(fill),
            fontSize = if (text.length > 2) 10.sp else 12.sp,
            fontWeight = FontWeight.Bold,
        ),
    )
}

@OptIn(ExperimentalTextApi::class)
private fun DrawScope.drawCenteredText(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    style: TextStyle,
) {
    val measured = textMeasurer.measure(text, style)
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(
            center.x - measured.size.width / 2f,
            center.y - measured.size.height / 2f,
        ),
    )
}

/** A small filled dot used by the legend, so it reads as the same object as the board markers. */
@Composable
fun DegreeSwatch(color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(size)) {
        drawCircle(color, this.size.minDimension / 2f)
    }
}
