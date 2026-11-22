package com.hcworks.madhvadvija.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Which mutt's daily page the Panchanga card reads. The local estimate is the fallback for both. */
enum class PanchangaMutt { MANTRALAYA, VYASARAJA }

private val Context.panchangaPrefs: DataStore<Preferences> by preferencesDataStore(name = "panchanga_prefs")

/** The Panchanga source choice, kept on this device (DataStore). Not part of the practice records or backups. */
class PanchangaPrefs(context: Context) {
    private val store = context.applicationContext.panchangaPrefs
    private val key = stringPreferencesKey("mutt")

    val flow: Flow<PanchangaMutt> = store.data.map { decode(it[key]) }

    suspend fun set(mutt: PanchangaMutt) {
        store.edit { it[key] = mutt.name }
    }

    private fun decode(raw: String?): PanchangaMutt =
        runCatching { PanchangaMutt.valueOf(raw.orEmpty()) }.getOrDefault(PanchangaMutt.MANTRALAYA)
}
