package com.koalasa.enforma.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.data.AccentColor
import com.koalasa.enforma.data.Difficulty
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.data.normalizeHomeEquipment
import com.koalasa.enforma.data.toggleHomeEquipment
import com.koalasa.enforma.data.StartScreen
import com.koalasa.enforma.data.allExercises
import com.koalasa.enforma.data.label
import com.koalasa.enforma.ui.components.EquipmentSelector
import com.koalasa.enforma.ui.components.FirstTimePhoto
import com.koalasa.enforma.ui.components.FirstTimeStepProgress
import com.koalasa.enforma.ui.components.HudBadge
import com.koalasa.enforma.ui.components.SectionTitle
import com.koalasa.enforma.ui.components.horizontalSwipe
import com.koalasa.enforma.ui.theme.LocalReduceMotion
import com.koalasa.enforma.ui.theme.accentName
import com.koalasa.enforma.util.buildHomeFavorites
import com.koalasa.enforma.util.homeEquipmentLabel
import kotlin.math.roundToInt

private val goals = listOf(
    "Perder peso",
    "Ganar fuerza",
    "Mejorar mi resistencia",
    "Ganar flexibilidad",
    "Mantenerme activo",
)

private val OnboardingMovements = listOf(
    Movement.SALTAR,
    Movement.PLANCHA,
    Movement.CARRERA,
    Movement.LEVANTAR,
    Movement.ESTIRAR,
    Movement.SENTADILLA,
    Movement.FLEXION,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(viewModel: MainViewModel, onFinished: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    var goal by remember { mutableStateOf(goals.last()) }
    var level by remember { mutableStateOf(Difficulty.PRINCIPIANTE) }
    var days by remember { mutableStateOf(4f) }
    var weight by remember { mutableStateOf("70") }
    var height by remember { mutableStateOf("170") }
    var age by remember { mutableStateOf("25") }
    var weeklyMinutesGoal by remember { mutableStateOf(150f) }
    var accentColor by remember { mutableStateOf(AccentColor.CYBER) }
    var startScreen by remember { mutableStateOf(StartScreen.INICIO) }
    var tutorialEnabled by remember { mutableStateOf(true) }
    var betaUpdates by remember { mutableStateOf(false) }
    var homeEquipment by remember { mutableStateOf(normalizeHomeEquipment(emptyList())) }
    val reduceMotion = LocalReduceMotion.current

    val weightValue = weight.toDoubleOrNull()
    val heightValue = height.toDoubleOrNull()
    val ageValue = age.toIntOrNull()
    val bodyDataValid = weightValue != null && weightValue in 20.0..300.0 &&
        heightValue != null && heightValue in 100.0..250.0 &&
        ageValue != null && ageValue in 10..100

    val canContinue = when (step) {
        2 -> bodyDataValid
        else -> true
    }
    val suggestedFavoriteIds = buildHomeFavorites(allExercises(), homeEquipment, level)
    val suggestedFavoriteNames = allExercises()
        .filter { it.id in suggestedFavoriteIds }
        .take(4)
        .map { it.name }

    fun toggleEquipment(equipment: Equipment) {
        homeEquipment = toggleHomeEquipment(homeEquipment, equipment)
    }

    fun previousStep() {
        if (step > 0) step--
    }

    fun nextStep() {
        if (!canContinue) return
        if (step < 6) {
            step++
        } else {
            viewModel.completeOnboarding(
                goal = goal,
                level = level,
                days = days.roundToInt(),
                weight = weightValue?.coerceIn(20.0, 300.0) ?: 70.0,
                height = heightValue?.coerceIn(100.0, 250.0) ?: 170.0,
                age = ageValue?.coerceIn(10, 100) ?: 25,
                accentColor = accentColor,
                startScreen = startScreen,
                betaUpdates = betaUpdates,
                weeklyMinutesGoal = weeklyMinutesGoal.roundToInt(),
                tutorialEnabled = tutorialEnabled,
                homeEquipment = homeEquipment,
            )
            onFinished()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .horizontalSwipe(
                onSwipeLeft = { nextStep() },
                onSwipeRight = { previousStep() },
                enabled = !reduceMotion,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HudBadge(text = "SISTEMA // CONFIGURACIÓN INICIAL")
        if (!reduceMotion) {
            Text(
                text = "Desliza para avanzar o volver",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FirstTimeStepProgress(
            current = step,
            total = 7,
            label = "Configuración inicial · paso ${step + 1} de 7",
            modifier = Modifier.padding(top = 16.dp, bottom = 18.dp),
        )

        AnimatedContent(targetState = step, label = "onboarding_step", modifier = Modifier.weight(1f)) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (currentStep) {
                    0 -> OnboardingPage(
                        movement = OnboardingMovements[0],
                        title = "Bienvenido a EnForma",
                        subtitle = "Tu gimnasio en casa, siempre contigo. Sin equipos complicados ni desplazamientos.",
                        content = {
                            SectionTitle("¿Qué quieres conseguir?")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                goals.forEach { option ->
                                    FilterChip(
                                        selected = goal == option,
                                        onClick = { goal = option },
                                        label = { Text(option) },
                                    )
                                }
                            }
                        },
                    )

                    1 -> OnboardingPage(
                        movement = OnboardingMovements[1],
                        title = "¿Cuál es tu nivel?",
                        subtitle = "Adaptaremos las recomendaciones a tu experiencia.",
                        content = {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Difficulty.entries.forEach { option ->
                                    FilterChip(
                                        selected = level == option,
                                        onClick = { level = option },
                                        label = { Text(option.label()) },
                                    )
                                }
                            }
                        },
                    )

                    2 -> OnboardingPage(
                        movement = OnboardingMovements[2],
                        title = "Tus datos corporales",
                        subtitle = "Nos ayudan a personalizar tu experiencia.",
                        content = {
                            OutlinedTextField(
                                value = weight,
                                onValueChange = { weight = it },
                                label = { Text("Peso (kg)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = height,
                                onValueChange = { height = it },
                                label = { Text("Altura (cm)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = age,
                                onValueChange = { age = it },
                                label = { Text("Edad") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (!bodyDataValid && (weight.isNotBlank() || height.isNotBlank() || age.isNotBlank())) {
                                Text(
                                    "Introduce valores válidos: peso 20-300 kg, altura 100-250 cm, edad 10-100.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        },
                    )

                    3 -> OnboardingPage(
                        movement = OnboardingMovements[3],
                        title = "Tu constancia",
                        subtitle = "Define tu ritmo semanal. Puedes cambiarlo cuando quieras.",
                        content = {
                            Text("${days.roundToInt()} días por semana", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Slider(value = days, onValueChange = { days = it }, valueRange = 1f..7f, steps = 5)
                            Text("${weeklyMinutesGoal.roundToInt()} minutos por semana", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Slider(value = weeklyMinutesGoal, onValueChange = { weeklyMinutesGoal = it }, valueRange = 30f..600f, steps = 18)
                        },
                    )

                    4 -> OnboardingPage(
                        movement = OnboardingMovements[4],
                        title = "¿Qué tienes en casa?",
                        subtitle = "Marca tu material. Añadiremos ejercicios que puedes hacer desde el primer día.",
                        content = {
                            SectionTitle("Material disponible")
                            EquipmentSelector(
                                selected = homeEquipment,
                                onToggle = { toggleEquipment(it) },
                            )
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${suggestedFavoriteIds.size} ejercicios se añadirán a favoritos",
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        homeEquipmentLabel(homeEquipment),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (suggestedFavoriteNames.isNotEmpty()) {
                                        Text(
                                            suggestedFavoriteNames.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        "También creararemos una rutina «En casa» con ese material.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        },
                    )

                    5 -> OnboardingPage(
                        movement = OnboardingMovements[5],
                        title = "Personalización inicial",
                        subtitle = "Ajusta la app a tu gusto desde el primer momento.",
                        content = {
                            SectionTitle("Color de acento")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AccentColor.entries.forEach { accent ->
                                    FilterChip(
                                        selected = accentColor == accent,
                                        onClick = { accentColor = accent },
                                        label = { Text(accentName(accent)) },
                                    )
                                }
                            }
                            SectionTitle("Pantalla de inicio")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                StartScreen.entries.forEach { screen ->
                                    FilterChip(
                                        selected = startScreen == screen,
                                        onClick = { startScreen = screen },
                                        label = { Text(screen.label()) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Activar tutorial", style = MaterialTheme.typography.bodyLarge)
                                    Text("Muestra guías al empezar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = tutorialEnabled, onCheckedChange = { tutorialEnabled = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Avisarme de funciones próximamente", style = MaterialTheme.typography.bodyLarge)
                                    Text("Recibe novedades y betas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = betaUpdates, onCheckedChange = { betaUpdates = it })
                            }
                        },
                    )

                    else -> OnboardingPage(
                        movement = OnboardingMovements[6],
                        title = "¡Todo listo!",
                        subtitle = "Revisa tus elecciones antes de empezar.",
                        content = {
                            Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Objetivo: $goal", style = MaterialTheme.typography.bodyMedium)
                                    Text("Nivel: ${level.label()}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Peso: ${weightValue?.roundToInt() ?: weight} kg · Altura: ${heightValue?.roundToInt() ?: height} cm · Edad: ${ageValue ?: age}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Constancia: ${days.roundToInt()} días/semana · ${weeklyMinutesGoal.roundToInt()} min/semana", style = MaterialTheme.typography.bodyMedium)
                                    Text("Material en casa: ${homeEquipmentLabel(homeEquipment)} · ${suggestedFavoriteIds.size} favoritos", style = MaterialTheme.typography.bodyMedium)
                                    Text("Acento: ${accentName(accentColor)} · Inicio: ${startScreen.label()}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Tutorial: ${if (tutorialEnabled) "Activado" else "Desactivado"} · Novedades: ${if (betaUpdates) "Activadas" else "Desactivadas"}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        },
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) {
                OutlinedButton(onClick = { previousStep() }, modifier = Modifier.weight(1f)) { Text("Atrás") }
            }
            Button(
                onClick = { nextStep() },
                enabled = canContinue,
                modifier = Modifier.weight(1f),
            ) {
                Text(if (step < 6) "Continuar" else "Empezar")
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    movement: Movement,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        FirstTimePhoto(
            movement = movement,
            modifier = Modifier.fillMaxWidth().height(148.dp),
            caption = "Vista previa · ${movement.label}",
        )
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}
