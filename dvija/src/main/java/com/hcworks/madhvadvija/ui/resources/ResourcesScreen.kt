package com.hcworks.madhvadvija.ui.resources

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.Border
import com.hcworks.madhvadvija.designsystem.DvijaText
import com.hcworks.madhvadvija.designsystem.Grid
import com.hcworks.madhvadvija.designsystem.Lines
import com.hcworks.madhvadvija.designsystem.Radius
import com.hcworks.madhvadvija.designsystem.SectionTitle
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.PanchangaDisplay
import com.hcworks.madhvadvija.domain.PanchangaSpan

/**
 * Resources (spec sections 4 and 6). The Sringeri panchanga is shown by the owner's decision, with its source and
 * review status. It is calendar data only: no procedure or mantra. Ritual references stay empty until a verified
 * source exists.
 */
@Composable
fun ResourcesScreen(viewModel: ResourcesViewModel) {
    val state by viewModel.state.collectAsState()
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("resources"),
        verticalArrangement = Arrangement.spacedBy(Space.S12),
    ) {
        PanchangaCard(state, viewModel)
        DvijaText(stringResource(R.string.resources_empty_title), style = MaterialTheme.typography.titleMedium)
        DvijaText(
            stringResource(R.string.resources_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PanchangaCard(state: PanchangaUiState, viewModel: ResourcesViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("panchanga"),
        shape = Radius.Shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(Border.Hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(Space.S16), verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            SectionTitle(R.drawable.ic_today, R.string.panchanga_kn_title)
            when {
                !state.loaded -> Unit
                state.failed -> DvijaText(stringResource(R.string.panchanga_load_failed), style = MaterialTheme.typography.bodyMedium)
                else -> {
                    DvijaText(
                        stringResource(R.string.panchanga_kn_source, state.publisher, state.samvatsara),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    DvijaText(
                        stringResource(R.string.panchanga_review_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    DvijaText(state.dateLabel, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("panchanga_date"))
                    DayButtons(state, viewModel)
                    val day = state.day
                    if (day == null) {
                        DvijaText(stringResource(R.string.panchanga_no_data, state.firstDate, state.lastDate), style = MaterialTheme.typography.bodyMedium)
                    } else {
                        DayRows(day)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayButtons(state: PanchangaUiState, viewModel: ResourcesViewModel) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S8), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
            onClick = viewModel::previousDay,
            enabled = state.hasPrevious,
            shape = Radius.Shape,
            modifier = Modifier.weight(Grid.Equal).height(Size.TouchTarget).testTag("panchanga_previous"),
        ) { DvijaText(stringResource(R.string.panchanga_previous), maxLines = Lines.Single) }
        TextButton(
            onClick = viewModel::showToday,
            shape = Radius.Shape,
            modifier = Modifier.height(Size.TouchTarget).testTag("panchanga_today"),
        ) { DvijaText(stringResource(R.string.panchanga_today), maxLines = Lines.Single) }
        OutlinedButton(
            onClick = viewModel::nextDay,
            enabled = state.hasNext,
            shape = Radius.Shape,
            modifier = Modifier.weight(Grid.Equal).height(Size.TouchTarget).testTag("panchanga_next"),
        ) { DvijaText(stringResource(R.string.panchanga_next), maxLines = Lines.Single) }
    }
}

@Composable
private fun DayRows(day: PanchangaDay) {
    Spacer(Modifier.height(Space.S4))
    val notAvailable = stringResource(R.string.panchanga_kn_not_available)
    Field(R.string.panchanga_kn_masa, day.masaKn ?: notAvailable)
    Field(R.string.panchanga_kn_paksha, day.pakshaKn ?: notAvailable)
    Field(R.string.panchanga_kn_tithi, timedSpans(day.tithis))
    Field(R.string.panchanga_kn_nakshatra, timedSpans(day.nakshatras))
    Field(R.string.panchanga_kn_yoga, ghatiSpan(day.yoga))
    Field(R.string.panchanga_kn_karana, ghatiSpan(day.karana))
    Field(R.string.panchanga_kn_sunrise, day.sunrise ?: notAvailable)
    Field(R.string.panchanga_kn_sunset, day.sunset ?: notAvailable)
}

/**
 * Tithi or nakshatra in Kannada, as the book prints them: the name and its ghati, then the clock end time in brackets,
 * marked "ಮರುದಿನ" (next day) after midnight.
 */
@Composable
private fun timedSpans(spans: List<PanchangaSpan>): String {
    if (spans.isEmpty()) return stringResource(R.string.panchanga_kn_not_available)
    return spans.map { span ->
        val name = PanchangaDisplay.nameKn(span) ?: stringResource(R.string.panchanga_kn_name_unconfirmed)
        val time = span.endTime
        when {
            time == null -> stringResource(R.string.panchanga_kn_until_ghati, name, PanchangaDisplay.ghati(span))
            span.isNextDay -> stringResource(R.string.panchanga_kn_until_clock_next_day, name, PanchangaDisplay.ghati(span), time)
            else -> stringResource(R.string.panchanga_kn_until_clock, name, PanchangaDisplay.ghati(span), time)
        }
    }.joinToString("\n")
}

/** Yoga or karana in Kannada: the name and its printed ghati (the source gives no clock time for these). */
@Composable
private fun ghatiSpan(span: PanchangaSpan?): String {
    if (span == null) return stringResource(R.string.panchanga_kn_not_available)
    val name = PanchangaDisplay.nameKn(span) ?: stringResource(R.string.panchanga_kn_name_unconfirmed)
    return stringResource(R.string.panchanga_kn_until_ghati, name, PanchangaDisplay.ghati(span))
}

@Composable
private fun Field(label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S12)) {
        DvijaText(
            stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(Grid.Equal),
        )
        DvijaText(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(Grid.Wide))
    }
}
