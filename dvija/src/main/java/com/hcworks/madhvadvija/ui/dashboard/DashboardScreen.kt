package com.hcworks.madhvadvija.ui.dashboard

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.ui.Destination
import com.hcworks.madhvadvija.ui.components.Pictogram
import com.hcworks.madhvadvija.ui.components.SectionTitle
import com.hcworks.madhvadvija.ui.theme.DvijaText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dashboard (spec section 9), portrait. Top to bottom: today's Sandhya periods; streak and the two Japa cards side
 * by side; the week as a list; today's remaining items; shortcuts in pairs, each with its pictogram.
 * Scrolls vertically; text is never shrunk.
 */
@Composable
fun DashboardScreen(viewModel: DashboardViewModel, onNavigate: (Destination) -> Unit) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("dashboard"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Header(state)
        TodayPeriods(state)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Streak(state, Modifier.weight(1f))
            GayatriCard(state, Modifier.weight(1f))
            NamaJapaCard(state, Modifier.weight(1f))
        }
        Week(state)
        TodayCard(state)
        Shortcuts(onNavigate)
        Spacer(Modifier.height(8.dp))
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
            Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pictogram(periodIcon(state.currentPeriod), size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                DvijaText(stringResource(R.string.dashboard_current_period), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PeriodChip(RitualPeriod.PRATAH, state.sandhyaPeriods[RitualPeriod.PRATAH], Modifier.weight(1f))
            PeriodChip(RitualPeriod.MADHYAHNA, state.sandhyaPeriods[RitualPeriod.MADHYAHNA], Modifier.weight(1f))
            PeriodChip(RitualPeriod.SAYAM, state.sandhyaPeriods[RitualPeriod.SAYAM], Modifier.weight(1f))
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
                    .padding(vertical = 3.dp)
                    .semantics { contentDescription = "${formatDay(day.date)}: $spokenState" },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                DvijaText(formatDay(day.date), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                StateChip(day.state, Modifier.width(128.dp).testTag("week_${day.date}"))
            }
        }
    }
}

@Composable
private fun Streak(state: DashboardState, modifier: Modifier) {
    DashCard(modifier, title = R.string.dashboard_streak) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Pictogram(R.drawable.ic_local_fire_department, size = 24.dp, tint = MaterialTheme.colorScheme.primary)
            DvijaText(state.streak.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        }
        DvijaText(stringResource(R.string.dashboard_days), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(6.dp))
        DvijaText(
            stringResource(R.string.dashboard_streak_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GayatriCard(state: DashboardState, modifier: Modifier) {
    DashCard(modifier, title = R.string.activity_japa_gayatri, icon = R.drawable.ic_self_improvement) {
        val tracked = "japa_gayatri" in state.trackedIds
        DvijaText(
            stringResource(if (tracked) R.string.dashboard_target_not_set else R.string.dashboard_not_tracked),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun NamaJapaCard(state: DashboardState, modifier: Modifier) {
    DashCard(modifier, title = R.string.dashboard_japa_nama_short, icon = R.drawable.ic_spa) {
        val tracked = "japa_nama" in state.trackedIds
        DvijaText(
            stringResource(if (tracked) R.string.dashboard_target_not_set else R.string.dashboard_not_tracked),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
        Spacer(Modifier.height(8.dp))
        state.todayItems.forEach { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                // Sandhya has three rows: each names its period so the rows are told apart.
                val rowName = if (item.activityId == "sandhya") {
                    "${stringResource(activityRes(item.activityId))} · ${stringResource(periodRes(item.period))}"
                } else {
                    stringResource(activityRes(item.activityId))
                }
                DvijaText(rowName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                DvijaText(stringResource(stateRes(item.state)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun Shortcuts(onNavigate: (Destination) -> Unit) {
    val shortcuts = listOf(
        Triple(R.string.shortcut_sandhya, R.drawable.ic_wb_twilight, Destination.NITYANUSHTHANA),
        Triple(R.string.shortcut_puja, R.drawable.ic_temple_hindu, Destination.NITYANUSHTHANA),
        Triple(R.string.shortcut_stotra, R.drawable.ic_music_note, Destination.PATHANA),
        Triple(R.string.shortcut_svadhyaya, R.drawable.ic_menu_book, Destination.PATHANA),
        Triple(R.string.shortcut_resources, R.drawable.ic_library_books, Destination.RESOURCES),
    )
    shortcuts.chunked(2).forEach { pair ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            pair.forEach { (label, icon, destination) ->
                OutlinedButton(
                    onClick = { onNavigate(destination) },
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Pictogram(icon, size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    DvijaText(stringResource(label), style = MaterialTheme.typography.labelLarge)
                }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun DashCard(modifier: Modifier, title: Int, icon: Int? = null, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            if (icon != null) {
                SectionTitle(icon, title)
            } else {
                DvijaText(stringResource(title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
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
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        DvijaText(
            stringResource(stateRes(state)),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp).fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = content,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PeriodChip(period: RitualPeriod, state: ActivityState?, modifier: Modifier) {
    val label = stringResource(periodRes(period))
    val status = state ?: ActivityState.NOT_DUE
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Pictogram(periodIcon(period), size = 20.dp, tint = MaterialTheme.colorScheme.primary)
        DvijaText(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        StateChip(status, Modifier.testTag("period_${period.name.lowercase()}"))
    }
}

private fun periodIcon(p: RitualPeriod): Int = when (p) {
    RitualPeriod.PRATAH -> R.drawable.ic_wb_sunny
    RitualPeriod.MADHYAHNA -> R.drawable.ic_wb_sunny
    RitualPeriod.SAYAM -> R.drawable.ic_wb_twilight
    RitualPeriod.RATRI -> R.drawable.ic_nightlight
    RitualPeriod.ANYTIME -> R.drawable.ic_schedule
}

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
