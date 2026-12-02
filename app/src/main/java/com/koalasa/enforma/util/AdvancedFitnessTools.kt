package com.koalasa.enforma.util

import kotlin.math.roundToInt

object AdvancedFitnessTools {
    
    /**
     * Calcula la repetición máxima estimada (1RM) usando la fórmula de Epley.
     */
    fun calculateOneRepMax(weight: Float, reps: Int): Float {
        if (reps <= 0 || weight <= 0f) return 0f
        if (reps == 1) return weight
        return weight * (1f + reps / 30f)
    }

    /**
     * Calcula las zonas de frecuencia cardíaca de entrenamiento según la edad.
     */
    fun calculateHeartRateZones(age: Int): Map<String, IntRange> {
        val maxHr = 220 - age
        return mapOf(
            "Recuperación (50-60%)" to ((maxHr * 0.5).roundToInt()..(maxHr * 0.6).roundToInt()),
            "Quema grasa (60-70%)" to ((maxHr * 0.6).roundToInt()..(maxHr * 0.7).roundToInt()),
            "Cardio (70-80%)" to ((maxHr * 0.7).roundToInt()..(maxHr * 0.8).roundToInt()),
            "Alto rendimiento (80-90%)" to ((maxHr * 0.8).roundToInt()..(maxHr * 0.9).roundToInt()),
            "Esfuerzo máximo (90-100%)" to ((maxHr * 0.9).roundToInt()..maxHr)
        )
    }

    /**
     * Calcula la recomendación de ingesta diaria de agua en mililitros según el peso y minutos de entrenamiento.
     */
    fun recommendedWaterMl(weightKg: Float, workoutMinutesToday: Int): Int {
        val baseWater = weightKg * 35f // 35ml por kg de peso
        val extraWater = (workoutMinutesToday / 30f) * 350f // 350ml extra por cada 30 min de ejercicio
        return (baseWater + extraWater).roundToInt()
    }

    /**
     * Calcula la densidad del entrenamiento (volumen total levantado / tiempo total en minutos).
     */
    fun calculateTrainingDensity(totalVolumeKg: Float, durationMinutes: Int): Float {
        if (durationMinutes <= 0) return 0f
        return totalVolumeKg / durationMinutes
    }
}
