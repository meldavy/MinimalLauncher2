package com.mel.android.minimallauncher2.ui.home

import android.text.format.DateFormat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mel.android.minimallauncher2.domain.model.AppModel
import com.mel.android.minimallauncher2.domain.repository.AppRepository
import com.mel.android.minimallauncher2.domain.service.NotificationService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class HomeUiState(
    val time: String = "",
    val dayOfWeek: String = "",
    val date: String = "",
    val shortcuts: List<AppModel> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val repository: AppRepository,
    private val notificationService: NotificationService
) : ViewModel() {

    private val _timeFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000)
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        _timeFlow,
        repository.getShortcuts()
    ) { currentTimeMillis, shortcuts ->
        val date = Date(currentTimeMillis)
        val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "MMMdyyyy")
        val formatter = SimpleDateFormat(pattern, Locale.getDefault())
        HomeUiState(
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date),
            dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(date),
            date = formatter.format(date),
            shortcuts = shortcuts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun removeFromShortcuts(app: AppModel) {
        viewModelScope.launch {
            repository.removeShortcut(app)
        }
    }

    fun launchApp(app: AppModel) {
        repository.launchApp(app)
    }

    fun expandNotifications() {
        notificationService.expandNotifications()
    }
}
