package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// Design tokens for Madhva Dvija. Every size, space, corner and border in the app comes from these objects.
// Do not add a value in app code: add a token here, document it in docs/design-system/DESIGN_SYSTEM.md, then use it.

/** Spacing scale in dp. Named by value. */
object Space {
    val S2 = 2.dp
    val S4 = 4.dp
    val S6 = 6.dp
    val S8 = 8.dp
    val S10 = 10.dp
    val S12 = 12.dp
    val S16 = 16.dp
    val S20 = 20.dp
    val S24 = 24.dp
    val S32 = 32.dp
}

/** Component sizes in dp. */
object Size {
    /** Pictograms beside text: section titles, period chips, row icons, state icons. */
    val IconInline = 20.dp
    /** Icons inside buttons, navigation bars and item actions. */
    val IconAction = 24.dp
    /** The smallest tappable area. */
    val TouchTarget = 48.dp
    /** Diameter of a day's ring in the weekly Sandhya overview (three equal parts). */
    val WeekRing = 40.dp
    /** Maximum width of text-heavy content on large screens. */
    val ContentMaxWidth = 720.dp
    /** Height of the floating dock. */
    val DockHeight = 64.dp
    /** Space the content keeps clear above the floating dock (dock height plus both margins). */
    val DockClearance = 96.dp
}

/** Corner radius. One radius for every container, button and field. */
object Radius {
    val Corner = 8.dp
    val Shape = RoundedCornerShape(8.dp)
}

/** Glass surfaces: the share of the surface colour that is opaque. The rest shows the content behind. */
object Glass {
    val Alpha = 0.9f
}

/** Shadow depths in dp. */
object Elevation {
    val Dock = 8.dp
}

/** Border widths in dp. */
object Border {
    val Hairline = 1.dp
    val Emphasis = 2.dp
}

/** Layout grid. Columns share a row with equal weight. */
object Grid {
    /** Equal share of a row (weight). */
    const val Equal = 1f
}

/** Text line limits. */
object Lines {
    /** One line only; longer text is cut rather than broken mid-word. */
    const val Single = 1
}
