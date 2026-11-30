package com.koalasa.enforma.util

import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.MuscleGroup
import com.koalasa.enforma.data.SetLog
import kotlin.math.roundToInt

data class ExerciseVolume(
    val exerciseId: String,
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val volumeKg: Double,
    val bestWeightKg: Double?,
)

data class MuscleVolume(
    val muscle: MuscleGroup,
    val sets: Int,
    val volumeKg: Double,
)

data class MuscleTrend(
    val muscle: MuscleGroup,
    val points: List<Pair<String, Double>>,
    val latestSets: Int,
)

fun weeklyMuscleTrends(
    logs: List<SetLog>,
    exercises: List<Exercise>,
    now: Long = System.currentTimeMillis(),
    weeks: Int = 12,
): List<MuscleTrend> {
    val day = 24L * 60 * 60 * 1000
    val currentWeekStart = now - ((now / day) % 7) * day
    val starts = (0 until weeks).map { currentWeekStart - (weeks - 1 - it) * 7 * day }
    val exerciseMap = exercises.associateBy { it.id }
    val completed = logs.filter { it.completed && it.timestamp >= starts.first() }
    val groups = completed.groupBy { log -> exerciseMap[log.exerciseId]?.muscleGroup }.filterKeys { it != null }
    return groups.map { (muscle, entries) ->
        MuscleTrend(
            muscle = muscle!!,
            points = starts.map { start ->
                val end = start + 7 * day
                val label = "S-${(weeks - 1 - starts.indexOf(start))}"
                val sets = entries.count { it.timestamp in start until end }
                label to sets.toDouble()
            },
            latestSets = entries.count { it.timestamp >= starts.last() },
        )
    }.sortedByDescending { it.latestSets }
}

data class TrainingInsights(
    val totalSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,
    val avgRpe: Double?,
    val byExercise: List<ExerciseVolume>,
    val byMuscle: List<MuscleVolume>,
    val plateauExerciseNames: List<String>,
)

fun trainingInsights(
    logs: List<SetLog>,
    exercises: List<Exercise>,
    now: Long = System.currentTimeMillis(),
    windowDays: Int = 28,
): TrainingInsights {
    val from = now - windowDays * 24L * 60 * 60 * 1000
    val completed = logs.filter { it.completed && it.timestamp >= from }
    val exerciseMap = exercises.associateBy { it.id }
    val byExercise = completed.groupBy { it.exerciseId }.map { (id, entries) ->
        ExerciseVolume(
            exerciseId = id,
            exerciseName = entries.lastOrNull()?.exerciseName ?: exerciseMap[id]?.name ?: id,
            sets = entries.size,
            reps = entries.sumOf { it.reps },
            volumeKg = entries.sumOf { (it.weightKg ?: 0.0) * it.reps },
            bestWeightKg = entries.mapNotNull { it.weightKg }.maxOrNull(),
        )
    }.sortedByDescending { it.volumeKg }

    val byMuscle = completed.groupBy { log -> exerciseMap[log.exerciseId]?.muscleGroup }
        .filterKeys { it != null }
        .map { (muscle, entries) ->
            MuscleVolume(
                muscle = muscle!!,
                sets = entries.size,
                volumeKg = entries.sumOf { (it.weightKg ?: 0.0) * it.reps },
            )
        }
        .sortedByDescending { it.sets }

    val halfway = now - (windowDays / 2) * 24L * 60 * 60 * 1000
    val plateau = byExercise.filter { volume ->
        val recent = completed.filter { it.exerciseId == volume.exerciseId && it.timestamp >= halfway }
        val older = completed.filter { it.exerciseId == volume.exerciseId && it.timestamp < halfway }
        val recentBest = recent.mapNotNull { it.weightKg }.maxOrNull()
        val olderBest = older.mapNotNull { it.weightKg }.maxOrNull()
        recent.size >= 2 && older.size >= 2 && recentBest != null && olderBest != null && recentBest <= olderBest
    }.map { it.exerciseName }

    return TrainingInsights(
        totalSets = completed.size,
        totalReps = completed.sumOf { it.reps },
        totalVolumeKg = completed.sumOf { (it.weightKg ?: 0.0) * it.reps },
        avgRpe = completed.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.average(),
        byExercise = byExercise,
        byMuscle = byMuscle,
        plateauExerciseNames = plateau,
    )
}

fun nextWeightSuggestion(
    logs: List<SetLog>,
    exerciseId: String,
    now: Long = System.currentTimeMillis(),
): Double? {
    val from = now - 28L * 24 * 60 * 60 * 1000
    val entries = logs.filter { it.exerciseId == exerciseId && it.completed && it.timestamp >= from }
    val last = entries.maxByOrNull { it.timestamp } ?: return null
    val weight = last.weightKg ?: return null
    val lastRpe = entries.maxByOrNull { it.timestamp }?.rpe
    return if (lastRpe != null && lastRpe >= 9) weight else weight + 2.5
}

fun formatVolume(value: Double): String = when {
    value >= 1000 -> "${(value / 1000).roundToInt()} mil kg"
    value >= 1 -> "${value.roundToInt()} kg"
    else -> "Sin peso registrado"
}
