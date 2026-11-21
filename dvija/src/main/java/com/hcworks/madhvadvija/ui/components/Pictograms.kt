package com.hcworks.madhvadvija.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.AlertKind
import com.hcworks.madhvadvija.designsystem.CarbonAlert
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.RitualPeriod

/** The pictogram for a ritual period: sunrise for Pratah, sun for Madhyahna, evening for Sayam. */
fun periodPictogram(period: RitualPeriod): Int = when (period) {
    RitualPeriod.PRATAH -> R.drawable.ic_wb_twilight
    RitualPeriod.MADHYAHNA -> R.drawable.ic_wb_sunny
    RitualPeriod.SAYAM -> R.drawable.ic_nights_stay
    RitualPeriod.RATRI -> R.drawable.ic_nightlight
    RitualPeriod.ANYTIME -> R.drawable.ic_schedule
}

/** The pictogram for each state. Every state has an icon; its word is the accessible name. */
fun stateIcon(state: ActivityState): Int = when (state) {
    ActivityState.COMPLETED -> R.drawable.ic_check_circle
    ActivityState.PENDING -> R.drawable.ic_schedule
    ActivityState.NOT_APPLICABLE -> R.drawable.ic_block
    ActivityState.MISSED, ActivityState.SKIPPED -> R.drawable.ic_close
    ActivityState.EXCUSED -> R.drawable.ic_event_busy
    ActivityState.NOT_DUE -> R.drawable.ic_today
}

/**
 * The alert kind of a state, for the state chips' containers. Completed is success, pending and excused are warning.
 * Missed, skipped, N/A and upcoming have no alert and stay neutral grey.
 */
fun stateAlert(state: ActivityState): AlertKind? = when (state) {
    ActivityState.COMPLETED -> AlertKind.SUCCESS
    ActivityState.PENDING, ActivityState.EXCUSED -> AlertKind.WARNING
    else -> null
}

/**
 * The icon colour for a state (owner decision, 22 Nov 2026): Completed green, Pending yellow, Excused amber,
 * and Missed, Skipped, N/A, Upcoming or no record in [neutral] grey. Pictograms that show a state use this.
 * Pending uses the solid yellow, which is about 1.6:1 on white; it is a deliberate choice, not a contrast pass.
 */
fun stateTint(state: ActivityState?, neutral: Color): Color = when (state) {
    ActivityState.COMPLETED -> CarbonAlert.SuccessSolid
    ActivityState.PENDING -> CarbonAlert.WarningSolid
    ActivityState.EXCUSED -> CarbonAlert.WarningIcon
    else -> neutral
}

/** The word for a state. It is the accessible name of the state icon. */
fun stateLabelRes(state: ActivityState): Int = when (state) {
    ActivityState.COMPLETED -> R.string.state_completed
    ActivityState.MISSED, ActivityState.SKIPPED -> R.string.state_missed
    ActivityState.PENDING -> R.string.state_pending
    ActivityState.NOT_DUE -> R.string.state_not_due
    ActivityState.NOT_APPLICABLE -> R.string.state_not_applicable
    ActivityState.EXCUSED -> R.string.state_excused
}

/** A state as its pictogram, drawn in [tint]. The word is the accessible name, so screen readers say the state. */
@Composable
fun StateGlyph(state: ActivityState, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(stateIcon(state)),
        contentDescription = stringResource(stateLabelRes(state)),
        modifier = modifier.size(Size.IconInline),
        tint = tint,
    )
}
