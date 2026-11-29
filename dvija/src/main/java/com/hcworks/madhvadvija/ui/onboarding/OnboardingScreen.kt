package com.hcworks.madhvadvija.ui.onboarding

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.Radius
import com.hcworks.madhvadvija.designsystem.Border

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.OnboardingRules
import com.hcworks.madhvadvija.domain.OnboardingState
import com.hcworks.madhvadvija.domain.OnboardingStep
import com.hcworks.madhvadvija.domain.PaddhatiStatus
import com.hcworks.madhvadvija.domain.Paddhatis
import com.hcworks.madhvadvija.onboarding.OnboardingViewModel
import com.hcworks.madhvadvija.designsystem.Pictogram
import com.hcworks.madhvadvija.designsystem.DvijaText

/** The seven-step onboarding in landscape (spec sections 3 and 5). Content is capped in width for large screens. */
@Composable
fun OnboardingScreen(viewModel: OnboardingViewModel, onFinished: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val total = OnboardingStep.entries.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.S16, vertical = Space.S12),
    ) {
        LinearProgressIndicator(
            progress = { OnboardingRules.progressFraction(state.step, total) },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_progress"),
        )
        Spacer(Modifier.height(Space.S16))
        Column(
            modifier = Modifier
                .weight(Grid.Equal)
                .verticalScroll(rememberScrollState())
                .widthIn(max = Size.ContentMaxWidth),
        ) {
            StepContent(state, viewModel)
        }
        HorizontalDivider(Modifier.padding(vertical = Space.S8))
        StepActions(state, viewModel, onFinished)
    }
}

@Composable
private fun StepContent(state: OnboardingState, vm: OnboardingViewModel) {
    when (state.step) {
        OnboardingStep.WELCOME -> Welcome()
        OnboardingStep.ASHRAMA -> AshramaStep(state, vm)
        OnboardingStep.PADDHATI -> PaddhatiStep(state, vm)
        OnboardingStep.ACTIVITIES -> ActivitiesStep(state, vm)
        OnboardingStep.PREFERENCES -> PreferencesStep(state, vm)
        OnboardingStep.REVIEW -> ReviewStep(state, vm)
        OnboardingStep.FINISH -> FinishStep()
    }
}

@Composable
private fun Heading(title: Int, help: Int? = null) {
    DvijaText(stringResource(title), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
    if (help != null) {
        Spacer(Modifier.height(Space.S8))
        DvijaText(stringResource(help), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(Space.S16))
}

@Composable
private fun Welcome() {
    Heading(R.string.welcome_title)
    DvijaText(stringResource(R.string.welcome_body), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun AshramaStep(state: OnboardingState, vm: OnboardingViewModel) {
    Heading(R.string.ashrama_title, R.string.ashrama_help)
    AshramaCard(
        title = R.string.ashrama_brahmachari,
        icon = R.drawable.ic_person,
        description = R.string.ashrama_brahmachari_desc,
        isSelected = state.ashrama == Ashrama.BRAHMACHARI,
        onClick = { vm.chooseAshrama(Ashrama.BRAHMACHARI) },
    )
    Spacer(Modifier.height(Space.S12))
    AshramaCard(
        title = R.string.ashrama_grihastha,
        icon = R.drawable.ic_home,
        description = R.string.ashrama_grihastha_desc,
        isSelected = state.ashrama == Ashrama.GRIHASTHA,
        onClick = { vm.chooseAshrama(Ashrama.GRIHASTHA) },
    )
    if (state.ashrama == null) {
        Spacer(Modifier.height(Space.S12))
        DvijaText(stringResource(R.string.ashrama_required), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun AshramaCard(title: Int, icon: Int, description: Int, isSelected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        shape = Radius.Shape,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { this.selected = isSelected; role = Role.RadioButton }
            .testTag(if (isSelected) "ashrama_selected" else "ashrama_option"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) scheme.primaryContainer else scheme.surfaceContainer,
        ),
        border = BorderStroke(if (isSelected) Border.Emphasis else Border.Hairline, if (isSelected) scheme.primary else scheme.outlineVariant),
    ) {
        Column(Modifier.padding(Space.S16)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.S10)) {
                Pictogram(
                    icon,
                    size = Size.IconInline,
                    tint = if (isSelected) scheme.onPrimaryContainer else scheme.primary,
                )
                DvijaText(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurface,
                )
            }
            Spacer(Modifier.height(Space.S4))
            DvijaText(
                stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PaddhatiStep(state: OnboardingState, vm: OnboardingViewModel) {
    Heading(R.string.paddhati_title, R.string.paddhati_help)
    OptionRow(
        label = R.string.paddhati_not_set,
        description = R.string.paddhati_not_set_desc,
        isSelected = state.paddhatiStatus == PaddhatiStatus.NOT_SET,
        onSelect = { vm.choosePaddhati(PaddhatiStatus.NOT_SET) },
    )
    OptionRow(
        label = R.string.paddhati_guru_family,
        description = R.string.paddhati_guru_family_desc,
        isSelected = state.paddhatiStatus == PaddhatiStatus.SELECTED && state.paddhatiId == Paddhatis.GURU_FAMILY,
        onSelect = { vm.choosePaddhati(PaddhatiStatus.SELECTED, Paddhatis.GURU_FAMILY) },
    )
    OptionRow(
        label = R.string.paddhati_rigveda_ashvalayana,
        description = R.string.paddhati_rigveda_ashvalayana_desc,
        isSelected = state.paddhatiStatus == PaddhatiStatus.SELECTED && state.paddhatiId == Paddhatis.RIGVEDA_ASHVALAYANA,
        onSelect = { vm.choosePaddhati(PaddhatiStatus.SELECTED, Paddhatis.RIGVEDA_ASHVALAYANA) },
    )
    OptionRow(
        label = R.string.paddhati_yajurveda_apastamba,
        description = R.string.paddhati_yajurveda_apastamba_desc,
        isSelected = state.paddhatiStatus == PaddhatiStatus.SELECTED && state.paddhatiId == Paddhatis.YAJURVEDA_APASTAMBA,
        onSelect = { vm.choosePaddhati(PaddhatiStatus.SELECTED, Paddhatis.YAJURVEDA_APASTAMBA) },
    )
    Spacer(Modifier.height(Space.S12))
    DvijaText(stringResource(R.string.paddhati_none_available), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun PreferencesStep(state: OnboardingState, vm: OnboardingViewModel) {
    Heading(R.string.preferences_title, R.string.preferences_help)
    SwitchRow(
        label = R.string.reminders_label,
        description = R.string.reminders_help,
        checked = state.remindersEnabled,
        onChange = vm::setReminders,
    )
    Spacer(Modifier.height(Space.S16))
    OutlinedTextField(
        value = state.japaGoal?.toString().orEmpty(),
        onValueChange = { text -> vm.setJapaGoal(text.filter(Char::isDigit).toLongOrNull()) },
        label = { DvijaText(stringResource(R.string.japa_goal_label)) },
        supportingText = { DvijaText(stringResource(R.string.japa_goal_help)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = Radius.Shape,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ActivitiesStep(state: OnboardingState, vm: OnboardingViewModel) {
    Heading(R.string.activities_title, R.string.activities_help)
    ActivityRow(R.string.activity_sandhya, R.string.activity_sandhya_desc, ActivityCategory.SANDHYA in state.tracked) {
        vm.setTracked(ActivityCategory.SANDHYA, it)
    }
    ActivityRow(R.string.activity_puja, null, ActivityCategory.PUJA in state.tracked) { vm.setTracked(ActivityCategory.PUJA, it) }
    ActivityRow(R.string.activity_japa, null, ActivityCategory.JAPA in state.tracked) { vm.setTracked(ActivityCategory.JAPA, it) }
    ActivityRow(R.string.activity_svadhyaya, null, ActivityCategory.SVADHYAYA in state.tracked) {
        vm.setTracked(ActivityCategory.SVADHYAYA, it)
    }
    ActivityRow(R.string.activity_stotra, null, ActivityCategory.STOTRA in state.tracked) { vm.setTracked(ActivityCategory.STOTRA, it) }

    if (state.ashrama == Ashrama.GRIHASTHA) {
        Spacer(Modifier.height(Space.S20))
        Heading(R.string.household_title, R.string.household_help)
        HouseholdObservance.entries.forEach { obs ->
            ActivityRow(householdLabel(obs), null, obs in state.householdObservances) { vm.setHousehold(obs, it) }
        }
    }

    if (state.tracked.isEmpty()) {
        Spacer(Modifier.height(Space.S12))
        DvijaText(stringResource(R.string.activities_empty_routine), color = MaterialTheme.colorScheme.error)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.emptyRoutineConfirmed, onCheckedChange = vm::setEmptyRoutineConfirmed)
            DvijaText(stringResource(R.string.activities_empty_confirm))
        }
    }
}

@Composable
private fun ReviewStep(state: OnboardingState, vm: OnboardingViewModel) {
    Heading(R.string.review_title, R.string.review_help)
    ReviewRow(R.string.review_ashrama, state.ashrama?.let { if (it == Ashrama.BRAHMACHARI) R.string.ashrama_brahmachari else R.string.ashrama_grihastha }, OnboardingStep.ASHRAMA, vm)
    ReviewRow(
        R.string.review_paddhati,
        if (state.paddhatiStatus == PaddhatiStatus.NOT_SET) R.string.review_not_set else R.string.review_selected,
        OnboardingStep.PADDHATI,
        vm,
    )
    val activityNames = state.tracked.map { stringResource(categoryRes(it)) }.joinToString()
    ReviewRow(R.string.review_activities, null, OnboardingStep.ACTIVITIES, vm, text = activityNames.ifBlank { null })
    if (state.ashrama == Ashrama.GRIHASTHA) {
        val household = state.householdObservances.map { stringResource(householdLabel(it)) }.joinToString()
        ReviewRow(R.string.review_household, null, OnboardingStep.ACTIVITIES, vm, text = household.ifBlank { null })
    }
    ReviewRow(R.string.review_reminders, if (state.remindersEnabled) R.string.review_on else R.string.review_off, OnboardingStep.PREFERENCES, vm)
    ReviewRow(R.string.review_goal, null, OnboardingStep.PREFERENCES, vm, text = state.japaGoal?.toString())
}

@Composable
private fun FinishStep() {
    Heading(R.string.finish_title)
    DvijaText(stringResource(R.string.finish_body), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun StepActions(state: OnboardingState, vm: OnboardingViewModel, onFinished: () -> Unit) {
    val step = state.step
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Space.S8, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (step != OnboardingStep.WELCOME) {
            OutlinedButton(onClick = vm::back, shape = Radius.Shape, modifier = Modifier.heightMin()) {
                DvijaText(stringResource(R.string.action_back))
            }
        }
        if (step == OnboardingStep.PADDHATI || step == OnboardingStep.PREFERENCES) {
            TextButton(
                onClick = {
                    if (step == OnboardingStep.PADDHATI) vm.choosePaddhati(PaddhatiStatus.NOT_SET)
                    if (step == OnboardingStep.PREFERENCES) {
                        vm.setReminders(false)
                        vm.setJapaGoal(null)
                    }
                    vm.next()
                },
                modifier = Modifier.heightMin(),
                shape = Radius.Shape,
            ) {
                DvijaText(stringResource(R.string.action_skip))
            }
        }
        if (step == OnboardingStep.FINISH) {
            val enabled = OnboardingRules.canFinish(state)
            Button(
                onClick = { vm.finish(onFinished) },
                enabled = enabled,
                shape = Radius.Shape,
                modifier = Modifier.heightMin().testTag("onboarding_finish"),
            ) {
                DvijaText(stringResource(R.string.action_finish))
            }
        } else {
            val enabled = OnboardingRules.canContinue(step, state)
            Button(onClick = { vm.next() }, enabled = enabled, shape = Radius.Shape, modifier = Modifier.heightMin().testTag("onboarding_continue")) {
                DvijaText(stringResource(R.string.action_continue))
            }
        }
    }
}

// Helpers


private fun Modifier.heightMin(): Modifier = this.heightIn(min = Size.TouchTarget)

@Composable
private fun OptionRow(label: Int, description: Int, isSelected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { this.selected = isSelected }
            .padding(vertical = Space.S4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = isSelected, onClick = onSelect)
        Column(Modifier.padding(start = Space.S8)) {
            DvijaText(stringResource(label), style = MaterialTheme.typography.titleSmall)
            DvijaText(stringResource(description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActivityRow(label: Int, description: Int?, checked: Boolean, onChange: (Boolean) -> Unit) {
    SwitchRow(label = label, description = description, checked = checked, onChange = onChange)
}

@Composable
private fun SwitchRow(label: Int, description: Int?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.S6),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(Grid.Equal).padding(end = Space.S12)) {
            DvijaText(stringResource(label), style = MaterialTheme.typography.titleSmall)
            if (description != null) {
                DvijaText(stringResource(description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ReviewRow(label: Int, valueRes: Int?, step: OnboardingStep, vm: OnboardingViewModel, text: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Space.S6),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(Grid.Equal)) {
            DvijaText(stringResource(label), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val value = text ?: valueRes?.let { stringResource(it) } ?: stringResource(R.string.review_none)
            DvijaText(value, style = MaterialTheme.typography.bodyLarge)
        }
        TextButton(onClick = { vm.goTo(step) }, shape = Radius.Shape, modifier = Modifier.heightMin()) {
            DvijaText(stringResource(R.string.action_edit))
        }
    }
}

private fun householdLabel(obs: HouseholdObservance): Int = when (obs) {
    HouseholdObservance.NAIVEDYA -> R.string.household_naivedya
    HouseholdObservance.VAISHVADEVA -> R.string.household_vaishvadeva
    HouseholdObservance.PANCHA_MAHAYAJNA_BRAHMA -> R.string.household_pancha_mahayajna_brahma
    HouseholdObservance.PANCHA_MAHAYAJNA_DEVA -> R.string.household_pancha_mahayajna_deva
    HouseholdObservance.PANCHA_MAHAYAJNA_PITRU -> R.string.household_pancha_mahayajna_pitru
    HouseholdObservance.PANCHA_MAHAYAJNA_BHUTA -> R.string.household_pancha_mahayajna_bhuta
    HouseholdObservance.PANCHA_MAHAYAJNA_MANUSHYA -> R.string.household_pancha_mahayajna_manushya
    HouseholdObservance.EKADASHI -> R.string.household_ekadashi
    HouseholdObservance.DVADASHI -> R.string.household_dvadashi
    HouseholdObservance.NAIMITTIKA_KARMA -> R.string.household_naimittika_karma
}

private fun categoryRes(category: ActivityCategory): Int = when (category) {
    ActivityCategory.SANDHYA -> R.string.activity_sandhya
    ActivityCategory.PUJA -> R.string.activity_puja
    ActivityCategory.JAPA -> R.string.activity_japa
    ActivityCategory.SVADHYAYA -> R.string.activity_svadhyaya
    ActivityCategory.STOTRA -> R.string.activity_stotra
    ActivityCategory.HOUSEHOLD -> R.string.household_title
}
