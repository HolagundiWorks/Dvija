package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color

// Surface patterns: the only place where clip, shadow and translucency are written. Components use these.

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
