package com.koalasa.enforma.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun Modifier.horizontalSwipe(
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    enabled: Boolean = true,
    threshold: Dp = 56.dp,
): Modifier {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    return pointerInput(enabled, thresholdPx, onSwipeLeft, onSwipeRight) {
        if (!enabled) return@pointerInput
        var totalDrag = 0f
        var handled = false
        detectHorizontalDragGestures(
            onDragEnd = {
                totalDrag = 0f
                handled = false
            },
            onDragCancel = {
                totalDrag = 0f
                handled = false
            },
            onHorizontalDrag = { _, dragAmount ->
                if (!handled) {
                    totalDrag += dragAmount
                    if (abs(totalDrag) >= thresholdPx) {
                        handled = true
                        if (totalDrag < 0f) onSwipeLeft() else onSwipeRight()
                    }
                }
            },
        )
    }
}
