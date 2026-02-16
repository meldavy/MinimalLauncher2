package com.mel.android.minimallauncher2.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class SettingsModel(
    val isKeyRemappingEnabled: Boolean = false,
    val selectedFont: String = "Default",
    val alignment: String = "Right"
)
