package com.koalasa.enforma.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.MuscleGroup
import com.koalasa.enforma.data.allExercises
import com.koalasa.enforma.data.label
import com.koalasa.enforma.ui.components.EmptyState
import com.koalasa.enforma.ui.components.ExerciseThumb

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf<MuscleGroup?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Exercise?>(null) }

    val exercises = allExercises(appData.customExercises).filter { exercise ->
        (group == null || exercise.muscleGroup == group) &&
            (!favoritesOnly || exercise.id in appData.favoriteExercises) &&
            (query.isBlank() || exercise.name.contains(query, true) || exercise.description.contains(query, true))
    }.sortedWith(
        compareByDescending<Exercise> { it.id in appData.favoriteExercises }
            .thenByDescending { it.isCustom }
            .thenBy { it.name }
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Ejercicios", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = Exercise(
                    id = viewModel.newId(),
                    name = "",
                    muscleGroup = MuscleGroup.CUERPO_COMPLETO,
                    description = "",
                    instructions = emptyList(),
                    isCustom = true,
                )
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Crear ejercicio")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar ejercicio") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
            )
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(selected = favoritesOnly, onClick = { favoritesOnly = !favoritesOnly }, label = { Text("Favoritos") })
                }
                (listOf<MuscleGroup?>(null) + MuscleGroup.entries).forEach { itemGroup ->
                    item {
                        FilterChip(
                            selected = group == itemGroup,
                            onClick = { group = itemGroup },
                            label = { Text(itemGroup?.label ?: "Todos") },
                        )
                    }
                }
            }
            if (exercises.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.SportsMartialArts,
                    title = "Sin resultados",
                    description = "Prueba con otra palabra o crea tu propio ejercicio con el botón +.",
                    movement = Movement.ESTIRAR,
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 20.dp,
                        top = 12.dp,
                        end = 20.dp,
                        bottom = 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(exercises, key = { it.id }) { exercise ->
                        Card(
                            onClick = { navController.navigate(Routes.exerciseDetail(exercise.id)) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ExerciseThumb(exercise = exercise, modifier = Modifier.size(62.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exercise.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${exercise.muscleGroup.label} · ${exercise.difficulty.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        if (exercise.isCustom) "Personalizado · ${exercise.equipment.label}"
                                        else exercise.equipment.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (exercise.isCustom) {
                                    IconButton(onClick = { editing = exercise }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar ejercicio")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { exercise ->
        CustomExerciseDialog(
            exercise = exercise,
            onDismiss = { editing = null },
            onSave = { saved ->
                viewModel.saveCustomExercise(saved)
                editing = null
            },
        )
    }
}
