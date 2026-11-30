package com.koalasa.enforma.ui.player

import android.app.Activity
import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.data.WorkoutRepository
import com.koalasa.enforma.ui.components.ProgressRing
import com.koalasa.enforma.util.formatCalories
import com.koalasa.enforma.util.formatClock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntervalTimerScreen(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    presetId: String,
) {
    val appData by mainViewModel.appData.collectAsState()
    val preset = appData.intervalPresets.find { it.id == presetId }
        ?: appData.intervalPresets.firstOrNull()
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val repository = remember { WorkoutRepository(application) }

    if (preset == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(title = { Text("Intervalos") }, navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            })
            Text("No hay intervalos configurados.", modifier = Modifier.padding(20.dp))
        }
        return
    }

    val intervalViewModel: IntervalViewModel = viewModel(
        factory = viewModelFactory {
            initializer { IntervalViewModel(application, preset, appData.settings, repository) }
        },
    )
    val state by intervalViewModel.state.collectAsState()
    val settings = appData.settings

    DisposableEffect(settings.keepScreenOn) {
        val window = (context as? Activity)?.window
        if (settings.keepScreenOn) window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    if (state.phase == IntervalPhase.FINISHED) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(80.dp))
            Text("¡Intervalos terminados!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("Has completado ${preset.rounds} rondas de ${preset.name}.", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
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
            Spacer(Modifier.height(20.dp))
            Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) { Text("Finalizar") }
        }
        return
    }

    val phaseInfo = when (state.phase) {
        IntervalPhase.WARMUP -> "CALENTAMIENTO" to "Prepara tu cuerpo"
        IntervalPhase.WORK -> "ESFUERZO" to "¡Dalo todo!"
        IntervalPhase.REST -> "DESCANSO" to "Recupera el aire"
        IntervalPhase.COOLDOWN -> "VUELTA A LA CALMA" to "Baja el ritmo"
        IntervalPhase.FINISHED -> "FIN" to ""
    }
    val totalForPhase = when (state.phase) {
        IntervalPhase.WARMUP -> preset.warmupSeconds
        IntervalPhase.WORK -> preset.workSeconds
        IntervalPhase.REST -> preset.restSeconds
        IntervalPhase.COOLDOWN -> preset.cooldownSeconds
        IntervalPhase.FINISHED -> 1
    }.coerceAtLeast(1)
    val progress = state.secondsLeft / totalForPhase.toFloat()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(preset.name, style = MaterialTheme.typography.titleMedium)
                    Text("Ronda ${state.round} de ${preset.rounds}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Salir")
                }
            },
            actions = {
                IconButton(onClick = { intervalViewModel.togglePause() }) {
                    Icon(
                        if (state.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = if (state.isPaused) "Reanudar" else "Pausar",
                    )
                }
            },
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            Text(phaseInfo.first, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            ProgressRing(progress = progress, size = 260.dp, strokeWidth = 16.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatClock(state.secondsLeft), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold)
                    Text(phaseInfo.second, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.isPaused) {
                        Text("EN PAUSA", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { intervalViewModel.skip() }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null)
                    Text("  Saltar fase")
                }
            }
            Text(
                "Tiempo total: ${formatClock(state.elapsedSeconds)} · ${formatCalories(state.calories)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
