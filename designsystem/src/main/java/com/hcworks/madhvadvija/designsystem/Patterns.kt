package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

// Surface patterns: the only place where clip, shadow, translucency and arcs are drawn. Components use these.

/**
 * A circle in equal parts, one per colour in [segments], clockwise from the top. [track] is a hairline around it.
 * Used for one day's Sandhya periods: the first part is Pratah, then Madhyahna, then Sayam.
 */
@Composable
fun SegmentedRing(segments: List<Color>, track: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sweep = 360f / segments.size
        segments.forEachIndexed { index, colour ->
            drawArc(color = colour, startAngle = -90f + index * sweep, sweepAngle = sweep, useCenter = true)
        }
        // A hairline from the centre to the edge at each boundary, so equal parts read as parts.
        val radius = size.minDimension / 2f
        segments.indices.forEach { index ->
            val angle = Math.toRadians((-90.0 + index * sweep).toDouble())
            val edge = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
            drawLine(color = track, start = center, end = edge, strokeWidth = Border.Hairline.toPx())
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
