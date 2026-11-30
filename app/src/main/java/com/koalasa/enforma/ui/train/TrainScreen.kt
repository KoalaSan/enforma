package com.koalasa.enforma.ui.train

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.allExercises
import com.koalasa.enforma.ui.components.SectionTitle
import com.koalasa.enforma.util.exerciseRanks
import com.koalasa.enforma.util.formatClock
import com.koalasa.enforma.util.formatVolume
import com.koalasa.enforma.util.generatePersonalPlan
import com.koalasa.enforma.util.muscleBalance
import com.koalasa.enforma.util.rankTitle
import com.koalasa.enforma.util.weekDayIndex

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val routines by viewModel.allRoutines.collectAsState()
    val todayRoutineId = appData.weeklyPlan[weekDayIndex(System.currentTimeMillis()).toString()]
    val todayRoutine = routines.find { it.id == todayRoutineId }
    val draftRoutine = routines.find { it.id == appData.sessionDraft?.routineId }
    val lastSession = appData.sessions.maxByOrNull { it.startTime }
    val lastRoutine = routines.find { it.id == appData.lastRoutineId }
    val allExerciseList = allExercises(appData.customExercises)
    val muscleState = muscleBalance(appData.setLogs, allExerciseList)
    val topRanks = exerciseRanks(appData.setLogs, allExerciseList).take(3)

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopAppBar(title = { Text("Entrenar", fontWeight = FontWeight.Bold) })
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionTitle("Empieza ahora", modifier = Modifier.padding(horizontal = 0.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TrainAction(
                    title = "Rutina rápida",
                    subtitle = "5 min",
                    icon = Icons.Filled.PlayArrow,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.player("express-5")) },
                )
                TrainAction(
                    title = "Intervalos",
                    subtitle = "Tabata",
                    icon = Icons.Filled.Timer,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.INTERVALS) },
                )
                TrainAction(
                    title = "Movilidad",
                    subtitle = "12 min",
                    icon = Icons.Filled.SelfImprovement,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.player("movilidad-matutina")) },
                )
            }

            SectionTitle("Plan personal local", modifier = Modifier.padding(horizontal = 0.dp))
            Card {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Se crea con tu objetivo, nivel, material y músculos menos trabajados.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = {
                            val plan = generatePersonalPlan(appData.settings, allExerciseList, muscleState)
                            viewModel.saveRoutine(plan)
                            navController.navigate(Routes.routineDetail(plan.id))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Generar mi plan") }
                }
            }

            if (draftRoutine != null && appData.sessionDraft != null) {
                SectionTitle("Sesión en curso", modifier = Modifier.padding(horizontal = 0.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(draftRoutine.name, fontWeight = FontWeight.Bold)
                            Text(
                                "Ejercicio ${appData.sessionDraft!!.exerciseIndex + 1} · ${formatClock(appData.sessionDraft!!.elapsedSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        TextButton(onClick = { viewModel.clearSessionDraft() }) { Text("Descartar") }
                        TextButton(onClick = { navController.navigate(Routes.player(draftRoutine.id)) }) { Text("Reanudar") }
                    }
                }
            }

            if (todayRoutine != null) {
                SectionTitle("Plan de hoy", modifier = Modifier.padding(horizontal = 0.dp))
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
                            )
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Empezar")
                    }
                }
            }

            if (lastRoutine != null) {
                SectionTitle("Repetir última rutina", modifier = Modifier.padding(horizontal = 0.dp))
                Button(
                    onClick = { navController.navigate(Routes.player(lastRoutine.id)) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(lastRoutine.name) }
            }

            SectionTitle("Biblioteca y planificación", modifier = Modifier.padding(horizontal = 0.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { navController.navigate(Routes.ROUTINES) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null)
                    Text("  Rutinas")
                }
                OutlinedButton(onClick = { navController.navigate(Routes.TEMPLATES) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Dashboard, contentDescription = null)
                    Text("  Plantillas")
                }
            }
            OutlinedButton(onClick = { navController.navigate(Routes.EXERCISES) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.SelfImprovement, contentDescription = null)
                Text("  Explorar ejercicios")
            }

            if (topRanks.isNotEmpty()) {
                SectionTitle("Tu ranking", modifier = Modifier.padding(horizontal = 0.dp))
                Card {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        topRanks.forEach { rank ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${rank.exerciseName} · Nv ${rank.level}", fontWeight = FontWeight.Bold)
                                    Text(rankTitle(rank.level), style = MaterialTheme.typography.labelSmall)
                                }
                                LinearProgressIndicator(progress = { rank.progress }, modifier = Modifier.fillMaxWidth())
                                Text(
                                    "${rank.xp} XP · ${rank.sets} series · ${formatVolume(rank.volumeKg)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            if (lastSession != null) {
                SectionTitle("Última sesión", modifier = Modifier.padding(horizontal = 0.dp))
                Card(onClick = { navController.navigate(Routes.HISTORY) }) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(lastSession.routineName, fontWeight = FontWeight.Bold)
                            Text("${lastSession.exercisesCompleted} ejercicios", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(formatClock(lastSession.durationSeconds), fontWeight = FontWeight.Bold)
                    }
                }
            }
            OutlinedButton(onClick = { navController.navigate(Routes.HISTORY) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.History, contentDescription = null)
                Text("  Ver historial")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TrainAction(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
