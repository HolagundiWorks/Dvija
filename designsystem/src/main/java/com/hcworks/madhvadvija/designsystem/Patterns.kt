package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath

// Surface patterns: the only place where clip, shadow, translucency and arcs are drawn. Components use these.

/**
 * A circle split into equal horizontal bands, one per colour in [segments], top to bottom. Hairlines separate the
 * bands and [track] outlines the circle. Used for one day's Sandhya periods: the top band is Pratah, then Madhyahna,
 * then Sayam.
 */
@Composable
fun SegmentedRing(segments: List<Color>, track: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val band = size.height / segments.size
        val disc = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset.Zero, size)) }
        clipPath(disc) {
            segments.forEachIndexed { index, colour ->
                drawRect(
                    color = colour,
                    topLeft = Offset(0f, index * band),
                    size = androidx.compose.ui.geometry.Size(size.width, band),
                )
            }
        }
        for (index in 1 until segments.size) {
            drawLine(
                color = track,
                start = Offset(0f, index * band),
                end = Offset(size.width, index * band),
                strokeWidth = Border.Hairline.toPx(),
            )
        }
        drawCircle(color = track, style = Stroke(width = Border.Hairline.toPx()))
    }
}

/**
 * A floating, translucent surface (glass): rounded, with a hairline outline and a soft shadow. The colour shows
 * through by [Glass.Alpha]. Blur of the content behind is not applied (it needs API 31 and a backdrop).
 */
fun Modifier.glassSurface(color: Color, outline: Color): Modifier = this
    .shadow(Elevation.Dock, Radius.Shape)
    .clip(Radius.Shape)
    .background(color.copy(alpha = Glass.Alpha))
    .border(Border.Hairline, outline, Radius.Shape)

/** The fill of a selected item inside a surface. */
fun Modifier.selectedFill(color: Color): Modifier = this
    .clip(Radius.Shape)
    .background(color)
