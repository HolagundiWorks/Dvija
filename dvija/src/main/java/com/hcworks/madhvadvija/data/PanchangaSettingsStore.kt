package com.hcworks.madhvadvija.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hcworks.madhvadvija.domain.PanchangaPlace
import com.hcworks.madhvadvija.domain.PanchangaPlaces
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.panchangaSettings: DataStore<Preferences> by preferencesDataStore(name = "panchanga_settings")

/** The place the calculated panchanga uses (Settings). Defaults to Sringeri. Kept in DataStore, not in Room. */
class PanchangaSettingsStore(context: Context) {
    private val store = context.applicationContext.panchangaSettings

    val place: Flow<PanchangaPlace> = store.data.map { PanchangaPlaces.byId(it[PLACE]) }

    suspend fun setPlace(id: String) {
        store.edit { it[PLACE] = PanchangaPlaces.byId(id).id }
    }

    private companion object {
        val PLACE = stringPreferencesKey("place_id")
    }
}
