package com.example.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp

private const val SHRINK_STEP = 0.94f
private const val MIN_FONT_SP = 9f

/**
 * Text for places that can't grow, such as a tab or the inside of a circle.
 * Uses the size in [style], and only goes smaller when the text would be cut off
 * or a word would be split across lines.
 */
@Composable
fun FitText(
    text: String,
    style: TextStyle,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = 1
) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val fittedStyle = remember(text, style, maxWidth, maxLines, density, measurer) {
        val constraints = Constraints(maxWidth = with(density) { maxWidth.roundToPx() }.coerceAtLeast(0))
        var size = style.fontSize.value
        var candidate = style
        while (size > MIN_FONT_SP) {
            val layout = measurer.measure(
                text = text,
                style = candidate,
                softWrap = maxLines > 1,
                maxLines = maxLines,
                constraints = constraints
            )
            if (layout.fits(text)) break
            size = (size * SHRINK_STEP).coerceAtLeast(MIN_FONT_SP)
            candidate = style.copy(fontSize = size.sp)
        }
        candidate
    }
    Text(
        text = text,
        style = fittedStyle,
        color = color,
        textAlign = TextAlign.Center,
        softWrap = maxLines > 1,
        maxLines = maxLines,
        modifier = modifier.widthIn(max = maxWidth)
    )
}

private fun TextLayoutResult.fits(text: String): Boolean {
    if (hasVisualOverflow) return false
    return (0 until lineCount - 1).all { line ->
        val end = getLineEnd(line)
        end >= text.length || text[end].isWhitespace() || text[end - 1].isWhitespace()
    }
}
