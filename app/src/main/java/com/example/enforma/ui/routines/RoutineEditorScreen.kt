package com.example.enforma.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.data.Difficulty
import com.example.enforma.data.Exercise
import com.example.enforma.data.Routine
import com.example.enforma.data.RoutineCategory
import com.example.enforma.data.RoutineExercise
import com.example.enforma.data.allExercises
import com.example.enforma.data.routineById
import com.example.enforma.ui.components.ExerciseThumb
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    routineId: String,
) {
    val appData by viewModel.appData.collectAsState()
    val exercises = allExercises(appData.customExercises)
    val existing = appData.customRoutines.find { it.id == routineId }

    var name by remember { mutableStateOf(existing?.name ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: RoutineCategory.PERSONALIZADA) }
    var level by remember { mutableStateOf(existing?.level ?: Difficulty.PRINCIPIANTE) }
    val items = remember { mutableStateListOf<RoutineExercise>() }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(routineId, existing?.id) {
        if (items.isEmpty() && existing != null) items.addAll(existing.exercises)
    }

    val duration = items.sumOf { it.sets * (if (it.isTimed) it.durationSeconds else 30) + it.sets * it.restSeconds } / 60

    TopAppBar(
        title = { Text(if (routineId == "new") "Nueva rutina" else "Editar rutina") },
        navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Filled.Close, contentDescription = "Cancelar")
            }
        },
        actions = {
            TextButton(
                enabled = name.isNotBlank() && items.isNotEmpty(),
                onClick = {
                    val routine = Routine(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        name = name.trim(),
                        description = description.trim().ifBlank { "Rutina personalizada" },
                        category = category,
                        level = level,
                        durationMinutes = duration.coerceAtLeast(1),
                        exercises = items.toList(),
                        isCustom = true,
                    )
                    viewModel.saveRoutine(routine)
                    navController.popBackStack()
                },
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        },
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la rutina") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
            }
            item {
                Text("Categoría", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    RoutineCategory.entries.filter { it != RoutineCategory.PERSONALIZADA }.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                        )
                    }
                }
            }
            item {
                Text("Nivel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = level == diff,
                            onClick = { level = diff },
                            label = {
                                Text(
                                    when (diff) {
                                        Difficulty.PRINCIPIANTE -> "Inicial"
                                        Difficulty.INTERMEDIO -> "Medio"
                                        Difficulty.AVANZADO -> "Avanzado"
                                    },
                                )
                            },
                        )
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Ejercicios (${items.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("≈ $duration min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            itemsIndexed(items) { index, item ->
                val exercise = exercises.find { it.id == item.exerciseId }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${index + 1}. ${exercise?.name ?: item.exerciseId}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { if (index > 0) { val x = items.removeAt(index); items.add(index - 1, x) } }) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Subir")
                            }
                            IconButton(onClick = { if (index < items.size - 1) { val x = items.removeAt(index); items.add(index + 1, x) } }) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = "Bajar")
                            }
                            IconButton(onClick = { items.removeAt(index) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Quitar")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Stepper("Series", item.sets, 1..10) { v -> items[index] = item.copy(sets = v) }
                            if (exercise?.isTimed == true) {
                                Stepper("Segundos", item.durationSeconds, 5..300, 5) { v -> items[index] = item.copy(durationSeconds = v) }
                            } else {
                                Stepper("Reps", item.reps, 1..50) { v -> items[index] = item.copy(reps = v) }
                            }
                        }
                        Stepper("Descanso (s)", item.restSeconds, 0..180, 5) { v -> items[index] = item.copy(restSeconds = v) }
                    }
                }
            }
            item {
                Button(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("  Añadir ejercicio")
                }
            }
        }
    }

    if (showPicker) {
        ExercisePickerDialog(
            exercises = exercises,
            onDismiss = { showPicker = false },
            onSelect = { exerciseId ->
                items.add(RoutineExercise(exerciseId = exerciseId, sets = 3, restSeconds = appData.settings.defaultRestSeconds))
                showPicker = false
            },
        )
    }
}

@Composable
private fun Stepper(
    label: String,
    value: Int,
    range: IntRange,
    step: Int = 1,
    onChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = { onChange((value - step).coerceIn(range)) }) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString(), fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
        IconButton(onClick = { onChange((value + step).coerceIn(range)) }) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = exercises.filter { it.name.contains(query, true) || it.muscleGroup.label.contains(query, true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir ejercicio") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Buscar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                    itemsIndexed(results) { _, exercise ->
                        TextButton(onClick = { onSelect(exercise.id) }, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ExerciseThumb(exercise = exercise, modifier = Modifier.size(40.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exercise.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${exercise.muscleGroup.label} · ${exercise.equipment.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}
