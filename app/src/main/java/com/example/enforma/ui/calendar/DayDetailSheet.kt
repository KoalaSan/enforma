package com.example.enforma.ui.calendar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.enforma.data.DayNote
import com.example.enforma.data.Routine
import com.example.enforma.data.SessionRecord
import com.example.enforma.ui.components.SwitchRow
import com.example.enforma.util.formatCalories
import com.example.enforma.util.formatClock
import com.example.enforma.util.formatTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    date: LocalDate,
    sessions: List<SessionRecord>,
    routines: List<Routine>,
    planRoutineId: String?,
    dayNote: DayNote?,
    onDismiss: () -> Unit,
    onPlanChange: (String?) -> Unit,
    onNoteChange: (String) -> Unit,
    onRestChange: (Boolean) -> Unit,
    onCompletedChange: (Boolean) -> Unit,
    onStartRoutine: (String) -> Unit,
) {
    var noteText by remember(date) { mutableStateOf(dayNote?.note.orEmpty()) }
    LaunchedEffect(date, dayNote?.note) {
        noteText = dayNote?.note.orEmpty()
    }
    val title = remember(date) {
        val formatted = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("es", "ES")))
        formatted.replaceFirstChar { it.uppercaseChar() }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            SheetLabel("Sesiones (${sessions.size})")
            if (sessions.isEmpty()) {
                Text(
                    "No hay sesiones este día.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sessions.forEach { session ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.routineName, fontWeight = FontWeight.Bold)
                                    Text(
                                        formatTime(session.startTime),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatClock(session.durationSeconds), fontWeight = FontWeight.Bold)
                                    Text(
                                        formatCalories(session.calories),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            SheetLabel("Plan del día")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = planRoutineId == null,
                    onClick = { onPlanChange(null) },
                    label = { Text("Sin plan") },
                )
                routines.forEach { routine ->
                    FilterChip(
                        selected = planRoutineId == routine.id,
                        onClick = { onPlanChange(routine.id) },
                        label = { Text(routine.name, maxLines = 1) },
                    )
                }
            }
            SheetLabel("Nota")
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Nota del día") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )
                TextButton(onClick = { onNoteChange(noteText) }) {
                    Text("Guardar nota")
                }
            }
            SwitchRow(
                title = "Descanso",
                subtitle = "Marca este día como de descanso",
                checked = dayNote?.restDay == true,
                onCheckedChange = onRestChange,
            )
            SwitchRow(
                title = "Completado",
                subtitle = "Marca la sesión planificada como hecha",
                checked = dayNote?.completed == true,
                onCheckedChange = onCompletedChange,
            )
            if (planRoutineId != null) {
                Button(
                    onClick = { onStartRoutine(planRoutineId) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  Empezar rutina")
                }
            }
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}
