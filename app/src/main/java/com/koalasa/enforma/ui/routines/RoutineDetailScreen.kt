package com.koalasa.enforma.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.dayNames
import com.koalasa.enforma.data.exerciseById
import com.koalasa.enforma.data.routineById
import com.koalasa.enforma.ui.components.ConfirmDialog
import com.koalasa.enforma.ui.components.ExerciseThumb
import com.koalasa.enforma.ui.components.FirstTimePhotoCollage
import com.koalasa.enforma.ui.components.HudBadge
import com.koalasa.enforma.ui.components.RoutineThumb
import com.koalasa.enforma.ui.components.categoryColor
import com.koalasa.enforma.util.formatClock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    routineId: String,
) {
    val appData by viewModel.appData.collectAsState()
    val routine = appData.customRoutines.find { it.id == routineId } ?: routineById(routineId)
    var showDelete by remember { mutableStateOf(false) }
    var showFirstWorkoutGuide by remember { mutableStateOf(false) }

    if (routine == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text("Rutina") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            })
            Text("No se encontró la rutina.", modifier = Modifier.padding(20.dp))
        }
        return
    }

    val isFavorite = routine.id in appData.favoriteRoutines

    fun startWorkout() {
        viewModel.rememberRoutine(routine.id)
        navController.navigate(Routes.player(routine.id))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(routine.name, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleRoutineFavorite(routine.id) }) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    TextButton(onClick = {
                        viewModel.archiveRoutine(routine.id)
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Filled.Archive, contentDescription = null)
                        Text("  Archivar")
                    }
                    if (routine.isCustom) {
                        IconButton(onClick = { navController.navigate(Routes.routineEditor(routine.id)) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                        }
                    }
                },
            )

            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(bottom = 88.dp),
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = categoryColor(routine.category).copy(alpha = 0.13f)),
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RoutineThumb(
                                routine = routine,
                                modifier = Modifier.size(96.dp).align(Alignment.CenterHorizontally),
                            )
                            Text(
                                routine.category.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = categoryColor(routine.category),
                                fontWeight = FontWeight.Bold,
                            )
                            Text(routine.description, style = MaterialTheme.typography.bodyMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                MetaText("${routine.durationMinutes} min", "Duración")
                                MetaText("${routine.exercises.size}", "Ejercicios")
                                MetaText("${routine.totalSets}", "Series")
                                MetaText(routine.level.name.lowercase().replaceFirstChar { it.uppercase() }, "Nivel")
                            }
                        }
                    }
                }

                item {
                    Text("Ejercicios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                itemsIndexed(routine.exercises) { index, item ->
                    val exercise = exerciseById(item.exerciseId, appData.customExercises)
                    if (exercise != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ExerciseThumb(exercise = exercise, modifier = Modifier.size(58.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${index + 1}. ${exercise.name}", fontWeight = FontWeight.Bold)
                                    Text(
                                        if (item.isTimed) "${item.sets} × ${formatClock(item.durationSeconds)}"
                                        else "${item.sets} × ${item.reps} repeticiones",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (item.restSeconds > 0) {
                                        Text(
                                            "Descanso: ${item.restSeconds} s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Añadir a mi semana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Elige los días en los que quieres hacer esta rutina.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        dayNames.forEachIndexed { index, name ->
                            FilterChip(
                                selected = appData.weeklyPlan[index.toString()] == routine.id,
                                onClick = {
                                    viewModel.setPlanDay(
                                        index,
                                        if (appData.weeklyPlan[index.toString()] == routine.id) null else routine.id,
                                    )
                                },
                                label = { Text(name) },
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                if (appData.sessions.isEmpty()) {
                    showFirstWorkoutGuide = true
                } else {
                    startWorkout()
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Text("  Empezar entrenamiento", modifier = Modifier.padding(start = 4.dp))
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Eliminar rutina",
            message = "¿Quieres eliminar «${routine.name}»? No se borrarán tus sesiones guardadas.",
            confirmLabel = "Eliminar",
            onConfirm = {
                viewModel.deleteRoutine(routine.id)
                showDelete = false
                navController.popBackStack()
            },
            onDismiss = { showDelete = false },
        )
    }

    if (showFirstWorkoutGuide) {
        AlertDialog(
            onDismissRequest = { showFirstWorkoutGuide = false },
            title = { Text("Tu primer entrenamiento") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HudBadge(text = "SISTEMA // PRIMER ENTRENAMIENTO")
                    FirstTimePhotoCollage(
                        movements = listOf(Movement.SENTADILLA, Movement.PLANCHA, Movement.ESTIRAR),
                        modifier = Modifier.fillMaxWidth().height(96.dp),
                    )
                    Text(
                        "Te guiaremos serie a serie. No hace falta correr: hazlo a tu ritmo.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "1. Sigue la figura y el temporizador de cada ejercicio.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "2. Al terminar, valora el esfuerzo y escribe una nota si quieres.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        "3. Podrás compartir tu resumen al acabar.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showFirstWorkoutGuide = false
                    startWorkout()
                }) {
                    Text("Empezar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFirstWorkoutGuide = false }) {
                    Text("Ahora no")
                }
            },
        )
    }
}

@Composable
private fun MetaText(value: String, label: String) {
    Column {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
