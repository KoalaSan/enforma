package com.example.enforma.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.example.enforma.data.MuscleGroup
import com.example.enforma.util.MuscleBalance

@Composable
fun MuscleMap(balance: List<MuscleBalance>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val scores = balance.associateBy { it.muscle }
    val maxScore = balance.maxOfOrNull { it.score } ?: 0.0
    fun colorFor(muscle: MuscleGroup) = scores[muscle]?.let { item ->
        if (item.score <= 0.0 || maxScore <= 0.0) {
            colors.surfaceVariant
        } else {
            colors.primary.copy(alpha = (0.25 + 0.75 * (item.score / maxScore)).toFloat().coerceIn(0.25f, 1f))
        }
    } ?: colors.surfaceVariant

    Canvas(modifier = modifier.size(240.dp)) {
        val w = size.width
        val h = size.height
        val radius = CornerRadius(w * 0.05f)
        drawCircle(color = colors.surfaceVariant, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.09f))
        drawCircle(color = colorFor(MuscleGroup.HOMBROS), radius = w * 0.085f, center = Offset(w * 0.30f, h * 0.23f))
        drawCircle(color = colorFor(MuscleGroup.HOMBROS), radius = w * 0.085f, center = Offset(w * 0.70f, h * 0.23f))
        drawRoundRect(
            color = colorFor(MuscleGroup.PECHO),
            topLeft = Offset(w * 0.37f, h * 0.17f),
            size = Size(w * 0.26f, h * 0.19f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.ESPALDA),
            topLeft = Offset(w * 0.37f, h * 0.36f),
            size = Size(w * 0.26f, h * 0.09f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.CORE),
            topLeft = Offset(w * 0.38f, h * 0.46f),
            size = Size(w * 0.24f, h * 0.14f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.BRAZOS),
            topLeft = Offset(w * 0.22f, h * 0.30f),
            size = Size(w * 0.09f, h * 0.28f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.BRAZOS),
            topLeft = Offset(w * 0.69f, h * 0.30f),
            size = Size(w * 0.09f, h * 0.28f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.GLUTEOS),
            topLeft = Offset(w * 0.37f, h * 0.60f),
            size = Size(w * 0.26f, h * 0.10f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.PIERNAS),
            topLeft = Offset(w * 0.36f, h * 0.71f),
            size = Size(w * 0.12f, h * 0.26f),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = colorFor(MuscleGroup.PIERNAS),
            topLeft = Offset(w * 0.52f, h * 0.71f),
            size = Size(w * 0.12f, h * 0.26f),
            cornerRadius = radius,
        )
    }
}
