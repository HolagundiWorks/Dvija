package com.hcworks.madhvadvija.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.DvijaText
import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.domain.JapaTargets

/** The user's daily japa goal as text: the preset name when the goal is a preset, or the count; null for no goal. */
@Composable
fun japaGoalText(goal: Long?): String? = goal?.let { count ->
    val preset = JapaTargets.presetFor(count)
    if (preset != null) {
        stringResource(R.string.japa_preset_label, JapaTargets.indianGrouping(count), stringResource(presetNameRes(preset)))
    } else {
        JapaTargets.indianGrouping(count)
    }
}

/**
 * Lifetime japa milestones for one practice: the last milestone reached, and the next one with a progress bar.
 * Used on the dashboard and the Japa screen. [total] is the practice's lifetime count.
 */
@Composable
fun JapaMilestoneProgress(total: Long, testTag: String, modifier: Modifier = Modifier) {
    Column(modifier) {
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
                modifier = Modifier.fillMaxWidth().testTag(testTag),
            )
        } else {
            DvijaText(stringResource(R.string.dashboard_japa_all_reached), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
