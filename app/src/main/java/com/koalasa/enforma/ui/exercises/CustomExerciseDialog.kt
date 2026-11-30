package com.koalasa.enforma.ui.exercises

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koalasa.enforma.data.Difficulty
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.MuscleGroup
import com.koalasa.enforma.data.label
import com.koalasa.enforma.ui.components.EquipmentSelector
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomExerciseDialog(
    exercise: Exercise,
    onDismiss: () -> Unit,
    onSave: (Exercise) -> Unit,
) {
    var name by remember { mutableStateOf(exercise.name) }
    var description by remember { mutableStateOf(exercise.description) }
    var instructions by remember { mutableStateOf(exercise.instructions.joinToString("\n")) }
    var tip by remember { mutableStateOf(exercise.tip) }
    var muscle by remember { mutableStateOf(exercise.muscleGroup) }
    var equipment by remember { mutableStateOf(exercise.equipment) }
    var difficulty by remember { mutableStateOf(exercise.difficulty) }
    var movement by remember { mutableStateOf(exercise.movement) }
    var met by remember { mutableStateOf(exercise.met.toFloat()) }
    var points by remember { mutableStateOf(exercise.points.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (exercise.name.isBlank()) "Nuevo ejercicio" else "Editar ejercicio") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") }, minLines = 2)
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Pasos (uno por línea)") },
                    minLines = 3,
                )
                OutlinedTextField(value = tip, onValueChange = { tip = it }, label = { Text("Consejo (opcional)") }, singleLine = true)

                Text("Grupo muscular", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    MuscleGroup.entries.forEach { option ->
                        FilterChip(
                            selected = muscle == option,
                            onClick = { muscle = option },
                            label = { Text(option.label) },
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(end = 6.dp))
                    }
                }

                Text("Material", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                EquipmentSelector(
                    selected = listOf(equipment),
                    onToggle = { equipment = it },
                    singleSelection = true,
                )

                Text("Nivel", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { option ->
                        FilterChip(
                            selected = difficulty == option,
                            onClick = { difficulty = option },
                            label = {
                                Text(
                                    when (option) {
                                        Difficulty.PRINCIPIANTE -> "Inicial"
                                        Difficulty.INTERMEDIO -> "Medio"
                                        Difficulty.AVANZADO -> "Avanzado"
                                    },
                                )
                            },
                        )
                    }
                }

                Text("Tipo de movimiento (animación)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Movement.entries.forEach { option ->
                        FilterChip(
                            selected = movement == option,
                            onClick = { movement = option },
                            label = { Text(option.label) },
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(end = 6.dp))
                    }
                }

                Text("Intensidad (MET): ${(met * 10).roundToInt() / 10f}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Slider(value = met, onValueChange = { met = it }, valueRange = 2f..11f, steps = 18)
                OutlinedTextField(
                    value = points,
                    onValueChange = { points = it },
                    label = { Text("Puntos (0 = automático)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        exercise.copy(
                            name = name.trim(),
                            description = description.trim().ifBlank { "Ejercicio personalizado" },
                            instructions = instructions.lines().map { it.trim() }.filter { it.isNotBlank() },
                            tip = tip.trim(),
                            muscleGroup = muscle,
                            equipment = equipment,
                            difficulty = difficulty,
                            movement = movement,
                            met = met.toDouble(),
                            points = points.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            isCustom = true,
                        ),
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
