package com.hcworks.madhvadvija.ui.resources

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.designsystem.DvijaCard
import com.hcworks.madhvadvija.designsystem.DvijaText
import com.hcworks.madhvadvija.designsystem.Grid
import com.hcworks.madhvadvija.designsystem.Lines
import com.hcworks.madhvadvija.designsystem.Radius
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.domain.PanchangaDay
import com.hcworks.madhvadvija.domain.CalculatedPanchangaDay
import com.hcworks.madhvadvija.domain.CalculatedSegment
import com.hcworks.madhvadvija.domain.PanchangaDisplay
import com.hcworks.madhvadvija.domain.PanchangaSpan

/**
 * Resources (spec sections 4 and 6). For the shown date: the Sringeri panchanga (bundled, by the owner's decision, with
 * its source and review status) and, when the Panchanga API is configured, the calculated Drigganita panchanga for the
 * place chosen in Settings, labelled separately. Both are calendar data only: no procedure or mantra. Ritual references
 * stay empty until a verified source exists.
 */
@Composable
fun ResourcesScreen(viewModel: ResourcesViewModel) {
    val state by viewModel.state.collectAsState()
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("resources"),
        verticalArrangement = Arrangement.spacedBy(Space.S12),
    ) {
        if (state.loaded) {
            DvijaText(state.dateLabel, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("panchanga_date"))
            DayButtons(state, viewModel)
        }
        PanchangaCard(state)
        CalculatedCard(state.calculated, viewModel)
        DvijaText(stringResource(R.string.resources_empty_title), style = MaterialTheme.typography.titleMedium)
        DvijaText(
            stringResource(R.string.resources_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PanchangaCard(state: PanchangaUiState) {
    DvijaCard(R.string.panchanga_kn_title, modifier = Modifier.fillMaxWidth().testTag("panchanga"), icon = R.drawable.ic_today) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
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

/** The calculated panchanga card: source line, then the day, or the state of the request. */
@Composable
private fun CalculatedCard(calculated: CalculatedUiState, viewModel: ResourcesViewModel) {
    DvijaCard(R.string.panchanga_calc_title, modifier = Modifier.fillMaxWidth().testTag("calculated_panchanga"), icon = R.drawable.ic_sun) {
        Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
            DvijaText(
                stringResource(R.string.panchanga_calc_source, calculated.place.nameEn),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val day = calculated.day
            when {
                calculated.status == CalculatedStatus.OFF ->
                    DvijaText(stringResource(R.string.panchanga_calc_off), style = MaterialTheme.typography.bodyMedium)
                calculated.status == CalculatedStatus.LOADING ->
                    DvijaText(stringResource(R.string.panchanga_calc_loading), style = MaterialTheme.typography.bodyMedium)
                calculated.status == CalculatedStatus.FAILED || day == null -> {
                    DvijaText(stringResource(R.string.panchanga_calc_failed), style = MaterialTheme.typography.bodyMedium)
                    TextButton(
                        onClick = viewModel::retryCalculated,
                        shape = Radius.Shape,
                        modifier = Modifier.height(Size.TouchTarget).testTag("calculated_retry"),
                    ) { DvijaText(stringResource(R.string.panchanga_calc_retry)) }
                }
                else -> CalculatedRows(day)
            }
        }
    }
}

@Composable
private fun CalculatedRows(day: CalculatedPanchangaDay) {
    Spacer(Modifier.height(Space.S4))
    val notAvailable = stringResource(R.string.panchanga_kn_not_available)
    Field(R.string.panchanga_kn_paksha, day.pakshaKn ?: notAvailable)
    Field(R.string.panchanga_kn_tithi, segments(day.tithis))
    Field(R.string.panchanga_kn_nakshatra, segments(day.nakshatras))
    Field(R.string.panchanga_kn_yoga, segments(day.yogas))
    Field(R.string.panchanga_kn_karana, segments(day.karanas))
    Field(R.string.panchanga_kn_sunrise, day.sunrise)
    Field(R.string.panchanga_kn_sunset, day.sunset)
    day.festivalKn?.let { festival ->
        Field(R.string.panchanga_kn_vishesha, festival)
        DvijaText(
            stringResource(R.string.panchanga_calc_festival_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Each segment of the day: name, ghati from sunrise and clock end ("ಮರುದಿನ" after midnight), or that it continues. */
@Composable
private fun segments(segments: List<CalculatedSegment>): String {
    if (segments.isEmpty()) return stringResource(R.string.panchanga_kn_not_available)
    return segments.map { segment ->
        val name = segment.nameKn ?: stringResource(R.string.panchanga_kn_name_unconfirmed)
        val time = segment.endTime
        val ghati = PanchangaDisplay.ghati(segment.ghati, segment.vighati)
        when {
            time == null || ghati == null -> stringResource(R.string.panchanga_kn_continues, name)
            segment.isNextDay -> stringResource(R.string.panchanga_kn_until_clock_next_day, name, ghati, time)
            else -> stringResource(R.string.panchanga_kn_until_clock, name, ghati, time)
        }
    }.joinToString("\n")
}

/** A label and its value, aligned on the first text baseline so Kannada labels and Latin times line up. */
@Composable
private fun Field(label: Int, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S12)) {
        DvijaText(
            stringResource(label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(Grid.Equal).alignByBaseline(),
        )
        DvijaText(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(Grid.Wide).alignByBaseline())
    }
}
