package com.example.enforma.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.Routes
import com.example.enforma.data.Difficulty
import com.example.enforma.data.Movement
import com.example.enforma.data.Sex
import com.example.enforma.data.Units
import com.example.enforma.data.label
import com.example.enforma.data.levelInfo
import com.example.enforma.ui.components.FirstTimeHint
import com.example.enforma.ui.components.SectionTitle
import com.example.enforma.ui.components.SliderRow
import com.example.enforma.ui.components.StatTile
import com.example.enforma.util.currentStreak
import com.example.enforma.util.formatDate
import com.example.enforma.util.formatLength
import com.example.enforma.util.formatWeight

private val profileGoals = listOf(
    "Perder peso",
    "Ganar fuerza",
    "Mejorar mi resistencia",
    "Ganar flexibilidad",
    "Mantenerme activo",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val settings = appData.settings
    val level = levelInfo(appData.points)
    var showBodyEditor by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = { Text("Perfil", fontWeight = FontWeight.Bold) },
            actions = {
                TextButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                    Icon(Icons.Filled.Settings, contentDescription = null)
                    Text("  Ajustes")
                }
            },
        )
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Nivel ${level.level}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("${level.pointsInLevel} / ${level.pointsPerLevel} puntos del nivel")
                    Text("Te faltan ${level.pointsToNext} puntos para el siguiente nivel", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("${appData.sessions.size}", "Sesiones", Icons.Filled.PlayArrow, Modifier.weight(1f))
                        StatTile("${currentStreak(appData.sessions)}", "Racha", Icons.Filled.LocalFireDepartment, Modifier.weight(1f))
                        StatTile("${appData.points}", "Puntos", Icons.Filled.EmojiEvents, Modifier.weight(1f))
                    }
                }
            }

            SectionTitle("Datos corporales", modifier = Modifier.padding(horizontal = 0.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${formatWeight(settings.weightKg, settings.units)} · ${formatLength(settings.heightCm, settings.units)} · ${settings.age} años",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text("Objetivo: ${settings.goalText}", style = MaterialTheme.typography.bodySmall)
                    Text("Nivel: ${settings.level.label()}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.units == Units.METRICO,
                            onClick = { viewModel.updateSettings { it.copy(units = Units.METRICO) } },
                            label = { Text("Métrico") },
                        )
                        FilterChip(
                            selected = settings.units == Units.IMPERIAL,
                            onClick = { viewModel.updateSettings { it.copy(units = Units.IMPERIAL) } },
                            label = { Text("Imperial") },
                        )
                    }
                    Button(onClick = { showBodyEditor = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Editar datos corporales")
                    }
                }
            }

            SectionTitle("Objetivo y nivel", modifier = Modifier.padding(horizontal = 0.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        profileGoals.forEach { goal ->
                            FilterChip(
                                selected = settings.goalText == goal,
                                onClick = { viewModel.updateSettings { it.copy(goalText = goal) } },
                                label = { Text(goal) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Difficulty.entries.forEach { difficulty ->
                            FilterChip(
                                selected = settings.level == difficulty,
                                onClick = { viewModel.updateSettings { it.copy(level = difficulty) } },
                                label = { Text(difficulty.label()) },
                            )
                        }
                    }
                    SliderRow(
                        title = "Días de entrenamiento por semana",
                        valueText = "${settings.weeklyGoal}",
                        value = settings.weeklyGoal.toFloat(),
                        onValueChange = { viewModel.updateSettings { s -> s.copy(weeklyGoal = it.toInt()) } },
                        valueRange = 1f..7f,
                        steps = 5,
                    )
                    SliderRow(
                        title = "Minutos por semana",
                        valueText = "${settings.weeklyMinutesGoal} min",
                        value = settings.weeklyMinutesGoal.toFloat(),
                        onValueChange = { viewModel.updateSettings { s -> s.copy(weeklyMinutesGoal = it.toInt()) } },
                        valueRange = 30f..600f,
                        steps = 19,
                    )
                }
            }

            SectionTitle("Medidas recientes", modifier = Modifier.padding(horizontal = 0.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (appData.measurements.isEmpty()) {
                        FirstTimeHint(
                            movement = Movement.CARRERA,
                            text = "Todavía no has registrado medidas.",
                        )
                    } else {
                        appData.measurements.take(4).forEach { measurement ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatDate(measurement.date), style = MaterialTheme.typography.bodySmall)
                                Text(
                                    listOfNotNull(
                                        measurement.weightKg?.let { formatWeight(it, settings.units) },
                                        measurement.waistCm?.let { "Cintura $it cm" },
                                    ).joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                    OutlinedButton(onClick = { navController.navigate(Routes.PROGRESS) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Ir a Estadísticas")
                    }
                }
            }

            SectionTitle("Accesos", modifier = Modifier.padding(horizontal = 0.dp))
            OutlinedButton(onClick = { navController.navigate(Routes.CALENDAR) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.CalendarToday, contentDescription = null)
                Text("  Calendario")
            }
            OutlinedButton(onClick = { navController.navigate(Routes.TUTORIAL) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ver tutorial otra vez")
            }
        }
    }

    if (showBodyEditor) {
        BodyEditorDialog(
            weight = settings.weightKg,
            height = settings.heightCm,
            age = settings.age,
            sex = settings.sex,
            onDismiss = { showBodyEditor = false },
            onSave = { weight, height, age, sex ->
                viewModel.updateSettings { it.copy(weightKg = weight, heightCm = height, age = age, sex = sex) }
                showBodyEditor = false
            },
        )
    }
}

@Composable
private fun BodyEditorDialog(
    weight: Double,
    height: Double,
    age: Int,
    sex: Sex,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Int, Sex) -> Unit,
) {
    var weightText by remember { mutableStateOf(weight.toString()) }
    var heightText by remember { mutableStateOf(height.toString()) }
    var ageText by remember { mutableStateOf(age.toString()) }
    var selectedSex by remember { mutableStateOf(sex) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Datos corporales") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("Altura (cm)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it },
                    label = { Text("Edad") },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Sex.entries.forEach { option ->
                        FilterChip(
                            selected = selectedSex == option,
                            onClick = { selectedSex = option },
                            label = {
                                Text(
                                    when (option) {
                                        Sex.FEMENINO -> "Mujer"
                                        Sex.MASCULINO -> "Hombre"
                                        Sex.OTRO -> "Otro"
                                    },
                                )
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    weightText.toDoubleOrNull()?.coerceIn(20.0, 300.0) ?: 70.0,
                    heightText.toDoubleOrNull()?.coerceIn(100.0, 250.0) ?: 170.0,
                    ageText.toIntOrNull()?.coerceIn(10, 100) ?: 30,
                    selectedSex,
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
