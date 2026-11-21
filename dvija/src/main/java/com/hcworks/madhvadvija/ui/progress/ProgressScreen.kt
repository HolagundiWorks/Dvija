package com.hcworks.madhvadvija.ui.progress

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.designsystem.Size

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.ProgressRules
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.designsystem.FilledItemIcon
import com.hcworks.madhvadvija.designsystem.OutlinedItemIcon
import com.hcworks.madhvadvija.designsystem.Pictogram
import com.hcworks.madhvadvija.ui.components.StateGlyph
import com.hcworks.madhvadvija.ui.components.stateTint
import com.hcworks.madhvadvija.ui.components.periodPictogram
import com.hcworks.madhvadvija.designsystem.DvijaText
import java.text.SimpleDateFormat
import java.util.Locale

/** Progress (spec section 4): the last 30 days of Sandhyavandana, with corrections for past periods. */
@Composable
fun ProgressScreen(viewModel: ProgressViewModel) {
    val state by viewModel.state.collectAsState()
    if (!state.loaded) return

    Column(Modifier.fillMaxWidth().testTag("progress"), verticalArrangement = Arrangement.spacedBy(Space.S12)) {
        DvijaText(
            stringResource(R.string.progress_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!state.sandhyaEnabled) {
            DvijaText(stringResource(R.string.progress_not_tracked), style = MaterialTheme.typography.bodyLarge)
        } else {
            DvijaText(
                stringResource(R.string.progress_completed_days, state.completedDays, ProgressRules.WINDOW_DAYS),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("progress_summary"),
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
                items(state.days, key = { it.date }) { day ->
                    DayRow(
                        day = day,
                        today = state.today,
                        onToggle = { period -> viewModel.togglePeriod(day.date, period) },
                        onExcuse = { period, excused -> viewModel.setExcused(day.date, period, excused) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayRow(
    day: ProgressDay,
    today: String,
    onToggle: (RitualPeriod) -> Unit,
    onExcuse: (RitualPeriod, Boolean) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.shapes.small)
            .padding(Space.S12)
            .testTag("day_${day.date}"),
        verticalArrangement = Arrangement.spacedBy(Space.S8),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            DvijaText(formatDate(day.date), style = MaterialTheme.typography.titleSmall)
            StateGlyph(day.dayState, stateTint(day.dayState, MaterialTheme.colorScheme.onSurfaceVariant))
        }
        Row(Modifier.fillMaxWidth()) {
        DashboardLogic.SANDHYA_PERIODS.forEach { period ->
            val periodState = day.periods[period]
            val editable = ProgressRules.isEditable(day.date, today, periodState)
            PeriodCell(
                date = day.date,
                period = period,
                state = periodState,
                editable = editable,
                onToggle = { onToggle(period) },
                onExcuse = { excused -> onExcuse(period, excused) },
                modifier = Modifier.weight(Grid.Equal),
            )
        }
        }
    }
}

@Composable
private fun PeriodCell(
    date: String,
    period: RitualPeriod,
    state: ActivityState?,
    editable: Boolean,
    onToggle: () -> Unit,
    onExcuse: (Boolean) -> Unit,
    modifier: Modifier,
) {
    Column(modifier.padding(horizontal = Space.S6), horizontalAlignment = Alignment.CenterHorizontally) {
        Pictogram(periodPictogram(period), size = Size.IconInline, tint = stateTint(state, MaterialTheme.colorScheme.onSurfaceVariant))
        DvijaText(stringResource(periodRes(period)), style = MaterialTheme.typography.labelLarge)
        if (state == null) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodySmall)
        } else {
            StateGlyph(state, stateTint(state, MaterialTheme.colorScheme.onSurface))
        }
        if (editable) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.S8, Alignment.CenterHorizontally)) {
                if (state == ActivityState.COMPLETED) {
                    OutlinedItemIcon(
                        icon = R.drawable.ic_undo,
                        description = stringResource(R.string.action_undo),
                        onClick = onToggle,
                        testTag = "toggle_${date}_${period.name}",
                    )
                } else {
                    FilledItemIcon(
                        icon = R.drawable.ic_check,
                        description = stringResource(R.string.practice_mark_done),
                        onClick = onToggle,
                        testTag = "toggle_${date}_${period.name}",
                    )
                }
                if (ProgressRules.canExcuse(state) || state == ActivityState.EXCUSED) {
                    val excused = state == ActivityState.EXCUSED
                    OutlinedItemIcon(
                        icon = if (excused) R.drawable.ic_undo else R.drawable.ic_event_busy,
                        description = stringResource(if (excused) R.string.progress_remove_excuse else R.string.progress_excuse),
                        onClick = { onExcuse(!excused) },
                        testTag = "excuse_${date}_${period.name}",
                    )
                }
            }
        }
    }
}

private fun formatDate(date: String): String {
    val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) ?: return date
    return SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(parsed)
}

private fun periodRes(p: RitualPeriod): Int = when (p) {
    RitualPeriod.PRATAH -> R.string.period_pratah
    RitualPeriod.MADHYAHNA -> R.string.period_madhyahna
    RitualPeriod.SAYAM -> R.string.period_sayam
    RitualPeriod.RATRI -> R.string.period_ratri
    RitualPeriod.ANYTIME -> R.string.period_anytime
}

private fun stateRes(s: ActivityState): Int = when (s) {
    ActivityState.COMPLETED -> R.string.state_completed
    ActivityState.MISSED, ActivityState.SKIPPED -> R.string.state_missed
    ActivityState.PENDING -> R.string.state_pending
    ActivityState.NOT_DUE -> R.string.state_not_due
    ActivityState.NOT_APPLICABLE -> R.string.state_not_applicable
    ActivityState.EXCUSED -> R.string.state_excused
}

private fun stateLabelRes(s: ActivityState?): Int = if (s == null) R.string.dashboard_not_tracked else stateRes(s)
