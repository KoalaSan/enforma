package com.example.enforma.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.data.Exercise
import com.example.enforma.data.RoutineExercise
import com.example.enforma.data.allExercises
import com.example.enforma.data.exerciseById
import com.example.enforma.data.label
import com.example.enforma.ui.components.ConfirmDialog
import com.example.enforma.ui.components.ExerciseFigure
import com.example.enforma.util.estimateCalories
import com.example.enforma.util.exerciseRank
import com.example.enforma.util.formatCalories
import com.example.enforma.util.formatProgressionTarget
import com.example.enforma.util.formatVolume
import com.example.enforma.util.progressionTarget
import com.example.enforma.util.rankTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    exerciseId: String,
) {
    val appData by viewModel.appData.collectAsState()
    val exercise = exerciseById(exerciseId, appData.customExercises)
    var showRoutinePicker by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Exercise?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    if (exercise == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text("Ejercicio") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            })
            Text("No se encontró el ejercicio.", modifier = Modifier.padding(20.dp))
        }
        return
    }

    val isFavorite = exercise.id in appData.favoriteExercises
    val rank = exerciseRank(appData.setLogs, allExercises(appData.customExercises), exercise.id)
    val rankDetailText = listOfNotNull(
        rank.bestWeightKg?.let { best -> "Mejor peso ${"%.1f".format(best)} kg" },
        rank.bestReps.takeIf { it > 0 }?.let { best -> "Mejor serie $best reps" },
    ).ifEmpty { listOf("Entrena este ejercicio para subir de nivel.") }.joinToString(" · ")
    var noteText by remember(exerciseId) { mutableStateOf(appData.exerciseNotes[exerciseId].orEmpty()) }
    var noteHadFocus by remember(exerciseId) { mutableStateOf(false) }
    val target = remember(appData.setLogs, exerciseId) {
        progressionTarget(appData.setLogs, exerciseId)
    }

    LaunchedEffect(exerciseId, appData.exerciseNotes[exerciseId]) {
        if (!noteHadFocus) noteText = appData.exerciseNotes[exerciseId].orEmpty()
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = { Text(exercise.name) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                if (exercise.isCustom) {
                    IconButton(onClick = { editing = exercise }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar ejercicio")
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar ejercicio")
                    }
                }
                IconButton(onClick = { viewModel.toggleExerciseFavorite(exercise.id) }) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        )
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            ) {
                ExerciseFigure(exercise = exercise, modifier = Modifier.fillMaxWidth().size(230.dp).padding(12.dp))
            }
            Text(exercise.description, style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, enabled = false, label = { Text(exercise.muscleGroup.label) })
                AssistChip(onClick = {}, enabled = false, label = { Text(exercise.equipment.label) })
                AssistChip(onClick = {}, enabled = false, label = {
                    Text(exercise.difficulty.name.lowercase().replaceFirstChar { it.uppercase() })
                })
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nivel $rank.level · ${rankTitle(rank.level)}", fontWeight = FontWeight.Bold)
                        Text("${rank.xp} XP", style = MaterialTheme.typography.labelLarge)
                    }
                    LinearProgressIndicator(progress = { rank.progress }, modifier = Modifier.fillMaxWidth())
                    Text(
                        "${rank.sets} series · ${rank.reps} repeticiones · ${formatVolume(rank.volumeKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        rankDetailText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sobrecarga progresiva local", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    if (target != null) {
                        Text(
                            "${target.action}: ${formatProgressionTarget(target)}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(target.reason, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text(
                            "Registra al menos una serie completada para calcular tu próximo objetivo.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cómo hacerlo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                exercise.instructions.forEachIndexed { index, instruction ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "${index + 1}.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(instruction, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
            if (exercise.tip.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Consejo", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(exercise.tip, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { value ->
                            noteText = value
                            viewModel.saveExerciseNote(exerciseId, value)
                        },
                        label = { Text("Nota personal") },
                        modifier = Modifier.fillMaxWidth().onFocusChanged { focusState ->
                            noteHadFocus = focusState.isFocused
                        },
                        minLines = 3,
                    )
                    Text(
                        "Se guarda automáticamente.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Gasto estimado", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${formatCalories(estimateCalories(exercise.met, appData.settings.weightKg, 600))} en 10 minutos",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Estimación orientativa según tu peso configurado.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(onClick = { showRoutinePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Añadir a una rutina personalizada")
            }
        }
    }

    if (showRoutinePicker) {
        val customRoutines = appData.customRoutines
        AlertDialog(
            onDismissRequest = { showRoutinePicker = false },
            title = { Text("Añadir a rutina") },
            text = {
                Column {
                    if (customRoutines.isEmpty()) {
                        Text("Todavía no tienes rutinas personalizadas. Crea una desde la pestaña Rutinas.")
                    } else {
                        customRoutines.forEach { routine ->
                            TextButton(
                                onClick = {
                                    viewModel.saveRoutine(
                                        routine.copy(
                                            exercises = routine.exercises + RoutineExercise(
                                                exerciseId = exercise.id,
                                                sets = 3,
                                                restSeconds = appData.settings.defaultRestSeconds,
                                            ),
                                        ),
                                    )
                                    showRoutinePicker = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(routine.name, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showRoutinePicker = false }) { Text("Cerrar") } },
        )
    }

    editing?.let { current ->
        CustomExerciseDialog(
            exercise = current,
            onDismiss = { editing = null },
            onSave = { saved ->
                viewModel.saveCustomExercise(saved)
                editing = null
            },
        )
    }
    if (showDelete) {
        ConfirmDialog(
            title = "Eliminar ejercicio",
            message = "Se quitará de favoritos y de tus rutinas personalizadas.",
            confirmLabel = "Eliminar",
            onConfirm = {
                viewModel.deleteCustomExercise(exercise.id)
                showDelete = false
                navController.popBackStack()
            },
            onDismiss = { showDelete = false },
        )
    }
}
