package com.mel.android.minimallauncher2.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mel.android.minimallauncher2.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isKeyRemappingEnabled: Boolean = false,
    val selectedFont: String = "Default",
    val alignment: String = "Right"
)

class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.isKeyRemappingEnabled().collect { enabled ->
                _uiState.update { it.copy(isKeyRemappingEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            repository.getSelectedFont().collect { font ->
                _uiState.update { it.copy(selectedFont = font) }
            }
        }
        viewModelScope.launch {
            repository.getAlignment().collect { alignment ->
                _uiState.update { it.copy(alignment = alignment) }
            }
        }
    }

    fun toggleKeyRemapping(enabled: Boolean) {
        viewModelScope.launch {
            repository.setKeyRemappingEnabled(enabled)
        }
    }

    fun setSelectedFont(font: String) {
        viewModelScope.launch {
            repository.setSelectedFont(font)
        }
    }

    fun setAlignment(alignment: String) {
        viewModelScope.launch {
            repository.setAlignment(alignment)
        }
    }
}
