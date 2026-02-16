package com.mel.android.minimallauncher2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PaginationPips(
    totalPages: Int,
    currentPageIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        repeat(totalPages) { index ->
            val isSelected = index == currentPageIndex
            Pip(isSelected = isSelected)
        }
    }
}

@Composable
private fun Pip(isSelected: Boolean) {
    val color = MaterialTheme.colorScheme.onBackground
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .then(
                if (isSelected) {
                    Modifier.background(color)
                } else {
                    Modifier.border(1.dp, color, CircleShape)
                }
            )
    )
}
