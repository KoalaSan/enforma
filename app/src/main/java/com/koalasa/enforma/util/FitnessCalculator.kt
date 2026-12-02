package com.koalasa.enforma.util

object FitnessCalculator {
    /**
     * Calcula el Índice de Masa Corporal (IMC).
     */
    fun calculateBMI(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val heightM = heightCm / 100f
        return weightKg / (heightM * heightM)
    }

    fun getBMICategory(bmi: Float): String {
        return when {
            bmi <= 0f -> "No disponible"
            bmi < 18.5f -> "Bajo peso"
            bmi < 25f -> "Peso normal (Saludable)"
            bmi < 30f -> "Sobrepeso"
            else -> "Obesidad"
        }
    }

    /**
     * Estima el gasto calórico diario (TDEE) usando la fórmula de Harris-Benedict simplificada.
     */
    fun calculateTDEE(weightKg: Float, heightCm: Float, age: Int, isMale: Boolean, activityMultiplier: Float): Int {
        if (weightKg <= 0f || heightCm <= 0f || age <= 0) return 2000
        val bmr = if (isMale) {
            (10 * weightKg) + (6.25 * heightCm) - (5 * age) + 5
        } else {
            (10 * weightKg) + (6.25 * heightCm) - (5 * age) - 161
        }
        return (bmr * activityMultiplier).toInt()
    }
}
