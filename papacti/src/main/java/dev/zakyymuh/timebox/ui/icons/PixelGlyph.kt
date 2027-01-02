package dev.zakyymuh.timebox.ui.icons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.zakyymuh.timebox.core.icons.PixelIcon
import dev.zakyymuh.timebox.core.location.Location
import kotlin.math.floor

/** The place's 8-bit icon: a house for Indoor, grass for the Farm. */
val Location.pixel: PixelIcon
    get() = when (this) {
        Location.INDOOR -> PixelIcon.INDOOR
        Location.FARM -> PixelIcon.FARM
    }

/**
 * One 8-bit icon in its own colours, at most [size] square; decorative unless it has a
 * [description]. Every drawn pixel is the same whole number of screen pixels, so the art
 * stays crisp, and what is left over is an even margin.
 */
@Composable
fun PixelGlyph(icon: PixelIcon, modifier: Modifier = Modifier, size: Dp = 32.dp, description: String? = null) {
    Spacer(
        modifier
            .size(size)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)
            .drawBehind {
                val cell = floor(this.size.minDimension / PixelIcon.SIZE).coerceAtLeast(1f)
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
