package com.mel.android.minimallauncher2.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mel.android.minimallauncher2.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private val keyRemappingEnabledKey = booleanPreferencesKey("key_remapping_enabled")
    private val selectedFontKey = stringPreferencesKey("selected_font")
    private val alignmentKey = stringPreferencesKey("alignment")

    override fun isKeyRemappingEnabled(): Flow<Boolean> = context.settingsDataStore.data.map { preferences ->
        preferences[keyRemappingEnabledKey] ?: false
    }

    override suspend fun setKeyRemappingEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[keyRemappingEnabledKey] = enabled
        }
    }

    override fun getSelectedFont(): Flow<String> = context.settingsDataStore.data.map { preferences ->
        preferences[selectedFontKey] ?: "Default"
    }

    override suspend fun setSelectedFont(fontName: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[selectedFontKey] = fontName
        }
    }

    override fun getAlignment(): Flow<String> = context.settingsDataStore.data.map { preferences ->
        preferences[alignmentKey] ?: "Right"
    }

    override suspend fun setAlignment(alignment: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[alignmentKey] = alignment
        }
    }
}
