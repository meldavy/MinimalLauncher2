package com.mel.android.minimallauncher2.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** Observable stream of the remapping toggle state. */
    fun isKeyRemappingEnabled(): Flow<Boolean>

    /** Sets the remapping toggle state. */
    suspend fun setKeyRemappingEnabled(enabled: Boolean)

    /** Observable stream of the selected font name. */
    fun getSelectedFont(): Flow<String>

    /** Sets the selected font name. */
    suspend fun setSelectedFont(fontName: String)

    /** Observable stream of the text alignment. "Left" or "Right". */
    fun getAlignment(): Flow<String>

    /** Sets the text alignment. */
    suspend fun setAlignment(alignment: String)
}
