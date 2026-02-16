package com.mel.android.minimallauncher2.ui.applist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mel.android.minimallauncher2.domain.model.AppModel
import com.mel.android.minimallauncher2.domain.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppListUiState(
    val pages: List<List<AppModel>> = emptyList(),
    val currentPageIndex: Int = 0,
    val isLoading: Boolean = false
)

class AppListViewModel(private val repository: AppRepository) : ViewModel() {

    private val _currentPageIndex = MutableStateFlow(0)
    private val ITEMS_PER_PAGE = 10

    private val pagedApps = repository.getInstalledApps()
        .map { apps -> apps.chunked(ITEMS_PER_PAGE) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<AppListUiState> = combine(
        pagedApps,
        _currentPageIndex
    ) { pages, currentIndex ->
        val safeIndex = if (pages.isEmpty()) 0 else currentIndex.coerceIn(0, pages.size - 1)
        
        AppListUiState(
            pages = pages,
            currentPageIndex = safeIndex,
            isLoading = pages.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppListUiState(isLoading = true)
    )

    fun addToShortcuts(app: AppModel) {
        viewModelScope.launch {
            repository.addShortcut(app)
        }
    }

    fun nextPage() {
        val currentState = uiState.value
        if (currentState.currentPageIndex < currentState.pages.size - 1) {
            _currentPageIndex.update { it + 1 }
        }
    }

    fun prevPage() {
        if (_currentPageIndex.value > 0) {
            _currentPageIndex.update { it - 1 }
        }
    }

    fun resetPage() {
        _currentPageIndex.value = 0
    }

    fun launchApp(app: AppModel) {
        repository.launchApp(app)
    }
}
