package com.mel.android.minimallauncher2.ui.applist

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import com.mel.android.minimallauncher2.domain.model.AppModel
import com.mel.android.minimallauncher2.ui.components.PaginationPips
import com.mel.android.minimallauncher2.ui.components.TextOnlyItem
import com.mel.android.minimallauncher2.ui.util.onSwipeVertical

@Composable
fun AppListScreen(
    viewModel: AppListViewModel,
    alignment: String,
    onBackToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var appMenuShow by remember { mutableStateOf<AppModel?>(null) }

    val horizontalAlignment = if (alignment == "Left") Alignment.Start else Alignment.End
    val pipsAlignment = if (alignment == "Left") Alignment.CenterEnd else Alignment.CenterStart
    val pipsPaddingModifier = if (alignment == "Left") Modifier.padding(end = 16.dp) else Modifier.padding(start = 16.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSwipeVertical(
                onSwipeUp = { viewModel.nextPage() },
                onSwipeDown = {
                    if (uiState.currentPageIndex == 0) {
                        onBackToHome()
                    } else {
                        viewModel.prevPage()
                    }
                }
            )
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.onBackground
            )
        } else {
            // Pagination Pips
            if (uiState.pages.isNotEmpty()) {
                PaginationPips(
                    totalPages = uiState.pages.size,
                    currentPageIndex = uiState.currentPageIndex,
                    modifier = Modifier
                        .align(pipsAlignment)
                        .then(pipsPaddingModifier)
                )

                // App list
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 34.dp),
                    horizontalAlignment = horizontalAlignment
                ) {
                    val currentPageApps = remember(uiState.pages, uiState.currentPageIndex) {
                        uiState.pages.getOrNull(uiState.currentPageIndex) ?: emptyList()
                    }
                    currentPageApps.forEach { app ->
                        key(app.packageName + app.label) {
                            TextOnlyItem(
                                label = app.label,
                                onTap = { viewModel.launchApp(app) },
                                onLongPress = {
                                    appMenuShow = app
                                },
                                alignment = alignment
                            )
                        }
                    }
                }
            }
        }
    }

    appMenuShow?.let { app ->
        AlertDialog(
            onDismissRequest = { appMenuShow = null },
            title = { Text(app.label) },
            text = {
                Column {
                    TextButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            viewModel.addToShortcuts(app)
                            appMenuShow = null
                        },
                        enabled = !app.isShortcut
                    ) {
                        Text("ADD TO SHORTCUTS", color = if (app.isShortcut) Color.Gray else Color.Black)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { appMenuShow = null }) {
                    Text("CANCEL", color = Color.Black)
                }
            },
            shape = RectangleShape,
            containerColor = Color.White,
            titleContentColor = Color.Black,
            textContentColor = Color.Black
        )
    }
}
