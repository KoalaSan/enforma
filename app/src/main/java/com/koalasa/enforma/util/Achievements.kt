package com.koalasa.enforma.util

import com.koalasa.enforma.data.AppData
import com.koalasa.enforma.data.Challenge
import com.koalasa.enforma.data.SessionRecord

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
) {
    val unlocked: Boolean get() = current >= target
}

fun challengeProgress(challenge: Challenge, sessions: List<SessionRecord>): Int {
    val inRange = sessions.filter { session ->
        val date = dayKey(session.startTime)
        date >= challenge.startDate && date <= challenge.endDate
    }
    return when (challenge.metric) {
        com.koalasa.enforma.data.GoalMetric.SESIONES -> inRange.size
        com.koalasa.enforma.data.GoalMetric.MINUTOS -> inRange.sumOf { it.durationSeconds } / 60
        com.koalasa.enforma.data.GoalMetric.CALORIAS -> inRange.sumOf { it.calories }.toInt()
    }
}

fun computeAchievements(data: AppData, now: Long = System.currentTimeMillis()): List<Achievement> {
    val sessions = data.sessions
    val nutritionDays = data.nutritionEntries.map { it.date }.toSet().size
    val habitChecks = data.habits.sumOf { it.completedDates.size }
    val challengesDone = data.challenges.count { challengeProgress(it, sessions) >= it.target }
    return listOf(
        Achievement("first_session", "Primer entrenamiento", "Completa tu primera sesión", sessions.size, 1),
        Achievement("ten_sessions", "Constante", "Completa 10 sesiones", sessions.size, 10),
        Achievement("streak_7", "Semana perfecta", "Entrena 7 días seguidos", currentStreak(sessions, now), 7),
        Achievement("best_streak_14", "Imparable", "Alcanza 14 días de racha", bestStreak(sessions), 14),
        Achievement("points_1000", "En forma", "Consigue 1000 puntos", data.points, 1000),
        Achievement("sets_50", "Técnica registrada", "Registra 50 series", data.setLogs.count { it.completed }, 50),
        Achievement("measurements_5", "Seguimiento", "Guarda 5 mediciones", data.measurements.size, 5),
        Achievement("habits_10", "Rutina sana", "Marca 10 hábitos", habitChecks, 10),
        Achievement("nutrition_7", "Nutrición consciente", "Registra comidas en 7 días", nutritionDays, 7),
        Achievement("challenge_done", "Reto cumplido", "Completa un reto", challengesDone, 1),
        Achievement("master_50", "Leyenda de EnForma", "Completa 50 sesiones de entrenamiento", sessions.size, 50),
        Achievement("calories_5000", "Quema total", "Acumula 5000 calorías quemadas", sessions.sumOf { it.calories }.toInt(), 5000),
    )
}
