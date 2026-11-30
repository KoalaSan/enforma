package com.koalasa.enforma.ui.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.Movement
import com.koalasa.enforma.ui.components.FirstTimePhoto
import com.koalasa.enforma.ui.components.FirstTimeStepProgress
import com.koalasa.enforma.ui.components.HudBadge
import com.koalasa.enforma.ui.components.horizontalSwipe
import com.koalasa.enforma.ui.theme.LocalReduceMotion

private data class TutorialSection(
    val title: String,
    val body: String,
    val icon: ImageVector,
    val movement: Movement,
    val preview: List<String>,
)

private val TutorialSections = listOf(
    TutorialSection(
        title = "Inicio",
        body = "Aquí verás tu resumen diario, tus rutinas recomendadas y un acceso rápido para empezar a entrenar.",
        icon = Icons.Filled.Home,
        movement = Movement.SALTAR,
        preview = listOf("Buenos días, listo para entrenar", "Rutina rápida · 5 min", "Tu objetivo semanal"),
    ),
    TutorialSection(
        title = "Rutinas",
        body = "Explora planes listos para usar, crea los tuyos y guarda tus favoritos para tenerlos siempre a mano.",
        icon = Icons.Filled.FitnessCenter,
        movement = Movement.LEVANTAR,
        preview = listOf("Fuerza · 20 min", "Movilidad · 12 min", "Crea tu propia rutina"),
    ),
    TutorialSection(
        title = "Ejercicios",
        body = "Consulta la biblioteca de ejercicios con su ejecución, músculos trabajados y consejos útiles.",
        icon = Icons.Filled.SportsMartialArts,
        movement = Movement.SENTADILLA,
        preview = listOf("Sentadilla · Piernas", "Plancha · Core", "Filtra por equipo"),
    ),
    TutorialSection(
        title = "Reproductor",
        body = "El reproductor te guía serie a serie con el tiempo, la siguiente acción y controles muy sencillos.",
        icon = Icons.Filled.PlayArrow,
        movement = Movement.FLEXION,
        preview = listOf("Serie 2 de 3", "12 repeticiones", "Pausa y reanuda"),
    ),
    TutorialSection(
        title = "Descansos",
        body = "Entre series tendrás una cuenta atrás configurable para recuperarte sin perder el ritmo.",
        icon = Icons.Filled.Timer,
        movement = Movement.ESTIRAR,
        preview = listOf("Descanso · 60 s", "Alarga 15 s si lo necesitas", "Sonido y vibración"),
    ),
    TutorialSection(
        title = "Calendario",
        body = "Organiza tus días de entrenamiento y descanso para mantener una rutina constante cada semana.",
        icon = Icons.Filled.CalendarMonth,
        movement = Movement.CARRERA,
        preview = listOf("Lun · Fuerza", "Mié · Movilidad", "Vie · Descanso"),
    ),
    TutorialSection(
        title = "Progreso",
        body = "Revisa tus sesiones, tu racha y tus medidas para ver cómo avanzas poco a poco.",
        icon = Icons.AutoMirrored.Filled.ShowChart,
        movement = Movement.REMO,
        preview = listOf("3 sesiones esta semana", "Racha de 7 días", "Nuevo récord personal"),
    ),
    TutorialSection(
        title = "Ajustes",
        body = "Personaliza el tema, los recordatorios, los tiempos y el resto de preferencias a tu medida.",
        icon = Icons.Filled.Settings,
        movement = Movement.PLANCHA,
        preview = listOf("Tema y color", "Recordatorios", "Objetivos semanales"),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreen(
    navController: NavHostController,
    viewModel: MainViewModel,
    startRoute: String = Routes.HOME,
) {
    val appData by viewModel.appData.collectAsState()
    val reduceMotion = LocalReduceMotion.current
    val step = appData.tutorialStep.coerceIn(TutorialSections.indices)
    val section = TutorialSections[step]

    fun goNext() {
        if (step == TutorialSections.lastIndex) {
            FinishTutorial(viewModel, navController, startRoute)
        } else {
            viewModel.setTutorialStep(step + 1)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tutorial",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                },
                actions = {
                    TextButton(onClick = { FinishTutorial(viewModel, navController, startRoute) }) {
                        Text("Saltar")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .horizontalSwipe(
                    onSwipeLeft = { goNext() },
                    onSwipeRight = { viewModel.setTutorialStep((step - 1).coerceAtLeast(0)) },
                    enabled = !reduceMotion,
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Conoce EnForma",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            HudBadge(text = "SISTEMA // GUÍA ENFORMA")
            if (!reduceMotion) {
                Text(
                    text = "Desliza para avanzar o volver",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FirstTimeStepProgress(
                current = step,
                total = TutorialSections.size,
                label = "Paso ${step + 1} de ${TutorialSections.size} · ${section.title}",
            )
            TutorialPhoneIllustration(section = section, step = step)
            CoachMarkOverlay(
                step = step,
                title = section.title,
                body = section.body,
                onPrevious = { viewModel.setTutorialStep((step - 1).coerceAtLeast(0)) },
                onNext = { goNext() },
                onSkip = { FinishTutorial(viewModel, navController, startRoute) },
            )
        }
    }
}

private fun FinishTutorial(viewModel: MainViewModel, navController: NavHostController, startRoute: String) {
    viewModel.completeTutorial()
    navController.navigate(startRoute) {
        popUpTo(Routes.TUTORIAL) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun TutorialPhoneIllustration(section: TutorialSection, step: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(330.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(32.dp),
            )
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(32.dp),
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .height(292.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp, 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                FirstTimePhoto(
                    movement = section.movement,
                    modifier = Modifier.fillMaxWidth().height(104.dp),
                    caption = section.title,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
                section.preview.forEach { line ->
                    TutorialPreviewRow(text = line)
                }
                Spacer(Modifier.weight(1f))
                TutorialPhoneDots(step = step)
            }
        }
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(42.dp),
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "${step + 1}", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun TutorialPreviewRow(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TutorialPhoneDots(step: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(TutorialSections.size) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == step) 16.dp else 6.dp, 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == step) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
            )
        }
    }
}
