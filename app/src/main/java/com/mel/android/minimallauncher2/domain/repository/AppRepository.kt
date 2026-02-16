package com.mel.android.minimallauncher2.domain.repository

import com.mel.android.minimallauncher2.domain.model.AppModel
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    /** Observable stream of all installed apps, sorted alphabetically. */
    fun getInstalledApps(): Flow<List<AppModel>>

    /** Observable stream of apps marked as shortcuts. Max 6-8 items recommended for 2:3 screen. */
    fun getShortcuts(): Flow<List<AppModel>>

    /** Adds an app to the shortcut list. Should check for capacity limits. */
    suspend fun addShortcut(app: AppModel): Result<Unit>

    /** Removes an app from the shortcut list. */
    suspend fun removeShortcut(app: AppModel)

    /** Launches the specified app. */
    fun launchApp(app: AppModel)
}
