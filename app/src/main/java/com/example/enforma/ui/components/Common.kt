package com.example.enforma.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.example.enforma.data.Exercise
import com.example.enforma.data.Movement
import com.example.enforma.data.MuscleGroup
import com.example.enforma.data.Routine
import com.example.enforma.data.RoutineTemplate
import com.example.enforma.ui.theme.LocalReduceMotion

@Composable
private fun animatedExercisePhase(): Float {
    val transition = rememberInfiniteTransition(label = "exercise_figure")
    val animated by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "exercise_phase",
    )
    return animated
}

@Composable
fun ExerciseFigure(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    forcedProgress: Float? = null,
) {
    val reduceMotion = LocalReduceMotion.current
    val phase = forcedProgress?.coerceIn(0f, 1f)
        ?: if (!reduceMotion && playing) animatedExercisePhase() else 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val surface = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = modifier) {
        val s = size.minDimension / 200f
        val cx = size.width / 2
        val cy = size.height / 2

        fun p(x: Float, y: Float) = Offset(cx + x * s, cy + y * s)

        fun line(a: Offset, b: Offset, color: Color = primary, width: Float = 7f) {
            drawLine(color, a, b, strokeWidth = width * s, cap = StrokeCap.Round)
        }

        fun circle(center: Offset, radius: Float, color: Color = primary) {
            drawCircle(color, radius = radius * s, center = center)
        }

        drawLine(
            color = surface,
            start = p(-72f, 86f),
            end = p(72f, 86f),
            strokeWidth = 3f * s,
            cap = StrokeCap.Round,
        )

        when (exercise.movement) {
            Movement.SENTADILLA -> {
                val knee = 16f + phase * 12f
                val drop = phase * 22f
                val hip = p(0f, -2f + drop)
                circle(p(0f, -68f + drop * 0.5f), 13f)
                line(p(0f, -54f + drop * 0.5f), hip)
                line(hip, p(-knee, 32f + drop * 0.2f))
                line(hip, p(knee, 32f + drop * 0.2f))
                line(p(-knee, 32f + drop * 0.2f), p(-26f, 84f))
                line(p(knee, 32f + drop * 0.2f), p(26f, 84f))
                line(p(-2f, -42f + drop * 0.5f), p(-30f, -10f + drop * 0.3f), secondary)
                line(p(2f, -42f + drop * 0.5f), p(30f, -10f + drop * 0.3f), secondary)
            }

            Movement.SALTAR -> {
                val open = phase
                circle(p(0f, -70f), 13f)
                line(p(0f, -56f), p(0f, 8f))
                val ankle = 18f + open * 42f
                line(p(0f, 8f), p(-ankle * 0.5f, 46f))
                line(p(0f, 8f), p(ankle * 0.5f, 46f))
                line(p(-ankle * 0.5f, 46f), p(-ankle, 84f - open * 12f))
                line(p(ankle * 0.5f, 46f), p(ankle, 84f - open * 12f))
                val handX = 16f + open * 40f
                val handY = -18f - open * 62f
                line(p(-3f, -44f), p(-handX, handY), secondary)
                line(p(3f, -44f), p(handX, handY), secondary)
            }

            Movement.FLEXION -> {
                val bend = phase * 26f
                circle(p(-46f, -22f + bend * 0.2f), 12f)
                line(p(-38f, -16f + bend * 0.2f), p(6f, 4f + bend * 0.1f))
                line(p(6f, 4f), p(58f, -6f))
                line(p(58f, -6f), p(76f, 40f))
                line(p(-32f, -8f), p(-16f, 16f + bend), secondary)
                line(p(-16f, 16f + bend), p(-46f, 30f + bend * 0.4f), secondary)
            }

            Movement.ABDOMINAL -> {
                val lift = phase * 26f
                circle(p(-30f, -30f - lift), 12f)
                line(p(-22f, -24f - lift), p(20f, 6f))
                line(p(20f, 6f), p(56f, 6f))
                line(p(56f, 6f), p(64f, 44f))
                line(p(64f, 44f), p(78f, 44f))
                line(p(-14f, -18f - lift), p(-30f, 2f - lift * 0.4f), secondary)
                line(p(-30f, 2f - lift * 0.4f), p(-48f, -8f - lift), secondary)
            }

            Movement.PLANCHA -> {
                val sink = phase * 5f
                circle(p(-62f, -14f + sink), 12f)
                line(p(-52f, -10f + sink), p(18f, 4f + sink))
                line(p(18f, 4f + sink), p(64f, 6f + sink))
                line(p(-48f, -8f + sink), p(-48f, 42f), secondary)
                line(p(18f, 4f + sink), p(22f, 50f))
                line(p(22f, 50f), p(26f, 84f))
            }

            Movement.CARRERA -> {
                val swap = phase * 2f - 1f
                circle(p(0f, -66f), 12f)
                line(p(0f, -54f), p(0f, 6f))
                line(p(0f, 6f), p(-26f * swap, 42f))
                line(p(-26f * swap, 42f), p(-36f * swap - 8f, 82f))
                line(p(0f, 6f), p(26f * swap, 42f))
                line(p(26f * swap, 42f), p(36f * swap + 8f, 82f))
                line(p(-2f, -42f), p(-26f * swap, -20f), secondary)
                line(p(2f, -42f), p(26f * swap, -20f), secondary)
            }

            Movement.ESTIRAR -> {
                val reach = phase
                circle(p(0f, -68f), 12f)
                line(p(0f, -56f), p(0f, 8f))
                line(p(0f, 8f), p(-20f, 46f))
                line(p(0f, 8f), p(20f, 46f))
                line(p(-20f, 46f), p(-24f, 84f))
                line(p(20f, 46f), p(24f, 84f))
                val armY = -44f - reach * 40f
                line(p(-2f, -44f), p(-34f - reach * 12f, armY), secondary)
                line(p(2f, -44f), p(34f + reach * 12f, armY), secondary)
                drawArc(
                    color = secondary,
                    startAngle = 200f,
                    sweepAngle = 140f * reach,
                    useCenter = false,
                    topLeft = p(-52f, -70f),
                    size = androidx.compose.ui.geometry.Size(104f * s, 104f * s),
                    style = Stroke(width = 2f * s),
                )
            }

            Movement.LEVANTAR -> {
                val lift = phase
                circle(p(0f, -64f - lift * 6f), 12f)
                line(p(0f, -52f - lift * 6f), p(0f, 6f))
                line(p(0f, 6f), p(-18f, 44f))
                line(p(0f, 6f), p(18f, 44f))
                line(p(-18f, 44f), p(-22f, 84f))
                line(p(18f, 44f), p(22f, 84f))
                val handY = -16f - lift * 56f
                line(p(-2f, -42f), p(-24f, handY), secondary)
                line(p(2f, -42f), p(24f, handY), secondary)
                line(p(-34f, handY), p(34f, handY), secondary, 6f)
            }

            Movement.REMO -> {
                val pull = phase
                circle(p(8f, -46f), 12f)
                line(p(2f, -38f), p(8f, 2f))
                line(p(8f, 2f), p(-34f, 40f))
                line(p(-34f, 40f), p(-40f, 84f))
                line(p(8f, 2f), p(46f, 40f))
                line(p(46f, 40f), p(52f, 84f))
                line(p(0f, -30f), p(-20f + pull * 24f, 6f - pull * 12f), secondary)
            }

            Movement.GIRO -> {
                val turn = phase
                circle(p(0f, -66f), 12f)
                line(p(0f, -54f), p(0f, 8f))
                line(p(0f, 8f), p(-18f, 46f))
                line(p(0f, 8f), p(18f, 46f))
                line(p(-18f, 46f), p(-20f, 84f))
                line(p(18f, 46f), p(20f, 84f))
                val offset = (turn * 2f - 1f) * 26f
                line(p(-2f, -42f), p(-30f + offset, -18f), secondary)
                line(p(2f, -42f), p(30f + offset, -18f), secondary)
            }
        }
    }
}

@Composable
private fun muscleTint(group: MuscleGroup): Color {
    val colors = MaterialTheme.colorScheme
    return when (group) {
        MuscleGroup.PIERNAS -> colors.primary
        MuscleGroup.GLUTEOS -> colors.secondary
        MuscleGroup.PECHO -> colors.tertiary
        MuscleGroup.ESPALDA -> colors.error
        MuscleGroup.HOMBROS -> colors.primaryContainer
        MuscleGroup.BRAZOS -> colors.secondaryContainer
        MuscleGroup.CORE -> colors.tertiaryContainer
        MuscleGroup.CARDIO -> colors.errorContainer
        MuscleGroup.CUERPO_COMPLETO -> colors.outline
        MuscleGroup.MOVILIDAD -> colors.onSurfaceVariant
    }
}

@Composable
fun MovementFigure(
    movement: Movement,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
) {
    val illustration = Exercise(
        id = "movement_illustration",
        name = movement.label,
        muscleGroup = MuscleGroup.CUERPO_COMPLETO,
        description = "",
        instructions = emptyList(),
        movement = movement,
    )
    ExerciseFigure(exercise = illustration, modifier = modifier, playing = playing)
}

@Composable
fun ExerciseThumb(exercise: Exercise, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(muscleTint(exercise.muscleGroup).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        ExerciseFigure(
            exercise = exercise,
            modifier = Modifier.fillMaxSize().padding(6.dp),
            playing = false,
            forcedProgress = 0.5f,
        )
    }
}

@Composable
fun RoutineThumb(routine: Routine, modifier: Modifier = Modifier) {
    val movement = when (routine.category) {
        com.example.enforma.data.RoutineCategory.FUERZA -> Movement.LEVANTAR
        com.example.enforma.data.RoutineCategory.CARDIO -> Movement.CARRERA
        com.example.enforma.data.RoutineCategory.HIIT -> Movement.SALTAR
        com.example.enforma.data.RoutineCategory.CORE -> Movement.PLANCHA
        com.example.enforma.data.RoutineCategory.MOVILIDAD -> Movement.ESTIRAR
        com.example.enforma.data.RoutineCategory.PERSONALIZADA -> Movement.SENTADILLA
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(categoryColor(routine.category).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        MovementFigure(movement = movement, modifier = Modifier.fillMaxSize().padding(6.dp), playing = false)
    }
}

@Composable
fun RoutineTemplateThumb(template: RoutineTemplate, modifier: Modifier = Modifier) {
    val movement = when (template.category) {
        com.example.enforma.data.RoutineCategory.FUERZA -> Movement.LEVANTAR
        com.example.enforma.data.RoutineCategory.CARDIO -> Movement.CARRERA
        com.example.enforma.data.RoutineCategory.HIIT -> Movement.SALTAR
        com.example.enforma.data.RoutineCategory.CORE -> Movement.PLANCHA
        com.example.enforma.data.RoutineCategory.MOVILIDAD -> Movement.ESTIRAR
        com.example.enforma.data.RoutineCategory.PERSONALIZADA -> Movement.SENTADILLA
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(categoryColor(template.category).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        MovementFigure(movement = movement, modifier = Modifier.fillMaxSize().padding(6.dp), playing = false)
    }
}

@Composable
fun FirstTimePhoto(
    movement: Movement,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ),
            )
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f), shape),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "ENFORMA · GUÍA VISUAL",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 7.dp),
            )
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                MovementFigure(
                    movement = movement,
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    playing = false,
                )
            }
            if (caption != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun FirstTimePhotoCollage(movements: List<Movement>, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        movements.take(3).forEach { movement ->
            FirstTimePhoto(movement = movement, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun HudBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
fun FirstTimeHint(
    movement: Movement,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FirstTimePhoto(movement = movement, modifier = Modifier.size(58.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun FirstTimeStepProgress(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val safeTotal = total.coerceAtLeast(1)
    val currentStep = (current + 1).coerceIn(1, safeTotal)
    val progress = currentStep / safeTotal.toFloat()
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label ?: "Paso $currentStep de $safeTotal",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${(progress * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}
