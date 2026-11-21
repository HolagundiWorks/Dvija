package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/** Every Material shape is the app's one radius. */
val DvijaShapes = Shapes(
    extraSmall = Radius.Shape,
    small = Radius.Shape,
    medium = Radius.Shape,
    large = Radius.Shape,
    extraLarge = Radius.Shape,
)

/** The one theme of the app: IBM Carbon, white. There is no dark theme and no theme switch. */
@Composable
fun MadhvaDvijaTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    remember(context) { ScriptFonts.init(context) }
    val typography = remember { dvijaTypography(ScriptFonts.latinFamily()) }
    MaterialTheme(
        colorScheme = CarbonLight,
        typography = typography,
        shapes = DvijaShapes,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            content()
        }
    }
}
