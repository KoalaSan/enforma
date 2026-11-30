package com.example.enforma.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.enforma.util.DayStat

@Composable
fun WeeklyBars(days: List<DayStat>, modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surfaceVariant
    val tertiary = MaterialTheme.colorScheme.tertiary
    val peak = days.maxOfOrNull { it.minutes } ?: 0
    val maxValue = maxOf(60, ((peak + 14) / 15) * 15)

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
            val barWidth = size.width / (days.size * 2f)
            days.forEachIndexed { index, day ->
                val barHeight = (day.minutes / maxValue.toFloat()) * (size.height - 16f)
                val x = index * barWidth * 2f + barWidth * 0.5f
                drawRoundRect(
                    color = surface,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                )
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = if (day.isToday) tertiary else primary,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            days.forEach { day ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(day.label, style = MaterialTheme.typography.labelMedium, fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal)
                    Text("${day.minutes}m", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun WeightChart(
    points: List<Pair<Long, Double>>,
    color: Color,
    modifier: Modifier = Modifier,
    unit: String = "kg",
    emptyMessage: String = "Registra al menos dos pesajes para ver la evolución.",
) {
    if (points.size < 2) {
        Text(emptyMessage, style = MaterialTheme.typography.bodySmall, modifier = modifier.padding(16.dp))
        return
    }
    val values = points.map { it.second }
    val min = values.minOrNull()!! - 0.5
    val max = values.maxOrNull()!! + 0.5
    val range = (max - min).coerceAtLeast(1.0)
    Canvas(modifier = modifier.fillMaxWidth().height(180.dp)) {
        val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width
        drawLine(
            color = Color.Gray.copy(alpha = 0.3f),
            start = Offset(0f, size.height - 2f),
            end = Offset(size.width, size.height - 2f),
            strokeWidth = 2f,
        )
        val coords = points.mapIndexed { index, pair ->
            val x = index * stepX
            val y = size.height - ((pair.second - min) / range * size.height).toFloat()
            Offset(x, y.coerceIn(0f, size.height))
        }
        coords.zipWithNext().forEach { (a, b) ->
            drawLine(color = color, start = a, end = b, strokeWidth = 4f)
        }
        coords.forEach { point ->
            drawCircle(color = color, radius = 6f, center = point)
            drawCircle(color = Color.White, radius = 2.5f, center = point)
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("${String.format("%.1f", min)} $unit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${String.format("%.1f", max)} $unit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ExerciseProgressChart(
    points: List<Pair<String, Double>>,
    unit: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (points.size < 2) {
        Text(
            "Registra al menos dos sesiones de este ejercicio para ver la evolución.",
            style = MaterialTheme.typography.bodySmall,
            modifier = modifier.padding(16.dp),
        )
        return
    }
    val values = points.map { it.second }
    val rawMin = values.minOrNull()!!
    val rawMax = values.maxOrNull()!!
    val padding = (rawMax - rawMin).coerceAtLeast(1.0) * 0.15
    val min = (rawMin - padding).coerceAtLeast(0.0)
    val max = rawMax + padding
    val range = (max - min).coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            val stepX = size.width / (points.size - 1)
            drawLine(
                color = Color.Gray.copy(alpha = 0.3f),
                start = Offset(0f, size.height - 2f),
                end = Offset(size.width, size.height - 2f),
                strokeWidth = 2f,
            )
            val coords = points.mapIndexed { index, pair ->
                val x = index * stepX
                val y = size.height - ((pair.second - min) / range * size.height).toFloat()
                Offset(x, y.coerceIn(0f, size.height))
            }
            coords.zipWithNext().forEach { (a, b) ->
                drawLine(color = color, start = a, end = b, strokeWidth = 4f)
            }
            coords.forEach { point ->
                drawCircle(color = color, radius = 6f, center = point)
                drawCircle(color = Color.White, radius = 2.5f, center = point)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(points.first().first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatExerciseValue(max) + " " + unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(formatExerciseValue(values.last()) + " " + unit, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

private fun formatExerciseValue(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else "%.1f".format(value)

@Composable
fun ActivityGrid(days: List<Pair<String, Boolean>>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        days.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(bottom = 5.dp)) {
                week.forEach { (_, active) ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .padding(1.dp),
                    ) {
                        androidx.compose.material3.Card(
                            shape = RoundedCornerShape(4.dp),
                            colors = androidx.compose.material3.CardDefaults.cardColors(
                                containerColor = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {}
                    }
                }
            }
        }
    }
}

@Composable
fun HeatmapGrid(days: List<Pair<String, Boolean>>, weeks: Int = 12, modifier: Modifier = Modifier) {
    val shown = days.takeLast(weeks * 7)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        shown.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { (_, active) ->
                    androidx.compose.material3.Card(
                        modifier = Modifier.size(14.dp),
                        shape = RoundedCornerShape(3.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {}
                }
            }
        }
    }
}
