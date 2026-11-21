package com.hcworks.madhvadvija.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

/**
 * Text with the font chosen by script: Baloo 2 for Latin, Noto for Kannada and Devanagari (see [ScriptFonts]).
 * All screen text goes through here, so script fallback is never skipped.
 */
@Composable
fun DvijaText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(fontFamily = ScriptFonts.familyFor(text)),
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
    )
}

