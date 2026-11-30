package com.koalasa.enforma.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.AppSettings
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.Routine
import com.koalasa.enforma.data.exerciseById
import com.koalasa.enforma.data.normalizeHomeEquipment
import com.koalasa.enforma.data.supportsExerciseEquipment
import com.koalasa.enforma.data.toggleHomeEquipment
import com.koalasa.enforma.ui.components.EquipmentSelector
import com.koalasa.enforma.ui.components.LevelCard
import com.koalasa.enforma.ui.components.MovementFigure
import com.koalasa.enforma.ui.components.ProgressRing
import com.koalasa.enforma.ui.components.RoutineCard
import com.koalasa.enforma.ui.components.SectionTitle
import com.koalasa.enforma.ui.components.StatTile
import com.koalasa.enforma.util.currentStreak
import com.koalasa.enforma.util.formatCalories
import com.koalasa.enforma.util.formatClock
import com.koalasa.enforma.util.formatWeight
import com.koalasa.enforma.util.sessionsInWeek
import com.koalasa.enforma.util.weekDayIndex
import com.koalasa.enforma.util.weekCalories
import com.koalasa.enforma.util.weekMinutes
import java.util.Calendar

private fun equipmentSummary(equipment: List<Equipment>): String {
    val selected = equipment.filterNot { it == Equipment.NINGUNO }
    return if (selected.isEmpty()) "Sin material" else selected.joinToString(" · ") { it.label }
}

private fun routineUsesOnlyEquipment(
    routine: Routine,
    homeEquipment: List<Equipment>,
    customExercises: List<Exercise>,
): Boolean {
    return routine.exercises.all { item ->
        val exerciseEquipment = exerciseById(item.exerciseId, customExercises)?.equipment ?: Equipment.NINGUNO
        supportsExerciseEquipment(homeEquipment, exerciseEquipment)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    val settings = appData.settings
    val sessions = appData.sessions
    val weekSessions = sessionsInWeek(sessions)
    val streak = currentStreak(sessions)
    val progress = if (settings.weeklyGoal > 0) weekSessions.size / settings.weeklyGoal.toFloat() else 0f
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 6 -> "Buenas noches"
        hour < 12 -> "Buenos días"
        hour < 20 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    val todayRoutineId = appData.weeklyPlan[weekDayIndex(System.currentTimeMillis()).toString()]
    val todayRoutine = routines.find { it.id == todayRoutineId }
    val lastRoutine = routines.find { it.id == appData.lastRoutineId }
    val recommended = routines.filter { it.level == settings.level }.take(6).ifEmpty { routines.take(6) }
    val lastSession = sessions.maxByOrNull { it.startTime }
    val draftRoutine = routines.find { it.id == appData.sessionDraft?.routineId }
    var showWeightDialog by remember { mutableStateOf(false) }
    val homeEquipment = normalizeHomeEquipment(settings.homeEquipment)
    val equipmentLabel = equipmentSummary(homeEquipment)
    val recommendedByEquipment = recommended.filter { routine ->
        routineUsesOnlyEquipment(routine, homeEquipment, appData.customExercises)
    }

    fun toggleEquipment(equipment: Equipment) {
        viewModel.updateSettings { it.copy(homeEquipment = toggleHomeEquipment(homeEquipment, equipment)) }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = {
                Column {
                    Text("EnForma", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Text("Entrena en casa, a tu ritmo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            actions = {
                Row(
                    modifier = Modifier.padding(end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(streak.toString(), fontWeight = FontWeight.Bold)
                }
            },
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(greeting, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "Tu objetivo: ${settings.goalText.lowercase()}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            "${weekSessions.size} de ${settings.weeklyGoal} sesiones esta semana",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        FilledTonalButton(onClick = { navController.navigate(Routes.STATS) }) {
                            Text("Ver mi progreso")
                        }
                    }
                    ProgressRing(progress = progress, size = 104.dp, strokeWidth = 9.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text("semana", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            LevelCard(points = appData.points, pointEvents = appData.pointEvents)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("Mi equipo y mi peso")
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Material en casa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(equipmentLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        EquipmentSelector(
                            selected = homeEquipment,
                            onToggle = { toggleEquipment(it) },
                        )
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Peso actual", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatWeight(settings.weightKg, settings.units), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            TextButtonSmall("Editar") { showWeightDialog = true }
                        }
                        Text(
                            "Se usa para calcular calorías y adaptar las rutinas a tu material.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("Empieza ahora")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        title = "Rutina rápida",
                        subtitle = "5 min",
                        icon = Icons.Filled.PlayArrow,
                        movement = Movement.SENTADILLA,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.player("express-5")) },
                    )
                    QuickAction(
                        title = "Intervalos",
                        subtitle = "Tabata",
                        icon = Icons.Filled.Timer,
                        movement = Movement.SALTAR,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.INTERVALS) },
                    )
                    QuickAction(
                        title = "Movilidad",
                        subtitle = "12 min",
                        icon = Icons.Filled.SelfImprovement,
                        movement = Movement.ESTIRAR,
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate(Routes.player("movilidad-matutina")) },
                    )
                }
                FilledTonalButton(
                    onClick = { navController.navigate(Routes.GENERATOR) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Generar 1000 entrenamientos")
                }
            }

            if (draftRoutine != null && appData.sessionDraft != null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Sesión en curso")
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(draftRoutine.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text(
                                    "Ejercicio ${appData.sessionDraft!!.exerciseIndex + 1} · ${formatClock(appData.sessionDraft!!.elapsedSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                                )
                            }
                            TextButtonSmall("Descartar") { viewModel.clearSessionDraft() }
                            TextButtonSmall("Reanudar") { navController.navigate(Routes.player(draftRoutine.id)) }
                        }
                    }
                }
            }

            if (lastRoutine != null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Continúa donde lo dejaste")
                    Card(
                        onClick = { navController.navigate(Routes.player(lastRoutine.id)) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lastRoutine.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text(
                                    "${lastRoutine.durationMinutes} min · ${lastRoutine.exercises.size} ejercicios",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                )
                            }
                            TextButtonSmall("Repetir") { navController.navigate(Routes.player(lastRoutine.id)) }
                        }
                    }
                }
            }

            if (todayRoutine != null) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("Tu plan de hoy")
                    Card(onClick = { navController.navigate(Routes.routineDetail(todayRoutine.id)) }) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(todayRoutine.name, fontWeight = FontWeight.Bold)
                                Text(
                                    "${todayRoutine.durationMinutes} min · ${todayRoutine.exercises.size} ejercicios",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Empezar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    "Recomendadas para tu material",
                    action = {
                        TextButtonSmall("Ver todas") { navController.navigate(Routes.ROUTINES) }
                    },
                )
                if (recommendedByEquipment.isEmpty()) {
                    Text(
                        "No hay rutinas que usen solo $equipmentLabel. Añade más material o consulta todas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        items(recommendedByEquipment, key = { it.id }) { routine ->
                            RoutineCard(
                                routine = routine,
                                isFavorite = routine.id in appData.favoriteRoutines,
                                onClick = { navController.navigate(Routes.routineDetail(routine.id)) },
                                modifier = Modifier.fillMaxWidth(0.82f),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle("Esta semana")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(
                        value = "${weekSessions.size}",
                        label = "Sesiones",
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = weekMinutes(sessions).toString(),
                        label = "Minutos",
                        icon = Icons.Filled.Timer,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = formatCalories(weekCalories(sessions).toDouble()),
                        label = "Calorías",
                        icon = Icons.Filled.LocalFireDepartment,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (lastSession != null) {
                Card(modifier = Modifier.fillMaxWidth(), onClick = { navController.navigate(Routes.HISTORY) }) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Última sesión", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(lastSession.routineName, fontWeight = FontWeight.Bold)
                        }
                        Text(formatClock(lastSession.durationSeconds), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
    if (showWeightDialog) {
        WeightDialog(
            settings = settings,
            onDismiss = { showWeightDialog = false },
            onSave = { weight ->
                viewModel.updateSettings { it.copy(weightKg = weight) }
                showWeightDialog = false
            },
        )
    }
}

@Composable
private fun QuickAction(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    movement: Movement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                MovementFigure(movement = movement, modifier = Modifier.size(88.dp), playing = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TextButtonSmall(text: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

private fun com.koalasa.enforma.data.AppSettings.goalLevel(): com.koalasa.enforma.data.Difficulty =
    when (goalText) {
        "Ganar fuerza" -> com.koalasa.enforma.data.Difficulty.INTERMEDIO
        "Mejorar mi resistencia" -> com.koalasa.enforma.data.Difficulty.AVANZADO
        else -> com.koalasa.enforma.data.Difficulty.PRINCIPIANTE
    }

@Composable
private fun WeightDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit,
) {
    var weight by remember { mutableStateOf("%.1f".format(settings.weightKg)) }
    var invalid by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar peso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Se guarda en kilogramos aunque uses unidades imperiales.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it; invalid = false },
                    label = { Text("Peso (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (invalid) {
                    Text("Introduce un peso entre 20 y 300 kg.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
                val value = weight.replace(',', '.').toDoubleOrNull()
                if (value != null && value in 20.0..300.0) {
                    onSave(value)
                } else {
                    invalid = true
                }
            }) { Text("Guardar") }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
