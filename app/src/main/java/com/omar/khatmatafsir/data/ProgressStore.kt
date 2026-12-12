package com.omar.khatmatafsir.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "khatma_progress")

enum class Part(val suffix: String) { QURAN("q"), TAFSIR("t") }

/** State keyed by Hijri date ("1448-07-03_q"), so regenerating the schedule never wipes progress. */
class ProgressStore(private val context: Context) {
    private fun key(dayKey: String, part: Part) = booleanPreferencesKey("${dayKey}_${part.suffix}")

    val state: Flow<Preferences> = context.dataStore.data

    fun isChecked(prefs: Preferences, dayKey: String, part: Part) = prefs[key(dayKey, part)] == true

    suspend fun set(dayKey: String, part: Part, checked: Boolean) {
        context.dataStore.edit { it[key(dayKey, part)] = checked }
    }

    fun checkedMap(): Flow<Map<String, Boolean>> = state.map { p -> p.asMap().mapKeys { it.key.name }.mapValues { it.value == true } }
}
