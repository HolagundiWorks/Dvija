package com.hcworks.madhvadvija.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hcworks.madhvadvija.container.AppContainer
import com.hcworks.madhvadvija.data.BackupCodec
import com.hcworks.madhvadvija.data.PracticeDatabase
import com.hcworks.madhvadvija.domain.ActivityCatalogue
import com.hcworks.madhvadvija.domain.ActivityCategory
import com.hcworks.madhvadvija.domain.Ashrama
import com.hcworks.madhvadvija.domain.DateKeys
import com.hcworks.madhvadvija.domain.HouseholdObservance
import com.hcworks.madhvadvija.domain.PanchangaPlaces
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SettingsState(
    val loaded: Boolean = false,
    val ashrama: Ashrama? = null,
    val categories: Map<ActivityCategory, Boolean> = emptyMap(),
    val household: Set<HouseholdObservance> = emptySet(),
    val gayatriGoal: Long? = null,
    val namaGoal: Long? = null,
    val reminders: Boolean = false,
    val theme: String = "system",
    /** The place the calculated panchanga is worked out for. */
    val panchangaPlaceId: String = PanchangaPlaces.DEFAULT.id,
    /** The ritual paddhati; null when not selected. */
    val paddhatiId: String? = null,
)

/** Settings (spec section 4). Each change goes through SettingsRepository, so history is kept. */
class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                container.database.profiles().observeProfile(PracticeDatabase.PROFILE_ID),
                container.database.profiles().observeProfileActivities(PracticeDatabase.PROFILE_ID),
                container.panchangaSettings.place,
            ) { profile, activities, place ->
                val byId = activities.associateBy { it.activityDefinitionId }
                fun on(id: String) = byId[id]?.enabled == true
                SettingsState(
                    loaded = profile != null,
                    ashrama = profile?.currentAshrama?.let { runCatching { Ashrama.valueOf(it) }.getOrNull() },
                    categories = mapOf(
                        ActivityCategory.SANDHYA to on("sandhya"),
                        ActivityCategory.PUJA to on("puja"),
                        ActivityCategory.JAPA to (on("japa_gayatri") || on("japa_nama")),
                        ActivityCategory.SVADHYAYA to on("svadhyaya"),
                        ActivityCategory.STOTRA to on("stotra"),
                    ),
                    household = HouseholdObservance.entries.filter { on("household_${it.name.lowercase()}") }.toSet(),
                    gayatriGoal = byId["japa_gayatri"]?.goal,
                    namaGoal = byId["japa_nama"]?.goal,
                    reminders = byId["sandhya"]?.reminderConfig != null,
                    theme = profile?.theme ?: "system",
                    panchangaPlaceId = place.id,
                    paddhatiId = profile?.paddhatiId,
                )
            }.collect { _state.value = it }
        }
    }

    private val today get() = DateKeys.today()

    fun changeAshrama(to: Ashrama) {
        viewModelScope.launch { container.settings.changeAshrama(to, System.currentTimeMillis(), today) }
    }

    fun setPaddhati(paddhatiId: String?) {
        viewModelScope.launch { container.settings.changePaddhati(paddhatiId, System.currentTimeMillis()) }
    }

    fun setCategory(category: ActivityCategory, on: Boolean) {
        viewModelScope.launch { container.settings.setCategoryEnabled(category, on, today) }
    }

    fun setHousehold(observance: HouseholdObservance, on: Boolean) {
        viewModelScope.launch { container.settings.setHouseholdEnabled(observance, on, today) }
    }

    fun setGoal(activityId: String, goal: Long?) {
        viewModelScope.launch { container.settings.setGoal(activityId, goal?.takeIf { it > 0 }) }
    }

    fun setReminders(on: Boolean) {
        viewModelScope.launch {
            container.settings.setSandhyaReminders(on)
            container.reminders.apply(on)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { container.settings.setTheme(theme) }
    }

    /** Household ids for the switch list, in catalogue order. */
    val householdOrder: List<HouseholdObservance> get() = ActivityCatalogue.household.mapNotNull { it.householdObservance }

    /** The backup file's text for this profile. Nothing leaves the device; the UI writes it where the user chose. */
    suspend fun exportBackup(): String =
        BackupCodec.encode(container.settings.exportSnapshot(), System.currentTimeMillis())

    /**
     * Replaces this device's records with a backup. Returns false if the text is not a valid backup for this profile,
     * and changes nothing in that case.
     */
    suspend fun importBackup(text: String): Boolean {
        val snapshot = runCatching { BackupCodec.decode(text) }.getOrNull() ?: return false
        return runCatching {
            container.settings.restoreSnapshot(snapshot)
            container.profiles.refreshDay(DateKeys.today())
            container.reminders.apply(snapshot.profileActivities.any { it.activityDefinitionId == "sandhya" && it.reminderConfig != null })
            true
        }.getOrElse { false }
    }

    fun setPanchangaPlace(id: String) {
        viewModelScope.launch { container.panchangaSettings.setPlace(id) }
    }
}
