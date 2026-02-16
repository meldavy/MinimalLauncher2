package com.mel.android.minimallauncher2.ui.home

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mel.android.minimallauncher2.domain.model.AppModel
import com.mel.android.minimallauncher2.ui.components.TextOnlyItem
import com.mel.android.minimallauncher2.ui.util.onSwipeVertical

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    alignment: String,
    onNavigateToAppList: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var appToRemove by remember { mutableStateOf<AppModel?>(null) }

    val horizontalAlignment = if (alignment == "Left") Alignment.Start else Alignment.End
    val textAlign = if (alignment == "Left") TextAlign.Start else TextAlign.End

    Column(
        modifier = Modifier
            .fillMaxSize()
            .onSwipeVertical(
                onSwipeUp = onNavigateToAppList,
                onSwipeDown = { viewModel.expandNotifications() }
            )
            .padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.Top
    ) {
        // Upper part of the screen (Time and Date) - Long tap opens settings
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f) // Takes available space above shortcuts
                .combinedClickable(
                    onClick = { /* Do nothing on single tap */ },
                    onLongClick = onNavigateToSettings
                )
                .padding(horizontal = 24.dp),
            horizontalAlignment = horizontalAlignment
        ) {
            Text(
                text = uiState.time,
                style = MaterialTheme.typography.displayMedium,
                textAlign = textAlign
            )
            Text(
                text = "${uiState.dayOfWeek}, ${uiState.date}",
                style = MaterialTheme.typography.titleMedium,
                textAlign = textAlign
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column {
            uiState.shortcuts.forEach { app ->
                TextOnlyItem(
                    label = app.label,
                    onTap = { viewModel.launchApp(app) },
                    onLongPress = { appToRemove = app },
                    alignment = alignment
                )
            }
        }
    }

    appToRemove?.let { app ->
        AlertDialog(
            onDismissRequest = { appToRemove = null },
            title = { Text("Remove Shortcut") },
            text = { Text("Remove ${app.label} from shortcuts?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeFromShortcuts(app)
                    appToRemove = null
                }) {
                    Text("REMOVE", color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { appToRemove = null }) {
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
