package com.example.enforma.util

import com.example.enforma.data.Units
import com.example.enforma.data.WeekStart
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val esLocale = Locale("es", "ES")
private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", esLocale)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", esLocale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", esLocale)

fun formatClock(totalSeconds: Int): String {
    val seconds = totalSeconds.coerceAtLeast(0)
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, secs)
    } else {
        "%02d:%02d".format(minutes, secs)
    }
}

fun formatMinutes(totalSeconds: Int): String {
    val minutes = (totalSeconds / 60f).roundToInt().coerceAtLeast(1)
    return "$minutes min"
}

fun formatDate(timestamp: Long): String =
    java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().format(dateFormatter)

fun formatShortDate(timestamp: Long): String =
    java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().format(shortDateFormatter)

fun formatTime(timestamp: Long): String =
    java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFormatter)

fun startOfDay(timestamp: Long): Long =
    java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun startOfWeek(timestamp: Long): Long = startOfWeek(timestamp, WeekStart.LUNES)

fun startOfWeek(timestamp: Long, weekStart: WeekStart): Long {
    val date = java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    val firstDay = if (weekStart == WeekStart.LUNES) 1 else 7
    val offset = (date.dayOfWeek.value - firstDay + 7) % 7
    return date.minusDays(offset.toLong()).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun dayKey(timestamp: Long): String =
    java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().toString()

fun daysSince(timestamp: Long): Long {
    val today = LocalDate.now(ZoneId.systemDefault())
    val other = java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    return java.time.temporal.ChronoUnit.DAYS.between(other, today)
}

fun weekDayIndex(timestamp: Long): Int = weekDayIndex(timestamp, WeekStart.LUNES)

fun weekDayIndex(timestamp: Long, weekStart: WeekStart): Int {
    val dayOfWeek = java.time.Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).dayOfWeek.value
    return if (weekStart == WeekStart.LUNES) dayOfWeek - 1 else dayOfWeek % 7
}

fun formatWeight(kg: Double, units: Units): String = when (units) {
    Units.METRICO -> String.format(esLocale, "%.1f kg", kg)
    Units.IMPERIAL -> String.format(esLocale, "%.1f lb", kg * 2.20462)
}

fun formatLength(cm: Double, units: Units): String = when (units) {
    Units.METRICO -> String.format(esLocale, "%.1f cm", cm)
    Units.IMPERIAL -> String.format(esLocale, "%.1f in", cm / 2.54)
}

fun formatCalories(kcal: Double): String = "${kcal.roundToInt()} kcal"

fun estimateCalories(met: Double, weightKg: Double, seconds: Int): Double =
    met * weightKg * (seconds / 3600.0) * 1.05
