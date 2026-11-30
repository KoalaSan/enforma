package com.koalasa.enforma.util

import com.koalasa.enforma.data.SessionRecord
import com.koalasa.enforma.data.WeekStart
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

private val calendarLocale = Locale("es", "ES")

private fun weekStartDay(weekStart: WeekStart): DayOfWeek =
    if (weekStart == WeekStart.LUNES) DayOfWeek.MONDAY else DayOfWeek.SUNDAY

fun monthCells(yearMonth: YearMonth, weekStart: WeekStart): List<LocalDate?> {
    val firstDay = yearMonth.atDay(1)
    val leading = (firstDay.dayOfWeek.value - weekStartDay(weekStart).value + 7) % 7
    val days = (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
    val trailing = (7 - (leading + days.size) % 7) % 7
    return List<LocalDate?>(leading) { null } + days + List<LocalDate?>(trailing) { null }
}

fun weekCells(date: LocalDate, weekStart: WeekStart): List<LocalDate> {
    val offset = (date.dayOfWeek.value - weekStartDay(weekStart).value + 7) % 7
    val start = date.minusDays(offset.toLong())
    return (0..6).map { start.plusDays(it.toLong()) }
}

fun sessionsForDate(sessions: List<SessionRecord>, date: LocalDate): List<SessionRecord> =
    sessions.filter { Instant.ofEpochMilli(it.startTime).atZone(ZoneId.systemDefault()).toLocalDate() == date }

fun monthName(yearMonth: YearMonth): String =
    yearMonth.month.getDisplayName(TextStyle.FULL, calendarLocale).replaceFirstChar { it.uppercaseChar() }
