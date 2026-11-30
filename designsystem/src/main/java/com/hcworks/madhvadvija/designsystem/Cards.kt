package com.hcworks.madhvadvija.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/**
 * The app's section card: surfaceContainer, 8 dp corner, hairline outline, 16 dp padding, and a title (with a
 * pictogram when [icon] is given). Used by the dashboard, Nityanushthana, Pathana and Resources screens.
 */
@Composable
fun DvijaCard(
    title: Int,
    modifier: Modifier = Modifier.fillMaxWidth(),
    icon: Int? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = Radius.Shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(Border.Hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Space.S16)) {
            if (icon != null) {
                SectionTitle(icon, title)
            } else {
                DvijaText(stringResource(title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(Space.S10))
            content()
        }
    }
}

/**
 * [DvijaCard] with a text title (for content whose titles come from data, such as guide steps), an optional
 * [subtitle] under it, and no pictogram.
 */
@Composable
fun DvijaTextCard(
    title: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = Radius.Shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(Border.Hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Space.S16)) {
            DvijaText(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                DvijaText(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(Space.S10))
            content()
        }
    }
}
