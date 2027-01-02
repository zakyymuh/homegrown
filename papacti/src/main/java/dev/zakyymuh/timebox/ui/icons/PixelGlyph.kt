package dev.zakyymuh.timebox.ui.icons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.core.location.Location
import dev.zakyymuh.timebox.ui.common.RoundButton
import dev.zakyymuh.timebox.ui.theme.Fresh
import kotlin.math.floor
import kotlin.math.round

/** The place's 8-bit icon: a house for Indoor, grass for the Farm. */
val Location.pixel: PixelIcon
    get() = when (this) {
        Location.INDOOR -> PixelIcon.INDOOR
        Location.FARM -> PixelIcon.FARM
    }

/**
 * One 8-bit icon in its own colours, about [size] square; decorative unless it has a
 * [description]. Every drawn pixel is the nearest whole number of screen pixels, so the art
 * stays crisp and centred, and may end a few screen pixels inside or outside [size].
 */
@Composable
fun PixelGlyph(icon: PixelIcon, modifier: Modifier = Modifier, size: Dp = 22.dp, description: String? = null) {
    Spacer(
        modifier
            .size(size)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .drawBehind {
                val cell = round(this.size.minDimension / PixelIcon.SIZE).coerceAtLeast(1f)
                val left = floor((this.size.width - cell * PixelIcon.SIZE) / 2)
                val top = floor((this.size.height - cell * PixelIcon.SIZE) / 2)
                icon.runs.forEach { run ->
                    drawRect(
                        color = Color(run.argb),
                        topLeft = Offset(left + run.x * cell, top + run.y * cell),
                        size = Size(run.length * cell, cell),
                    )
                }
            },
    )
}

/** A round button with one icon, the icon set's version of [RoundButton]. */
@Composable
fun IconButtonRound(
    icon: PixelIcon,
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    container: Color = Fresh.Card,
    size: Dp = 48.dp,
) {
    RoundButton(onClick = onClick, modifier = modifier, container = container, size = size, description = description) {
        PixelGlyph(icon, size = size * 0.54f)
    }
}

/** The symbols written in text, by :core's care levels and the shared Settings, as icons. */
private val symbols = mapOf(
    "☀️" to PixelIcon.LIGHT,
    "🪨" to PixelIcon.ROCK,
    "🌙" to PixelIcon.MOON,
    "📱" to PixelIcon.PHONE,
    "👤" to PixelIcon.ACCOUNT,
    "↪" to PixelIcon.LOG_OUT,
    "×" to PixelIcon.CLOSE,
)

/** Only the care levels: a cross's name keeps its own "×". */
private val careSymbols = symbols.filterKeys { it == "☀️" || it == "🪨" }

private val carePattern = Regex(careSymbols.keys.joinToString("|"))

/** One [symbol] as its icon, or as plain text when it has none. */
@Composable
fun PixelSymbol(symbol: String) {
    val icon = symbols[symbol]
    if (icon != null) {
        PixelGlyph(icon)
    } else {
        Text(symbol, style = MaterialTheme.typography.titleMedium, color = Fresh.Ink)
    }
}

/** Text whose suns and rocks are drawn as 8-bit icons, a little larger than the letters. */
@Composable
fun PixelText(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Fresh.Ink, maxLines: Int = Int.MAX_VALUE) {
    val side = (style.fontSize.value * 1.3f).sp
    val sideDp = with(LocalDensity.current) { side.toDp() }
    Text(
        text = buildAnnotatedString {
            var from = 0
            carePattern.findAll(text).forEach { found ->
                append(text.substring(from, found.range.first))
                appendInlineContent(found.value, found.value)
                from = found.range.last + 1
            }
            append(text.substring(from))
        },
        inlineContent = careSymbols.mapValues { (_, icon) ->
            InlineTextContent(Placeholder(side, side, PlaceholderVerticalAlign.TextCenter)) { PixelGlyph(icon, size = sideDp) }
        },
        style = style,
        color = color,
        maxLines = maxLines,
        modifier = modifier,
    )
}
