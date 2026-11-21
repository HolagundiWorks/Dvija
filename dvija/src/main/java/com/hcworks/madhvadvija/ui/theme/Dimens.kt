package com.hcworks.madhvadvija.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * The one scale for icons, touch targets and corners. Use these values; do not add new sizes.
 * - IconInline (20 dp): pictograms beside text (titles, chips, rows, state icons).
 * - IconAction (24 dp): icons inside buttons, navigation bars and item actions.
 * - TouchTarget (48 dp): the smallest tappable area.
 * - Corner (8 dp): every button, card, field, dialog and chip.
 */
object Dimens {
    val IconInline = 20.dp
    val IconAction = 24.dp
    val TouchTarget = 48.dp
    val Corner = 8.dp
    val CornerShape = RoundedCornerShape(8.dp)
}
