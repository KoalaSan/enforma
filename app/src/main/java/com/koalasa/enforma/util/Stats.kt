package com.koalasa.enforma.util

import com.koalasa.enforma.data.GoalMetric
import com.koalasa.enforma.data.SessionRecord
import com.koalasa.enforma.data.WeekStart
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

fun sessionsInWeek(
    sessions: List<SessionRecord>,
    now: Long = System.currentTimeMillis(),
    weekStart: WeekStart = WeekStart.LUNES,
): List<SessionRecord> {
    val from = startOfWeek(now, weekStart)
    return sessions.filter { it.startTime >= from && it.startTime <= now }
}

fun sessionsToday(sessions: List<SessionRecord>, now: Long = System.currentTimeMillis()): List<SessionRecord> {
    val from = startOfDay(now)
    return sessions.filter { it.startTime >= from && it.startTime <= now }
}

fun weekMinutes(
    sessions: List<SessionRecord>,
    now: Long = System.currentTimeMillis(),
    weekStart: WeekStart = WeekStart.LUNES,
): Int = sessionsInWeek(sessions, now, weekStart).sumOf { it.durationSeconds } / 60

fun weekCalories(
    sessions: List<SessionRecord>,
    now: Long = System.currentTimeMillis(),
    weekStart: WeekStart = WeekStart.LUNES,
): Int = sessionsInWeek(sessions, now, weekStart).sumOf { it.calories }.roundToInt()

fun currentStreak(sessions: List<SessionRecord>, now: Long = System.currentTimeMillis()): Int {
    if (sessions.isEmpty()) return 0
    val days = sessions.map { dayKey(it.startTime) }.toSet()
    var cursor = LocalDate.now(ZoneId.systemDefault())
    var streak = 0
    if (cursor.toString() !in days) {
        cursor = cursor.minusDays(1)
    }
    while (cursor.toString() in days) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}

fun bestStreak(sessions: List<SessionRecord>): Int {
    val sorted = sessions.map { dayKey(it.startTime) }.toSortedSet()
    var best = 0
    var current = 0
    var previous: LocalDate? = null
    sorted.forEach { key ->
        val date = LocalDate.parse(key)
        current = if (previous != null && date == previous!!.plusDays(1)) current + 1 else 1
        best = maxOf(best, current)
        previous = date
    }
    return best
}

data class DayStat(val key: String, val label: String, val minutes: Int, val count: Int, val isToday: Boolean)

fun last7Days(sessions: List<SessionRecord>, now: Long = System.currentTimeMillis()): List<DayStat> {
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val labels = listOf("L", "M", "X", "J", "V", "S", "D")
    return (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val sessionsForDay = sessions.filter { dayKey(it.startTime) == date.toString() }
        DayStat(
            key = date.toString(),
            label = labels[date.dayOfWeek.value - 1],
            minutes = sessionsForDay.sumOf { it.durationSeconds } / 60,
            count = sessionsForDay.size,
            isToday = offset == 0,
        )
    }
}

fun last28Days(sessions: List<SessionRecord>, now: Long = System.currentTimeMillis()): List<Pair<String, Boolean>> {
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val active = sessions.map { dayKey(it.startTime) }.toSet()
    return (27 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        date.toString() to (date.toString() in active)
    }
}

fun totalMinutes(sessions: List<SessionRecord>): Int = sessions.sumOf { it.durationSeconds } / 60

fun longestSession(sessions: List<SessionRecord>): SessionRecord? = sessions.maxByOrNull { it.durationSeconds }

private fun periodStart(period: String, now: Long, weekStart: WeekStart): Long {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    return if (period.equals("mes", ignoreCase = true)) {
        date.withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
    } else {
        startOfWeek(now, weekStart)
    }
}

fun goalCurrentValue(
    metric: GoalMetric,
    period: String,
    sessions: List<SessionRecord>,
    now: Long = System.currentTimeMillis(),
    weekStart: WeekStart = WeekStart.LUNES,
): Int {
    val from = periodStart(period, now, weekStart)
    val inPeriod = sessions.filter { it.startTime >= from && it.startTime <= now }
    return when (metric) {
        GoalMetric.SESIONES -> inPeriod.size
        GoalMetric.MINUTOS -> inPeriod.sumOf { it.durationSeconds } / 60
        GoalMetric.CALORIAS -> inPeriod.sumOf { it.calories }.roundToInt()
    }
}

fun habitWeekDays(weekStart: WeekStart, now: Long = System.currentTimeMillis()): List<LocalDate> {
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val firstDay = if (weekStart == WeekStart.LUNES) 1 else 7
    val offset = (today.dayOfWeek.value - firstDay + 7) % 7
    val start = today.minusDays(offset.toLong())
    return (0..6).map { start.plusDays(it.toLong()) }
}

fun habitStreak(completedDates: List<String>, now: Long = System.currentTimeMillis()): Int {
    if (completedDates.isEmpty()) return 0
    val done = completedDates.toSet()
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    var cursor = if (today.toString() in done) today else today.minusDays(1)
    var streak = 0
    while (cursor.toString() in done) {
        streak++
        cursor = cursor.minusDays(1)
    }
    return streak
}
