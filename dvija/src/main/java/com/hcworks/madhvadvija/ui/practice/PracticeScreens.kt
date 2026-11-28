package com.hcworks.madhvadvija.ui.practice

import com.hcworks.madhvadvija.domain.JapaTargets
import com.hcworks.madhvadvija.domain.PracticeRules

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.designsystem.FilledItemIcon
import com.hcworks.madhvadvija.designsystem.OutlinedItemIcon
import com.hcworks.madhvadvija.designsystem.Pictogram
import com.hcworks.madhvadvija.designsystem.SectionTitle
import com.hcworks.madhvadvija.ui.components.JapaMilestoneProgress
import com.hcworks.madhvadvija.ui.components.StateGlyph
import com.hcworks.madhvadvija.ui.components.japaGoalText
import com.hcworks.madhvadvija.ui.components.periodPictogram
import androidx.compose.foundation.layout.width
import com.hcworks.madhvadvija.designsystem.DvijaText

/**
 * Nityanushthana (spec section 4): the daily Sandhya periods, Deva Puja and any household observances the user
 * turned on. Shows completion records only. No ritual steps appear here; they need verified references (M6).
 */
@Composable
fun NityanushthanaScreen(viewModel: PracticeViewModel) {
    val state by viewModel.state.collectAsState()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("nityanushthana"), verticalArrangement = Arrangement.spacedBy(Space.S12)) {
        Notice(R.string.practice_notice_nityanushthana)
        val sandhya = state.rows.filter { it.activityId == "sandhya" }
        DashCard(R.string.activity_sandhya, R.drawable.ic_wb_twilight) {
            if ("sandhya" !in state.tracked) {
                DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            }
            listOf(RitualPeriod.PRATAH, RitualPeriod.MADHYAHNA, RitualPeriod.SAYAM).forEach { period ->
                val row = sandhya.firstOrNull { it.period == period }
                if (row != null) {
                    ToggleRow(
                        label = stringResource(periodRes(period)),
                        state = row.state,
                        onToggle = { viewModel.toggle("sandhya", period) },
                        testTag = "sandhya_${period.name.lowercase()}",
                        icon = periodPictogram(period),
                    )
                }
            }
        }
        val puja = state.rows.filter { it.activityId == "puja" }
        DashCard(R.string.activity_puja, R.drawable.ic_temple_hindu) {
            if (puja.isEmpty()) {
                DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
            }
            puja.forEach { row ->
                ToggleRow(stringResource(R.string.activity_puja), row.state, { viewModel.toggle("puja", row.period) }, "puja")
            }
        }
        val household = state.rows.filter { it.activityId.startsWith("household_") }
        if (household.isNotEmpty()) {
            DashCard(R.string.household_title, R.drawable.ic_home) {
                DvijaText(stringResource(R.string.household_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                household.forEach { row ->
                    ToggleRow(stringResource(householdRes(row.activityId)), row.state, { viewModel.toggle(row.activityId, row.period) }, row.activityId)
                }
            }
        }
    }
}

/** Pathana and Japa (spec section 4): Gayatri and Nama Japa are separate counters, with no double counting. */
@Composable
fun PathanaScreen(viewModel: PracticeViewModel) {
    val state by viewModel.state.collectAsState()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("pathana"), verticalArrangement = Arrangement.spacedBy(Space.S12)) {
        Notice(R.string.practice_notice_pathana)
        listOf("japa_gayatri" to R.string.activity_japa_gayatri, "japa_nama" to R.string.activity_japa_nama).forEach { (id, title) ->
            val row = state.rows.firstOrNull { it.activityId == id }
            DashCard(title, practiceIcon(id)) {
                if (row == null) {
                    DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
                    return@DashCard
                }
                DvijaText(stringResource(R.string.practice_count_today, row.total), style = MaterialTheme.typography.titleMedium)
                val goalText = japaGoalText(row.goal)
                DvijaText(
                    goalText?.let { stringResource(R.string.practice_goal_text, it) } ?: stringResource(R.string.practice_no_goal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Space.S8))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S24)) {
                    PracticeRules.COUNT_AMOUNTS.forEach { amount ->
                        CountIcon(
                            amount = amount,
                            onClick = { viewModel.logCount(id, amount) },
                            testTag = "add_${id}_$amount",
                        )
                    }
                }
                Spacer(Modifier.height(Space.S8))
                ToggleRow(stringResource(R.string.practice_mark_complete), row.state, { viewModel.toggle(id, RitualPeriod.ANYTIME) }, id)
                Spacer(Modifier.height(Space.S8))
                val lifetime = state.lifetimeOf(id)
                DvijaText(stringResource(R.string.practice_lifetime, JapaTargets.indianGrouping(lifetime)), style = MaterialTheme.typography.bodyMedium)
                JapaMilestoneProgress(lifetime, testTag = "practice_milestone_$id")
            }
        }
        listOf("svadhyaya" to R.string.activity_svadhyaya, "stotra" to R.string.activity_stotra).forEach { (id, title) ->
            val rows = state.rows.filter { it.activityId == id }
            DashCard(title, practiceIcon(id)) {
                if (rows.isEmpty()) {
                    DvijaText(stringResource(R.string.dashboard_not_tracked), style = MaterialTheme.typography.bodyMedium)
                }
                rows.forEach { row ->
                    DvijaText(stringResource(R.string.practice_minutes_today, row.minutes), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(Space.S8))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S24)) {
                        PracticeRules.MINUTE_AMOUNTS.forEach { minutes ->
                            MinuteIcon(
                                minutes = minutes,
                                onClick = { viewModel.logMinutes(id, minutes) },
                                testTag = "minutes_${id}_$minutes",
                            )
                        }
                    }
                    Spacer(Modifier.height(Space.S8))
                    ToggleRow(stringResource(title), row.state, { viewModel.toggle(id, row.period) }, id)
                }
            }
        }
    }
}

@Composable
private fun Notice(text: Int) {
    DvijaText(stringResource(text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun DashCard(title: Int, icon: Int? = null, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Spacer(Modifier.height(Space.S8))
            content()
        }
    }
}

/** A row that shows the state as text, with a single toggle button. Completion is never shown by colour alone. */
@Composable
private fun ToggleRow(label: String, state: ActivityState, onToggle: () -> Unit, testTag: String, icon: Int? = null) {
    val done = state == ActivityState.COMPLETED
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.S4).testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.weight(Grid.Equal).padding(end = Space.S8), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Pictogram(icon, size = Size.IconInline, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(Space.S12))
            }
            Column {
                DvijaText(label, style = MaterialTheme.typography.titleSmall)
                StateGlyph(state, MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (done) {
            OutlinedItemIcon(
                icon = R.drawable.ic_undo,
                description = stringResource(R.string.action_undo),
                onClick = onToggle,
            )
        } else {
            FilledItemIcon(
                icon = R.drawable.ic_check,
                description = stringResource(R.string.practice_mark_done),
                onClick = onToggle,
            )
        }
    }
}

/** Logs [minutes] of reading or recitation. The icon is the action; the amount is shown under it. */
@Composable
private fun MinuteIcon(minutes: Long, onClick: () -> Unit, testTag: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedItemIcon(
            icon = R.drawable.ic_add,
            description = stringResource(R.string.action_add_minutes, minutes),
            onClick = onClick,
            testTag = testTag,
        )
        DvijaText(stringResource(R.string.practice_add_minutes, minutes), style = MaterialTheme.typography.labelMedium)
    }
}

/** Adds [amount] to a count. The icon is the action; the amount is shown under it. */
@Composable
private fun CountIcon(amount: Long, onClick: () -> Unit, testTag: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedItemIcon(
            icon = R.drawable.ic_add,
            description = stringResource(R.string.action_add_count, amount),
            onClick = onClick,
            testTag = testTag,
        )
        DvijaText(stringResource(R.string.practice_add_count, amount), style = MaterialTheme.typography.labelMedium)
    }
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

/** The pictogram for a practice card, by activity id. */
private fun practiceIcon(id: String): Int = when (id) {
    "sandhya" -> R.drawable.ic_wb_twilight
    "puja" -> R.drawable.ic_temple_hindu
    "japa_gayatri" -> R.drawable.ic_self_improvement
    "japa_nama" -> R.drawable.ic_spa
    "svadhyaya" -> R.drawable.ic_menu_book
    "stotra" -> R.drawable.ic_music_note
    else -> R.drawable.ic_home
}

private fun householdRes(id: String): Int = when (id) {
    "household_naivedya" -> R.string.household_naivedya
    "household_vaishvadeva" -> R.string.household_vaishvadeva
    "household_pancha_mahayajna_brahma" -> R.string.household_pancha_mahayajna_brahma
    "household_pancha_mahayajna_deva" -> R.string.household_pancha_mahayajna_deva
    "household_pancha_mahayajna_pitru" -> R.string.household_pancha_mahayajna_pitru
    "household_pancha_mahayajna_bhuta" -> R.string.household_pancha_mahayajna_bhuta
    "household_pancha_mahayajna_manushya" -> R.string.household_pancha_mahayajna_manushya
    "household_ekadashi" -> R.string.household_ekadashi
    "household_dvadashi" -> R.string.household_dvadashi
    "household_naimittika_karma" -> R.string.household_naimittika_karma
    else -> R.string.household_title
}
