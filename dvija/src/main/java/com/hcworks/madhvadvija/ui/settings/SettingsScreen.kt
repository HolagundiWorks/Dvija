package com.hcworks.madhvadvija.ui.settings

import com.hcworks.madhvadvija.reminders.needsNotificationPermission

import com.hcworks.madhvadvija.designsystem.Grid

import com.hcworks.madhvadvija.designsystem.Space
import com.hcworks.madhvadvija.designsystem.Size
import com.hcworks.madhvadvija.designsystem.Radius

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hcworks.madhvadvija.BuildConfig
import com.hcworks.madhvadvija.R
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.JapaPreset
import com.hcworks.madhvadvija.domain.PanchangaPlaces
import com.hcworks.madhvadvija.domain.Paddhatis
import com.hcworks.madhvadvija.domain.JapaTargets
import com.hcworks.madhvadvija.ui.components.presetNameRes
import com.hcworks.madhvadvija.designsystem.SectionTitle
import com.hcworks.madhvadvija.designsystem.DvijaText
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Settings (spec section 4), in one scrolling column. Each change is saved as it is made. */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val state by viewModel.state.collectAsState()
    var pendingAshrama by remember { mutableStateOf<Ashrama?>(null) }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<Int?>(null) }
    var pendingImport by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = runCatching {
                    val text = viewModel.exportBackup()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(text) }
                            ?: error("no output stream")
                    }
                }.isSuccess
                message = if (saved) R.string.backup_export_done else R.string.backup_export_failed
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }
                }.getOrNull()
                if (text == null) message = R.string.backup_import_failed else pendingImport = text
            }
        }
    }

    // Until the profile is read, the state is the default (no ashrama, switches off). Showing that could save a wrong value on tap.
    if (!state.loaded) return

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("settings"),
        verticalArrangement = Arrangement.spacedBy(Space.S16),
    ) {
        Section(R.string.settings_section_ashrama) {
            DvijaText(stringResource(R.string.settings_ashrama_current, stringResource(ashramaRes(state.ashrama))), style = MaterialTheme.typography.bodyLarge)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S8)) {
                listOf(Ashrama.BRAHMACHARI, Ashrama.GRIHASTHA).forEach { option ->
                    OutlinedButton(
                        onClick = { if (option != state.ashrama) pendingAshrama = option },
                        shape = Radius.Shape,
                        modifier = Modifier.weight(Grid.Equal).height(Size.TouchTarget),
                    ) { DvijaText(stringResource(ashramaRes(option))) }
                }
            }
        }

        Section(R.string.settings_section_paddhati) {
            DvijaText(stringResource(R.string.paddhati_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf(
                Triple(null, R.string.paddhati_not_set, R.string.paddhati_not_set_desc),
                Triple(Paddhatis.GURU_FAMILY, R.string.paddhati_guru_family, R.string.paddhati_guru_family_desc),
                Triple(Paddhatis.RIGVEDA_ASHVALAYANA, R.string.paddhati_rigveda_ashvalayana, R.string.paddhati_rigveda_ashvalayana_desc),
                Triple(Paddhatis.YAJURVEDA_APASTAMBA, R.string.paddhati_yajurveda_apastamba, R.string.paddhati_yajurveda_apastamba_desc),
            ).forEach { (id, label, description) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = Space.S4).testTag("paddhati_${id ?: "not_set"}")
                        .selectable(selected = state.paddhatiId == id, role = Role.RadioButton, onClick = { viewModel.setPaddhati(id) }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = state.paddhatiId == id, onClick = null)
                    Column(Modifier.padding(start = Space.S8)) {
                        DvijaText(stringResource(label), style = MaterialTheme.typography.bodyLarge)
                        DvijaText(stringResource(description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Section(R.string.settings_section_activities) {
            Toggle(R.string.activity_sandhya, state.categories[ActivityCategory.SANDHYA] == true, "toggle_sandhya") {
                viewModel.setCategory(ActivityCategory.SANDHYA, it)
            }
            Toggle(R.string.activity_puja, state.categories[ActivityCategory.PUJA] == true, "toggle_puja") {
                viewModel.setCategory(ActivityCategory.PUJA, it)
            }
            Toggle(R.string.activity_japa, state.categories[ActivityCategory.JAPA] == true, "toggle_japa") {
                viewModel.setCategory(ActivityCategory.JAPA, it)
            }
            Toggle(R.string.activity_svadhyaya, state.categories[ActivityCategory.SVADHYAYA] == true, "toggle_svadhyaya") {
                viewModel.setCategory(ActivityCategory.SVADHYAYA, it)
            }
            Toggle(R.string.activity_stotra, state.categories[ActivityCategory.STOTRA] == true, "toggle_stotra") {
                viewModel.setCategory(ActivityCategory.STOTRA, it)
            }
        }

        if (state.ashrama == Ashrama.GRIHASTHA) {
            Section(R.string.household_title) {
                DvijaText(stringResource(R.string.household_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                viewModel.householdOrder.forEach { obs ->
                    Toggle(householdRes(obs), obs in state.household, "household_${obs.name.lowercase()}") { viewModel.setHousehold(obs, it) }
                }
            }
        }

        Section(R.string.settings_section_goals) {
            DvijaText(stringResource(R.string.settings_goal_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            DvijaText(stringResource(R.string.japa_preset_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            GoalField(R.string.settings_gayatri_goal, state.gayatriGoal, "japa_gayatri", viewModel)
            GoalField(R.string.settings_nama_goal, state.namaGoal, "japa_nama", viewModel)
        }

        Section(R.string.settings_section_reminders) {
            Toggle(R.string.reminders_label, state.reminders, "toggle_reminders") { on ->
                if (on && needsNotificationPermission()) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                viewModel.setReminders(on)
            }
            DvijaText(stringResource(R.string.settings_reminders_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Section(R.string.settings_section_theme) {
            listOf("system" to R.string.theme_system, "light" to R.string.theme_light, "dark" to R.string.theme_dark).forEach { (value, label) ->
                Row(
                    Modifier.fillMaxWidth().height(Size.TouchTarget)
                        .selectable(selected = state.theme == value, role = Role.RadioButton, onClick = { viewModel.setTheme(value) }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = state.theme == value, onClick = null)
                    DvijaText(stringResource(label))
                }
            }
        }

        Section(R.string.settings_section_panchanga) {
            DvijaText(stringResource(R.string.settings_panchanga_help), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PanchangaPlaces.ALL.forEach { place ->
                Row(
                    Modifier.fillMaxWidth().height(Size.TouchTarget).testTag("place_${place.id}")
                        .selectable(selected = state.panchangaPlaceId == place.id, role = Role.RadioButton, onClick = { viewModel.setPanchangaPlace(place.id) }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = state.panchangaPlaceId == place.id, onClick = null)
                    DvijaText(place.nameEn)
                }
            }
        }

        Section(R.string.settings_section_data) {
            DvijaText(
                stringResource(R.string.backup_help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.S8)) {
                OutlinedButton(
                    onClick = { exportLauncher.launch("dwija-backup.json") },
                    shape = Radius.Shape,
                    modifier = Modifier.weight(Grid.Equal).height(Size.TouchTarget).testTag("backup_export"),
                ) { DvijaText(stringResource(R.string.backup_export)) }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                    shape = Radius.Shape,
                    modifier = Modifier.weight(Grid.Equal).height(Size.TouchTarget).testTag("backup_import"),
                ) { DvijaText(stringResource(R.string.backup_import)) }
            }
            message?.let { DvijaText(stringResource(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("backup_message")) }
        }

        Section(R.string.settings_section_about) {
            DvijaText(stringResource(R.string.settings_about_body, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodyMedium)
            DvijaText(stringResource(R.string.settings_privacy_body), style = MaterialTheme.typography.bodyMedium)
            DvijaText(stringResource(R.string.settings_privacy_paddhati), style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(Space.S8))
    }

    pendingImport?.let { text ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            shape = Radius.Shape,
            title = { DvijaText(stringResource(R.string.backup_import_confirm_title)) },
            text = { DvijaText(stringResource(R.string.backup_import_confirm_body)) },
            confirmButton = {
                Button(onClick = {
                    pendingImport = null
                    scope.launch {
                        message = if (viewModel.importBackup(text)) R.string.backup_import_done else R.string.backup_import_failed
                    }
                }, shape = Radius.Shape, modifier = Modifier.testTag("confirm_import")) { DvijaText(stringResource(R.string.backup_import_confirm_action)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingImport = null }, shape = Radius.Shape) { DvijaText(stringResource(R.string.action_cancel)) }
            },
        )
    }

    pendingAshrama?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingAshrama = null },
            shape = Radius.Shape,
            title = { DvijaText(stringResource(R.string.settings_ashrama_change_title)) },
            text = { DvijaText(stringResource(R.string.settings_ashrama_change_body)) },
            confirmButton = {
                Button(onClick = {
                    viewModel.changeAshrama(target)
                    pendingAshrama = null
                }, shape = Radius.Shape, modifier = Modifier.testTag("confirm_ashrama")) { DvijaText(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingAshrama = null }, shape = Radius.Shape) { DvijaText(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun Section(title: Int, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = Space.S4), verticalArrangement = Arrangement.spacedBy(Space.S8)) {
        SectionTitle(sectionIcon(title), title)
        content()
    }
}

private fun sectionIcon(title: Int): Int = when (title) {
    R.string.settings_section_ashrama -> R.drawable.ic_person
    R.string.settings_section_paddhati -> R.drawable.ic_menu_book
    R.string.settings_section_activities -> R.drawable.ic_today
    R.string.household_title -> R.drawable.ic_home
    R.string.settings_section_goals -> R.drawable.ic_self_improvement
    R.string.settings_section_reminders -> R.drawable.ic_schedule
    R.string.settings_section_theme -> R.drawable.ic_wb_sunny
    R.string.settings_section_panchanga -> R.drawable.ic_today
    R.string.settings_section_data -> R.drawable.ic_library_books
    else -> R.drawable.ic_menu_book
}

@Composable
private fun Toggle(label: Int, checked: Boolean, testTag: String, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(Size.TouchTarget).testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DvijaText(stringResource(label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(Grid.Equal))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** A daily japa goal: optional preset counts, and a field for a custom count. Tapping the chosen preset clears it. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun GoalField(label: Int, goal: Long?, activityId: String, viewModel: SettingsViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(Space.S8)) {
        DvijaText(stringResource(label), style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.S8),
            verticalArrangement = Arrangement.spacedBy(Space.S4),
        ) {
            JapaPreset.entries.forEach { preset ->
                val selected = goal == preset.count
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.setGoal(activityId, if (selected) null else preset.count) },
                    label = {
                        DvijaText(
                            stringResource(R.string.japa_preset_label, JapaTargets.indianGrouping(preset.count), stringResource(presetNameRes(preset))),
                        )
                    },
                    shape = Radius.Shape,
                    modifier = Modifier.testTag("preset_${activityId}_${preset.name.lowercase()}"),
                )
            }
        }
        OutlinedTextField(
            value = goal?.toString().orEmpty(),
            onValueChange = { text -> viewModel.setGoal(activityId, text.filter(Char::isDigit).toLongOrNull()) },
            label = { DvijaText(stringResource(R.string.japa_custom_goal)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = Radius.Shape,
            modifier = Modifier.fillMaxWidth().testTag("goal_$activityId"),
        )
    }
}

private fun ashramaRes(a: Ashrama?): Int = when (a) {
    Ashrama.BRAHMACHARI -> R.string.ashrama_brahmachari
    Ashrama.GRIHASTHA -> R.string.ashrama_grihastha
    null -> R.string.review_not_set
}

private fun householdRes(obs: HouseholdObservance): Int = when (obs) {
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
