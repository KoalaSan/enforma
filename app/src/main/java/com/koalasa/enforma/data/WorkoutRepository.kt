package com.koalasa.enforma.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "enforma_data")

private val APP_DATA_KEY = stringPreferencesKey("app_data_v1")

class WorkoutRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val prettyJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val appData: StateFlow<AppData> = context.dataStore.data
        .map { prefs -> decodeAppData(prefs[APP_DATA_KEY]) }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, AppData())

    suspend fun update(transform: (AppData) -> AppData) = withContext(Dispatchers.IO) {
        context.dataStore.edit { prefs ->
            val current = decodeAppData(prefs[APP_DATA_KEY])
            prefs[APP_DATA_KEY] = json.encodeToString(AppData.serializer(), sanitize(transform(current)))
        }
    }

    fun updateAsync(transform: (AppData) -> AppData) {
        scope.launch { update(transform) }
    }

    suspend fun replaceAll(data: AppData) = withContext(Dispatchers.IO) {
        context.dataStore.edit { prefs ->
            prefs[APP_DATA_KEY] = json.encodeToString(AppData.serializer(), sanitize(data))
        }
    }

    fun serialize(data: AppData, pretty: Boolean = false): String {
        val encoder = if (pretty) prettyJson else json
        return encoder.encodeToString(BackupData.serializer(), BackupData(data = data))
    }

    fun deserialize(raw: String): AppData? = runCatching {
        val backup = json.decodeFromString<BackupData>(raw)
        when {
            backup.version > CURRENT_SCHEMA_VERSION -> null
            else -> sanitize(backup.data)
        }
    }.getOrNull()

    private fun decodeAppData(raw: String?): AppData {
        if (raw.isNullOrBlank()) return AppData()
        return runCatching { sanitize(json.decodeFromString<AppData>(raw)) }.getOrDefault(AppData())
    }

    private fun sanitize(data: AppData): AppData {
        val equipment = normalizeHomeEquipment(data.settings.homeEquipment)
        return data.copy(
            settings = data.settings.copy(
                fontSizeScale = data.settings.fontSizeScale.coerceIn(0.8f, 1.4f),
                weeklyGoal = data.settings.weeklyGoal.coerceIn(1, 7),
                weeklyMinutesGoal = data.settings.weeklyMinutesGoal.coerceAtLeast(1),
                countdownSeconds = data.settings.countdownSeconds.coerceIn(0, 10),
                defaultRestSeconds = data.settings.defaultRestSeconds.coerceIn(15, 300),
                longRestSeconds = data.settings.longRestSeconds.coerceIn(30, 300),
                hydrationReminderMinutes = data.settings.hydrationReminderMinutes.coerceIn(0, 120),
                weightKg = if (data.settings.weightKg in 20.0..300.0) data.settings.weightKg else 70.0,
                heightCm = if (data.settings.heightCm in 100.0..250.0) data.settings.heightCm else 170.0,
                age = data.settings.age.coerceIn(10, 100),
                dailyCalorieGoal = data.settings.dailyCalorieGoal.coerceIn(800, 6000),
                homeEquipment = equipment,
            ),
            points = data.points.coerceAtLeast(0),
            pointEvents = data.pointEvents.take(100),
            restLog = data.restLog.take(500),
            setLogs = data.setLogs.take(5000),
            nutritionEntries = data.nutritionEntries.take(3000),
            challenges = data.challenges.take(100),
            progressPhotos = data.progressPhotos.filter { it.path.isNotBlank() }.take(200),
            sessions = data.sessions.sortedByDescending { it.startTime },
            lastSeenVersion = data.lastSeenVersion.ifBlank { "1.0" },
        )
    }

    private companion object {
        const val CURRENT_SCHEMA_VERSION = 6
    }
}
