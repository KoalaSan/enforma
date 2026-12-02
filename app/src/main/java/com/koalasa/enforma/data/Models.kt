package com.koalasa.enforma.data

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
enum class AccentColor { CORAL, OCEAN, MINT, VIOLET, SUNSET, CYBER, EMERALD, GOLD, ARCTIC }

@Serializable
enum class Difficulty { PRINCIPIANTE, INTERMEDIO, AVANZADO }

@Serializable
enum class MuscleGroup {
    PIERNAS, GLUTEOS, PECHO, ESPALDA, HOMBROS, BRAZOS, CORE, CARDIO, CUERPO_COMPLETO, MOVILIDAD;

    val label: String
        get() = when (this) {
            PIERNAS -> "Piernas"
            GLUTEOS -> "Glúteos"
            PECHO -> "Pecho"
            ESPALDA -> "Espalda"
            HOMBROS -> "Hombros"
            BRAZOS -> "Brazos"
            CORE -> "Core"
            CARDIO -> "Cardio"
            CUERPO_COMPLETO -> "Cuerpo completo"
            MOVILIDAD -> "Movilidad"
        }
}

enum class EquipmentGroup(val label: String) {
    BASICO("Básicos"),
    PESO("Pesos y carga"),
    RESISTENCIA("Elásticos y resistencia"),
    APOYO("Apoyo y estabilidad"),
    CARDIO("Cardio"),
    MOVILIDAD("Movilidad"),
    HOGAR("Objetos del hogar"),
    TECNOLOGIA("Tecnología"),
}

@Serializable
enum class Equipment {
    NINGUNO, ESTERILLA, SILLA, BOTELLAS, BANDA, BARRA,
    COJIN, ALMOHADA, TOALLA, SABANA, MOCHILA, LIBROS, BIDON, GARRAFA,
    CUBO, BALDE, BOLSA, MALETIN, ALFOMBRA, SILLON, TABURETE, BANCO,
    MESA, SOFA, ESCALERA, STEP, BARANDILLA, PUERTA, PARED, CINCHA,
    CUERDA, CORDEL, GOMA, BANDA_CIRCULAR, RESISTENCIA_TUBO, EXPANDER,
    CINCHA_TOBILLO, PESAS_TOBILLO, PESAS_MUNECA, CHALECO_PESAS, CINTURON_PESAS,
    MANCUERNA, PESA_RUSA, KETTLEBELL, DISCO, BARRA_PARED, SACO_ARENA,
    LADRILLOS, PIEDRAS, PELOTA, BALON, PELOTA_TENIS, PELOTA_PILATES,
    RODILLO, FOAM_ROLLER, BLOQUE_YOGA, BICICLETA, CINTA_CORRER, ELIPTICA,
    REMO_MAQUINA, MOVIL, RELOJ, TABLET, BALANZA, ALTAVOZ;

    val label: String
        get() = when (this) {
            NINGUNO -> "Solo básicos"
            ESTERILLA -> "Esterilla"
            SILLA -> "Silla"
            BOTELLAS -> "Botellas"
            BANDA -> "Banda elástica"
            BARRA -> "Barra / mancuernas"
            COJIN -> "Cojín"
            ALMOHADA -> "Almohada"
            TOALLA -> "Toalla"
            SABANA -> "Sábana"
            MOCHILA -> "Mochila"
            LIBROS -> "Libros"
            BIDON -> "Bidón"
            GARRAFA -> "Garrafa"
            CUBO -> "Cubo"
            BALDE -> "Balde"
            BOLSA -> "Bolsa resistente"
            MALETIN -> "Maletín"
            ALFOMBRA -> "Alfombra"
            SILLON -> "Sillón"
            TABURETE -> "Taburete"
            BANCO -> "Banco"
            MESA -> "Mesa"
            SOFA -> "Sofá"
            ESCALERA -> "Escalera"
            STEP -> "Step / plataforma"
            BARANDILLA -> "Barandilla"
            PUERTA -> "Puerta"
            PARED -> "Pared"
            CINCHA -> "Cincha"
            CUERDA -> "Cuerda de saltar"
            CORDEL -> "Cordel"
            GOMA -> "Goma elástica"
            BANDA_CIRCULAR -> "Banda circular"
            RESISTENCIA_TUBO -> "Tubo de resistencia"
            EXPANDER -> "Expander"
            CINCHA_TOBILLO -> "Cincha de tobillo"
            PESAS_TOBILLO -> "Pesas de tobillo"
            PESAS_MUNECA -> "Pesas de muñeca"
            CHALECO_PESAS -> "Chaleco con peso"
            CINTURON_PESAS -> "Cinturón con peso"
            MANCUERNA -> "Mancuernas"
            PESA_RUSA -> "Pesa rusa"
            KETTLEBELL -> "Kettlebell"
            DISCO -> "Discos"
            BARRA_PARED -> "Barra de pared"
            SACO_ARENA -> "Saco de arena"
            LADRILLOS -> "Ladrillos"
            PIEDRAS -> "Piedras"
            PELOTA -> "Pelota"
            BALON -> "Balón"
            PELOTA_TENIS -> "Pelota de tenis"
            PELOTA_PILATES -> "Pelota de pilates"
            RODILLO -> "Rodillo"
            FOAM_ROLLER -> "Foam roller"
            BLOQUE_YOGA -> "Bloque de yoga"
            BICICLETA -> "Bicicleta"
            CINTA_CORRER -> "Cinta de correr"
            ELIPTICA -> "Elíptica"
            REMO_MAQUINA -> "Máquina de remo"
            MOVIL -> "Móvil"
            RELOJ -> "Reloj / smartwatch"
            TABLET -> "Tablet"
            BALANZA -> "Báscula"
            ALTAVOZ -> "Altavoz"
        }

    val group: EquipmentGroup
        get() = when (this) {
            NINGUNO, ESTERILLA, SILLA, BOTELLAS -> EquipmentGroup.BASICO
            BARRA, MANCUERNA, PESA_RUSA, KETTLEBELL, DISCO, BARRA_PARED,
            SACO_ARENA, LADRILLOS, PIEDRAS, PESAS_TOBILLO, PESAS_MUNECA,
            CHALECO_PESAS, CINTURON_PESAS -> EquipmentGroup.PESO
            BANDA, CINCHA, GOMA, BANDA_CIRCULAR, RESISTENCIA_TUBO, EXPANDER -> EquipmentGroup.RESISTENCIA
            COJIN, ALMOHADA, TOALLA, SABANA, STEP, CINCHA_TOBILLO -> EquipmentGroup.APOYO
            MOCHILA, LIBROS, BIDON, GARRAFA, CUBO, BALDE, BOLSA, MALETIN,
            ALFOMBRA, SILLON, TABURETE, BANCO, MESA, SOFA, ESCALERA,
            BARANDILLA, PUERTA, PARED -> EquipmentGroup.HOGAR
            CUERDA, CORDEL, BICICLETA, CINTA_CORRER, ELIPTICA, REMO_MAQUINA -> EquipmentGroup.CARDIO
            PELOTA, BALON, PELOTA_TENIS, PELOTA_PILATES, RODILLO, FOAM_ROLLER, BLOQUE_YOGA -> EquipmentGroup.MOVILIDAD
            MOVIL, RELOJ, TABLET, BALANZA, ALTAVOZ -> EquipmentGroup.TECNOLOGIA
        }

    val isRequired: Boolean
        get() = this == ESTERILLA || this == SILLA || this == BOTELLAS
}

@Serializable
enum class Movement {
    SALTAR, SENTADILLA, FLEXION, ABDOMINAL, PLANCHA, CARRERA, ESTIRAR, LEVANTAR, REMO, GIRO;

    val label: String
        get() = when (this) {
            SALTAR -> "Salto"
            SENTADILLA -> "Sentadilla"
            FLEXION -> "Flexión / empuje"
            ABDOMINAL -> "Abdominal"
            PLANCHA -> "Plancha"
            CARRERA -> "Carrera"
            ESTIRAR -> "Estiramiento"
            LEVANTAR -> "Levantamiento"
            REMO -> "Tirón / remo"
            GIRO -> "Rotación"
        }
}

@Serializable
enum class RoutineCategory {
    FUERZA, CARDIO, HIIT, CORE, MOVILIDAD, PERSONALIZADA;

    val label: String
        get() = when (this) {
            FUERZA -> "Fuerza"
            CARDIO -> "Cardio"
            HIIT -> "HIIT"
            CORE -> "Core"
            MOVILIDAD -> "Movilidad"
            PERSONALIZADA -> "Personalizada"
        }
}

@Serializable
enum class Sex { FEMENINO, MASCULINO, OTRO }

@Serializable
enum class Units { METRICO, IMPERIAL }

@Serializable
enum class SessionMode { RUTINA, INTERVALOS, LIBRE }

@Serializable
enum class RestMode { NORMAL, LARGO, SIN_DESCANSO }

@Serializable
enum class WeekStart { LUNES, DOMINGO }

@Serializable
enum class CalendarView { MES, SEMANA }

@Serializable
enum class SoundProfile { SUAVE, NORMAL, INTENSO }

@Serializable
enum class SoundStyle { CLASICO, NATURAL, ELECTRONICO }

@Serializable
enum class StartScreen { INICIO, ENTRENAR, CALENDARIO, ESTADISTICAS, PERFIL, RUTINAS, PROGRESO }

@Serializable
enum class GoalMetric { SESIONES, MINUTOS, CALORIAS }

@Serializable
enum class MealType {
    DESAYUNO, COMIDA, CENA, SNACK;

    val label: String
        get() = when (this) {
            DESAYUNO -> "Desayuno"
            COMIDA -> "Comida"
            CENA -> "Cena"
            SNACK -> "Snack"
        }
}

@Serializable
data class PointEvent(
    val exerciseId: String,
    val exerciseName: String,
    val points: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val reason: String = "Ejercicio completado",
)

data class LevelInfo(
    val level: Int,
    val currentPoints: Int,
    val pointsInLevel: Int,
    val pointsPerLevel: Int,
    val progress: Float,
    val pointsToNext: Int,
)

fun levelInfo(points: Int): LevelInfo {
    val perLevel = 500
    val safe = points.coerceAtLeast(0)
    val level = safe / perLevel + 1
    val inLevel = safe % perLevel
    return LevelInfo(
        level = level,
        currentPoints = safe,
        pointsInLevel = inLevel,
        pointsPerLevel = perLevel,
        progress = inLevel.toFloat() / perLevel,
        pointsToNext = perLevel - inLevel,
    )
}

@Serializable
data class DayNote(
    val date: String,
    val note: String = "",
    val restDay: Boolean = false,
    val completed: Boolean = false,
)

@Serializable
data class RoutineTemplate(
    val id: String,
    val name: String,
    val description: String = "",
    val category: RoutineCategory = RoutineCategory.PERSONALIZADA,
    val level: Difficulty = Difficulty.PRINCIPIANTE,
    val durationMinutes: Int = 15,
    val exercises: List<RoutineExercise> = emptyList(),
    val tags: List<String> = emptyList(),
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class PersonalRecord(
    val exerciseId: String,
    val value: Double,
    val unit: String,
    val date: Long,
)

@Serializable
data class ProgressPhoto(
    val id: String,
    val date: Long,
    val path: String,
    val label: String = "Frente",
    val note: String = "",
)

@Serializable
data class TrainingGoal(
    val id: String,
    val metric: GoalMetric,
    val target: Int,
    val period: String = "semana",
)

@Serializable
data class NutritionEntry(
    val id: String,
    val date: String,
    val mealType: MealType,
    val name: String,
    val calories: Int,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val note: String = "",
)

@Serializable
data class Challenge(
    val id: String,
    val name: String,
    val metric: GoalMetric,
    val target: Int,
    val startDate: String,
    val endDate: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class RestLog(
    val exerciseId: String,
    val plannedSeconds: Int,
    val actualSeconds: Int,
)

@Serializable
data class SetLog(
    val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int = 0,
    val weightKg: Double? = null,
    val durationSeconds: Int = 0,
    val rpe: Int? = null,
    val completed: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
)

@Serializable
data class SessionDraft(
    val routineId: String,
    val exerciseIndex: Int = 0,
    val setIndex: Int = 0,
    val phase: String = "COUNTDOWN",
    val elapsedSeconds: Int = 0,
    val calories: Double = 0.0,
    val completedExercises: Int = 0,
    val savedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class HabitEntry(
    val id: String,
    val name: String,
    val completedDates: List<String> = emptyList(),
)

@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: Equipment = Equipment.NINGUNO,
    val difficulty: Difficulty = Difficulty.PRINCIPIANTE,
    val movement: Movement = Movement.SENTADILLA,
    val description: String,
    val instructions: List<String>,
    val tip: String = "",
    val met: Double = 5.0,
    val points: Int = 0,
    val isCustom: Boolean = false,
) {
    val isTimed: Boolean get() = movement == Movement.PLANCHA || movement == Movement.ESTIRAR
}

@Serializable
data class RoutineExercise(
    val exerciseId: String,
    val sets: Int = 3,
    val reps: Int = 12,
    val durationSeconds: Int = 0,
    val restSeconds: Int = 60,
) {
    val isTimed: Boolean get() = durationSeconds > 0
}

@Serializable
data class Routine(
    val id: String,
    val name: String,
    val description: String,
    val category: RoutineCategory,
    val level: Difficulty = Difficulty.PRINCIPIANTE,
    val durationMinutes: Int = 15,
    val exercises: List<RoutineExercise>,
    val isCustom: Boolean = false,
) {
    val totalSets: Int get() = exercises.sumOf { it.sets }
}

@Serializable
data class SessionRecord(
    val id: String,
    val routineId: String? = null,
    val routineName: String,
    val startTime: Long,
    val durationSeconds: Int,
    val calories: Double,
    val exercisesCompleted: Int,
    val totalExercises: Int,
    val mode: SessionMode = SessionMode.RUTINA,
    val note: String = "",
)

@Serializable
data class BodyMeasurement(
    val id: String,
    val date: Long,
    val weightKg: Double? = null,
    val waistCm: Double? = null,
    val hipCm: Double? = null,
    val chestCm: Double? = null,
    val note: String = "",
)

@Serializable
data class IntervalPreset(
    val id: String,
    val name: String,
    val workSeconds: Int,
    val restSeconds: Int,
    val rounds: Int,
    val warmupSeconds: Int = 0,
    val cooldownSeconds: Int = 0,
)

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColor: AccentColor = AccentColor.CYBER,
    val dynamicColor: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val voiceEnabled: Boolean = false,
    val countdownSeconds: Int = 3,
    val defaultRestSeconds: Int = 60,
    val autoStartNext: Boolean = false,
    val keepScreenOn: Boolean = true,
    val immersivePlayer: Boolean = false,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val reminderDays: List<Int> = listOf(1, 2, 3, 4, 5),
    val weeklyGoal: Int = 4,
    val weightKg: Double = 70.0,
    val heightCm: Double = 170.0,
    val age: Int = 30,
    val sex: Sex = Sex.OTRO,
    val units: Units = Units.METRICO,
    val goalText: String = "Mantenerme activo",
    val level: Difficulty = Difficulty.PRINCIPIANTE,
    val fontSizeScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val highContrast: Boolean = false,
    val largeButtons: Boolean = false,
    val oneHandMode: Boolean = false,
    val weekStart: WeekStart = WeekStart.LUNES,
    val calendarView: CalendarView = CalendarView.MES,
    val soundProfile: SoundProfile = SoundProfile.NORMAL,
    val longRestEverySets: Int = 0,
    val longRestSeconds: Int = 120,
    val restExtendSeconds: Int = 15,
    val hydrationReminderMinutes: Int = 0,
    val weeklyMinutesGoal: Int = 120,
    val language: String = "es",
    val tutorialEnabled: Boolean = true,
    val startScreen: StartScreen = StartScreen.INICIO,
    val betaUpdates: Boolean = false,
    val soundStyle: SoundStyle = SoundStyle.CLASICO,
    val achievementSound: Boolean = true,
    val restChime: Boolean = true,
    val countdownSound: Boolean = true,
    val spotifyEnabled: Boolean = false,
    val spotifyAutoOpen: Boolean = false,
    val spotifyPlaylist: String = "",
    val dailyCalorieGoal: Int = 2000,
    val homeEquipment: List<Equipment> = listOf(Equipment.ESTERILLA, Equipment.SILLA, Equipment.BOTELLAS),
)

@Serializable
data class AppData(
    val settings: AppSettings = AppSettings(),
    val customRoutines: List<Routine> = emptyList(),
    val customExercises: List<Exercise> = emptyList(),
    val favoriteExercises: List<String> = emptyList(),
    val favoriteRoutines: List<String> = emptyList(),
    val sessions: List<SessionRecord> = emptyList(),
    val measurements: List<BodyMeasurement> = emptyList(),
    val weeklyPlan: Map<String, String> = emptyMap(),
    val intervalPresets: List<IntervalPreset> = defaultIntervalPresets(),
    val onboardingDone: Boolean = false,
    val lastRoutineId: String? = null,
    val tutorialDone: Boolean = false,
    val tutorialStep: Int = 0,
    val lastSeenVersion: String = "1.0",
    val templates: List<RoutineTemplate> = defaultRoutineTemplates(),
    val dayNotes: List<DayNote> = emptyList(),
    val dayPlans: Map<String, String> = emptyMap(),
    val goals: List<TrainingGoal> = emptyList(),
    val personalRecords: List<PersonalRecord> = emptyList(),
    val restLog: List<RestLog> = emptyList(),
    val setLogs: List<SetLog> = emptyList(),
    val sessionDraft: SessionDraft? = null,
    val exerciseNotes: Map<String, String> = emptyMap(),
    val archivedRoutineIds: List<String> = emptyList(),
    val recentlyDeletedRoutines: List<Routine> = emptyList(),
    val recentlyDeletedTemplates: List<RoutineTemplate> = emptyList(),
    val recentlyDeletedExercises: List<Exercise> = emptyList(),
    val habits: List<HabitEntry> = emptyList(),
    val sessionMood: Map<String, Int> = emptyMap(),
    val sessionEffort: Map<String, Int> = emptyMap(),
    val sessionNotes: Map<String, String> = emptyMap(),
    val tags: List<String> = emptyList(),
    val points: Int = 0,
    val lastLevelSeen: Int = 1,
    val pointEvents: List<PointEvent> = emptyList(),
    val nutritionEntries: List<NutritionEntry> = emptyList(),
    val challenges: List<Challenge> = emptyList(),
    val progressPhotos: List<ProgressPhoto> = emptyList(),
)

@Serializable
data class BackupData(
    val version: Int = 6,
    val exportedAt: Long = System.currentTimeMillis(),
    val data: AppData = AppData(),
)

fun defaultIntervalPresets(): List<IntervalPreset> = listOf(
    IntervalPreset("tabata", "Tabata clásico", 20, 10, 8, 0, 0),
    IntervalPreset("hiit40", "HIIT 40/20", 40, 20, 6, 0, 0),
    IntervalPreset("emom", "EMOM / Fuerza", 50, 10, 10, 10, 0),
    IntervalPreset("interval", "Intervalos 30/30", 30, 30, 8, 60, 60),
    IntervalPreset("express", "Express 15/5", 15, 5, 12, 30, 30),
)

val dayNames = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

fun pointsForExercise(exercise: Exercise): Int {
    if (exercise.points > 0) return exercise.points
    val base = (exercise.met * 4).roundToInt()
    val difficultyBonus = when (exercise.difficulty) {
        Difficulty.PRINCIPIANTE -> 0
        Difficulty.INTERMEDIO -> 3
        Difficulty.AVANZADO -> 6
    }
    return (base + difficultyBonus + if (exercise.isTimed) 2 else 0).coerceIn(5, 40)
}

fun Difficulty.label(): String = when (this) {
    Difficulty.PRINCIPIANTE -> "Principiante"
    Difficulty.INTERMEDIO -> "Intermedio"
    Difficulty.AVANZADO -> "Avanzado"
}

fun StartScreen.label(): String = when (this) {
    StartScreen.INICIO -> "Inicio"
    StartScreen.ENTRENAR -> "Entrenar"
    StartScreen.CALENDARIO -> "Calendario"
    StartScreen.ESTADISTICAS -> "Estadísticas"
    StartScreen.PERFIL -> "Perfil"
    StartScreen.RUTINAS -> "Rutinas"
    StartScreen.PROGRESO -> "Progreso"
}

fun SoundStyle.label(): String = when (this) {
    SoundStyle.CLASICO -> "Clásico"
    SoundStyle.NATURAL -> "Natural"
    SoundStyle.ELECTRONICO -> "Electrónico"
}

fun SessionMode.label(): String = when (this) {
    SessionMode.RUTINA -> "Rutina"
    SessionMode.INTERVALOS -> "Intervalos"
    SessionMode.LIBRE -> "Libre"
}
