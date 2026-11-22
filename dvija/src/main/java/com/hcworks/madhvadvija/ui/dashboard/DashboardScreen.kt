package com.hcworks.madhvadvija.ui.dashboard

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.designsystem.SectionCard
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.SegmentedRing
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.PanchangaOrigin
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.designsystem.Pictogram
import com.hcworks.madhvadvija.designsystem.SectionTitle
import com.hcworks.madhvadvija.ui.components.StateGlyph
import com.hcworks.madhvadvija.ui.components.stateTint
import com.hcworks.madhvadvija.ui.components.stateAlert
import com.hcworks.madhvadvija.designsystem.container
import com.hcworks.madhvadvija.designsystem.onContainer
import com.hcworks.madhvadvija.ui.components.periodPictogram
import androidx.compose.foundation.layout.Box
import com.hcworks.madhvadvija.designsystem.DvijaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dashboard (spec section 9), portrait. Top to bottom: the header; the Sandhya streak (current and best); today's
 * Sandhya periods; the week as seven day rings (three parts each); the Japa goals; today's remaining items.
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
        StreakCard(state)
        TodayPeriods(state)
        Week(state)
        JapaGoalCard(state)
        TodayCard(state)
        PanchangaCard(state)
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
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_sandhya_today, icon = R.drawable.ic_wb_twilight) {
        if (!state.sandhyaEnabled) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            return@SectionCard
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
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_sandhya_week, icon = R.drawable.ic_today) {
        if (!state.sandhyaEnabled) {
            DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            return@SectionCard
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            state.week.forEach { day -> DayRing(day, Modifier.weight(Grid.Equal)) }
        }
        DvijaText(
            stringResource(R.string.dashboard_week_legend),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One day as a circle in three equal horizontal bands (Pratah top, Madhyahna middle, Sayam bottom), coloured by each period's state. */
@Composable
private fun DayRing(day: WeekDay, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val periods = DashboardLogic.SANDHYA_PERIODS
    val spoken = periods.map { period ->
        "${stringResource(periodRes(period))} ${stringResource(stateRes(day.periods[period] ?: ActivityState.NOT_APPLICABLE))}"
    }.joinToString(", ")
    Column(
        modifier = modifier
            .semantics { contentDescription = "${formatDay(day.date)}: $spoken" }
            .testTag("week_${day.date}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.S4),
    ) {
        SegmentedRing(
            segments = periods.map { stateTint(day.periods[it], scheme.surfaceContainerHigh) },
            track = scheme.outlineVariant,
            gap = scheme.surfaceContainer,
            modifier = Modifier.size(Size.WeekRing),
        )
        DvijaText(formatWeekday(day.date), style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

/** Current and best Sandhyavandana streak, side by side, in one card. */
@Composable
private fun StreakCard(state: DashboardState) {
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_streak, icon = R.drawable.ic_local_fire_department) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S12)) {
            StreakFigure(state.streak, R.string.dashboard_streak_current, Modifier.weight(Grid.Equal))
            StreakFigure(state.bestStreak, R.string.dashboard_streak_best, Modifier.weight(Grid.Equal))
        }
        DvijaText(
            stringResource(R.string.dashboard_streak_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StreakFigure(days: Int, label: Int, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Space.S4)) {
        DvijaText(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.S6)) {
            DvijaText(days.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            DvijaText(stringResource(R.string.dashboard_days), style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** The two Japa goals side by side: Gayatri and Nama Japa. A goal is shown only when it is set. */
@Composable
private fun JapaGoalCard(state: DashboardState) {
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_japa_goal, icon = R.drawable.ic_self_improvement) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S12)) {
            JapaGoalLine(R.string.activity_japa_gayatri, "japa_gayatri" in state.trackedIds, state.gayatriGoal, Modifier.weight(Grid.Equal))
            JapaGoalLine(R.string.dashboard_japa_nama_short, "japa_nama" in state.trackedIds, state.namaGoal, Modifier.weight(Grid.Equal))
        }
    }
}

@Composable
private fun JapaGoalLine(name: Int, tracked: Boolean, goal: Long?, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Space.S4)) {
        DvijaText(stringResource(name), style = MaterialTheme.typography.titleSmall)
        val text = when {
            goal != null -> stringResource(R.string.practice_goal, goal.toInt())
            tracked -> stringResource(R.string.dashboard_target_not_set)
            else -> stringResource(R.string.dashboard_not_tracked)
        }
        DvijaText(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Today's Panchanga: the Mantralaya daily page, or a local estimate when that page cannot be read. Shown only for the
 * current day. While the fetch is pending nothing is shown. An estimate is labelled as one. Values are the source's names.
 */
@Composable
private fun PanchangaCard(state: DashboardState) {
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_panchanga, icon = R.drawable.ic_menu_book) {
        val day = state.panchanga?.takeIf { it.date == state.today }
        when {
            day != null -> {
                PanchangaLine(R.string.panchanga_tithi, "${day.tithi} · ${day.paksha}")
                PanchangaLine(R.string.panchanga_nakshatra, day.nakshatra)
                PanchangaLine(R.string.panchanga_vara, day.vara)
                PanchangaLine(R.string.panchanga_masa, day.masa)
                DvijaText(
                    stringResource(
                        when (day.origin) {
                            PanchangaOrigin.MANTRALAYA -> R.string.panchanga_source
                            PanchangaOrigin.VYASARAJA -> R.string.panchanga_vyasaraja_source
                            PanchangaOrigin.ESTIMATE -> R.string.panchanga_estimate_source
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.panchangaChecked && state.panchanga == null -> DvijaText(
                stringResource(R.string.panchanga_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PanchangaLine(label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        DvijaText(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DvijaText(value, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.End, modifier = Modifier.weight(Grid.Equal))
    }
}

@Composable
private fun TodayCard(state: DashboardState) {
    SectionCard(modifier = Modifier.fillMaxWidth(), title = R.string.dashboard_today, icon = R.drawable.ic_schedule) {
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
                StateGlyph(item.state, stateTint(item.state, MaterialTheme.colorScheme.onSurfaceVariant))
            }
        }
    }
}


/** A period: its pictogram, coloured by the state, and its name. The state is spoken, not drawn as a bar. */
@Composable
private fun PeriodChip(period: RitualPeriod, state: ActivityState?, modifier: Modifier) {
    val label = stringResource(periodRes(period))
    val status = state ?: ActivityState.NOT_DUE
    val spoken = stringResource(stateRes(status))
    Column(
        modifier
            .semantics { contentDescription = "$label: $spoken" }
            .testTag("period_${period.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.S6),
    ) {
        Pictogram(periodIcon(period), size = Size.IconInline, tint = stateTint(status, MaterialTheme.colorScheme.onSurfaceVariant))
        DvijaText(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun periodIcon(p: RitualPeriod): Int = periodPictogram(p)

private fun formatToday(date: String): String {
    if (date.isBlank()) return ""
    val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) }.getOrNull() ?: return date
    return SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(parsed ?: Date())
}

private fun formatWeekday(date: String): String {
    val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date) }.getOrNull() ?: return date
    return SimpleDateFormat("EEE", Locale.getDefault()).format(parsed)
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
