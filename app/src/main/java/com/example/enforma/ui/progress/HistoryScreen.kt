package com.example.enforma.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.data.Movement
import com.example.enforma.data.SessionMode
import com.example.enforma.data.SessionRecord
import com.example.enforma.data.label
import com.example.enforma.ui.components.ConfirmDialog
import com.example.enforma.ui.components.EmptyState
import com.example.enforma.util.formatCalories
import com.example.enforma.util.formatClock
import com.example.enforma.util.formatDate
import com.example.enforma.util.formatTime
import com.example.enforma.util.totalMinutes
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    var filter by remember { mutableStateOf<SessionMode?>(null) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    var detail by remember { mutableStateOf<SessionRecord?>(null) }
    var editing by remember { mutableStateOf<SessionRecord?>(null) }

    val sessions = appData.sessions.filter { filter == null || it.mode == filter }.sortedByDescending { it.startTime }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Historial") },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
        )
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (listOf<SessionMode?>(null) + SessionMode.entries).forEach { mode ->
                FilterChip(
                    selected = filter == mode,
                    onClick = { filter = mode },
                    label = { Text(mode?.label() ?: "Todas") },
                )
            }
        }
        if (sessions.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.History,
                title = "Sin sesiones",
                description = "Completa un entrenamiento y aparecerá aquí.",
                movement = Movement.CARRERA,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        "${sessions.size} sesiones · ${totalMinutes(sessions)} minutos en total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(sessions, key = { it.id }) { session ->
                    Card(modifier = Modifier.fillMaxWidth(), onClick = { detail = session }) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.routineName, fontWeight = FontWeight.Bold)
                                Text(
                                    "${formatDate(session.startTime)} · ${formatTime(session.startTime)} · ${session.mode.label()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                Text(formatClock(session.durationSeconds), fontWeight = FontWeight.Bold)
                                Text(formatCalories(session.calories), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { editing = session }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { pendingDelete = session.id }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { id ->
        ConfirmDialog(
            title = "Eliminar sesión",
            message = "¿Quieres borrar esta sesión de tu historial?",
            confirmLabel = "Eliminar",
            onConfirm = { viewModel.deleteSession(id); pendingDelete = null },
            onDismiss = { pendingDelete = null },
        )
    }
    detail?.let { session ->
        val savedNote = appData.sessionNotes[session.id] ?: session.note
        val savedMood = appData.sessionMood[session.id]
        val savedEffort = appData.sessionEffort[session.id]
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(session.routineName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Fecha: ${formatDate(session.startTime)} a las ${formatTime(session.startTime)}")
                    Text("Duración: ${formatClock(session.durationSeconds)}")
                    Text("Calorías: ${formatCalories(session.calories)}")
                    Text("Ejercicios: ${session.exercisesCompleted} de ${session.totalExercises}")
                    Text("Modalidad: ${session.mode.label()}")
                    if (savedNote.isNotBlank()) Text("Nota: $savedNote")
                    savedMood?.let { Text("Ánimo: $it/5") }
                    savedEffort?.let { Text("Esfuerzo: $it/10") }
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { detail = null }) { Text("Cerrar") }
                    TextButton(onClick = { editing = session; detail = null }) { Text("Editar") }
                }
            },
        )
    }
    editing?.let { session ->
        SessionEditDialog(
            session = session,
            initialNote = appData.sessionNotes[session.id] ?: session.note,
            initialMood = appData.sessionMood[session.id]?.coerceIn(1, 5) ?: 3,
            initialEffort = appData.sessionEffort[session.id]?.coerceIn(1, 10) ?: 5,
            onDismiss = { editing = null },
            onSave = { note, mood, effort ->
                viewModel.saveSessionNote(session.id, note)
                viewModel.saveSessionMood(session.id, mood)
                viewModel.saveSessionEffort(session.id, effort)
                editing = null
            },
        )
    }
}

@Composable
private fun SessionEditDialog(
    session: SessionRecord,
    initialNote: String,
    initialMood: Int,
    initialEffort: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int) -> Unit,
) {
    var note by remember { mutableStateOf(initialNote) }
    var mood by remember { mutableStateOf(initialMood) }
    var effort by remember { mutableStateOf(initialEffort) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar sesión") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(session.routineName, fontWeight = FontWeight.Bold)
                Text(
                    "${formatDate(session.startTime)} · ${formatTime(session.startTime)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
                Text("Ánimo: $mood/5", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = mood.toFloat(),
                    onValueChange = { mood = it.roundToInt() },
                    valueRange = 1f..5f,
                    steps = 4,
                )
                Text("Esfuerzo: $effort/10", style = MaterialTheme.typography.bodySmall)
                Slider(
                    value = effort.toFloat(),
                    onValueChange = { effort = it.roundToInt() },
                    valueRange = 1f..10f,
                    steps = 9,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(note.trim(), mood, effort) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
