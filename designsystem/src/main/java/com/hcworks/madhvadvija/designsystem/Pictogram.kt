package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp

/** A pictogram. Pass a description only when the icon alone carries the meaning. Default size: IconAction. */
@Composable
fun Pictogram(
    icon: Int,
    size: Dp = Size.IconAction,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    description: String? = null,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = description,
        modifier = Modifier.size(size),
        tint = tint,
    )
}

/** A pictogram beside a section title. The icon is decorative: the title is what screen readers announce. */
@Composable
fun SectionTitle(icon: Int, title: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Pictogram(icon, size = Size.IconInline, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(Space.S8))
        DvijaText(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
