package com.example.enforma.util

import com.example.enforma.data.SetLog
import kotlin.math.roundToInt

data class ProgressionTarget(
    val exerciseId: String,
    val weightKg: Double?,
    val reps: Int?,
    val durationSeconds: Int?,
    val action: String,
    val reason: String,
)

fun progressionTarget(
    logs: List<SetLog>,
    exerciseId: String,
    now: Long = System.currentTimeMillis(),
): ProgressionTarget? {
    val from = now - 56L * 24 * 60 * 60 * 1000
    val entries = logs
        .filter { it.exerciseId == exerciseId && it.completed && it.timestamp >= from }
        .sortedBy { it.timestamp }
    val last = entries.lastOrNull() ?: return null
    val recent = entries.takeLast(4)
    val rpeValues = recent.mapNotNull { it.rpe }
    val avgRpe = rpeValues.takeIf { it.isNotEmpty() }?.average()
    val lastRpe = last.rpe
    val weight = last.weightKg?.takeIf { it > 0.0 }
    val reps = last.reps.takeIf { it > 0 }
    val duration = last.durationSeconds.takeIf { it > 0 }

    val hard = (avgRpe != null && avgRpe >= 9.0) || (lastRpe != null && lastRpe >= 9)
    val easy = (avgRpe != null && avgRpe <= 7.0) || (lastRpe != null && lastRpe <= 6)

    var nextWeight = weight
    var nextReps = reps
    var nextDuration = duration
    val action: String
    val reason: String

    when {
        hard -> {
            action = "Mantener"
            reason = "El esfuerzo fue alto; conserva la carga y repite la serie."
        }
        easy && weight != null -> {
            val increment = if (weight >= 20.0) 2.5 else 1.25
            nextWeight = (weight + increment * 100).roundToInt() / 100.0
            action = "Subir peso"
            reason = "Terminaste con RPE ${lastRpe ?: avgRpe?.roundToInt()}, así que puedes añadir $increment kg."
        }
        easy && duration != null -> {
            nextDuration = duration + 5
            action = "Subir tiempo"
            reason = "Terminaste con RPE bajo; añade 5 segundos."
        }
        easy && reps != null && reps < 15 -> {
            nextReps = reps + 1
            action = "Subir reps"
            reason = "Terminaste con RPE bajo; añade una repetición."
        }
        reps != null && reps >= 12 && weight == null && lastRpe == null -> {
            action = "Mantener"
            reason = "Sin RPE registrado; mantén $reps repeticiones hasta poder valorar el esfuerzo."
        }
        else -> {
            action = "Mantener"
            reason = when {
                rpeValues.isEmpty() -> "Sin RPE reciente; repite la última carga para consolidar."
                else -> "RPE ${avgRpe?.roundToInt()}; la carga actual sigue siendo adecuada."
            }
        }
    }

    return ProgressionTarget(
        exerciseId = exerciseId,
        weightKg = nextWeight,
        reps = nextReps,
        durationSeconds = nextDuration,
        action = action,
        reason = reason,
    )
}

fun formatProgressionTarget(target: ProgressionTarget): String = listOfNotNull(
    target.weightKg?.let { weight ->
        val value = if (weight % 1.0 == 0.0) weight.toLong().toString() else "%.2f".format(weight)
        "$value kg"
    },
    target.reps?.let { "$it reps" },
    target.durationSeconds?.let { "$it s" },
).joinToString(" · ").ifBlank { "Sin objetivo previo" }
