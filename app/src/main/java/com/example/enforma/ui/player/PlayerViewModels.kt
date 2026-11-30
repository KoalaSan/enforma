package com.example.enforma.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.enforma.MainViewModel
import com.example.enforma.data.AppSettings
import com.example.enforma.data.Exercise
import com.example.enforma.data.IntervalPreset
import com.example.enforma.data.PersonalRecord
import com.example.enforma.data.RestLog
import com.example.enforma.data.Routine
import com.example.enforma.data.RoutineExercise
import com.example.enforma.data.SessionDraft
import com.example.enforma.data.SessionMode
import com.example.enforma.data.SessionRecord
import com.example.enforma.data.SetLog
import com.example.enforma.data.WorkoutRepository
import com.example.enforma.data.exerciseById
import com.example.enforma.data.pointsForExercise
import com.example.enforma.util.FeedbackManager
import com.example.enforma.util.estimateCalories
import com.example.enforma.util.progressionTarget
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class PlayerPhase { COUNTDOWN, EXERCISE, REST, FINISHED }

data class PlayerState(
    val routine: Routine? = null,
    val exerciseIndex: Int = 0,
    val setIndex: Int = 0,
    val phase: PlayerPhase = PlayerPhase.COUNTDOWN,
    val countdownLeft: Int = 3,
    val secondsLeft: Int = 0,
    val elapsedSeconds: Int = 0,
    val calories: Double = 0.0,
    val completedExercises: Int = 0,
    val isPaused: Boolean = false,
    val showExitDialog: Boolean = false,
    val restTotalSeconds: Int = 0,
    val restReason: String = "",
    val restSkipped: Boolean = false,
    val perceivedEffort: Int = 0,
    val mood: Int = 0,
    val note: String = "",
    val sessionId: String = "",
    val repsInput: String = "",
    val weightInput: String = "",
    val rpeInput: Int = 0,
    val weightSuggestion: String = "",
    val newRecordText: String = "",
)

class WorkoutPlayerViewModel(
    application: Application,
    private val mainViewModel: MainViewModel,
    private val routine: Routine,
    private val settings: AppSettings,
    private val repository: WorkoutRepository,
    private val customExercises: List<Exercise>,
    initialDraft: SessionDraft? = null,
    initialSetLogs: List<SetLog> = emptyList(),
) : AndroidViewModel(application) {

    private val feedback = FeedbackManager(application.applicationContext)
    private val routineExercises = routine.exercises
    private val draft = initialDraft?.takeIf { it.routineId == routine.id }

    private fun timedSeconds(index: Int): Int {
        val item = routineExercises.getOrNull(index) ?: return 0
        return if (item.durationSeconds > 0) item.durationSeconds else 0
    }

    private fun restSecondsFor(item: RoutineExercise, nextSet: Int): Int {
        val longRest = settings.longRestEverySets > 0 && nextSet > 0 && nextSet % settings.longRestEverySets == 0
        return if (longRest) settings.longRestSeconds else item.restSeconds
    }

    private fun isLongRest(nextSet: Int): Boolean =
        settings.longRestEverySets > 0 && nextSet > 0 && nextSet % settings.longRestEverySets == 0

    private fun restoredPhase(): PlayerPhase = runCatching {
        PlayerPhase.valueOf(draft?.phase ?: PlayerPhase.COUNTDOWN.name)
    }.getOrDefault(PlayerPhase.COUNTDOWN)

    private val _state = MutableStateFlow(
        PlayerState(
            routine = routine,
            exerciseIndex = (draft?.exerciseIndex ?: 0).coerceIn(0, routineExercises.lastIndex.coerceAtLeast(0)),
            setIndex = draft?.setIndex ?: 0,
            phase = restoredPhase(),
            countdownLeft = if (draft == null) settings.countdownSeconds else 0,
            secondsLeft = when (restoredPhase()) {
                PlayerPhase.EXERCISE -> timedSeconds(draft?.exerciseIndex ?: 0)
                PlayerPhase.REST -> routineExercises.getOrNull(draft?.exerciseIndex ?: 0)?.restSeconds ?: 0
                else -> 0
            },
            elapsedSeconds = draft?.elapsedSeconds ?: 0,
            calories = draft?.calories ?: 0.0,
            completedExercises = draft?.completedExercises ?: 0,
        )
    )
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    private var ticker: Job? = null
    private var sessionSaved = false
    private val awardedExercises = mutableSetOf<String>()
    private val pendingLogs = initialSetLogs.toMutableList()

    init {
        _state.value = prepareInputs(_state.value)
        announceExercise(_state.value.exerciseIndex)
        startTicker()
    }

    private fun suggestionFor(index: Int): String {
        val exerciseId = routineExercises.getOrNull(index)?.exerciseId ?: return ""
        val history = repository.appData.value.setLogs + pendingLogs
        val value = progressionTarget(history, exerciseId)?.weightKg ?: return ""
        return if (value % 1.0 == 0.0) value.toLong().toString() else "%.1f".format(value)
    }

    private fun prepareInputs(state: PlayerState): PlayerState {
        val item = routineExercises.getOrNull(state.exerciseIndex)
        val suggestion = suggestionFor(state.exerciseIndex)
        return state.copy(
            sessionId = state.sessionId.ifBlank { UUID.randomUUID().toString() },
            repsInput = if (item?.isTimed == true) "" else (item?.reps ?: 0).toString(),
            weightInput = suggestion,
            rpeInput = 0,
            weightSuggestion = suggestion,
        )
    }

    private fun formatRecordValue(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else "%.1f".format(value)

    private fun checkNewRecord(log: SetLog): String? {
        if (!log.completed) return null
        val value: Double
        val unit: String
        when {
            (log.weightKg ?: 0.0) > 0.0 -> {
                value = log.weightKg!!
                unit = "kg"
            }
            log.durationSeconds > 0 -> {
                value = log.durationSeconds.toDouble()
                unit = "s"
            }
            log.reps > 0 -> {
                value = log.reps.toDouble()
                unit = "rep"
            }
            else -> return null
        }
        val previous = repository.appData.value.personalRecords
            .filter { it.exerciseId == log.exerciseId && it.unit == unit }
            .maxOfOrNull { it.value } ?: 0.0
        if (value <= previous + 0.001) return null
        val text = "Nuevo récord: ${log.exerciseName} ${formatRecordValue(value)} $unit"
        mainViewModel.savePersonalRecord(
            PersonalRecord(log.exerciseId, value, unit, System.currentTimeMillis())
        )
        cue(text, strong = true, sound = false)
        return text
    }

    private fun logCurrentSet(state: PlayerState, completed: Boolean): String? {
        val item = routineExercises.getOrNull(state.exerciseIndex) ?: return null
        val exercise = exerciseById(item.exerciseId, customExercises) ?: return null
        val reps = if (item.isTimed) 0 else state.repsInput.toIntOrNull()?.coerceIn(0, 100) ?: item.reps
        val log = SetLog(
            id = UUID.randomUUID().toString(),
            sessionId = state.sessionId.ifBlank { UUID.randomUUID().toString() },
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = state.setIndex + 1,
            reps = reps,
            weightKg = state.weightInput.toDoubleOrNull()?.coerceIn(0.0, 500.0),
            durationSeconds = if (item.isTimed) item.durationSeconds else 0,
            rpe = state.rpeInput.takeIf { it in 1..10 },
            completed = completed,
        )
        pendingLogs.add(log)
        mainViewModel.saveSetLog(log)
        return checkNewRecord(log)
    }

    private fun completeSetFrom(state: PlayerState, completed: Boolean) {
        val recordMessage = logCurrentSet(state, completed)
        val next = prepareInputs(afterSet(state)).copy(newRecordText = recordMessage ?: state.newRecordText)
        _state.value = next
        persistDraft(next)
    }

    fun completeSet(completed: Boolean = true) {
        val current = _state.value
        if (current.phase != PlayerPhase.EXERCISE) return
        completeSetFrom(current, completed)
    }

    fun setReps(value: String) {
        _state.value = _state.value.copy(repsInput = value)
    }

    fun setWeight(value: String) {
        _state.value = _state.value.copy(weightInput = value)
    }

    fun setRpe(value: Int) {
        _state.value = _state.value.copy(rpeInput = value.coerceIn(0, 10))
    }

    fun loggedSetCount(): Int = pendingLogs.count { it.sessionId == _state.value.sessionId }

    private fun cue(text: String, strong: Boolean = false, sound: Boolean = settings.soundEnabled) {
        feedback.cue(
            text = text,
            sound = sound,
            vibration = settings.vibrationEnabled,
            voice = settings.voiceEnabled,
            strong = strong,
            profile = settings.soundProfile,
            style = settings.soundStyle,
        )
    }

    private fun restCue(text: String) {
        cue(text, sound = false)
        if (settings.soundEnabled && settings.restChime) {
            feedback.restChime(profile = settings.soundProfile, style = settings.soundStyle)
        }
    }

    private fun awardExercise(index: Int) {
        val item = routineExercises.getOrNull(index) ?: return
        val exercise = exerciseById(item.exerciseId, customExercises) ?: return
        if (!awardedExercises.add(exercise.id)) return
        mainViewModel.awardExercisePoints(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            points = pointsForExercise(exercise),
            reason = "Ejercicio completado",
        )
    }

    private fun announceExercise(index: Int) {
        val name = exerciseById(routineExercises.getOrNull(index)?.exerciseId.orEmpty(), customExercises)?.name
        if (!name.isNullOrBlank()) cue("Siguiente ejercicio: $name")
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val current = _state.value
                if (current.isPaused || current.phase == PlayerPhase.FINISHED) continue
                tick()
            }
        }
    }

    private fun tick() {
        val current = _state.value
        if (routineExercises.isEmpty()) return
        val item = routineExercises[current.exerciseIndex]
        val exercise = exerciseById(item.exerciseId, customExercises)
        var next = current.copy(elapsedSeconds = current.elapsedSeconds + 1)

        when (current.phase) {
            PlayerPhase.COUNTDOWN -> {
                val left = current.countdownLeft - 1
                next = if (left <= 0) {
                    cue("¡Vamos!")
                    next.copy(
                        phase = PlayerPhase.EXERCISE,
                        countdownLeft = 0,
                        secondsLeft = timedSeconds(current.exerciseIndex),
                    )
                } else {
                    if (left <= 3 && settings.countdownSound && settings.soundEnabled) {
                        feedback.beep(profile = settings.soundProfile, style = settings.soundStyle)
                    }
                    next.copy(countdownLeft = left)
                }
            }

            PlayerPhase.EXERCISE -> {
                if (exercise != null) {
                    next = next.copy(calories = next.calories + estimateCalories(exercise.met, settings.weightKg, 1))
                }
                if (item.isTimed) {
                    val left = current.secondsLeft - 1
                    next = if (left <= 0) {
                        completeSetFrom(next, true)
                        return
                    } else next.copy(secondsLeft = left)
                } else {
                    next = next.copy(secondsLeft = current.secondsLeft + 1)
                }
            }

            PlayerPhase.REST -> {
                val left = current.secondsLeft - 1
                if (left in 1..3 && settings.countdownSound && settings.soundEnabled) {
                    feedback.beep(profile = settings.soundProfile, style = settings.soundStyle)
                }
                next = if (left <= 0) afterRest(next) else next.copy(secondsLeft = left)
            }

            PlayerPhase.FINISHED -> return
        }
        _state.value = next
        if (next.elapsedSeconds % 10 == 0 && next.phase != PlayerPhase.FINISHED) persistDraft(next)
    }

    private fun afterSet(state: PlayerState): PlayerState {
        val item = routineExercises.getOrNull(state.exerciseIndex) ?: return finish(state)
        val nextSet = state.setIndex + 1
        if (nextSet < item.sets) {
            val rest = restSecondsFor(item, nextSet)
            restCue(if (isLongRest(nextSet)) "Descanso largo" else "Descansa")
            return if (rest > 0) {
                state.copy(
                    setIndex = nextSet,
                    phase = PlayerPhase.REST,
                    secondsLeft = rest,
                    restTotalSeconds = rest,
                    restReason = if (isLongRest(nextSet)) "Descanso largo" else "Descanso",
                    restSkipped = false,
                )
            } else {
                state.copy(setIndex = nextSet, phase = PlayerPhase.EXERCISE, secondsLeft = timedSeconds(state.exerciseIndex))
            }
        }
        awardExercise(state.exerciseIndex)
        val completed = state.completedExercises + 1
        val nextIndex = state.exerciseIndex + 1
        if (nextIndex >= routineExercises.size) return finish(state.copy(completedExercises = completed))
        announceExercise(nextIndex)
        return state.copy(
            exerciseIndex = nextIndex,
            setIndex = 0,
            phase = if (settings.autoStartNext) PlayerPhase.EXERCISE else PlayerPhase.COUNTDOWN,
            countdownLeft = settings.countdownSeconds,
            secondsLeft = timedSeconds(nextIndex),
            completedExercises = completed,
            restTotalSeconds = 0,
            restReason = "",
            restSkipped = false,
        )
    }

    private fun afterRest(state: PlayerState): PlayerState {
        val item = routineExercises.getOrNull(state.exerciseIndex)
        if (item != null && state.restTotalSeconds > 0) {
            val actual = if (state.restSkipped) {
                (state.restTotalSeconds - state.secondsLeft).coerceAtLeast(0)
            } else {
                state.restTotalSeconds
            }
            viewModelScope.launch {
                repository.update { data ->
                    data.copy(restLog = (listOf(RestLog(item.exerciseId, state.restTotalSeconds, actual)) + data.restLog).take(500))
                }
            }
        }
        cue("Siguiente serie")
        return state.copy(
            phase = PlayerPhase.EXERCISE,
            secondsLeft = timedSeconds(state.exerciseIndex),
            restTotalSeconds = 0,
            restReason = "",
            restSkipped = false,
        )
    }

    private fun finish(state: PlayerState): PlayerState {
        var savedId = state.sessionId
        if (!sessionSaved) {
            sessionSaved = true
            cue("¡Rutina completada!", strong = true, sound = false)
            if (settings.soundEnabled && settings.achievementSound) {
                feedback.success(profile = settings.soundProfile, style = settings.soundStyle)
            }
            savedId = UUID.randomUUID().toString()
            val record = SessionRecord(
                id = savedId,
                routineId = routine.id,
                routineName = routine.name,
                startTime = System.currentTimeMillis() - state.elapsedSeconds * 1000L,
                durationSeconds = state.elapsedSeconds,
                calories = state.calories,
                exercisesCompleted = state.completedExercises,
                totalExercises = routineExercises.size,
                mode = SessionMode.RUTINA,
                note = state.note,
            )
            viewModelScope.launch {
                repository.update {
                    it.copy(sessions = listOf(record) + it.sessions, lastRoutineId = routine.id, sessionDraft = null)
                }
            }
        }
        return state.copy(phase = PlayerPhase.FINISHED, isPaused = true, sessionId = savedId)
    }

    fun currentExercise(): Exercise? =
        exerciseById(routineExercises.getOrNull(_state.value.exerciseIndex)?.exerciseId.orEmpty(), customExercises)

    fun skip() {
        val current = _state.value
        _state.value = when (current.phase) {
            PlayerPhase.COUNTDOWN -> current.copy(
                phase = PlayerPhase.EXERCISE,
                countdownLeft = 0,
                secondsLeft = timedSeconds(current.exerciseIndex),
            )
            PlayerPhase.EXERCISE -> {
                completeSetFrom(current, false)
                return
            }
            PlayerPhase.REST -> afterRest(current.copy(restSkipped = true))
            PlayerPhase.FINISHED -> current
        }
    }

    fun previous() {
        val current = _state.value
        if (current.exerciseIndex == 0 && current.setIndex == 0) return
        val newIndex = if (current.setIndex > 0) current.exerciseIndex else current.exerciseIndex - 1
        val newSet = if (current.setIndex > 0) current.setIndex - 1 else routineExercises[newIndex].sets - 1
        _state.value = prepareInputs(
            current.copy(
                exerciseIndex = newIndex,
                setIndex = newSet,
                phase = PlayerPhase.EXERCISE,
                countdownLeft = 0,
                secondsLeft = timedSeconds(newIndex),
            )
        )
    }

    fun togglePause() {
        val current = _state.value
        _state.value = current.copy(isPaused = !current.isPaused)
        if (!current.isPaused) cue("Continuamos")
    }

    fun extendRest(seconds: Int = settings.restExtendSeconds) {
        val current = _state.value
        if (current.phase != PlayerPhase.REST) return
        _state.value = current.copy(
            secondsLeft = current.secondsLeft + seconds,
            restTotalSeconds = current.restTotalSeconds + seconds,
        )
    }

    fun shortenRest(seconds: Int = settings.restExtendSeconds) {
        val current = _state.value
        if (current.phase != PlayerPhase.REST) return
        val left = (current.secondsLeft - seconds).coerceAtLeast(1)
        _state.value = current.copy(
            secondsLeft = left,
            restTotalSeconds = (current.restTotalSeconds - seconds).coerceAtLeast(left),
        )
    }

    fun skipRest() {
        val current = _state.value
        if (current.phase != PlayerPhase.REST) return
        _state.value = afterRest(current.copy(restSkipped = true))
    }

    fun setEffort(value: Int) {
        _state.value = _state.value.copy(perceivedEffort = value.coerceIn(1, 10))
    }

    fun setMood(value: Int) {
        _state.value = _state.value.copy(mood = value.coerceIn(1, 5))
    }

    fun setNote(value: String) {
        _state.value = _state.value.copy(note = value)
    }

    fun requestExit() {
        _state.value = _state.value.copy(showExitDialog = true)
    }

    fun dismissExit() {
        _state.value = _state.value.copy(showExitDialog = false)
    }

    private fun persistDraft(state: PlayerState) {
        if (state.phase == PlayerPhase.FINISHED || sessionSaved) return
        val draft = SessionDraft(
            routineId = routine.id,
            exerciseIndex = state.exerciseIndex,
            setIndex = state.setIndex,
            phase = state.phase.name,
            elapsedSeconds = state.elapsedSeconds,
            calories = state.calories,
            completedExercises = state.completedExercises,
        )
        viewModelScope.launch {
            repository.update { it.copy(sessionDraft = draft) }
        }
    }

    fun clearDraft() {
        viewModelScope.launch {
            repository.update { it.copy(sessionDraft = null) }
        }
    }

    fun savePartialSession() {
        val current = _state.value
        if (sessionSaved || current.phase == PlayerPhase.FINISHED) return
        if (current.elapsedSeconds < 10 && current.completedExercises == 0) return
        sessionSaved = true
        val record = SessionRecord(
            id = UUID.randomUUID().toString(),
            routineId = routine.id,
            routineName = routine.name,
            startTime = System.currentTimeMillis() - current.elapsedSeconds * 1000L,
            durationSeconds = current.elapsedSeconds,
            calories = current.calories,
            exercisesCompleted = current.completedExercises,
            totalExercises = routineExercises.size,
            mode = SessionMode.RUTINA,
            note = current.note,
        )
        viewModelScope.launch {
            repository.update { it.copy(sessions = listOf(record) + it.sessions, lastRoutineId = routine.id, sessionDraft = null) }
        }
    }

    fun stop() {
        ticker?.cancel()
        persistDraft(_state.value)
    }

    override fun onCleared() {
        stop()
        feedback.close()
        super.onCleared()
    }
}

enum class IntervalPhase { WARMUP, WORK, REST, COOLDOWN, FINISHED }

data class IntervalState(
    val preset: IntervalPreset? = null,
    val phase: IntervalPhase = IntervalPhase.WARMUP,
    val round: Int = 1,
    val secondsLeft: Int = 0,
    val elapsedSeconds: Int = 0,
    val calories: Double = 0.0,
    val isPaused: Boolean = false,
)

class IntervalViewModel(
    application: Application,
    private val preset: IntervalPreset,
    private val settings: AppSettings,
    private val repository: WorkoutRepository,
) : AndroidViewModel(application) {

    private val feedback = FeedbackManager(application.applicationContext)

    private fun initialSeconds(): Int = if (preset.warmupSeconds > 0) {
        preset.warmupSeconds
    } else {
        preset.workSeconds
    }

    private val _state = MutableStateFlow(
        IntervalState(
            preset = preset,
            phase = if (preset.warmupSeconds > 0) IntervalPhase.WARMUP else IntervalPhase.WORK,
            secondsLeft = initialSeconds(),
        )
    )
    val state: StateFlow<IntervalState> = _state.asStateFlow()

    private var ticker: Job? = null
    private var sessionSaved = false

    init {
        cue(if (preset.warmupSeconds > 0) "Calentamiento" else "Empieza el esfuerzo")
        startTicker()
    }

    private fun cue(text: String, strong: Boolean = false, sound: Boolean = settings.soundEnabled) {
        feedback.cue(
            text = text,
            sound = sound,
            vibration = settings.vibrationEnabled,
            voice = settings.voiceEnabled,
            strong = strong,
            profile = settings.soundProfile,
            style = settings.soundStyle,
        )
    }

    private fun restCue(text: String) {
        cue(text, sound = false)
        if (settings.soundEnabled && settings.restChime) {
            feedback.restChime(profile = settings.soundProfile, style = settings.soundStyle)
        }
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val current = _state.value
                if (current.isPaused || current.phase == IntervalPhase.FINISHED) continue
                tick()
            }
        }
    }

    private fun tick() {
        val current = _state.value
        var next = current.copy(elapsedSeconds = current.elapsedSeconds + 1)
        next = when (current.phase) {
            IntervalPhase.WARMUP -> {
                val left = current.secondsLeft - 1
                if (left <= 0) {
                    cue("A trabajar", strong = true)
                    next.copy(phase = IntervalPhase.WORK, round = 1, secondsLeft = preset.workSeconds)
                } else {
                    next.copy(secondsLeft = left)
                }
            }
            IntervalPhase.WORK -> {
                next = next.copy(calories = next.calories + estimateCalories(8.0, settings.weightKg, 1))
                val left = current.secondsLeft - 1
                if (left <= 0) endWork(next) else next.copy(secondsLeft = left)
            }
            IntervalPhase.REST -> {
                val left = current.secondsLeft - 1
                if (left in 1..3 && settings.countdownSound && settings.soundEnabled) {
                    feedback.beep(profile = settings.soundProfile, style = settings.soundStyle)
                }
                if (left <= 0) {
                    cue("Siguiente ronda")
                    next.copy(phase = IntervalPhase.WORK, round = current.round + 1, secondsLeft = preset.workSeconds)
                } else {
                    next.copy(secondsLeft = left)
                }
            }
            IntervalPhase.COOLDOWN -> {
                val left = current.secondsLeft - 1
                if (left <= 0) finish(next) else next.copy(secondsLeft = left)
            }
            IntervalPhase.FINISHED -> return
        }
        _state.value = next
    }

    private fun endWork(state: IntervalState): IntervalState {
        return if (state.round < preset.rounds) {
            if (preset.restSeconds > 0) {
                restCue("Descansa")
                state.copy(phase = IntervalPhase.REST, secondsLeft = preset.restSeconds)
            } else {
                cue("Siguiente ronda")
                state.copy(round = state.round + 1, secondsLeft = preset.workSeconds)
            }
        } else if (preset.cooldownSeconds > 0) {
            cue("Vuelta a la calma")
            state.copy(phase = IntervalPhase.COOLDOWN, secondsLeft = preset.cooldownSeconds)
        } else {
            finish(state)
        }
    }

    private fun finish(state: IntervalState): IntervalState {
        if (!sessionSaved) {
            sessionSaved = true
            cue("¡Entrenamiento terminado!", strong = true, sound = false)
            if (settings.soundEnabled && settings.achievementSound) {
                feedback.success(profile = settings.soundProfile, style = settings.soundStyle)
            }
            val record = SessionRecord(
                id = UUID.randomUUID().toString(),
                routineId = null,
                routineName = preset.name,
                startTime = System.currentTimeMillis() - state.elapsedSeconds * 1000L,
                durationSeconds = state.elapsedSeconds,
                calories = state.calories,
                exercisesCompleted = preset.rounds,
                totalExercises = preset.rounds,
                mode = SessionMode.INTERVALOS,
            )
            viewModelScope.launch {
                repository.update { it.copy(sessions = listOf(record) + it.sessions) }
            }
        }
        return state.copy(phase = IntervalPhase.FINISHED, isPaused = true)
    }

    fun skip() {
        val current = _state.value
        _state.value = when (current.phase) {
            IntervalPhase.WARMUP -> current.copy(phase = IntervalPhase.WORK, round = 1, secondsLeft = preset.workSeconds)
            IntervalPhase.WORK -> endWork(current)
            IntervalPhase.REST -> current.copy(
                phase = IntervalPhase.WORK,
                round = current.round + 1,
                secondsLeft = preset.workSeconds,
            )
            IntervalPhase.COOLDOWN -> finish(current)
            IntervalPhase.FINISHED -> current
        }
    }

    fun togglePause() {
        val current = _state.value
        _state.value = current.copy(isPaused = !current.isPaused)
        if (!current.isPaused) cue("Continuamos")
    }

    fun stop() {
        ticker?.cancel()
    }

    override fun onCleared() {
        stop()
        feedback.close()
        super.onCleared()
    }
}
