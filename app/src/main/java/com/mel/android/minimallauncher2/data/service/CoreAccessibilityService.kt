package com.mel.android.minimallauncher2.data.service

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import com.mel.android.minimallauncher2.data.repository.SettingsRepositoryImpl
import com.mel.android.minimallauncher2.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CoreAccessibilityService : AccessibilityService() {

    private lateinit var settingsRepository: SettingsRepository
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var isRemappingEnabled = false

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepositoryImpl(applicationContext)
        serviceScope.launch {
            settingsRepository.isKeyRemappingEnabled().collect {
                isRemappingEnabled = it
            }
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!isRemappingEnabled) {
            return super.onKeyEvent(event)
        }

        val keyCode = event.keyCode

        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_APP_SWITCH) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (keyCode) {
                    KeyEvent.KEYCODE_BACK -> performGlobalAction(GLOBAL_ACTION_RECENTS)
                    KeyEvent.KEYCODE_APP_SWITCH -> performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
            return true
        }
        return super.onKeyEvent(event)
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {
        // Not used
    }

    override fun onInterrupt() {
        // Not used
    }
}
