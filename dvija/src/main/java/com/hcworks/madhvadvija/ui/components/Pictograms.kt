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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.RitualPeriod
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

/** The pictogram for a ritual period: sunrise for Pratah, sun for Madhyahna, evening for Sayam. */
fun periodPictogram(period: RitualPeriod): Int = when (period) {
    RitualPeriod.PRATAH -> R.drawable.ic_wb_twilight
    RitualPeriod.MADHYAHNA -> R.drawable.ic_wb_sunny
    RitualPeriod.SAYAM -> R.drawable.ic_nights_stay
    RitualPeriod.RATRI -> R.drawable.ic_nightlight
    RitualPeriod.ANYTIME -> R.drawable.ic_schedule
}

/** The pictogram for a state that is shown as an icon, or null for states still shown as text. */
fun stateIcon(state: ActivityState): Int? = when (state) {
    ActivityState.COMPLETED -> R.drawable.ic_check_circle
    ActivityState.PENDING -> R.drawable.ic_schedule
    ActivityState.NOT_APPLICABLE -> R.drawable.ic_block
    else -> null
}

/** The word for a state. It is the text for states without an icon, and the description for those with one. */
fun stateLabelRes(state: ActivityState): Int = when (state) {
    ActivityState.COMPLETED -> R.string.state_completed
    ActivityState.MISSED, ActivityState.SKIPPED -> R.string.state_missed
    ActivityState.PENDING -> R.string.state_pending
    ActivityState.NOT_DUE -> R.string.state_not_due
    ActivityState.NOT_APPLICABLE -> R.string.state_not_applicable
    ActivityState.EXCUSED -> R.string.state_excused
}

/**
 * A state as a pictogram (Completed, Pending, N/A) or as its word (Missed, Excused, Upcoming). The word is always the
 * accessible name, so screen readers say the state either way.
 */
@Composable
fun StateGlyph(state: ActivityState, tint: Color, textStyle: TextStyle = MaterialTheme.typography.bodySmall, modifier: Modifier = Modifier) {
    val label = stringResource(stateLabelRes(state))
    val icon = stateIcon(state)
    if (icon != null) {
        Icon(
            painter = painterResource(icon),
            contentDescription = label,
            modifier = modifier.size(22.dp),
            tint = tint,
        )
    } else {
        DvijaText(label, style = textStyle, color = tint, modifier = modifier, textAlign = TextAlign.Center)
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
