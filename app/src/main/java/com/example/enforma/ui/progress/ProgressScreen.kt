package com.example.enforma.ui.progress

import android.content.Context
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.core.content.FileProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.enforma.MainViewModel
import com.example.enforma.Routes
import com.example.enforma.data.BodyMeasurement
import com.example.enforma.data.Challenge
import com.example.enforma.data.Exercise
import com.example.enforma.data.GoalMetric
import com.example.enforma.data.MealType
import com.example.enforma.data.Movement
import com.example.enforma.data.NutritionEntry
import com.example.enforma.data.PersonalRecord
import com.example.enforma.data.ProgressPhoto
import com.example.enforma.data.SessionRecord
import com.example.enforma.data.SetLog
import com.example.enforma.data.TrainingGoal
import com.example.enforma.data.WeekStart
import com.example.enforma.data.MuscleGroup
import com.example.enforma.data.allExercises
import com.example.enforma.data.label
import com.example.enforma.data.dayNames
import com.example.enforma.data.exerciseById
import com.example.enforma.ui.components.ConfirmDialog
import com.example.enforma.ui.components.ExerciseThumb
import com.example.enforma.ui.components.FirstTimeHint
import com.example.enforma.ui.components.LevelCard
import com.example.enforma.ui.components.MuscleMap
import com.example.enforma.ui.components.ProgressRing
import com.example.enforma.ui.components.SectionTitle
import com.example.enforma.ui.components.SliderRow
import com.example.enforma.ui.components.StatTile
import com.example.enforma.ui.components.SwitchRow
import com.example.enforma.util.bestStreak
import com.example.enforma.util.challengeProgress
import com.example.enforma.util.computeAchievements
import com.example.enforma.util.currentStreak
import com.example.enforma.util.dayKey
import com.example.enforma.util.formatCalories
import com.example.enforma.util.formatClock
import com.example.enforma.util.formatDate
import com.example.enforma.util.formatShortDate
import com.example.enforma.util.formatWeight
import com.example.enforma.util.goalCurrentValue
import com.example.enforma.util.habitStreak
import com.example.enforma.util.habitWeekDays
import com.example.enforma.util.last7Days
import com.example.enforma.util.muscleBalance
import com.example.enforma.util.sessionsInWeek
import com.example.enforma.util.ShareManager
import com.example.enforma.util.formatVolume
import com.example.enforma.util.startOfWeek
import com.example.enforma.util.totalMinutes
import com.example.enforma.util.trainingInsights
import com.example.enforma.util.weeklyMuscleTrends
import com.example.enforma.util.weekCalories
import com.example.enforma.util.weekMinutes
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlin.math.roundToInt

private data class WeekSummary(val sessions: Int, val minutes: Int, val calories: Int)

private enum class MeasurementMetric(val label: String, val unit: String) {
    PESO("Peso", "kg"),
    CINTURA("Cintura", "cm"),
    CADERA("Cadera", "cm"),
    PECHO("Pecho", "cm"),
}

private data class ExerciseSeries(
    val id: String,
    val name: String,
    val points: List<Pair<String, Double>>,
    val unit: String,
)

private fun buildExerciseSeries(
    logs: List<SetLog>,
    customExercises: List<Exercise>,
    now: Long = System.currentTimeMillis(),
): List<ExerciseSeries> {
    val cutoff = now - 180L * 24 * 60 * 60 * 1000
    return logs
        .filter { it.completed && it.timestamp >= cutoff }
        .groupBy { it.exerciseId }
        .mapNotNull { (exerciseId, exerciseLogs) ->
            val weighted = exerciseLogs.filter { (it.weightKg ?: 0.0) > 0.0 }
            val timed = exerciseLogs.filter { it.durationSeconds > 0 }
            val reps = exerciseLogs.filter { it.reps > 0 }
            val (selected, unit) = when {
                weighted.isNotEmpty() -> weighted to "kg"
                timed.isNotEmpty() -> timed to "s"
                else -> reps to "rep"
            }
            if (selected.size < 2) return@mapNotNull null
            val points = selected
                .groupBy { dayKey(it.timestamp) }
                .toSortedMap()
                .map { (date, dayLogs) ->
                    val value = when (unit) {
                        "kg" -> dayLogs.maxOf { it.weightKg ?: 0.0 }
                        "s" -> dayLogs.maxOf { it.durationSeconds.toDouble() }
                        else -> dayLogs.maxOf { it.reps.toDouble() }
                    }
                    date to value
                }
            ExerciseSeries(
                id = exerciseId,
                name = exerciseById(exerciseId, customExercises)?.name ?: exerciseId,
                points = points,
                unit = unit,
            )
        }
        .sortedByDescending { it.points.size }
        .take(8)
}

private fun summarizeRange(sessions: List<SessionRecord>, start: Long, end: Long): WeekSummary {
    val list = sessions.filter { it.startTime >= start && it.startTime < end }
    return WeekSummary(
        sessions = list.size,
        minutes = list.sumOf { it.durationSeconds } / 60,
        calories = list.sumOf { it.calories }.roundToInt(),
    )
}

private fun deltaText(current: Int, previous: Int): String {
    val diff = current - previous
    return if (diff > 0) "+$diff" else "$diff"
}

private fun lastNDaysActive(sessions: List<SessionRecord>, n: Int, now: Long = System.currentTimeMillis()): List<Pair<String, Boolean>> {
    val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val active = sessions.map { dayKey(it.startTime) }.toSet()
    return (n - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        date.toString() to (date.toString() in active)
    }
}

private fun goalMetricLabel(metric: GoalMetric): String = when (metric) {
    GoalMetric.SESIONES -> "Sesiones"
    GoalMetric.MINUTOS -> "Minutos"
    GoalMetric.CALORIAS -> "Calorías"
}

private fun createCameraFile(context: Context): File {
    val directory = File(context.cacheDir, "shared").apply { mkdirs() }
    return File(directory, "progreso-${System.currentTimeMillis()}.jpg")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(navController: NavHostController, viewModel: MainViewModel, title: String = "Tu progreso") {
    val appData by viewModel.appData.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var shareError by remember { mutableStateOf(false) }
    var showMeasurement by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }
    var planDay by remember { mutableStateOf<Int?>(null) }
    var selectedSession by remember { mutableStateOf<SessionRecord?>(null) }
    var showAddRecord by remember { mutableStateOf(false) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var goalMetric by remember { mutableStateOf(GoalMetric.SESIONES) }
    var goalTarget by remember { mutableFloatStateOf(3f) }
    var newHabit by remember { mutableStateOf("") }
    var recordExerciseId by remember { mutableStateOf<String?>(null) }
    var recordValue by remember { mutableStateOf("") }
    var recordUnit by remember { mutableStateOf("kg") }
    var selectedNutritionDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var showNutritionDialog by remember { mutableStateOf(false) }
    var pendingNutritionDelete by remember { mutableStateOf<String?>(null) }
    var nutritionName by remember { mutableStateOf("") }
    var nutritionCaloriesInput by remember { mutableStateOf("") }
    var nutritionProtein by remember { mutableStateOf("") }
    var nutritionCarbs by remember { mutableStateOf("") }
    var nutritionFat by remember { mutableStateOf("") }
    var nutritionMeal by remember { mutableStateOf(MealType.COMIDA) }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var challengeName by remember { mutableStateOf("") }
    var challengeTarget by remember { mutableStateOf("8") }
    var challengeDays by remember { mutableStateOf("30") }
    var challengeMetric by remember { mutableStateOf(GoalMetric.SESIONES) }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var pendingPhotoPath by remember { mutableStateOf<String?>(null) }
    var photoLabel by remember { mutableStateOf("Frente") }
    var photoNote by remember { mutableStateOf("") }
    var pendingPhotoDelete by remember { mutableStateOf<ProgressPhoto?>(null) }
    var compareSelection by remember { mutableStateOf<List<String>>(emptyList()) }
    var showPhotoCompare by remember { mutableStateOf(false) }
    var selectedSeriesId by remember { mutableStateOf<String?>(null) }
    var selectedTrendMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedMeasurementMetric by remember { mutableStateOf(MeasurementMetric.PESO) }

    val takePhotoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val source = pendingPhotoPath
        if (!success || source.isNullOrBlank()) {
            Toast.makeText(context, "No se pudo tomar la foto", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }
        val target = File(context.filesDir, "progreso-${System.currentTimeMillis()}.jpg")
        runCatching {
            File(source).copyTo(target, overwrite = true)
            pendingPhotoPath = target.absolutePath
            photoLabel = "Frente"
            photoNote = ""
            showPhotoDialog = true
        }.onFailure {
            Toast.makeText(context, "No se pudo guardar la foto", Toast.LENGTH_SHORT).show()
        }
    }
    val pickPhotoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val target = File(context.filesDir, "progreso-${System.currentTimeMillis()}.jpg")
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Imagen no disponible")
            pendingPhotoPath = target.absolutePath
            photoLabel = "Frente"
            photoNote = ""
            showPhotoDialog = true
        }.onFailure {
            Toast.makeText(context, "No se pudo importar la imagen", Toast.LENGTH_SHORT).show()
        }
    }

    val sessions = appData.sessions
    val settings = appData.settings
    val weightPoints = appData.measurements
        .filter { it.weightKg != null }
        .sortedBy { it.date }
        .map { it.date to it.weightKg!! }
    val measurementPoints = appData.measurements
        .mapNotNull { measurement ->
            val value = when (selectedMeasurementMetric) {
                MeasurementMetric.PESO -> measurement.weightKg
                MeasurementMetric.CINTURA -> measurement.waistCm
                MeasurementMetric.CADERA -> measurement.hipCm
                MeasurementMetric.PECHO -> measurement.chestCm
            }
            value?.let { measurement.date to it }
        }
        .sortedBy { it.first }
    val now = System.currentTimeMillis()
    val currentStart = startOfWeek(now, settings.weekStart)
    val prevStart = currentStart - 7L * 24 * 60 * 60 * 1000
    val previous = summarizeRange(sessions, prevStart, currentStart)
    val current = WeekSummary(
        sessions = sessionsInWeek(sessions, now, settings.weekStart).size,
        minutes = weekMinutes(sessions, now, settings.weekStart),
        calories = weekCalories(sessions, now, settings.weekStart),
    )
    val avgRest = if (appData.restLog.isEmpty()) null else appData.restLog.map { it.actualSeconds }.average().roundToInt()
    val insights = trainingInsights(appData.setLogs, allExercises(appData.customExercises), now)
    val weeklyMinutesGoal = settings.weeklyMinutesGoal.coerceAtLeast(1)
    val weeklyMinutesProgress = (current.minutes.toFloat() / weeklyMinutesGoal).coerceIn(0f, 1f)
    val habitDays = habitWeekDays(settings.weekStart, now)
    val habitDayLabels = if (settings.weekStart == WeekStart.LUNES) {
        listOf("L", "M", "X", "J", "V", "S", "D")
    } else {
        listOf("D", "L", "M", "X", "J", "V", "S")
    }
    val nutritionEntries = appData.nutritionEntries
        .filter { it.date == selectedNutritionDate }
        .sortedBy { it.mealType.ordinal }
    val nutritionCaloriesTotal = nutritionEntries.sumOf { it.calories }
    val calorieGoal = settings.dailyCalorieGoal.coerceAtLeast(1)
    val calorieProgress = (nutritionCaloriesTotal.toFloat() / calorieGoal).coerceIn(0f, 1f)
    val achievements = computeAchievements(appData, now)
    val balance = muscleBalance(appData.setLogs, allExercises(appData.customExercises))
    val maxBalanceScore = balance.maxOfOrNull { it.score }?.coerceAtLeast(1.0) ?: 1.0
    val exerciseSeries = buildExerciseSeries(appData.setLogs, appData.customExercises, now)
    val selectedSeries = exerciseSeries.firstOrNull { it.id == selectedSeriesId } ?: exerciseSeries.firstOrNull()
    val muscleTrends = weeklyMuscleTrends(appData.setLogs, allExercises(appData.customExercises), now)
    val selectedTrend = muscleTrends.firstOrNull { it.muscle == selectedTrendMuscle } ?: muscleTrends.firstOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(title, fontWeight = FontWeight.Bold) })
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
            listOf("Resumen", "Historial", "Medidas", "Objetivos", "Nutrición", "Retos", "Logros", "Mapa", "Fotos").forEachIndexed { index, title ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
            }
        }
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            when (tab) {
                0 -> {
                    LevelCard(
                        points = appData.points,
                        pointEvents = appData.pointEvents,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                    Button(
                        onClick = { shareError = !ShareManager.shareProgress(context, appData) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    ) {
                        Text("Compartir progreso")
                    }
                    if (shareError) {
                        Text(
                            "No se pudo compartir el progreso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp),
                        )
                    }
                    SectionTitle("Esta semana", modifier = Modifier.padding(top = 16.dp))
                    Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatTile("${current.sessions}", "Sesiones", Icons.Filled.PlayArrow, Modifier.weight(1f))
                        StatTile("${current.minutes}", "Minutos", Icons.Filled.Timer, Modifier.weight(1f))
                        StatTile(formatCalories(current.calories.toDouble()), "Calorías", Icons.Filled.LocalFireDepartment, Modifier.weight(1f))
                    }
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("Minutos por día", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                            WeeklyBars(days = last7Days(sessions))
                            ProgressRing(progress = weeklyMinutesProgress, size = 132.dp, strokeWidth = 12.dp) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${current.minutes}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("/ $weeklyMinutesGoal min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                "Objetivo semanal: ${(weeklyMinutesProgress * 100).roundToInt()}% completado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    SectionTitle("Comparativa semanal", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Métrica", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Actual", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Anterior", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("Δ", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sesiones", modifier = Modifier.weight(1f))
                                Text("${current.sessions}", modifier = Modifier.weight(1f))
                                Text("${previous.sessions}", modifier = Modifier.weight(1f))
                                Text(deltaText(current.sessions, previous.sessions), modifier = Modifier.weight(0.7f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Minutos", modifier = Modifier.weight(1f))
                                Text("${current.minutes}", modifier = Modifier.weight(1f))
                                Text("${previous.minutes}", modifier = Modifier.weight(1f))
                                Text(deltaText(current.minutes, previous.minutes), modifier = Modifier.weight(0.7f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Calorías", modifier = Modifier.weight(1f))
                                Text("${current.calories}", modifier = Modifier.weight(1f))
                                Text("${previous.calories}", modifier = Modifier.weight(1f))
                                Text(deltaText(current.calories, previous.calories), modifier = Modifier.weight(0.7f))
                            }
                        }
                    }
                    SectionTitle("Constancia", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Column {
                                    Text("${currentStreak(sessions)} días", fontWeight = FontWeight.Bold)
                                    Text("Racha actual", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column {
                                    Text("${bestStreak(sessions)} días", fontWeight = FontWeight.Bold)
                                    Text("Mejor racha", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            HeatmapGrid(days = lastNDaysActive(sessions, 84), weeks = 12)
                            Text("Últimas 12 semanas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    SectionTitle("Registro de descansos", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Descanso real medio: ${avgRest?.let { formatClock(it) } ?: "Sin datos"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (appData.restLog.isEmpty()) {
                                Text("Sin descansos registrados.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text("Ejercicio", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                    Text("Planeado", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Real", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                }
                                appData.restLog.take(5).forEach { log ->
                                    val name = exerciseById(log.exerciseId, appData.customExercises)?.name ?: log.exerciseId
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Text(name, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall)
                                        Text(formatClock(log.plannedSeconds), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                        Text(formatClock(log.actualSeconds), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    if (insights.totalSets > 0) {
                        SectionTitle("Registro de series (28 días)", modifier = Modifier.padding(top = 12.dp))
                        Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    StatTile("${insights.totalSets}", "Series", Icons.Filled.FitnessCenter, Modifier.weight(1f))
                                    StatTile("${insights.totalReps}", "Reps", Icons.Filled.PlayArrow, Modifier.weight(1f))
                                    StatTile(formatVolume(insights.totalVolumeKg), "Volumen", Icons.AutoMirrored.Filled.ShowChart, Modifier.weight(1f))
                                }
                                insights.avgRpe?.let {
                                    Text("RPE medio: ${"%.1f".format(it)}/10", style = MaterialTheme.typography.bodySmall)
                                }
                                insights.byMuscle.take(5).forEach { muscle ->
                                    Text(
                                        "${muscle.muscle.label}: ${muscle.sets} series · ${formatVolume(muscle.volumeKg)}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                                if (insights.plateauExerciseNames.isNotEmpty()) {
                                    Text(
                                        "Sin progreso de peso reciente: ${insights.plateauExerciseNames.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                    )
                                }
                                Text(
                                    "Los datos aparecen al registrar peso/repeticiones por serie en el reproductor.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    SectionTitle("Récords personales", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (appData.personalRecords.isEmpty()) {
                                Text("Sin récords registrados.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                appData.personalRecords.sortedByDescending { it.date }.forEach { record ->
                                    val name = exerciseById(record.exerciseId, appData.customExercises)?.name ?: record.exerciseId
                                    val valueText = if (record.value % 1.0 == 0.0) {
                                        record.value.toLong().toString()
                                    } else {
                                        "%.1f".format(record.value)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(name, fontWeight = FontWeight.Bold)
                                            Text(formatShortDate(record.date), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("$valueText ${record.unit}", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            OutlinedButton(onClick = { showAddRecord = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Text("  Añadir récord")
                            }
                        }
                    }
                    SectionTitle("Evolución del peso", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            WeightChart(points = weightPoints, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    SectionTitle("Totales", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${sessions.size}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text("Sesiones", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${totalMinutes(sessions)}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text("Minutos", style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(formatCalories(sessions.sumOf { it.calories }), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                                Text("Calorías", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                1 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { navController.navigate(Routes.HISTORY) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver historial completo (${sessions.size})")
                        }
                        if (sessions.isEmpty()) {
                            Text("Todavía no has registrado ninguna sesión.")
                        } else {
                            sessions.take(6).forEach { session ->
                                Card(modifier = Modifier.fillMaxWidth().clickable { selectedSession = session }) {
                                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(session.routineName, fontWeight = FontWeight.Bold)
                                            Text(formatDate(session.startTime), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(formatClock(session.durationSeconds), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Peso actual: ${formatWeight(settings.weightKg, settings.units)}", fontWeight = FontWeight.Bold)
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Evolución de medidas", fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MeasurementMetric.entries.forEach { metric ->
                                        FilterChip(
                                            selected = selectedMeasurementMetric == metric,
                                            onClick = { selectedMeasurementMetric = metric },
                                            label = { Text(metric.label) },
                                        )
                                    }
                                }
                                WeightChart(
                                    points = measurementPoints,
                                    color = MaterialTheme.colorScheme.primary,
                                    unit = selectedMeasurementMetric.unit,
                                    emptyMessage = "Registra al menos dos valores de ${selectedMeasurementMetric.label.lowercase()} para ver la evolución.",
                                )
                            }
                        }
                        Button(onClick = { showMeasurement = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Registrar medición")
                        }
                        appData.measurements.forEach { measurement ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(formatDate(measurement.date), fontWeight = FontWeight.Bold)
                                        Text(
                                            listOfNotNull(
                                                measurement.weightKg?.let { formatWeight(it, settings.units) },
                                                measurement.waistCm?.let { "Cintura $it cm" },
                                                measurement.hipCm?.let { "Cadera $it cm" },
                                                measurement.chestCm?.let { "Pecho $it cm" },
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (measurement.note.isNotBlank()) {
                                            Text(measurement.note, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    IconButton(onClick = { pendingDelete = measurement.id }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    SliderRow(
                        title = "Objetivo semanal",
                        valueText = "${settings.weeklyGoal} sesiones",
                        value = settings.weeklyGoal.toFloat(),
                        onValueChange = { value -> viewModel.updateSettings { it.copy(weeklyGoal = value.toInt()) } },
                        valueRange = 1f..7f,
                        steps = 5,
                    )
                    SwitchRow(
                        title = "Recordatorios",
                        subtitle = "Aviso diario a la hora configurada",
                        checked = settings.remindersEnabled,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(remindersEnabled = enabled) } },
                    )
                    SectionTitle("Metas de entrenamiento", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoalMetric.entries.forEach { metric ->
                                    FilterChip(
                                        selected = goalMetric == metric,
                                        onClick = { goalMetric = metric },
                                        label = { Text(goalMetricLabel(metric)) },
                                    )
                                }
                            }
                            val (min, max) = when (goalMetric) {
                                GoalMetric.SESIONES -> 1f to 14f
                                GoalMetric.MINUTOS -> 30f to 600f
                                GoalMetric.CALORIAS -> 100f to 5000f
                            }
                            if (goalTarget < min || goalTarget > max) goalTarget = min
                            Text("Objetivo: ${goalTarget.toInt()} ${goalMetricLabel(goalMetric).lowercase()}")
                            Slider(
                                value = goalTarget.coerceIn(min, max),
                                onValueChange = { goalTarget = it },
                                valueRange = min..max,
                            )
                            Button(onClick = {
                                viewModel.saveGoal(TrainingGoal(UUID.randomUUID().toString(), goalMetric, goalTarget.toInt()))
                            }, modifier = Modifier.fillMaxWidth()) { Text("Guardar meta") }
                            appData.goals.forEach { goal ->
                                val actual = goalCurrentValue(goal.metric, goal.period, sessions, now, settings.weekStart)
                                val fraction = if (goal.target > 0) (actual.toFloat() / goal.target).coerceIn(0f, 1f) else 0f
                                val periodLabel = if (goal.period.equals("mes", ignoreCase = true)) "este mes" else "esta semana"
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${goalMetricLabel(goal.metric)} · $periodLabel", fontWeight = FontWeight.Bold)
                                            Text(
                                                "$actual / ${goal.target} ${goalMetricLabel(goal.metric).lowercase()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { fraction },
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                    SectionTitle("Hábitos", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newHabit,
                                    onValueChange = { newHabit = it },
                                    label = { Text("Nuevo hábito") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                )
                                IconButton(onClick = {
                                    if (newHabit.isNotBlank()) {
                                        viewModel.addHabit(newHabit)
                                        newHabit = ""
                                    }
                                }) { Icon(Icons.Filled.Add, contentDescription = "Añadir hábito") }
                            }
                            if (appData.habits.isEmpty()) {
                                Text("Sin hábitos registrados.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                appData.habits.forEach { habit ->
                                    val streak = habitStreak(habit.completedDates, now)
                                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Text(habit.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            Text(
                                                "Racha: $streak ${if (streak == 1) "día" else "días"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            IconButton(onClick = { viewModel.deleteHabit(habit.id) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                            }
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                            habitDays.forEach { date ->
                                                val key = date.toString()
                                                val done = key in habit.completedDates
                                                Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable { viewModel.toggleHabitDate(habit.id, key) },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                        contentColor = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    ),
                                                ) {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        Text(habitDayLabels[date.dayOfWeek.value - 1], style = MaterialTheme.typography.labelSmall)
                                                        Text(if (done) "✓" else "·", style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                    SectionTitle("Plan semanal", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            dayNames.forEachIndexed { index, name ->
                                val routineId = appData.weeklyPlan[index.toString()]
                                val routine = routines.find { it.id == routineId }
                                TextButton(onClick = { planDay = index }, modifier = Modifier.fillMaxWidth()) {
                                    Text("$name: ${routine?.name ?: "Sin planificar"}", modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                    SectionTitle("Peso corporal", modifier = Modifier.padding(top = 12.dp))
                    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(formatWeight(settings.weightKg, settings.units), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Se usa para estimar las calorías de cada sesión.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                4 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = {
                                runCatching { selectedNutritionDate = LocalDate.parse(selectedNutritionDate).minusDays(1).toString() }
                            }) { Text("Anterior") }
                            Text(selectedNutritionDate, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = {
                                runCatching { selectedNutritionDate = LocalDate.parse(selectedNutritionDate).plusDays(1).toString() }
                            }) { Text("Siguiente") }
                        }
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("$nutritionCaloriesTotal / $calorieGoal kcal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                LinearProgressIndicator(progress = { calorieProgress }, modifier = Modifier.fillMaxWidth())
                                Text(
                                    "Proteína ${nutritionEntries.sumOf { it.proteinG }.roundToInt()} g · " +
                                        "Carbos ${nutritionEntries.sumOf { it.carbsG }.roundToInt()} g · " +
                                        "Grasa ${nutritionEntries.sumOf { it.fatG }.roundToInt()} g",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        SliderRow(
                            title = "Objetivo calórico diario",
                            valueText = "$calorieGoal kcal",
                            value = calorieGoal.toFloat(),
                            onValueChange = { viewModel.updateSettings { s -> s.copy(dailyCalorieGoal = it.toInt()) } },
                            valueRange = 800f..6000f,
                            steps = 52,
                        )
                        Button(onClick = { showNutritionDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Añadir alimento")
                        }
                        if (nutritionEntries.isEmpty()) {
                            Text("Sin comidas registradas para este día.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            nutritionEntries.forEach { entry ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.name, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${entry.mealType.label} · ${entry.calories} kcal · P ${entry.proteinG.roundToInt()} g · C ${entry.carbsG.roundToInt()} g · G ${entry.fatG.roundToInt()} g",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { pendingNutritionDelete = entry.id }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Retos activos", modifier = Modifier.padding(horizontal = 0.dp))
                        Button(onClick = { showChallengeDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Text("  Nuevo reto")
                        }
                        if (appData.challenges.isEmpty()) {
                            Text("Crea un reto de sesiones, minutos o calorías con fecha de inicio y fin.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            appData.challenges.forEach { challenge ->
                                val progress = challengeProgress(challenge, sessions)
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(challenge.name, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { viewModel.deleteChallenge(challenge.id) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                                            }
                                        }
                                        Text(
                                            "${goalMetricLabel(challenge.metric)}: $progress / ${challenge.target} · ${challenge.startDate} a ${challenge.endDate}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        LinearProgressIndicator(
                                            progress = { (progress.toFloat() / challenge.target.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Logros", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                achievements.forEach { achievement ->
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                if (achievement.unlocked) "✓ ${achievement.title}" else achievement.title,
                                                fontWeight = FontWeight.Bold,
                                                color = if (achievement.unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text("${achievement.current.coerceAtMost(achievement.target)}/${achievement.target}", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(achievement.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        LinearProgressIndicator(
                                            progress = { (achievement.current.toFloat() / achievement.target).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            "Los logros se calculan con tus datos guardados; no necesitan conexión.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                7 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Mapa corporal", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                MuscleMap(balance = balance)
                                Text(
                                    "Cuanto más intenso el color, más trabajo has registrado en esa zona.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        SectionTitle("Zonas por trabajar", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                balance.filterNot { it.strong }.take(6).forEach { item ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(item.muscle.label, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${item.sets} series · ${formatVolume(item.volumeKg)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { (item.score / maxBalanceScore).toFloat().coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                        SectionTitle("Volumen semanal por músculo", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (muscleTrends.isEmpty()) {
                                    Text(
                                        "Registra series para ver la evolución de volumen de cada músculo.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        muscleTrends.take(5).forEach { trend ->
                                            FilterChip(
                                                selected = selectedTrend?.muscle == trend.muscle,
                                                onClick = { selectedTrendMuscle = trend.muscle },
                                                label = { Text(trend.muscle.label) },
                                            )
                                        }
                                    }
                                    selectedTrend?.let { trend ->
                                        Text(
                                            "Series por semana · últimas 12 semanas · ${trend.latestSets} esta semana",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        ExerciseProgressChart(
                                            points = trend.points,
                                            unit = "series",
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                }
                            }
                        }
                        SectionTitle("Evolución por ejercicio", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (exerciseSeries.isEmpty()) {
                                    Text(
                                        "Registra series con peso, repeticiones o duración para ver la curva de un ejercicio.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        exerciseSeries.take(4).forEach { series ->
                                            FilterChip(
                                                selected = selectedSeries?.id == series.id,
                                                onClick = { selectedSeriesId = series.id },
                                                label = { Text(series.name) },
                                            )
                                        }
                                    }
                                    selectedSeries?.let { series ->
                                        Text(
                                            "Mejor valor diario en ${series.unit} · últimos 180 días",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        ExerciseProgressChart(
                                            points = series.points,
                                            unit = series.unit,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                8 -> {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitle("Fotos de progreso", modifier = Modifier.padding(horizontal = 0.dp))
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = {
                                            val file = createCameraFile(context)
                                            pendingPhotoPath = file.absolutePath
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "${context.packageName}.fileprovider",
                                                file,
                                            )
                                            takePhotoLauncher.launch(uri)
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Hacer foto") }
                                    OutlinedButton(
                                        onClick = { pickPhotoLauncher.launch("image/*") },
                                        modifier = Modifier.weight(1f),
                                    ) { Text("Elegir imagen") }
                                }
                                Text(
                                    "Las fotos se guardan solo en este dispositivo y no se suben a ningún servidor.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (compareSelection.isNotEmpty()) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("${compareSelection.size}/2 fotos seleccionadas")
                                    Row {
                                        TextButton(onClick = { compareSelection = emptyList() }) {
                                            Text("Limpiar")
                                        }
                                        if (compareSelection.size == 2) {
                                            Button(onClick = { showPhotoCompare = true }) {
                                                Text("Comparar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (appData.progressPhotos.isEmpty()) {
                            FirstTimeHint(
                                movement = Movement.ESTIRAR,
                                text = "Aún no tienes fotos. Añade una para comparar tu evolución.",
                            )
                        } else {
                            appData.progressPhotos.sortedByDescending { it.date }.forEach { photo ->
                                ProgressPhotoCard(
                                    photo = photo,
                                    selected = photo.id in compareSelection,
                                    onToggleCompare = {
                                        compareSelection = when {
                                            photo.id in compareSelection -> compareSelection - photo.id
                                            compareSelection.size >= 2 -> compareSelection.drop(1) + photo.id
                                            else -> compareSelection + photo.id
                                        }
                                    },
                                    onDelete = { pendingPhotoDelete = photo },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedSession?.let { session ->
        SessionDetailDialog(
            session = session,
            note = appData.sessionNotes[session.id],
            mood = appData.sessionMood[session.id],
            effort = appData.sessionEffort[session.id],
            onDismiss = { selectedSession = null },
        )
    }
    if (showAddRecord) {
        AddRecordDialog(
            exercises = allExercises(appData.customExercises),
            selectedExerciseId = recordExerciseId,
            value = recordValue,
            unit = recordUnit,
            onSelectExercise = { recordExerciseId = it },
            onValueChange = { recordValue = it },
            onUnitChange = { recordUnit = it },
            onPickExercise = { showExercisePicker = true },
            onDismiss = { showAddRecord = false },
            onSave = {
                val value = recordValue.toDoubleOrNull()
                val id = recordExerciseId
                if (value != null && id != null && recordUnit.isNotBlank()) {
                    viewModel.savePersonalRecord(PersonalRecord(id, value, recordUnit.trim(), System.currentTimeMillis()))
                    showAddRecord = false
                    recordValue = ""
                    recordExerciseId = null
                }
            },
        )
    }
    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = allExercises(appData.customExercises),
            onSelect = { recordExerciseId = it; showExercisePicker = false },
            onDismiss = { showExercisePicker = false },
        )
    }
    if (showMeasurement) {
        MeasurementDialog(
            settings = settings,
            onDismiss = { showMeasurement = false },
            onSave = { measurement ->
                viewModel.saveMeasurement(measurement)
                showMeasurement = false
            },
        )
    }
    pendingDelete?.let { id ->
        ConfirmDialog(
            title = "Eliminar medición",
            message = "¿Quieres borrar esta medición?",
            confirmLabel = "Eliminar",
            onConfirm = { viewModel.deleteMeasurement(id); pendingDelete = null },
            onDismiss = { pendingDelete = null },
        )
    }
    pendingPhotoDelete?.let { photo ->
        ConfirmDialog(
            title = "Eliminar foto",
            message = "¿Borrar la foto del ${formatShortDate(photo.date)}?",
            confirmLabel = "Eliminar",
            onConfirm = {
                runCatching { File(photo.path).delete() }
                viewModel.deleteProgressPhoto(photo.id)
                pendingPhotoDelete = null
            },
            onDismiss = { pendingPhotoDelete = null },
        )
    }
    if (showPhotoDialog) {
        PhotoDetailsDialog(
            label = photoLabel,
            note = photoNote,
            onLabelChange = { photoLabel = it },
            onNoteChange = { photoNote = it },
            onDismiss = {
                pendingPhotoPath?.let { runCatching { File(it).delete() } }
                showPhotoDialog = false
                pendingPhotoPath = null
            },
            onSave = {
                val path = pendingPhotoPath
                if (!path.isNullOrBlank()) {
                    viewModel.saveProgressPhoto(
                        ProgressPhoto(
                            id = UUID.randomUUID().toString(),
                            date = System.currentTimeMillis(),
                            path = path,
                            label = photoLabel.trim().ifBlank { "Frente" },
                            note = photoNote.trim(),
                        ),
                    )
                    showPhotoDialog = false
                    pendingPhotoPath = null
                }
            },
        )
    }
    if (showPhotoCompare) {
        val chosen = compareSelection
            .mapNotNull { id -> appData.progressPhotos.find { it.id == id } }
            .sortedBy { it.date }
        if (chosen.size == 2) {
            PhotoCompareDialog(
                before = chosen[0],
                after = chosen[1],
                onDismiss = { showPhotoCompare = false },
            )
        }
    }
    planDay?.let { day ->
        PlanDayDialog(
            day = day,
            routines = routines,
            selected = appData.weeklyPlan[day.toString()],
            onSelect = { id -> viewModel.setPlanDay(day, id); planDay = null },
            onDismiss = { planDay = null },
        )
    }
    if (showNutritionDialog) {
        NutritionDialog(
            date = selectedNutritionDate,
            name = nutritionName,
            calories = nutritionCaloriesInput,
            protein = nutritionProtein,
            carbs = nutritionCarbs,
            fat = nutritionFat,
            mealType = nutritionMeal,
            onNameChange = { nutritionName = it },
            onCaloriesChange = { nutritionCaloriesInput = it },
            onProteinChange = { nutritionProtein = it },
            onCarbsChange = { nutritionCarbs = it },
            onFatChange = { nutritionFat = it },
            onMealTypeChange = { nutritionMeal = it },
            onDismiss = { showNutritionDialog = false },
            onSave = { entry ->
                viewModel.saveNutritionEntry(entry)
                nutritionName = ""
                nutritionCaloriesInput = ""
                nutritionProtein = ""
                nutritionCarbs = ""
                nutritionFat = ""
                nutritionMeal = MealType.COMIDA
                showNutritionDialog = false
            },
        )
    }
    pendingNutritionDelete?.let { id ->
        ConfirmDialog(
            title = "Eliminar comida",
            message = "¿Quieres borrar este registro de comida?",
            confirmLabel = "Eliminar",
            onConfirm = { viewModel.deleteNutritionEntry(id); pendingNutritionDelete = null },
            onDismiss = { pendingNutritionDelete = null },
        )
    }
    if (showChallengeDialog) {
        ChallengeDialog(
            name = challengeName,
            target = challengeTarget,
            days = challengeDays,
            metric = challengeMetric,
            onNameChange = { challengeName = it },
            onTargetChange = { challengeTarget = it },
            onDaysChange = { challengeDays = it },
            onMetricChange = { challengeMetric = it },
            onDismiss = { showChallengeDialog = false },
            onSave = { challenge ->
                viewModel.saveChallenge(challenge)
                challengeName = ""
                challengeTarget = "8"
                challengeDays = "30"
                challengeMetric = GoalMetric.SESIONES
                showChallengeDialog = false
            },
        )
    }
}

@Composable
private fun SessionDetailDialog(
    session: SessionRecord,
    note: String?,
    mood: Int?,
    effort: Int?,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(session.routineName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(formatDate(session.startTime), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Duración: ${formatClock(session.durationSeconds)}")
                Text("Calorías: ${formatCalories(session.calories)}")
                Text("Ejercicios: ${session.exercisesCompleted}")
                note?.takeIf { it.isNotBlank() }?.let { Text("Nota: $it") }
                mood?.let { Text("Ánimo: $it/5") }
                effort?.let { Text("Esfuerzo: $it/10") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

@Composable
private fun AddRecordDialog(
    exercises: List<com.example.enforma.data.Exercise>,
    selectedExerciseId: String?,
    value: String,
    unit: String,
    onSelectExercise: (String) -> Unit,
    onValueChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    onPickExercise: () -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    val selectedName = exercises.find { it.id == selectedExerciseId }?.name ?: "Elegir ejercicio"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir récord") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onPickExercise, modifier = Modifier.fillMaxWidth()) { Text(selectedName) }
                OutlinedTextField(value = value, onValueChange = onValueChange, label = { Text("Valor") }, singleLine = true)
                OutlinedTextField(value = unit, onValueChange = onUnitChange, label = { Text("Unidad") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<com.example.enforma.data.Exercise>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elegir ejercicio") },
        text = {
            Column(modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                exercises.forEach { exercise ->
                    TextButton(onClick = { onSelect(exercise.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ExerciseThumb(exercise = exercise, modifier = Modifier.size(40.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exercise.name, fontWeight = FontWeight.Bold)
                                Text(
                                    exercise.muscleGroup.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

@Composable
private fun MeasurementDialog(
    settings: com.example.enforma.data.AppSettings,
    onDismiss: () -> Unit,
    onSave: (BodyMeasurement) -> Unit,
) {
    var weight by remember { mutableStateOf(settings.weightKg.toString()) }
    var waist by remember { mutableStateOf("") }
    var hip by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva medición") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Peso (kg)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = waist, onValueChange = { waist = it }, label = { Text("Cintura") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = hip, onValueChange = { hip = it }, label = { Text("Cadera") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = chest, onValueChange = { chest = it }, label = { Text("Pecho (cm)") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    BodyMeasurement(
                        id = UUID.randomUUID().toString(),
                        date = System.currentTimeMillis(),
                        weightKg = weight.toDoubleOrNull(),
                        waistCm = waist.toDoubleOrNull(),
                        hipCm = hip.toDoubleOrNull(),
                        chestCm = chest.toDoubleOrNull(),
                        note = note.trim(),
                    ),
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun PlanDayDialog(
    day: Int,
    routines: List<com.example.enforma.data.Routine>,
    selected: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan para ${dayNames[day]}") },
        text = {
            Column {
                TextButton(onClick = { onSelect(null) }, modifier = Modifier.fillMaxWidth()) { Text("Sin planificar", modifier = Modifier.fillMaxWidth()) }
                routines.forEach { routine ->
                    TextButton(onClick = { onSelect(routine.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "${if (selected == routine.id) "✓ " else ""}${routine.name}",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

@Composable
private fun NutritionDialog(
    date: String,
    name: String,
    calories: String,
    protein: String,
    carbs: String,
    fat: String,
    mealType: MealType,
    onNameChange: (String) -> Unit,
    onCaloriesChange: (String) -> Unit,
    onProteinChange: (String) -> Unit,
    onCarbsChange: (String) -> Unit,
    onFatChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onDismiss: () -> Unit,
    onSave: (NutritionEntry) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir comida · $date") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Alimento") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MealType.entries.forEach { meal ->
                        FilterChip(
                            selected = mealType == meal,
                            onClick = { onMealTypeChange(meal) },
                            label = { Text(meal.label) },
                        )
                    }
                }
                OutlinedTextField(
                    value = calories,
                    onValueChange = onCaloriesChange,
                    label = { Text("Calorías") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = onProteinChange,
                        label = { Text("Proteína g") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = onCarbsChange,
                        label = { Text("Carbos g") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = fat,
                    onValueChange = onFatChange,
                    label = { Text("Grasa g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedCalories = calories.toIntOrNull() ?: 0
                if (name.isNotBlank() && parsedCalories > 0) {
                    onSave(
                        NutritionEntry(
                            id = UUID.randomUUID().toString(),
                            date = date,
                            mealType = mealType,
                            name = name.trim(),
                            calories = parsedCalories,
                            proteinG = (protein.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            carbsG = (carbs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                            fatG = (fat.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        ),
                    )
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun ChallengeDialog(
    name: String,
    target: String,
    days: String,
    metric: GoalMetric,
    onNameChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onDaysChange: (String) -> Unit,
    onMetricChange: (GoalMetric) -> Unit,
    onDismiss: () -> Unit,
    onSave: (Challenge) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo reto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalMetric.entries.forEach { option ->
                        FilterChip(
                            selected = metric == option,
                            onClick = { onMetricChange(option) },
                            label = { Text(goalMetricLabel(option)) },
                        )
                    }
                }
                OutlinedTextField(
                    value = target,
                    onValueChange = onTargetChange,
                    label = { Text("Objetivo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = days,
                    onValueChange = onDaysChange,
                    label = { Text("Duración (días)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsedTarget = target.toIntOrNull() ?: 0
                val parsedDays = days.toIntOrNull() ?: 0
                val today = LocalDate.now()
                if (name.isNotBlank() && parsedTarget > 0 && parsedDays > 0) {
                    onSave(
                        Challenge(
                            id = UUID.randomUUID().toString(),
                            name = name.trim(),
                            metric = metric,
                            target = parsedTarget,
                            startDate = today.toString(),
                            endDate = today.plusDays((parsedDays - 1).toLong()).toString(),
                        ),
                    )
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun ProgressPhotoCard(
    photo: ProgressPhoto,
    selected: Boolean,
    onToggleCompare: () -> Unit,
    onDelete: () -> Unit,
) {
    val bitmap = remember(photo.path) {
        runCatching { BitmapFactory.decodeFile(photo.path) }.getOrNull()?.asImageBitmap()
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto de progreso ${photo.label}",
                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(
                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Sin vista", style = MaterialTheme.typography.labelSmall)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(photo.label, fontWeight = FontWeight.Bold)
                Text(
                    formatShortDate(photo.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (photo.note.isNotBlank()) {
                    Text(photo.note, style = MaterialTheme.typography.bodySmall)
                }
                FilterChip(
                    selected = selected,
                    onClick = onToggleCompare,
                    label = { Text(if (selected) "Seleccionada" else "Comparar") },
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar foto")
            }
        }
    }
}

@Composable
private fun PhotoDetailsDialog(
    label: String,
    note: String,
    onLabelChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Detalles de la foto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("¿Qué vista es?", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Frente", "Perfil", "Espalda", "Otro").forEach { option ->
                        FilterChip(
                            selected = label == option,
                            onClick = { onLabelChange(option) },
                            label = { Text(option) },
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    label = { Text("Nota (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun PhotoCompareDialog(
    before: ProgressPhoto,
    after: ProgressPhoto,
    onDismiss: () -> Unit,
) {
    val beforeBitmap = remember(before.path) {
        runCatching { BitmapFactory.decodeFile(before.path) }.getOrNull()?.asImageBitmap()
    }
    val afterBitmap = remember(after.path) {
        runCatching { BitmapFactory.decodeFile(after.path) }.getOrNull()?.asImageBitmap()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Antes y después") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComparePhotoColumn("Antes", before, beforeBitmap, Modifier.weight(1f))
                    ComparePhotoColumn("Después", after, afterBitmap, Modifier.weight(1f))
                }
                Text(
                    "La foto más antigua aparece a la izquierda. Puedes cambiar la selección cuando cierres esta ventana.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
    )
}

@Composable
private fun ComparePhotoColumn(
    label: String,
    photo: ProgressPhoto,
    bitmap: ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto $label",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 320.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 320.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("Imagen no disponible", style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(formatShortDate(photo.date), style = MaterialTheme.typography.labelSmall)
        if (photo.note.isNotBlank()) {
            Text(photo.note, style = MaterialTheme.typography.labelSmall)
        }
    }
}
