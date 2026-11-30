package com.koalasa.enforma.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.CalendarView
import com.koalasa.enforma.data.WeekStart
import com.koalasa.enforma.data.dayNames
import com.koalasa.enforma.ui.components.SectionTitle
import com.koalasa.enforma.ui.components.StatTile
import com.koalasa.enforma.ui.components.horizontalSwipe
import com.koalasa.enforma.ui.theme.LocalReduceMotion
import com.koalasa.enforma.util.currentStreak
import com.koalasa.enforma.util.formatCalories
import com.koalasa.enforma.util.monthCells
import com.koalasa.enforma.util.monthName
import com.koalasa.enforma.util.sessionsForDate
import com.koalasa.enforma.util.weekCells
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    val settings = appData.settings
    val sessions = appData.sessions
    val notes = remember(appData.dayNotes) { appData.dayNotes.associateBy { it.date } }
    val plans = appData.dayPlans
    val today = LocalDate.now()
    val reduceMotion = LocalReduceMotion.current

    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var weekAnchor by remember { mutableStateOf(today) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val cells = when (settings.calendarView) {
        CalendarView.MES -> monthCells(visibleMonth, settings.weekStart)
        CalendarView.SEMANA -> weekCells(weekAnchor, settings.weekStart)
    }
    val weekdayLabels = if (settings.weekStart == WeekStart.LUNES) {
        dayNames
    } else {
        listOf("Dom") + dayNames.take(6)
    }
    val monthSessions = sessions.filter { session ->
        val date = Instant.ofEpochMilli(session.startTime).atZone(ZoneId.systemDefault()).toLocalDate()
        YearMonth.from(date) == visibleMonth
    }

    fun shiftPeriod(delta: Int) {
        if (settings.calendarView == CalendarView.SEMANA) {
            weekAnchor = weekAnchor.plusWeeks(delta.toLong())
            visibleMonth = YearMonth.from(weekAnchor)
        } else {
            visibleMonth = visibleMonth.plusMonths(delta.toLong())
        }
    }

    fun goToToday() {
        visibleMonth = YearMonth.from(today)
        weekAnchor = today
        selectedDate = null
    }

    fun setView(view: CalendarView) {
        if (view == settings.calendarView) return
        if (view == CalendarView.SEMANA) {
            weekAnchor = selectedDate ?: today
        }
        visibleMonth = YearMonth.from(weekAnchor)
        viewModel.updateSettings { it.copy(calendarView = view) }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(title = { Text("Calendario", fontWeight = FontWeight.Bold) })
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = { shiftPeriod(-1) }) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = "Anterior")
            }
            Text(
                "${monthName(visibleMonth)} ${visibleMonth.year}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = { shiftPeriod(1) }) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "Siguiente")
            }
            TextButton(onClick = { goToToday() }) {
                Text("Hoy")
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = settings.calendarView == CalendarView.MES,
                onClick = { setView(CalendarView.MES) },
                label = { Text("Mes") },
            )
            FilterChip(
                selected = settings.calendarView == CalendarView.SEMANA,
                onClick = { setView(CalendarView.SEMANA) },
                label = { Text("Semana") },
            )
        }
        if (!reduceMotion) {
            Text(
                text = "Desliza el calendario para cambiar de ${if (settings.calendarView == CalendarView.SEMANA) "semana" else "mes"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            weekdayLabels.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .horizontalSwipe(
                    onSwipeLeft = { shiftPeriod(1) },
                    onSwipeRight = { shiftPeriod(-1) },
                    enabled = !reduceMotion,
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        val planId = date?.let { plans[it.toString()] }
                        CalendarDayCell(
                            date = date,
                            onClick = { date?.let { selectedDate = it } },
                            modifier = Modifier.weight(1f),
                            isSelected = date != null && date == selectedDate,
                            isToday = date == today,
                            sessionCount = date?.let { sessionsForDate(sessions, it).size } ?: 0,
                            planLabel = planId?.let { id -> routines.find { routine -> routine.id == id }?.name },
                            restDay = date?.let { notes[it.toString()]?.restDay == true } ?: false,
                            completed = date?.let { notes[it.toString()]?.completed == true } ?: false,
                            showWeekday = settings.calendarView == CalendarView.SEMANA,
                        )
                    }
                }
            }
        }
        SectionTitle("Resumen del mes", modifier = Modifier.padding(top = 16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatTile("${monthSessions.size}", "Sesiones", Icons.Filled.PlayArrow, Modifier.weight(1f))
            StatTile("${monthSessions.sumOf { it.durationSeconds } / 60}", "Minutos", Icons.Filled.Timer, Modifier.weight(1f))
            StatTile(formatCalories(monthSessions.sumOf { it.calories }), "Calorías", Icons.Filled.LocalFireDepartment, Modifier.weight(1f))
            StatTile("${currentStreak(sessions)}", "Racha", Icons.Filled.EmojiEvents, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
    }

    selectedDate?.let { date ->
        DayDetailSheet(
            date = date,
            sessions = sessionsForDate(sessions, date),
            routines = routines,
            planRoutineId = plans[date.toString()],
            dayNote = notes[date.toString()],
            onDismiss = { selectedDate = null },
            onPlanChange = { id -> viewModel.setDayPlan(date.toString(), id) },
            onNoteChange = { text -> viewModel.setDayNote(date.toString(), text) },
            onRestChange = { rest -> viewModel.setDayRest(date.toString(), rest) },
            onCompletedChange = { completed -> viewModel.setDayCompleted(date.toString(), completed) },
            onStartRoutine = { id -> navController.navigate(Routes.player(id)) },
        )
    }
}
