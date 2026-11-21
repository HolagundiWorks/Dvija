package com.hcworks.madhvadvija.ui.components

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
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.ui.theme.DvijaText

/**
 * A pictogram beside a section title. The icon is decorative: the title is what screen readers announce.
 */
@Composable
fun SectionTitle(icon: Int, title: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Pictogram(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        DvijaText(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** A single pictogram. Pass a description only when the icon alone carries the meaning. */
@Composable
fun Pictogram(icon: Int, size: Dp = 24.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant, description: String? = null) {
    Icon(
        painter = painterResource(icon),
        contentDescription = description,
        modifier = Modifier.size(size),
        tint = tint,
    )
}
