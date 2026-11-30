package com.example.enforma.ui.generator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.Routes
import com.example.enforma.data.Exercise
import com.example.enforma.data.Equipment
import com.example.enforma.data.allExercises
import com.example.enforma.data.normalizeHomeEquipment
import com.example.enforma.data.toggleHomeEquipment
import com.example.enforma.ui.components.EquipmentSelector
import com.example.enforma.ui.components.ExerciseThumb
import com.example.enforma.ui.components.HudBadge
import com.example.enforma.util.GeneratedWorkout
import com.example.enforma.util.generateWorkouts
import com.example.enforma.util.toRoutine

private val PageSize = 24

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneratorScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    var selectedEquipment by remember {
        mutableStateOf(normalizeHomeEquipment(appData.settings.homeEquipment))
    }
    var durationFilter by remember { mutableStateOf<Int?>(null) }
    var page by remember { mutableStateOf(0) }

    fun toggleEquipment(equipment: Equipment) {
        selectedEquipment = toggleHomeEquipment(selectedEquipment, equipment)
        page = 0
    }

    val catalog = remember(appData.customExercises) { allExercises() + appData.customExercises }
    val workouts = remember(catalog, selectedEquipment) {
        generateWorkouts(catalog, selectedEquipment, 1000)
    }
    val filtered = remember(workouts, durationFilter) {
        if (durationFilter == null) workouts else workouts.filter { it.durationMinutes == durationFilter }
    }
    val visible = filtered.drop(page * PageSize).take(PageSize)
    val exercisesById = remember(catalog) { catalog.associateBy { it.id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Generador 1000", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HudBadge(text = "SISTEMA // 1000 PROTOCOLOS")
                    Text(
                        "Genera entrenamientos nuevos con los ejercicios que ya tienes. Cambia el material o la duración y guarda el que te guste.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text("Material disponible", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    EquipmentSelector(
                        selected = selectedEquipment,
                        onToggle = { toggleEquipment(it) },
                    )
                    Text("Duración", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = durationFilter == null,
                            onClick = { durationFilter = null; page = 0 },
                            label = { Text("Todas") },
                        )
                        listOf(5, 10, 15, 20).forEach { minutes ->
                            FilterChip(
                                selected = durationFilter == minutes,
                                onClick = { durationFilter = minutes; page = 0 },
                                label = { Text("$minutes min") },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { page = if ((page + 1) * PageSize >= filtered.size) 0 else page + 1 },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Ver otros")
                        }
                        Text(
                            "${filtered.size} resultados",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            items(visible, key = { it.seed }) { workout ->
                GeneratedWorkoutCard(
                    workout = workout,
                    exercisesById = exercisesById,
                    onStart = {
                        val routine = workout.toRoutine(catalog)
                        viewModel.saveRoutine(routine)
                        navController.navigate(Routes.routineDetail(routine.id))
                    },
                )
            }
        }
    }
}

@Composable
private fun GeneratedWorkoutCard(
    workout: GeneratedWorkout,
    exercisesById: Map<String, Exercise>,
    onStart: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HudBadge(text = "${workout.durationMinutes} MIN · ${workout.sets}×${workout.reps} · ${workout.focus.uppercase()}")
            Text(workout.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                workout.exerciseIds.take(5).forEach { id ->
                    exercisesById[id]?.let { exercise ->
                        ExerciseThumb(exercise = exercise, modifier = Modifier.size(56.dp))
                    }
                }
            }
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(44.dp)) {
                Text("Guardar y ver rutina")
            }
        }
    }
}
