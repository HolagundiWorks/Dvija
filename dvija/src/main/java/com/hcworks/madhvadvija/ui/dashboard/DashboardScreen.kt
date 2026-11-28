package com.hcworks.madhvadvija.ui.dashboard

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.Radius
import com.hcworks.madhvadvija.designsystem.Border

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityState
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.JapaTargets
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.designsystem.Pictogram
import com.hcworks.madhvadvija.designsystem.SectionTitle
import com.hcworks.madhvadvija.ui.components.StateGlyph
import com.hcworks.madhvadvija.ui.components.milestoneNameRes
import com.hcworks.madhvadvija.ui.components.presetNameRes
import com.hcworks.madhvadvija.ui.components.periodPictogram
import androidx.compose.foundation.layout.Box
import com.hcworks.madhvadvija.designsystem.DvijaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dashboard (spec section 9), portrait. Top to bottom: today's Sandhya periods; streak and the two Japa cards side
 * by side; the week as a list; today's remaining items.
 * Scrolls vertically; text is never shrunk.
 */
@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("dashboard"),
        verticalArrangement = Arrangement.spacedBy(Space.S12),
    ) {
        Header(state)
        TodayPeriods(state)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S12)) {
            Streak(state, Modifier.weight(Grid.Equal))
            GayatriCard(state, Modifier.weight(Grid.Equal))
            NamaJapaCard(state, Modifier.weight(Grid.Equal))
        }
        Week(state)
        TodayCard(state)
        Spacer(Modifier.height(Space.S8))
    }
}

@Composable
private fun Header(state: DashboardState) {
    Column(Modifier.fillMaxWidth()) {
        DvijaText(formatToday(state.today), style = MaterialTheme.typography.titleMedium)
        DvijaText(
            stringResource(ashramaRes(state.ashrama)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            Modifier.fillMaxWidth().padding(top = Space.S6),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DvijaText(stringResource(R.string.dashboard_current_period), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            DvijaText(stringResource(periodRes(state.currentPeriod)), style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun TodayPeriods(state: DashboardState) {
    DashCard(Modifier.fillMaxWidth(), title = R.string.dashboard_sandhya_today, icon = R.drawable.ic_wb_twilight) {
        if (!state.sandhyaEnabled) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            return@DashCard
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S8)) {
            PeriodChip(RitualPeriod.PRATAH, state.sandhyaPeriods[RitualPeriod.PRATAH], Modifier.weight(Grid.Equal))
            PeriodChip(RitualPeriod.MADHYAHNA, state.sandhyaPeriods[RitualPeriod.MADHYAHNA], Modifier.weight(Grid.Equal))
            PeriodChip(RitualPeriod.SAYAM, state.sandhyaPeriods[RitualPeriod.SAYAM], Modifier.weight(Grid.Equal))
        }
    }
}

@Composable
private fun Week(state: DashboardState) {
    DashCard(Modifier.fillMaxWidth(), title = R.string.dashboard_sandhya_week, icon = R.drawable.ic_today) {
        if (!state.sandhyaEnabled) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            return@DashCard
        }
        state.week.forEach { day ->
            val spokenState = stringResource(stateRes(day.state))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Space.S4)
                    .semantics { contentDescription = "${formatDay(day.date)}: $spokenState" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DvijaText(formatDay(day.date), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(Grid.Equal))
                StateChip(day.state, Modifier.width(Size.StateChipWidth).testTag("week_${day.date}"))
            }
        }
    }
}

@Composable
private fun Streak(state: DashboardState, modifier: Modifier) {
    DashCard(modifier, title = R.string.dashboard_streak) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.S6)) {
            Pictogram(R.drawable.ic_local_fire_department, size = Size.IconInline, tint = MaterialTheme.colorScheme.primary)
            DvijaText(state.streak.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        DvijaText(stringResource(R.string.dashboard_days), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(Space.S6))
        DvijaText(
            stringResource(R.string.dashboard_streak_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GayatriCard(state: DashboardState, modifier: Modifier) {
    JapaCard(R.string.activity_japa_gayatri, R.drawable.ic_self_improvement, "japa_gayatri", state.gayatriGoal, state.gayatriTotal, state, modifier)
}

@Composable
private fun NamaJapaCard(state: DashboardState, modifier: Modifier) {
    JapaCard(R.string.dashboard_japa_nama_short, R.drawable.ic_spa, "japa_nama", state.namaGoal, state.namaTotal, state, modifier)
}

/**
 * One japa practice: the user's daily goal (optional) and the next lifetime milestone with its progress. The running
 * count is shown on the Japa screen, not here (spec section 9).
 */
@Composable
private fun JapaCard(title: Int, icon: Int, activityId: String, goal: Long?, total: Long, state: DashboardState, modifier: Modifier) {
    DashCard(modifier, title = title, icon = icon) {
        if (activityId !in state.trackedIds) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val goalText = goal?.let { count ->
                val preset = JapaTargets.presetFor(count)
                if (preset != null) {
                    stringResource(R.string.japa_preset_label, JapaTargets.indianGrouping(count), stringResource(presetNameRes(preset)))
                } else {
                    JapaTargets.indianGrouping(count)
                }
            }
            DvijaText(
                if (goalText != null) stringResource(R.string.dashboard_japa_goal, goalText) else stringResource(R.string.dashboard_japa_no_goal),
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(Space.S6))
            JapaTargets.highestReached(total)?.let { reached ->
                DvijaText(
                    stringResource(R.string.dashboard_japa_reached, stringResource(milestoneNameRes(reached))),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            val next = JapaTargets.next(total)
            if (next != null) {
                DvijaText(
                    stringResource(R.string.dashboard_japa_next, stringResource(milestoneNameRes(next)), JapaTargets.indianGrouping(next.count)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.S4))
                LinearProgressIndicator(
                    progress = { JapaTargets.progressToNext(total) },
                    modifier = Modifier.fillMaxWidth().testTag("milestone_$activityId"),
                )
            } else {
                DvijaText(stringResource(R.string.dashboard_japa_all_reached), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TodayCard(state: DashboardState) {
    DashCard(Modifier.fillMaxWidth(), title = R.string.dashboard_today, icon = R.drawable.ic_schedule) {
        val next = state.nextItem
        if (next == null) {
            DvijaText(stringResource(R.string.dashboard_nothing_left), style = MaterialTheme.typography.bodyLarge)
        } else {
            DvijaText(stringResource(R.string.dashboard_next), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            DvijaText(
                "${stringResource(activityRes(next.activityId))} · ${stringResource(periodRes(next.period))}",
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Spacer(Modifier.height(Space.S8))
        state.todayItems.forEach { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = Space.S2), horizontalArrangement = Arrangement.SpaceBetween) {
                // Sandhya has three rows: each names its period so the rows are told apart.
                val rowName = if (item.activityId == "sandhya") {
                    "${stringResource(activityRes(item.activityId))} · ${stringResource(periodRes(item.period))}"
                } else {
                    stringResource(activityRes(item.activityId))
                }
                DvijaText(rowName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(Grid.Equal))
                StateGlyph(item.state, MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DashCard(modifier: Modifier, title: Int, icon: Int? = null, content: @Composable () -> Unit) {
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

/** A state shown by text and shape, never by colour alone (spec section 16). */
@Composable
private fun StateChip(state: ActivityState, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        ActivityState.COMPLETED -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        ActivityState.MISSED -> scheme.errorContainer to scheme.onErrorContainer
        ActivityState.PENDING -> scheme.primaryContainer to scheme.onPrimaryContainer
        else -> scheme.surfaceContainerHighest to scheme.onSurfaceVariant
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = Radius.Shape,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Box(Modifier.padding(horizontal = Space.S4, vertical = Space.S6).fillMaxWidth(), contentAlignment = Alignment.Center) {
            StateGlyph(state, content, textStyle = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun PeriodChip(period: RitualPeriod, state: ActivityState?, modifier: Modifier) {
    val label = stringResource(periodRes(period))
    val status = state ?: ActivityState.NOT_DUE
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.S6)) {
        Pictogram(periodIcon(period), size = Size.IconInline, tint = MaterialTheme.colorScheme.primary)
        DvijaText(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        StateChip(status, Modifier.testTag("period_${period.name.lowercase()}"))
    }
}

private fun periodIcon(p: RitualPeriod): Int = periodPictogram(p)

private fun formatToday(date: String): String {
    if (date.isBlank()) return ""
    val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) }.getOrNull() ?: return date
    return SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(parsed ?: Date())
}

private fun formatDay(date: String): String {
    val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) }.getOrNull() ?: return date
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(parsed)
}

private fun ashramaRes(a: Ashrama?): Int = when (a) {
    Ashrama.BRAHMACHARI -> R.string.ashrama_brahmachari
    Ashrama.GRIHASTHA -> R.string.ashrama_grihastha
    null -> R.string.review_not_set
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

private fun activityRes(id: String): Int = when (id) {
    "sandhya" -> R.string.activity_sandhya
    "puja" -> R.string.activity_puja
    "japa_gayatri" -> R.string.activity_japa_gayatri
    "japa_nama" -> R.string.activity_japa_nama
    "svadhyaya" -> R.string.activity_svadhyaya
    "stotra" -> R.string.activity_stotra
    else -> R.string.dashboard_title
}
