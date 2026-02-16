package com.mel.android.minimallauncher2.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mel.android.minimallauncher2.domain.model.AppModel
import com.mel.android.minimallauncher2.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shortcuts")

class AppRepositoryImpl(private val context: Context) : AppRepository {

    private val packageManager: PackageManager = context.packageManager
    private val shortcutsKey = stringSetPreferencesKey("shortcut_packages")

    override fun getInstalledApps(): Flow<List<AppModel>> = combine(
        getAllInstalledApps(),
        getShortcuts()
    ) { allApps, shortcuts ->
        val shortcutPackages = shortcuts.map { "${it.packageName}/${it.activityName}" }.toSet()
        allApps.map { app ->
            val appId = "${app.packageName}/${app.activityName}"
            app.copy(
                isShortcut = shortcutPackages.contains(appId)
            )
        }.sortedBy { it.label.lowercase() }
    }

    override fun getShortcuts(): Flow<List<AppModel>> = context.dataStore.data.map { preferences ->
        val shortcutIds = preferences[shortcutsKey] ?: emptySet()
        getAllInstalledAppsSync()
            .filter { shortcutIds.contains("${it.packageName}/${it.activityName}") }
            .map { app ->
                app.copy(
                    isShortcut = true
                )
            }
    }

    override suspend fun addShortcut(app: AppModel): Result<Unit> {
        context.dataStore.edit { preferences ->
            val currentShortcuts = preferences[shortcutsKey] ?: emptySet()
            if (currentShortcuts.size >= 8) {
                // Limit reached (spec says 6-8)
                return@edit
            }
            val newShortcuts = currentShortcuts.toMutableSet()
            newShortcuts.add("${app.packageName}/${app.activityName}")
            preferences[shortcutsKey] = newShortcuts
        }
        return Result.success(Unit)
    }

    override suspend fun removeShortcut(app: AppModel) {
        context.dataStore.edit { preferences ->
            val currentShortcuts = preferences[shortcutsKey] ?: emptySet()
            val newShortcuts = currentShortcuts.toMutableSet()
            newShortcuts.remove("${app.packageName}/${app.activityName}")
            preferences[shortcutsKey] = newShortcuts
        }
    }


    override fun launchApp(app: AppModel) {
        val intent = packageManager.getLaunchIntentForPackage(app.packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun getAllInstalledApps(): Flow<List<AppModel>> = flow {
        emit(getAllInstalledAppsSync())
    }

    private fun getAllInstalledAppsSync(): List<AppModel> {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return packageManager.queryIntentActivities(intent, 0).map { resolveInfo ->
            AppModel(
                packageName = resolveInfo.activityInfo.packageName,
                activityName = resolveInfo.activityInfo.name,
                label = resolveInfo.loadLabel(packageManager).toString()
            )
        }
    }

    private fun getQuickKeys(): Flow<Map<String, Int>> = context.dataStore.data.map { preferences ->
        val quickKeys = mutableMapOf<String, Int>()
        // This is a bit inefficient as it iterates over all preferences, 
        // but since it's a small app and DataStore is meant for small data, it should be fine.
        preferences.asMap().forEach { (key, value) ->
            if (key.name.startsWith("app_quick_key_") && value is Int) {
                val appId = key.name.removePrefix("app_quick_key_")
                quickKeys[appId] = value
            }
        }
        quickKeys
    }
}
