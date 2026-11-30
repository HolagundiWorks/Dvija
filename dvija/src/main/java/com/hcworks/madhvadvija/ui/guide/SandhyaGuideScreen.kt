package com.hcworks.madhvadvija.ui.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.DvijaCard
import com.hcworks.madhvadvija.designsystem.DvijaText
import com.hcworks.madhvadvija.designsystem.DvijaTextCard
import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.domain.DashboardLogic
import com.hcworks.madhvadvija.domain.GuideBlock
import com.hcworks.madhvadvija.domain.GuideStep
import com.hcworks.madhvadvija.domain.RitualPeriod
import com.hcworks.madhvadvija.domain.SandhyaGuide

/**
 * Sandhyavandana guide (spec section 4, ritual detail): the steps for one Sandhya, with procedure in English as printed
 * in the source and mantras in Kannada script. Shown only for a paddhati with an installed guide.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SandhyaGuideScreen(viewModel: SandhyaGuideViewModel) {
    val state by viewModel.state.collectAsState()
    if (!state.loaded) return
    val guide = state.guide
    Column(Modifier.fillMaxWidth().testTag("sandhya_guide")) {
        if (guide == null) {
            NoGuide(state.failed)
            return
        }
        val periods = DashboardLogic.SANDHYA_PERIODS
        PrimaryTabRow(selectedTabIndex = periods.indexOf(state.period)) {
            periods.forEach { period ->
                Tab(
                    selected = state.period == period,
                    onClick = { viewModel.showPeriod(period) },
                    text = { DvijaText(stringResource(periodRes(period))) },
                    modifier = Modifier.testTag("guide_tab_${period.name.lowercase()}"),
                )
            }
        }
        val steps = guide.steps(state.period)
        // A new list per period, so switching tabs starts at the top.
        key(state.period) { LazyColumn(
            Modifier.fillMaxWidth().testTag("guide_steps"),
            verticalArrangement = Arrangement.spacedBy(Space.S12),
        ) {
            item { Header(guide) }
            if (steps == null) {
                item { SourceNeeded() }
            } else {
                items(steps, key = { it.number }) { step ->
                    if (steps.firstOrNull { it.section == step.section } == step) SectionHeading(step.section)
                    StepCard(guide, state.period, step)
                }
                item { GotraTable(guide) }
            }
            item { SourceCard(guide) }
        } }
    }
}

@Composable
private fun NoGuide(failed: Boolean) {
    DvijaCard(R.string.guide_title, modifier = Modifier.fillMaxWidth().padding(top = Space.S12), icon = R.drawable.ic_menu_book) {
        DvijaText(
            stringResource(if (failed) R.string.guide_failed else R.string.guide_choose_paddhati),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Header(guide: SandhyaGuide) {
    Column(Modifier.fillMaxWidth().padding(top = Space.S12), verticalArrangement = Arrangement.spacedBy(Space.S4)) {
        DvijaText(guide.titleKn, style = MaterialTheme.typography.titleLarge)
        DvijaText(guide.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DvijaText(stringResource(R.string.guide_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SourceNeeded() {
    DvijaCard(R.string.guide_source_needed_title, icon = R.drawable.ic_menu_book) {
        DvijaText(stringResource(R.string.guide_source_needed), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SectionHeading(section: String) {
    DvijaText(
        stringResource(if (section == "poorvangam") R.string.guide_section_poorvangam else R.string.guide_section_uttarangam),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = Space.S8, bottom = Space.S8),
    )
}

@Composable
private fun StepCard(guide: SandhyaGuide, period: RitualPeriod, step: GuideStep) {
    DvijaTextCard(
        title = stringResource(R.string.guide_step_title, step.number, step.titleKn),
        subtitle = step.title,
        modifier = Modifier.fillMaxWidth().testTag("guide_step_${step.number}"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            step.blocks.forEach { block -> Block(guide, period, block) }
        }
    }
}

@Composable
private fun Block(guide: SandhyaGuide, period: RitualPeriod, block: GuideBlock) {
    when (block) {
        is GuideBlock.Procedure -> DvijaText(
            stringResource(R.string.guide_procedure, block.text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        is GuideBlock.Note -> DvijaText(block.text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        is GuideBlock.Repeat -> {
            val target = guide.step(period, block.step)?.titleKn.orEmpty()
            val text = if (block.times == null) {
                stringResource(R.string.guide_repeat, block.step, target)
            } else {
                stringResource(R.string.guide_repeat_times, block.step, target, block.times)
            }
            DvijaText(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        is GuideBlock.Mantra -> Column {
            block.label?.let { DvijaText(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
            MantraLines(block.lines)
        }
        is GuideBlock.Viniyoga -> Column {
            DvijaText(stringResource(R.string.guide_viniyoga), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            block.lines.forEach { DvijaText(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        is GuideBlock.Actions -> Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            block.items.forEach { item ->
                Column {
                    DvijaText(item.mantra, style = MaterialTheme.typography.bodyLarge)
                    DvijaText(item.action, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        is GuideBlock.Nyasa -> Column {
            DvijaText(stringResource(R.string.guide_nyasa), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            MantraLines(block.lines)
        }
    }
}

@Composable
private fun MantraLines(lines: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.S4)) {
        lines.forEach { DvijaText(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@Composable
private fun GotraTable(guide: SandhyaGuide) {
    if (guide.gotras.isEmpty()) return
    DvijaCard(R.string.guide_gotra_title, icon = R.drawable.ic_library_books) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            DvijaText(
                stringResource(R.string.guide_sutras, guide.sutras.joinToString { "${it.kn} (${it.en})" }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            guide.gotras.forEach { row ->
                Column {
                    DvijaText(stringResource(R.string.guide_gotra_row, row.gotraKn, row.gotraEn), style = MaterialTheme.typography.titleSmall)
                    DvijaText(row.pravaraKn, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun SourceCard(guide: SandhyaGuide) {
    DvijaCard(R.string.guide_source_title, modifier = Modifier.fillMaxWidth().padding(bottom = Space.S16), icon = R.drawable.ic_menu_book) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S4)) {
            DvijaText(guide.source.title, style = MaterialTheme.typography.bodyMedium)
            DvijaText(guide.source.compilers, style = MaterialTheme.typography.bodySmall)
            DvijaText(guide.source.published, style = MaterialTheme.typography.bodySmall)
            DvijaText(guide.source.tradition, style = MaterialTheme.typography.bodySmall)
            guide.notes.forEach { DvijaText(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            DvijaText(
                stringResource(if (guide.reviewStatus == "reviewed") R.string.guide_reviewed else R.string.guide_not_reviewed),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private fun periodRes(p: RitualPeriod): Int = when (p) {
    RitualPeriod.MADHYAHNA -> R.string.period_madhyahna
    RitualPeriod.SAYAM -> R.string.period_sayam
    else -> R.string.period_pratah
}
