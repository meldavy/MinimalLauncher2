package com.mel.android.minimallauncher2.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppModel(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isShortcut: Boolean = false
)
