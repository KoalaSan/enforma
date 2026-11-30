package com.example.enforma.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.Routes
import com.example.enforma.data.Movement
import com.example.enforma.data.RoutineCategory
import com.example.enforma.data.label
import com.example.enforma.ui.components.EmptyState
import com.example.enforma.ui.components.RoutineCard
import androidx.compose.material.icons.filled.FitnessCenter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinesScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<RoutineCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

    val filtered = routines.filter { routine ->
        routine.id !in appData.archivedRoutineIds &&
            (category == null || routine.category == category) &&
            (!favoritesOnly || routine.id in appData.favoriteRoutines) &&
            (query.isBlank() || routine.name.contains(query, true) || routine.description.contains(query, true))
    }.sortedWith(
        compareByDescending<com.example.enforma.data.Routine> { it.id in appData.favoriteRoutines }
            .thenByDescending { it.isCustom }
            .thenBy { it.name }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rutinas", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.TEMPLATES) }) {
                        Icon(Icons.Filled.Dashboard, contentDescription = "Plantillas")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Routes.routineEditor("new")) }) {
                Icon(Icons.Filled.Add, contentDescription = "Crear rutina")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar rutina") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            )
            androidx.compose.foundation.lazy.LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("Favoritas") },
                    )
                }
                (listOf<RoutineCategory?>(null) + RoutineCategory.entries).forEach { itemCategory ->
                    item {
                        FilterChip(
                            selected = category == itemCategory,
                            onClick = { category = itemCategory },
                            label = { Text(itemCategory?.label ?: "Todas") },
                        )
                    }
                }
            }
            if (filtered.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.FitnessCenter,
                    title = "No hay rutinas",
                    description = "Prueba con otra búsqueda o crea tu propia rutina con el botón +.",
                    movement = Movement.SENTADILLA,
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.id }) { routine ->
                        RoutineCard(
                            routine = routine,
                            isFavorite = routine.id in appData.favoriteRoutines,
                            onClick = { navController.navigate(Routes.routineDetail(routine.id)) },
                            onFavoriteClick = { viewModel.toggleRoutineFavorite(routine.id) },
                        )
                    }
                    item { Box(Modifier.padding(bottom = 72.dp)) }
                }
            }
        }
    }
}
