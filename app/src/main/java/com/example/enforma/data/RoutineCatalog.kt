package com.example.enforma.data

import kotlinx.serialization.Serializable

@Serializable
data class RoutineDraft(
    val name: String,
    val description: String,
    val category: RoutineCategory,
    val level: Difficulty,
)

val routineCatalog: List<Routine> = listOf(
    Routine(
        "fullbody-inicio", "Full body principiante",
        "Una sesión completa y suave para empezar a entrenar en casa sin material.",
        RoutineCategory.FUERZA, Difficulty.PRINCIPIANTE, 18,
        listOf(
            RoutineExercise("sentadilla", 3, 12, restSeconds = 60),
            RoutineExercise("flexion_inclinada", 3, 10, restSeconds = 60),
            RoutineExercise("remo_botellas", 3, 12, restSeconds = 60),
            RoutineExercise("puente_gluteo", 3, 15, restSeconds = 45),
            RoutineExercise("plancha", 3, durationSeconds = 25, restSeconds = 45),
            RoutineExercise("gato_vaca", 2, 10, restSeconds = 20),
        ),
    ),
    Routine(
        "core-10", "Core en 10 minutos",
        "Seis ejercicios para activar y fortalecer todo el abdomen.",
        RoutineCategory.CORE, Difficulty.INTERMEDIO, 10,
        listOf(
            RoutineExercise("plancha", 3, durationSeconds = 30, restSeconds = 20),
            RoutineExercise("abdominales", 3, 15, restSeconds = 20),
            RoutineExercise("plancha_lateral", 2, durationSeconds = 25, restSeconds = 20),
            RoutineExercise("elevacion_piernas", 3, 12, restSeconds = 20),
            RoutineExercise("bicicleta", 3, 20, restSeconds = 20),
            RoutineExercise("respiracion_diafragmatica", 1, durationSeconds = 60, restSeconds = 0),
        ),
    ),
    Routine(
        "hiit-quema", "HIIT quema grasa",
        "Intervalos de alta intensidad con ejercicios sin material. ¡Máximo esfuerzo!",
        RoutineCategory.HIIT, Difficulty.AVANZADO, 15,
        listOf(
            RoutineExercise("jumping_jacks", 4, 40, restSeconds = 20),
            RoutineExercise("mountain_climber", 4, 30, restSeconds = 20),
            RoutineExercise("burpee", 4, 20, restSeconds = 25),
            RoutineExercise("rodillas_alto", 4, 40, restSeconds = 20),
            RoutineExercise("sentadilla_salto", 4, 25, restSeconds = 25),
        ),
    ),
    Routine(
        "piernas-gluteos", "Piernas y glúteos",
        "Fuerza y tonificación de la cadena inferior con variaciones progresivas.",
        RoutineCategory.FUERZA, Difficulty.INTERMEDIO, 22,
        listOf(
            RoutineExercise("sentadilla", 4, 15, restSeconds = 60),
            RoutineExercise("zancada", 3, 12, restSeconds = 60),
            RoutineExercise("puente_gluteo", 4, 20, restSeconds = 45),
            RoutineExercise("estocada_lateral", 3, 12, restSeconds = 60),
            RoutineExercise("zancada_atras", 3, 12, restSeconds = 60),
            RoutineExercise("puente_una_pierna", 2, 10, restSeconds = 45),
        ),
    ),
    Routine(
        "tren-superior", "Tren superior",
        "Pecho, espalda, hombros y brazos usando solo botellas y una silla.",
        RoutineCategory.FUERZA, Difficulty.INTERMEDIO, 20,
        listOf(
            RoutineExercise("flexion", 4, 12, restSeconds = 60),
            RoutineExercise("remo_botellas", 4, 12, restSeconds = 60),
            RoutineExercise("press_hombros", 3, 12, restSeconds = 60),
            RoutineExercise("fondos_silla", 3, 12, restSeconds = 45),
            RoutineExercise("elevaciones_laterales", 3, 15, restSeconds = 30),
            RoutineExercise("cocupas_brazo", 3, 15, restSeconds = 30),
        ),
    ),
    Routine(
        "cardio-sin-salto", "Cardio sin salto",
        "Rutina cardiovascular de bajo impacto, ideal para entrenar sin molestar.",
        RoutineCategory.CARDIO, Difficulty.PRINCIPIANTE, 14,
        listOf(
            RoutineExercise("jumping_jacks_sin_salto", 4, 40, restSeconds = 20),
            RoutineExercise("mountain_climber", 3, 25, restSeconds = 25),
            RoutineExercise("talones_gluteos", 4, 40, restSeconds = 20),
            RoutineExercise("zancada", 3, 16, restSeconds = 25),
            RoutineExercise("jumping_jacks_sin_salto", 3, 40, restSeconds = 20),
        ),
    ),
    Routine(
        "movilidad-matutina", "Movilidad matutina",
        "Despierta el cuerpo con suavidad: perfecta al levantarte o antes de dormir.",
        RoutineCategory.MOVILIDAD, Difficulty.PRINCIPIANTE, 12,
        listOf(
            RoutineExercise("gato_vaca", 2, 12, restSeconds = 15),
            RoutineExercise("círculos_brazos", 2, 15, restSeconds = 10),
            RoutineExercise("rotacion_tronco", 2, 12, restSeconds = 15),
            RoutineExercise("estiramiento_cadera", 2, durationSeconds = 40, restSeconds = 10),
            RoutineExercise("estiramiento_pecho", 2, durationSeconds = 30, restSeconds = 10),
            RoutineExercise("estiramiento_cuello", 1, durationSeconds = 30, restSeconds = 0),
        ),
    ),
    Routine(
        "express-5", "Express 5 minutos",
        "Cuando no tienes tiempo: cinco minutos para activar todo el cuerpo.",
        RoutineCategory.FUERZA, Difficulty.PRINCIPIANTE, 5,
        listOf(
            RoutineExercise("sentadilla", 2, 15, restSeconds = 15),
            RoutineExercise("flexion_inclinada", 2, 12, restSeconds = 15),
            RoutineExercise("mountain_climber", 2, 30, restSeconds = 15),
            RoutineExercise("puente_gluteo", 2, 15, restSeconds = 15),
            RoutineExercise("plancha", 2, durationSeconds = 20, restSeconds = 15),
        ),
    ),
    Routine(
        "espalda-postura", "Espalda y postura",
        "Contrarresta las horas sentado con tirones y extensores de la espalda.",
        RoutineCategory.FUERZA, Difficulty.PRINCIPIANTE, 16,
        listOf(
            RoutineExercise("remo_botellas", 3, 15, restSeconds = 45),
            RoutineExercise("superman", 3, 15, restSeconds = 30),
            RoutineExercise("dominadas_banda", 3, 15, restSeconds = 30),
            RoutineExercise("estiramiento_pecho", 2, durationSeconds = 40, restSeconds = 15),
            RoutineExercise("gato_vaca", 2, 12, restSeconds = 15),
            RoutineExercise("plancha", 2, durationSeconds = 30, restSeconds = 20),
        ),
    ),
    Routine(
        "desafio-20", "Desafío 20 minutos",
        "Sesión larga y variada de fuerza, cardio y core para los días con más tiempo.",
        RoutineCategory.FUERZA, Difficulty.AVANZADO, 20,
        listOf(
            RoutineExercise("sentadilla_salto", 4, 20, restSeconds = 45),
            RoutineExercise("flexion", 4, 15, restSeconds = 45),
            RoutineExercise("burpee", 4, 15, restSeconds = 45),
            RoutineExercise("peso_muerto", 4, 15, restSeconds = 45),
            RoutineExercise("zancada", 3, 20, restSeconds = 40),
            RoutineExercise("mountain_climber", 3, 40, restSeconds = 30),
            RoutineExercise("plancha_lateral", 3, durationSeconds = 40, restSeconds = 20),
            RoutineExercise("bicicleta", 3, 25, restSeconds = 20),
        ),
    ),
)

fun routineById(id: String): Routine? =
    routineCatalog.find { it.id == id }
