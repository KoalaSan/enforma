package com.example.enforma.util

import com.example.enforma.data.AppSettings
import com.example.enforma.data.Equipment
import com.example.enforma.data.Exercise
import com.example.enforma.data.MuscleGroup
import com.example.enforma.data.Routine
import com.example.enforma.data.RoutineCategory
import com.example.enforma.data.RoutineExercise
import com.example.enforma.data.SetLog
import com.example.enforma.data.normalizeHomeEquipment
import com.example.enforma.data.supportsExerciseEquipment
import java.util.UUID
import kotlin.math.roundToInt

data class ExerciseRank(
    val exerciseId: String,
    val exerciseName: String,
    val level: Int,
    val xp: Int,
    val xpInLevel: Int,
    val xpPerLevel: Int,
    val progress: Float,
    val sets: Int,
    val reps: Int,
    val volumeKg: Double,
    val bestWeightKg: Double?,
    val bestReps: Int,
)

data class MuscleBalance(
    val muscle: MuscleGroup,
    val sets: Int,
    val volumeKg: Double,
    val score: Double,
    val level: Int,
    val weak: Boolean,
    val strong: Boolean,
)

private const val XP_PER_LEVEL = 100
private const val MUSCLE_XP_PER_LEVEL = 20

private fun setXp(log: SetLog): Int {
    val weightBonus = ((log.weightKg ?: 0.0) / 5.0).roundToInt().coerceAtMost(20)
    val durationBonus = log.durationSeconds / 15
    return 10 + log.reps.coerceAtMost(30) + weightBonus + durationBonus
}

private fun exerciseRankOf(
    exerciseId: String,
    exerciseName: String,
    entries: List<SetLog>,
): ExerciseRank {
    val xp = entries.sumOf(::setXp)
    val level = xp / XP_PER_LEVEL + 1
    return ExerciseRank(
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        level = level,
        xp = xp,
        xpInLevel = xp % XP_PER_LEVEL,
        xpPerLevel = XP_PER_LEVEL,
        progress = (xp % XP_PER_LEVEL).toFloat() / XP_PER_LEVEL,
        sets = entries.size,
        reps = entries.sumOf { it.reps },
        volumeKg = entries.sumOf { (it.weightKg ?: 0.0) * it.reps },
        bestWeightKg = entries.mapNotNull { it.weightKg }.maxOrNull(),
        bestReps = entries.maxOfOrNull { it.reps } ?: 0,
    )
}

fun exerciseRanks(logs: List<SetLog>, exercises: List<Exercise>): List<ExerciseRank> {
    val exerciseMap = exercises.associateBy { it.id }
    return logs.filter { it.completed }
        .groupBy { it.exerciseId }
        .map { (id, entries) ->
            exerciseRankOf(
                exerciseId = id,
                exerciseName = entries.lastOrNull()?.exerciseName ?: exerciseMap[id]?.name ?: id,
                entries = entries,
            )
        }
        .sortedByDescending { it.level }
}

fun exerciseRank(logs: List<SetLog>, exercises: List<Exercise>, exerciseId: String): ExerciseRank {
    val name = exercises.firstOrNull { it.id == exerciseId }?.name ?: exerciseId
    return exerciseRanks(logs, exercises).firstOrNull { it.exerciseId == exerciseId }
        ?: exerciseRankOf(exerciseId, name, emptyList())
}

fun rankTitle(level: Int): String = when {
    level >= 10 -> "Élite"
    level >= 6 -> "Avanzado"
    level >= 3 -> "Intermedio"
    else -> "Novato"
}

fun muscleBalance(logs: List<SetLog>, exercises: List<Exercise>): List<MuscleBalance> {
    val exerciseMap = exercises.associateBy { it.id }
    val completed = logs.filter { it.completed }
    val grouped = completed.groupBy { log -> exerciseMap[log.exerciseId]?.muscleGroup }
        .filterKeys { it != null }
        .mapValues { (_, entries) -> entries }
    val raw = MuscleGroup.entries.associate { muscle ->
        val entries = grouped[muscle].orEmpty()
        val sets = entries.size
        val volume = entries.sumOf { (it.weightKg ?: 0.0) * it.reps }
        val xp = entries.sumOf(::setXp)
        muscle to Triple(sets, volume, xp)
    }
    val activeScores = raw.values.map { (sets, _, xp) -> sets * 6.0 + xp / 4.0 }.filter { it > 0.0 }
    val average = if (activeScores.isEmpty()) 0.0 else activeScores.average()
    return MuscleGroup.entries.map { muscle ->
        val (sets, volume, xp) = raw.getValue(muscle)
        val score = sets * 6.0 + xp / 4.0
        MuscleBalance(
            muscle = muscle,
            sets = sets,
            volumeKg = volume,
            score = score,
            level = score.div(MUSCLE_XP_PER_LEVEL).roundToInt() + 1,
            weak = score <= average * 0.6,
            strong = average > 0.0 && score >= average * 1.4,
        )
    }.sortedByDescending { it.score }
}

fun generatePersonalPlan(
    settings: AppSettings,
    exercises: List<Exercise>,
    balance: List<MuscleBalance>,
): Routine {
    val goal = settings.goalText.lowercase()
    val strengthFocus = "fuerza" in goal || "músculo" in goal || "muscul" in goal
    val cardioFocus = "perder" in goal || "resistencia" in goal || "cardio" in goal
    val goalMuscles = when {
        "perder" in goal || "resistencia" in goal || "cardio" in goal -> listOf(
            MuscleGroup.CARDIO,
            MuscleGroup.CUERPO_COMPLETO,
            MuscleGroup.PIERNAS,
            MuscleGroup.CORE,
        )
        strengthFocus -> listOf(
            MuscleGroup.PIERNAS,
            MuscleGroup.PECHO,
            MuscleGroup.ESPALDA,
            MuscleGroup.HOMBROS,
            MuscleGroup.CORE,
        )
        else -> listOf(
            MuscleGroup.CUERPO_COMPLETO,
            MuscleGroup.PIERNAS,
            MuscleGroup.PECHO,
            MuscleGroup.ESPALDA,
            MuscleGroup.CORE,
        )
    }
    val weakMuscles = balance.filter { it.weak && it.muscle != MuscleGroup.MOVILIDAD }
        .map { it.muscle }
        .take(2)
    val targetMuscles = (weakMuscles + goalMuscles).distinct()
    val availableEquipment = normalizeHomeEquipment(settings.homeEquipment)
    val eligible = exercises.filter { exercise ->
        exercise.difficulty.ordinal <= settings.level.ordinal &&
            supportsExerciseEquipment(availableEquipment, exercise.equipment)
    }
    val selected = LinkedHashMap<String, Exercise>()
    targetMuscles.forEach { muscle ->
        eligible.filter { it.muscleGroup == muscle && it.id !in selected }
            .maxByOrNull { it.met + it.points }
            ?.let { selected[it.id] = it }
    }
    val sessionMinutes = (settings.weeklyMinutesGoal / settings.weeklyGoal.coerceAtLeast(1)).coerceIn(10, 60)
    val wanted = (sessionMinutes / 5).coerceIn(3, 6)
    eligible.sortedByDescending { it.met + it.points }.forEach { exercise ->
        if (selected.size >= wanted) return@forEach
        if (exercise.id !in selected) selected[exercise.id] = exercise
    }
    val reps = if (strengthFocus) 8 else if (cardioFocus) 15 else 12
    val rest = when {
        strengthFocus -> (settings.defaultRestSeconds + 30).coerceAtMost(180)
        cardioFocus -> (settings.defaultRestSeconds - 15).coerceAtLeast(20)
        else -> settings.defaultRestSeconds
    }
    return Routine(
        id = UUID.randomUUID().toString(),
        name = "Plan ${settings.goalText}",
        description = "Plan local con ${selected.size} ejercicios para tu nivel, material y objetivos. " +
            "Prioriza: ${targetMuscles.take(4).joinToString(", ") { it.label }}.",
        category = if (cardioFocus) RoutineCategory.CARDIO else RoutineCategory.FUERZA,
        level = settings.level,
        durationMinutes = sessionMinutes,
        exercises = selected.values.map { exercise ->
            RoutineExercise(
                exerciseId = exercise.id,
                sets = if (exercise.isTimed) 1 else 3,
                reps = reps,
                durationSeconds = if (exercise.isTimed) 45 else 0,
                restSeconds = rest,
            )
        },
        isCustom = true,
    )
}
