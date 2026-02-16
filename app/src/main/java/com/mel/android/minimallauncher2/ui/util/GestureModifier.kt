package com.mel.android.minimallauncher2.ui.util

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

fun Modifier.onSwipeVertical(
    onSwipeUp: () -> Unit = {},
    onSwipeDown: () -> Unit = {},
    threshold: Float = 40f
): Modifier = this.pointerInput(Unit) {
    var totalDrag = 0f
    var hasTriggered = false
    detectDragGestures(
        onDragStart = { 
            totalDrag = 0f 
            hasTriggered = false
        },
        onDragEnd = { },
        onDragCancel = { },
        onDrag = { change, dragAmount ->
            change.consume()
            if (!hasTriggered) {
                totalDrag += dragAmount.y
                if (abs(totalDrag) > threshold) {
                    hasTriggered = true
                    if (totalDrag < 0) {
                        onSwipeUp()
                    } else {
                        onSwipeDown()
                    }
                }
            }
        }
    )
}
