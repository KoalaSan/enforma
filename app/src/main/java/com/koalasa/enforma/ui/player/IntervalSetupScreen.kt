package com.koalasa.enforma.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.koalasa.enforma.data.IntervalPreset
import com.koalasa.enforma.util.formatClock
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntervalSetupScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    var editing by remember { mutableStateOf<IntervalPreset?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Intervalos", fontWeight = FontWeight.Bold) },
            actions = {
                IconButton(onClick = { viewModel.restorePresets() }) {
                    Icon(Icons.Filled.Restore, contentDescription = "Restaurar presets")
                }
            },
        )
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            "Alterna esfuerzo y descanso con tiempos precisos. Ideal para HIIT y Tabata.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            item {
                Text("Presets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(appData.intervalPresets, key = { it.id }) { preset ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(preset.name, fontWeight = FontWeight.Bold)
                            Text(
                                "${preset.rounds} rondas · ${preset.workSeconds}s esfuerzo / ${preset.restSeconds}s descanso",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (preset.warmupSeconds > 0 || preset.cooldownSeconds > 0) {
                                Text(
                                    "Calienta ${formatClock(preset.warmupSeconds)} · Vuelta a la calma ${formatClock(preset.cooldownSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        IconButton(onClick = { editing = preset }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = { viewModel.deletePreset(preset.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                        }
                        IconButton(onClick = { navController.navigate(Routes.intervalTimer(preset.id)) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Empezar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            item {
                Button(onClick = {
                    editing = IntervalPreset(
                        id = UUID.randomUUID().toString(),
                        name = "Mi intervalo",
                        workSeconds = 30,
                        restSeconds = 30,
                        rounds = 8,
                    )
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text("  Crear intervalo personalizado")
                }
            }
        }
    }

    editing?.let { preset ->
        PresetEditorDialog(
            preset = preset,
            isNew = appData.intervalPresets.none { it.id == preset.id },
            onDismiss = { editing = null },
            onSave = { updated ->
                viewModel.savePreset(updated)
                editing = null
            },
        )
    }
}

@Composable
private fun PresetEditorDialog(
    preset: IntervalPreset,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (IntervalPreset) -> Unit,
) {
    var name by remember { mutableStateOf(preset.name) }
    var work by remember { mutableStateOf(preset.workSeconds.toString()) }
    var rest by remember { mutableStateOf(preset.restSeconds.toString()) }
    var rounds by remember { mutableStateOf(preset.rounds.toString()) }
    var warmup by remember { mutableStateOf(preset.warmupSeconds.toString()) }
    var cooldown by remember { mutableStateOf(preset.cooldownSeconds.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Nuevo intervalo" else "Editar intervalo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = work, onValueChange = { work = it }, label = { Text("Esfuerzo (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = rest, onValueChange = { rest = it }, label = { Text("Descanso (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rounds, onValueChange = { rounds = it }, label = { Text("Rondas") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = warmup, onValueChange = { warmup = it }, label = { Text("Calenta. (s)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = cooldown, onValueChange = { cooldown = it }, label = { Text("Vuelta calma (s)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    preset.copy(
                        name = name.ifBlank { "Intervalo" },
                        workSeconds = work.toIntOrNull()?.coerceIn(5, 600) ?: 30,
                        restSeconds = rest.toIntOrNull()?.coerceIn(0, 600) ?: 30,
                        rounds = rounds.toIntOrNull()?.coerceIn(1, 50) ?: 8,
                        warmupSeconds = warmup.toIntOrNull()?.coerceIn(0, 600) ?: 0,
                        cooldownSeconds = cooldown.toIntOrNull()?.coerceIn(0, 600) ?: 0,
                    ),
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
