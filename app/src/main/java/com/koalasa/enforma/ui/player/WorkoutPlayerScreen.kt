package com.koalasa.enforma.ui.player

import android.app.Activity
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.WorkoutRepository
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.exerciseById
import com.koalasa.enforma.data.routineById
import com.koalasa.enforma.ui.components.ConfirmDialog
import com.koalasa.enforma.ui.components.FirstTimePhoto
import com.koalasa.enforma.ui.components.ExerciseFigure
import com.koalasa.enforma.ui.components.ProgressRing
import com.koalasa.enforma.util.ShareManager
import com.koalasa.enforma.util.SpotifyManager
import com.koalasa.enforma.util.formatCalories
import com.koalasa.enforma.util.formatClock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlayerScreen(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    routineId: String,
) {
    val appData by mainViewModel.appData.collectAsState()
    val settings = appData.settings
    val routine = appData.customRoutines.find { it.id == routineId } ?: routineById(routineId)
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val repository = remember { WorkoutRepository(application) }

    if (routine == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text("Entrenamiento") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            })
            Text("No se encontró la rutina.", modifier = Modifier.padding(20.dp))
        }
        return
    }

    LaunchedEffect(Unit) {
        if (settings.spotifyEnabled && settings.spotifyAutoOpen) {
            SpotifyManager.open(context, settings.spotifyPlaylist)
        }
    }

    val playerViewModel: WorkoutPlayerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                WorkoutPlayerViewModel(
                    application,
                    mainViewModel,
                    routine,
                    settings,
                    repository,
                    appData.customExercises,
                    appData.sessionDraft,
                    appData.setLogs,
                )
            }
        },
    )
    val state by playerViewModel.state.collectAsState()
    val item = routine.exercises.getOrNull(state.exerciseIndex)
    val exercise = item?.let { exerciseById(it.exerciseId, appData.customExercises) }

    DisposableEffect(settings.keepScreenOn, settings.immersivePlayer) {
        val activity = context as? Activity
        val window = activity?.window
        if (settings.keepScreenOn) window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        if (settings.immersivePlayer) controller?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    if (state.showExitDialog) {
        ConfirmDialog(
            title = "¿Salir del entrenamiento?",
            message = "Se guardará el progreso parcial de la sesión.",
            confirmLabel = "Salir y guardar",
            onConfirm = {
                playerViewModel.savePartialSession()
                playerViewModel.stop()
                navController.popBackStack()
            },
            onDismiss = { playerViewModel.dismissExit() },
        )
    }

    if (state.phase == PlayerPhase.FINISHED) {
        FinishScreen(state = state, viewModel = playerViewModel, mainViewModel = mainViewModel, onClose = {
            playerViewModel.stop()
            navController.popBackStack()
        })
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Ejercicio ${state.exerciseIndex + 1} de ${routine.exercises.size}", style = MaterialTheme.typography.titleMedium)
                    Text(routine.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = { playerViewModel.requestExit() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Salir")
                }
            },
            actions = {
                IconButton(onClick = { playerViewModel.togglePause() }) {
                    Icon(
                        if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (state.isPaused) "Reanudar" else "Pausar",
                    )
                }
            },
        )
        val setFraction = if (item != null && item.sets > 0) state.setIndex / item.sets.toFloat() else 0f
        LinearProgressIndicator(
            progress = { (state.exerciseIndex + setFraction) / routine.exercises.size.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(6.dp),
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            if (exercise != null) {
                ExerciseFigure(
                    exercise = exercise,
                    modifier = Modifier.size(190.dp),
                    playing = !state.isPaused && state.phase == PlayerPhase.EXERCISE,
                )
            }

            Text(
                when (state.phase) {
                    PlayerPhase.COUNTDOWN -> "PREPARACIÓN"
                    PlayerPhase.EXERCISE -> "¡A POR ELLO!"
                    PlayerPhase.REST -> "DESCANSO"
                    PlayerPhase.FINISHED -> "FINALIZADO"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                exercise?.name.orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )

            if (item != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Serie ${state.setIndex + 1} de ${item.sets}", style = MaterialTheme.typography.bodyMedium)
                    (0 until item.sets).forEach { index ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .padding(1.dp),
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (index <= state.setIndex) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                shape = androidx.compose.foundation.shape.CircleShape,
                            ) {}
                        }
                    }
                }
            }

            val ringProgress: Float
            val bigText: String
            val smallText: String
            when (state.phase) {
                PlayerPhase.COUNTDOWN -> {
                    ringProgress = if (settings.countdownSeconds > 0) state.countdownLeft / settings.countdownSeconds.toFloat() else 0f
                    bigText = state.countdownLeft.toString()
                    smallText = "Empieza en..."
                }
                PlayerPhase.REST -> {
                    ringProgress = if (item != null && item.restSeconds > 0) state.secondsLeft / item.restSeconds.toFloat() else 0f
                    bigText = formatClock(state.secondsLeft)
                    smallText = "Respira y recupérate"
                }
                PlayerPhase.EXERCISE -> {
                    if (item?.isTimed == true) {
                        ringProgress = if (item.durationSeconds > 0) state.secondsLeft / item.durationSeconds.toFloat() else 0f
                        bigText = formatClock(state.secondsLeft)
                        smallText = "Mantén la posición"
                    } else {
                        ringProgress = (state.secondsLeft % 60) / 60f
                        bigText = formatClock(state.secondsLeft)
                        smallText = "A tu ritmo"
                    }
                }
                PlayerPhase.FINISHED -> {
                    ringProgress = 1f
                    bigText = ""
                    smallText = ""
                }
            }

            ProgressRing(progress = ringProgress, size = 230.dp, strokeWidth = 15.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(bigText, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold)
                    Text(smallText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.isPaused) {
                        Spacer(Modifier.height(6.dp))
                        Text("EN PAUSA", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (state.phase == PlayerPhase.EXERCISE && item != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Registrar serie ${state.setIndex + 1}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (item.isTimed) {
                            Text(
                                "Ejercicio cronometrado: ${item.durationSeconds} s por serie.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = state.repsInput,
                                    onValueChange = { playerViewModel.setReps(it) },
                                    label = { Text("Reps") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = state.weightInput,
                                    onValueChange = { playerViewModel.setWeight(it) },
                                    label = { Text("Peso (kg)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        if (state.weightSuggestion.isNotBlank()) {
                            Text(
                                "Sugerencia local: ${state.weightSuggestion} kg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (state.newRecordText.isNotBlank()) {
                            Text(
                                state.newRecordText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        Text(
                            if (state.rpeInput == 0) "RPE: sin registrar" else "RPE: ${state.rpeInput}/10",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Slider(
                            value = state.rpeInput.toFloat(),
                            onValueChange = { playerViewModel.setRpe(it.toInt()) },
                            valueRange = 0f..10f,
                            steps = 10,
                        )
                        Button(
                            onClick = { playerViewModel.completeSet(true) },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Completar serie ${state.setIndex + 1}") }
                    }
                }
            }

            if (state.phase == PlayerPhase.REST) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalButton(onClick = { playerViewModel.shortenRest(settings.restExtendSeconds) }) {
                        Icon(Icons.Filled.Remove, contentDescription = null)
                        Text(" ${settings.restExtendSeconds}s")
                    }
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    FilledTonalButton(onClick = { playerViewModel.extendRest(settings.restExtendSeconds) }) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text(" ${settings.restExtendSeconds}s")
                    }
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    OutlinedButton(onClick = { playerViewModel.skipRest() }) { Text("Saltar descanso") }
                }
                if (state.restReason.isNotBlank()) {
                    Text(state.restReason, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { playerViewModel.previous() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Anterior", modifier = Modifier.size(32.dp))
                }
                Button(onClick = { playerViewModel.togglePause() }, modifier = Modifier.size(width = 150.dp, height = 56.dp)) {
                    Icon(
                        if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = null,
                    )
                    Text(if (state.isPaused) "Seguir" else "Pausar")
                }
                IconButton(onClick = { playerViewModel.skip() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Saltar", modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
private fun FinishScreen(
    state: PlayerState,
    viewModel: WorkoutPlayerViewModel,
    mainViewModel: MainViewModel,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var shareError by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        FirstTimePhoto(
            movement = Movement.SALTAR,
            modifier = Modifier.fillMaxWidth().height(154.dp),
            caption = "Objetivo completado",
        )
        Text(
            "¡Rutina completada!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Text(
            "Has terminado ${state.completedExercises} ejercicios. ¡Buen trabajo!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatClock(state.elapsedSeconds), fontWeight = FontWeight.Bold)
                    Text("Tiempo", style = MaterialTheme.typography.labelSmall)
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatCalories(state.calories), fontWeight = FontWeight.Bold)
                    Text("Calorías", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Series registradas: ${viewModel.loggedSetCount()}",
            style = MaterialTheme.typography.labelLarge,
        )
        Text("Esfuerzo percibido: ${state.perceivedEffort}/10", style = MaterialTheme.typography.labelLarge)
        Slider(
            value = state.perceivedEffort.toFloat(),
            onValueChange = { value ->
                viewModel.setEffort(value.toInt())
                mainViewModel.saveSessionEffort(state.sessionId, value.toInt())
            },
            valueRange = 1f..10f,
            steps = 8,
        )
        Text("¿Cómo te has sentido?", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..5).forEach { value ->
                FilledTonalButton(onClick = {
                    viewModel.setMood(value)
                    mainViewModel.saveSessionMood(state.sessionId, value)
                }) { Text(value.toString()) }
            }
        }
        OutlinedTextField(
            value = state.note,
            onValueChange = { value ->
                viewModel.setNote(value)
                mainViewModel.saveSessionNote(state.sessionId, value)
            },
            label = { Text("Nota de la sesión") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = {
                shareError = !ShareManager.shareWorkoutSummary(
                    context = context,
                    routineName = state.routine?.name ?: "Entrenamiento",
                    elapsedSeconds = state.elapsedSeconds,
                    calories = state.calories,
                    completedExercises = state.completedExercises,
                    loggedSets = viewModel.loggedSetCount(),
                    effort = state.perceivedEffort,
                    mood = state.mood,
                    note = state.note,
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Compartir entrenamiento")
        }
        if (shareError) {
            Text(
                "No se pudo compartir el entrenamiento.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("Finalizar")
        }
    }
}
