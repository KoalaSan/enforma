package com.koalasa.enforma

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.koalasa.enforma.data.AccentColor
import com.koalasa.enforma.data.AppData
import com.koalasa.enforma.data.AppSettings
import com.koalasa.enforma.data.BodyMeasurement
import com.koalasa.enforma.data.Challenge
import com.koalasa.enforma.data.DayNote
import com.koalasa.enforma.data.Difficulty
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.GoalMetric
import com.koalasa.enforma.data.HabitEntry
import com.koalasa.enforma.data.IntervalPreset
import com.koalasa.enforma.data.NutritionEntry
import com.koalasa.enforma.data.PersonalRecord
import com.koalasa.enforma.data.PointEvent
import com.koalasa.enforma.data.ProgressPhoto
import com.koalasa.enforma.data.RestLog
import com.koalasa.enforma.data.Routine
import com.koalasa.enforma.data.RoutineTemplate
import com.koalasa.enforma.data.SessionDraft
import com.koalasa.enforma.data.SessionRecord
import com.koalasa.enforma.data.SetLog
import com.koalasa.enforma.data.StartScreen
import com.koalasa.enforma.data.TrainingGoal
import com.koalasa.enforma.data.templateById
import com.koalasa.enforma.data.WorkoutRepository
import com.koalasa.enforma.data.allExercises
import com.koalasa.enforma.data.normalizeHomeEquipment
import com.koalasa.enforma.data.defaultIntervalPresets
import com.koalasa.enforma.data.REQUIRED_HOME_EQUIPMENT
import com.koalasa.enforma.data.routineCatalog
import com.koalasa.enforma.util.CURRENT_APP_VERSION
import com.koalasa.enforma.util.ReminderScheduler
import com.koalasa.enforma.util.buildHomeFavorites
import com.koalasa.enforma.util.buildHomeRoutine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutRepository(application.applicationContext)

    private val _showReleaseNotes = MutableStateFlow(false)
    val showReleaseNotes: StateFlow<Boolean> = _showReleaseNotes.asStateFlow()

    val appData: StateFlow<AppData> = repository.appData

    val settings = appData.map { it.settings }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val allRoutines = appData.map { data ->
        data.customRoutines + routineCatalog
    }.stateIn(viewModelScope, SharingStarted.Eagerly, routineCatalog)

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            repository.update { data ->
                val nextSettings = transform(data.settings)
                if (nextSettings.remindersEnabled != data.settings.remindersEnabled ||
                    nextSettings.reminderHour != data.settings.reminderHour ||
                    nextSettings.reminderMinute != data.settings.reminderMinute ||
                    nextSettings.reminderDays != data.settings.reminderDays ||
                    nextSettings.hydrationReminderMinutes != data.settings.hydrationReminderMinutes
                ) {
                    ReminderScheduler.schedule(getApplication(), nextSettings)
                }
                data.copy(settings = nextSettings)
            }
        }
    }

    fun refreshReminders() {
        ReminderScheduler.schedule(getApplication(), settings.value)
    }

    fun toggleExerciseFavorite(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val favorites = data.favoriteExercises
                data.copy(
                    favoriteExercises = if (id in favorites) favorites - id else favorites + id,
                )
            }
        }
    }

    fun toggleRoutineFavorite(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val favorites = data.favoriteRoutines
                data.copy(
                    favoriteRoutines = if (id in favorites) favorites - id else favorites + id,
                )
            }
        }
    }

    fun saveRoutine(routine: Routine) {
        viewModelScope.launch {
            repository.update { data ->
                val exists = data.customRoutines.any { it.id == routine.id }
                data.copy(
                    customRoutines = if (exists) {
                        data.customRoutines.map { if (it.id == routine.id) routine else it }
                    } else {
                        data.customRoutines + routine
                    },
                )
            }
        }
    }

    fun saveCustomExercise(exercise: Exercise) {
        viewModelScope.launch {
            repository.update { data ->
                val exists = data.customExercises.any { it.id == exercise.id }
                data.copy(
                    customExercises = if (exists) {
                        data.customExercises.map { if (it.id == exercise.id) exercise else it }
                    } else {
                        data.customExercises + exercise
                    },
                )
            }
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val exercise = data.customExercises.find { it.id == id } ?: return@update data
                data.copy(
                    customExercises = data.customExercises.filterNot { it.id == id },
                    favoriteExercises = data.favoriteExercises.filterNot { it == id },
                    customRoutines = data.customRoutines.map { routine ->
                        routine.copy(exercises = routine.exercises.filterNot { it.exerciseId == id })
                    },
                    templates = data.templates.map { template ->
                        template.copy(exercises = template.exercises.filterNot { it.exerciseId == id })
                    },
                    recentlyDeletedExercises = listOf(exercise) + data.recentlyDeletedExercises,
                )
            }
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val routine = data.customRoutines.find { it.id == id } ?: return@update data
                data.copy(
                    customRoutines = data.customRoutines.filterNot { it.id == id },
                    favoriteRoutines = data.favoriteRoutines.filterNot { it == id },
                    weeklyPlan = data.weeklyPlan.filterValues { it != id },
                    dayPlans = data.dayPlans.filterValues { it != id },
                    recentlyDeletedRoutines = listOf(routine) + data.recentlyDeletedRoutines,
                )
            }
        }
    }

    fun rememberRoutine(id: String) {
        viewModelScope.launch {
            repository.update { it.copy(lastRoutineId = id) }
        }
    }

    fun saveSession(record: SessionRecord) {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(sessions = listOf(record) + data.sessions)
            }
        }
    }

    fun awardExercisePoints(exerciseId: String, exerciseName: String, points: Int, reason: String = "Ejercicio completado") {
        if (points <= 0) return
        viewModelScope.launch {
            repository.update { data ->
                val event = PointEvent(exerciseId, exerciseName, points, reason = reason)
                data.copy(
                    points = data.points + points,
                    pointEvents = (listOf(event) + data.pointEvents).take(100),
                )
            }
        }
    }

    fun deleteSession(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(sessions = data.sessions.filterNot { it.id == id }) }
        }
    }

    fun saveMeasurement(measurement: BodyMeasurement) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.measurements.filterNot { it.id == measurement.id }
                data.copy(measurements = (listOf(measurement) + existing).sortedByDescending { it.date })
            }
        }
    }

    fun deleteMeasurement(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(measurements = data.measurements.filterNot { it.id == id }) }
        }
    }

    fun setPlanDay(dayIndex: Int, routineId: String?) {
        viewModelScope.launch {
            repository.update { data ->
                val plan = data.weeklyPlan.toMutableMap()
                val key = dayIndex.toString()
                if (routineId == null) plan.remove(key) else plan[key] = routineId
                val today = LocalDate.now()
                val current = today.dayOfWeek.value - 1
                val offset = (dayIndex - current + 7) % 7
                val dateKey = today.plusDays(offset.toLong()).toString()
                val dayPlans = data.dayPlans.toMutableMap()
                if (routineId == null) dayPlans.remove(dateKey) else dayPlans[dateKey] = routineId
                data.copy(weeklyPlan = plan, dayPlans = dayPlans)
            }
        }
    }

    fun savePreset(preset: IntervalPreset) {
        viewModelScope.launch {
            repository.update { data ->
                val exists = data.intervalPresets.any { it.id == preset.id }
                data.copy(
                    intervalPresets = if (exists) {
                        data.intervalPresets.map { if (it.id == preset.id) preset else it }
                    } else {
                        data.intervalPresets + preset
                    },
                )
            }
        }
    }

    fun deletePreset(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(intervalPresets = data.intervalPresets.filterNot { it.id == id })
            }
        }
    }

    fun restorePresets() {
        viewModelScope.launch {
            repository.update { data -> data.copy(intervalPresets = defaultIntervalPresets()) }
        }
    }

    fun completeOnboarding(
        goal: String,
        level: Difficulty,
        days: Int,
        weight: Double,
        height: Double,
        age: Int,
        accentColor: AccentColor,
        startScreen: StartScreen,
        betaUpdates: Boolean,
        weeklyMinutesGoal: Int,
        tutorialEnabled: Boolean = true,
        homeEquipment: List<Equipment> = REQUIRED_HOME_EQUIPMENT,
    ) {
        val availableEquipment = normalizeHomeEquipment(homeEquipment)
        viewModelScope.launch {
            repository.update { data ->
                val exercises = allExercises(data.customExercises)
                val favorites = buildHomeFavorites(exercises, availableEquipment, level)
                val homeRoutine = buildHomeRoutine(exercises, favorites, availableEquipment)
                data.copy(
                    settings = data.settings.copy(
                        weeklyGoal = days,
                        goalText = goal,
                        level = level,
                        weightKg = weight,
                        heightCm = height,
                        age = age,
                        accentColor = accentColor,
                        startScreen = startScreen,
                        betaUpdates = betaUpdates,
                        weeklyMinutesGoal = weeklyMinutesGoal,
                        tutorialEnabled = tutorialEnabled,
                        reminderDays = (0 until days).toList(),
                        homeEquipment = availableEquipment,
                    ),
                    onboardingDone = true,
                    favoriteExercises = (data.favoriteExercises + favorites).distinct(),
                    customRoutines = if (homeRoutine != null && data.customRoutines.none { it.id == homeRoutine.id }) {
                        data.customRoutines + homeRoutine
                    } else {
                        data.customRoutines
                    },
                )
            }
        }
    }

    fun importData(raw: String, onResult: (Boolean) -> Unit) {
        val parsed = repository.deserialize(raw)
        if (parsed == null) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            repository.replaceAll(parsed)
            ReminderScheduler.schedule(getApplication(), parsed.settings)
            onResult(true)
        }
    }

    fun exportData(pretty: Boolean = false): String = repository.serialize(appData.value, pretty)

    fun setTutorialStep(step: Int) {
        viewModelScope.launch {
            repository.update { it.copy(tutorialStep = step.coerceAtLeast(0)) }
        }
    }

    fun completeTutorial() {
        viewModelScope.launch {
            repository.update { it.copy(tutorialDone = true, tutorialStep = 0, lastSeenVersion = CURRENT_APP_VERSION) }
        }
    }

    fun reopenTutorial() {
        viewModelScope.launch {
            repository.update { it.copy(tutorialDone = false, tutorialStep = 0) }
        }
    }

    fun markVersionSeen() {
        viewModelScope.launch {
            repository.update { it.copy(lastSeenVersion = CURRENT_APP_VERSION) }
        }
    }

    fun requestReleaseNotes() {
        _showReleaseNotes.value = true
    }

    fun dismissReleaseNotes() {
        _showReleaseNotes.value = false
    }

    fun setDayPlan(date: String, routineId: String?) {
        viewModelScope.launch {
            repository.update { data ->
                val plan = data.dayPlans.toMutableMap()
                if (routineId == null) plan.remove(date) else plan[date] = routineId
                val weeklyPlan = data.weeklyPlan.toMutableMap()
                runCatching {
                    val weekday = (LocalDate.parse(date).dayOfWeek.value - 1).toString()
                    if (routineId == null) weeklyPlan.remove(weekday) else weeklyPlan[weekday] = routineId
                }
                data.copy(dayPlans = plan, weeklyPlan = weeklyPlan)
            }
        }
    }

    fun setDayNote(date: String, note: String) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.dayNotes.associateBy { it.date }.toMutableMap()
                val current = existing[date] ?: DayNote(date = date)
                existing[date] = current.copy(note = note)
                data.copy(dayNotes = existing.values.toList())
            }
        }
    }

    fun setDayRest(date: String, rest: Boolean) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.dayNotes.associateBy { it.date }.toMutableMap()
                val current = existing[date] ?: DayNote(date = date)
                existing[date] = current.copy(restDay = rest)
                data.copy(dayNotes = existing.values.toList())
            }
        }
    }

    fun setDayCompleted(date: String, completed: Boolean) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.dayNotes.associateBy { it.date }.toMutableMap()
                val current = existing[date] ?: DayNote(date = date)
                existing[date] = current.copy(completed = completed)
                data.copy(dayNotes = existing.values.toList())
            }
        }
    }

    fun saveTemplate(template: RoutineTemplate) {
        viewModelScope.launch {
            repository.update { data ->
                val exists = data.templates.any { it.id == template.id }
                data.copy(
                    templates = if (exists) {
                        data.templates.map { if (it.id == template.id) template else it }
                    } else {
                        data.templates + template
                    },
                )
            }
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val template = data.templates.find { it.id == id } ?: return@update data
                data.copy(
                    templates = data.templates.filterNot { it.id == id },
                    recentlyDeletedTemplates = listOf(template) + data.recentlyDeletedTemplates,
                )
            }
        }
    }

    fun duplicateTemplate(id: String): String? {
        val source = templateById(id, appData.value.templates) ?: return null
        val copy = source.copy(
            id = newId(),
            name = "${source.name} (copia)",
            isCustom = true,
            createdAt = System.currentTimeMillis(),
        )
        saveTemplate(copy)
        return copy.id
    }

    fun createRoutineFromTemplate(id: String): String? {
        val template = templateById(id, appData.value.templates) ?: return null
        val routine = Routine(
            id = newId(),
            name = template.name,
            description = template.description,
            category = template.category,
            level = template.level,
            durationMinutes = template.durationMinutes,
            exercises = template.exercises,
            isCustom = true,
        )
        saveRoutine(routine)
        return routine.id
    }

    fun restoreTemplate(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val template = data.recentlyDeletedTemplates.find { it.id == id } ?: return@update data
                data.copy(
                    recentlyDeletedTemplates = data.recentlyDeletedTemplates.filterNot { it.id == id },
                    templates = listOf(template) + data.templates,
                )
            }
        }
    }

    fun archiveRoutine(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(
                    archivedRoutineIds = (listOf(id) + data.archivedRoutineIds).distinct(),
                    favoriteRoutines = data.favoriteRoutines.filterNot { it == id },
                )
            }
        }
    }

    fun restoreRoutine(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val deleted = data.recentlyDeletedRoutines.find { it.id == id }
                data.copy(
                    archivedRoutineIds = data.archivedRoutineIds.filterNot { it == id },
                    recentlyDeletedRoutines = data.recentlyDeletedRoutines.filterNot { it.id == id },
                    customRoutines = if (deleted != null && data.customRoutines.none { it.id == id }) {
                        listOf(deleted) + data.customRoutines
                    } else {
                        data.customRoutines
                    },
                )
            }
        }
    }

    fun restoreExercise(id: String) {
        viewModelScope.launch {
            repository.update { data ->
                val exercise = data.recentlyDeletedExercises.find { it.id == id } ?: return@update data
                data.copy(
                    recentlyDeletedExercises = data.recentlyDeletedExercises.filterNot { it.id == id },
                    customExercises = listOf(exercise) + data.customExercises,
                )
            }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(
                    recentlyDeletedRoutines = emptyList(),
                    recentlyDeletedTemplates = emptyList(),
                    recentlyDeletedExercises = emptyList(),
                )
            }
        }
    }

    fun saveGoal(goal: TrainingGoal) {
        viewModelScope.launch {
            repository.update { data ->
                val exists = data.goals.any { it.id == goal.id }
                data.copy(goals = if (exists) data.goals.map { if (it.id == goal.id) goal else it } else data.goals + goal)
            }
        }
    }

    fun deleteGoal(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(goals = data.goals.filterNot { it.id == id }) }
        }
    }

    fun savePersonalRecord(record: PersonalRecord) {
        viewModelScope.launch {
            repository.update { data ->
                val previous = data.personalRecords.filterNot { it.exerciseId == record.exerciseId }
                data.copy(personalRecords = (listOf(record) + previous).sortedByDescending { it.date })
            }
        }
    }

    fun saveProgressPhoto(photo: ProgressPhoto) {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(progressPhotos = (listOf(photo) + data.progressPhotos).sortedByDescending { it.date }.take(200))
            }
        }
    }

    fun deleteProgressPhoto(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(progressPhotos = data.progressPhotos.filterNot { it.id == id }) }
        }
    }

    fun saveRestLog(log: RestLog) {
        viewModelScope.launch {
            repository.update { data -> data.copy(restLog = (listOf(log) + data.restLog).take(500)) }
        }
    }

    fun saveSetLog(log: SetLog) {
        viewModelScope.launch {
            repository.update { data -> data.copy(setLogs = (listOf(log) + data.setLogs).take(5000)) }
        }
    }

    fun saveSetLogs(logs: List<SetLog>) {
        if (logs.isEmpty()) return
        viewModelScope.launch {
            repository.update { data -> data.copy(setLogs = (logs + data.setLogs).take(5000)) }
        }
    }

    fun saveSessionDraft(draft: SessionDraft) {
        viewModelScope.launch {
            repository.update { it.copy(sessionDraft = draft) }
        }
    }

    fun clearSessionDraft() {
        viewModelScope.launch {
            repository.update { it.copy(sessionDraft = null) }
        }
    }

    fun saveExerciseNote(exerciseId: String, note: String) {
        viewModelScope.launch {
            repository.update { data ->
                val notes = data.exerciseNotes.toMutableMap()
                if (note.isBlank()) notes.remove(exerciseId) else notes[exerciseId] = note
                data.copy(exerciseNotes = notes)
            }
        }
    }

    fun saveSessionNote(sessionId: String, note: String) {
        viewModelScope.launch {
            repository.update { data ->
                val notes = data.sessionNotes.toMutableMap()
                if (note.isBlank()) notes.remove(sessionId) else notes[sessionId] = note
                data.copy(sessionNotes = notes)
            }
        }
    }

    fun saveSessionMood(sessionId: String, mood: Int) {
        viewModelScope.launch {
            repository.update { data -> data.copy(sessionMood = data.sessionMood + (sessionId to mood)) }
        }
    }

    fun saveSessionEffort(sessionId: String, effort: Int) {
        viewModelScope.launch {
            repository.update { data -> data.copy(sessionEffort = data.sessionEffort + (sessionId to effort)) }
        }
    }

    fun addTag(tag: String) {
        viewModelScope.launch {
            repository.update { data ->
                val value = tag.trim()
                if (value.isBlank()) data else data.copy(tags = (data.tags + value).distinct().sorted())
            }
        }
    }

    fun saveNutritionEntry(entry: NutritionEntry) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.nutritionEntries.filterNot { it.id == entry.id }
                data.copy(nutritionEntries = (listOf(entry) + existing).take(3000))
            }
        }
    }

    fun deleteNutritionEntry(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(nutritionEntries = data.nutritionEntries.filterNot { it.id == id }) }
        }
    }

    fun saveChallenge(challenge: Challenge) {
        viewModelScope.launch {
            repository.update { data ->
                val existing = data.challenges.filterNot { it.id == challenge.id }
                data.copy(challenges = (listOf(challenge) + existing).take(100))
            }
        }
    }

    fun deleteChallenge(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(challenges = data.challenges.filterNot { it.id == id }) }
        }
    }

    fun addHabit(name: String) {
        viewModelScope.launch {
            repository.update { data ->
                val value = name.trim()
                if (value.isBlank()) data else data.copy(habits = data.habits + HabitEntry(id = newId(), name = value))
            }
        }
    }

    fun toggleHabitDate(id: String, date: String) {
        viewModelScope.launch {
            repository.update { data ->
                data.copy(
                    habits = data.habits.map { habit ->
                        if (habit.id != id) habit
                        else habit.copy(
                            completedDates = if (date in habit.completedDates) habit.completedDates - date
                            else habit.completedDates + date,
                        )
                    },
                )
            }
        }
    }

    fun deleteHabit(id: String) {
        viewModelScope.launch {
            repository.update { data -> data.copy(habits = data.habits.filterNot { it.id == id }) }
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            repository.replaceAll(AppData())
            ReminderScheduler.cancel(getApplication())
        }
    }

    fun newId(): String = UUID.randomUUID().toString()
}
