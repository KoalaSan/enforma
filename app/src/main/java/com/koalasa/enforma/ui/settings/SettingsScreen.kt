package com.koalasa.enforma.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.ScreenLockRotation
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.koalasa.enforma.MainViewModel
import com.koalasa.enforma.Routes
import com.koalasa.enforma.data.AccentColor
import com.koalasa.enforma.data.CalendarView
import com.koalasa.enforma.data.dayNames
import com.koalasa.enforma.data.SessionRecord
import com.koalasa.enforma.data.Sex
import com.koalasa.enforma.data.SoundProfile
import com.koalasa.enforma.data.SoundStyle
import com.koalasa.enforma.data.StartScreen
import com.koalasa.enforma.data.ThemeMode
import com.koalasa.enforma.data.label
import com.koalasa.enforma.data.Units
import com.koalasa.enforma.data.WeekStart
import com.koalasa.enforma.ui.components.ConfirmDialog
import com.koalasa.enforma.ui.components.SectionTitle
import com.koalasa.enforma.ui.components.SliderRow
import com.koalasa.enforma.ui.components.SwitchRow
import com.koalasa.enforma.ui.theme.accentName
import com.koalasa.enforma.ui.theme.accentSeed
import com.koalasa.enforma.util.FeedbackManager
import com.koalasa.enforma.util.ReminderScheduler
import com.koalasa.enforma.util.SpotifyManager
import com.koalasa.enforma.util.formatLength
import com.koalasa.enforma.util.formatWeight
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController, viewModel: MainViewModel) {
    val appData by viewModel.appData.collectAsState()
    val allRoutines by viewModel.allRoutines.collectAsState()
    val settings = appData.settings
    val archivedRoutines = appData.archivedRoutineIds.mapNotNull { id ->
        allRoutines.find { it.id == id }
    }
    val context = LocalContext.current
    val feedback = remember { FeedbackManager(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { feedback.close() }
    }
    var showTimePicker by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var spotifyStatus by remember { mutableStateOf("") }

    val timePickerState = rememberTimePickerState(
        initialHour = settings.reminderHour,
        initialMinute = settings.reminderMinute,
        is24Hour = true,
    )

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.refreshReminders()
        } else {
            toastMessage = "Activa las notificaciones desde los ajustes del sistema"
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            writeBackup(context, uri, viewModel.exportData())
            toastMessage = "Copia de seguridad exportada"
        }
    }
    val exportPrettyLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            writeBackup(context, uri, viewModel.exportData(pretty = true))
            toastMessage = "Copia legible exportada"
        }
    }
    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            writeBackup(context, uri, sessionsCsv(appData.sessions))
            toastMessage = "Sesiones exportadas en CSV"
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (raw != null) {
                viewModel.importData(raw) { ok ->
                    toastMessage = if (ok) "Datos restaurados correctamente" else "El archivo no es válido"
                }
            }
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            toastMessage = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Ajustes", fontWeight = FontWeight.Bold) })
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {

            SectionTitle("Tutorial y acceso rápido", modifier = Modifier.padding(top = 16.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { navController.navigate(Routes.TUTORIAL) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Ver tutorial", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { navController.navigate(Routes.CALENDAR) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Abrir calendario", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { navController.navigate(Routes.TEMPLATES) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Plantillas", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    TextButton(
                        onClick = {
                            viewModel.reopenTutorial()
                            navController.navigate(Routes.TUTORIAL)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text("Ver tutorial otra vez")
                    }
                    SwitchRow(
                        title = "Tutorial activo",
                        subtitle = "Muestra las guías de la app",
                        checked = settings.tutorialEnabled,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(tutorialEnabled = enabled) } },
                    )
                    SwitchRow(
                        title = "Funciones próximamente",
                        subtitle = "Recibe avisos de las novedades que vayamos añadiendo",
                        checked = settings.betaUpdates,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(betaUpdates = enabled) } },
                    )
                    OutlinedButton(
                        onClick = { viewModel.requestReleaseNotes() },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Ver novedades de la aplicación")
                    }
                }
            }

            SectionTitle("Apariencia", modifier = Modifier.padding(top = 16.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tema", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.updateSettings { it.copy(themeMode = mode) } },
                                label = {
                                    Text(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> "Sistema"
                                            ThemeMode.LIGHT -> "Claro"
                                            ThemeMode.DARK -> "Oscuro"
                                        },
                                    )
                                },
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SwitchRow(
                            title = "Colores del sistema",
                            subtitle = "Usa la paleta de Android 12+",
                            checked = settings.dynamicColor,
                            onCheckedChange = { viewModel.updateSettings { s -> s.copy(dynamicColor = it) } },
                        )
                    }
                    Text("Color de acento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                        AccentColor.entries.forEach { accent ->
                            val selected = settings.accentColor == accent && !settings.dynamicColor
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                                viewModel.updateSettings { it.copy(accentColor = accent, dynamicColor = false) }
                            }) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(accentSeed(accent), CircleShape)
                                        .then(
                                            if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            else Modifier,
                                        ),
                                )
                                Text(accentName(accent), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text("Pantalla al iniciar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StartScreen.entries.forEach { screen ->
                            FilterChip(
                                selected = settings.startScreen == screen,
                                onClick = { viewModel.updateSettings { it.copy(startScreen = screen) } },
                                label = { Text(screen.label()) },
                            )
                        }
                    }
                }
            }

            SectionTitle("Entrenamiento", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    SliderRow(
                        title = "Descanso entre series",
                        valueText = "${settings.defaultRestSeconds} s",
                        value = settings.defaultRestSeconds.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(defaultRestSeconds = v.toInt()) } },
                        valueRange = 15f..180f,
                        steps = 10,
                    )
                    SliderRow(
                        title = "Cuenta atrás inicial",
                        valueText = "${settings.countdownSeconds} s",
                        value = settings.countdownSeconds.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(countdownSeconds = v.toInt()) } },
                        valueRange = 0f..10f,
                        steps = 9,
                    )
                    SliderRow(
                        title = "Descanso largo cada N series",
                        valueText = if (settings.longRestEverySets == 0) "Desactivado" else "${settings.longRestEverySets}",
                        value = settings.longRestEverySets.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(longRestEverySets = v.toInt()) } },
                        valueRange = 0f..8f,
                        steps = 7,
                    )
                    SliderRow(
                        title = "Duración descanso largo",
                        valueText = "${settings.longRestSeconds} s",
                        value = settings.longRestSeconds.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(longRestSeconds = v.toInt()) } },
                        valueRange = 30f..300f,
                        steps = 9,
                    )
                    SliderRow(
                        title = "Ampliar descanso",
                        valueText = "${settings.restExtendSeconds} s",
                        value = settings.restExtendSeconds.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(restExtendSeconds = v.toInt()) } },
                        valueRange = 5f..60f,
                        steps = 11,
                    )
                    SliderRow(
                        title = "Recordatorio de hidratación",
                        valueText = if (settings.hydrationReminderMinutes == 0) "Desactivado" else "${settings.hydrationReminderMinutes} min",
                        value = settings.hydrationReminderMinutes.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(hydrationReminderMinutes = v.toInt()) } },
                        valueRange = 0f..60f,
                        steps = 12,
                    )
                    SliderRow(
                        title = "Objetivo semanal de entrenamiento",
                        valueText = "${settings.weeklyMinutesGoal} min",
                        value = settings.weeklyMinutesGoal.toFloat(),
                        onValueChange = { v -> viewModel.updateSettings { it.copy(weeklyMinutesGoal = v.toInt()) } },
                        valueRange = 30f..600f,
                        steps = 19,
                    )
                    SwitchRow(
                        title = "Inicio automático",
                        subtitle = "Empieza la siguiente serie sin pulsar nada",
                        checked = settings.autoStartNext,
                        onCheckedChange = { enabled -> viewModel.updateSettings { s -> s.copy(autoStartNext = enabled) } },
                    )
                    SwitchRow(
                        title = "Mantener pantalla encendida",
                        checked = settings.keepScreenOn,
                        onCheckedChange = { viewModel.updateSettings { s -> s.copy(keepScreenOn = it) } },
                    )
                    SwitchRow(
                        title = "Modo pantalla completa",
                        checked = settings.immersivePlayer,
                        onCheckedChange = { viewModel.updateSettings { s -> s.copy(immersivePlayer = it) } },
                    )
                }
            }

            SectionTitle("Sonidos", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    SwitchRow(
                        title = "Sonidos",
                        subtitle = "Pitidos al cambiar de fase",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        checked = settings.soundEnabled,
                        onCheckedChange = { viewModel.updateSettings { s -> s.copy(soundEnabled = it) } },
                    )
                    SwitchRow(
                        title = "Vibración",
                        icon = Icons.Filled.Vibration,
                        checked = settings.vibrationEnabled,
                        onCheckedChange = { viewModel.updateSettings { s -> s.copy(vibrationEnabled = it) } },
                    )
                    SwitchRow(
                        title = "Indicaciones de voz",
                        subtitle = "Anuncia el ejercicio y el descanso (requiere datos de voz en español)",
                        icon = Icons.Filled.RecordVoiceOver,
                        checked = settings.voiceEnabled,
                        onCheckedChange = { viewModel.updateSettings { s -> s.copy(voiceEnabled = it) } },
                    )
                    Text("Perfil de sonido", modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                        SoundProfile.entries.forEach { profile ->
                            FilterChip(
                                selected = settings.soundProfile == profile,
                                onClick = { viewModel.updateSettings { it.copy(soundProfile = profile) } },
                                label = {
                                    Text(
                                        when (profile) {
                                            SoundProfile.SUAVE -> "Suave"
                                            SoundProfile.NORMAL -> "Normal"
                                            SoundProfile.INTENSO -> "Intenso"
                                        },
                                    )
                                },
                            )
                        }
                    }
                    Text("Estilo de sonido", modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                        SoundStyle.entries.forEach { style ->
                            FilterChip(
                                selected = settings.soundStyle == style,
                                onClick = { viewModel.updateSettings { it.copy(soundStyle = style) } },
                                label = { Text(style.label()) },
                            )
                        }
                    }
                    SwitchRow(
                        title = "Sonido de logro",
                        subtitle = "Aviso al completar un entrenamiento",
                        checked = settings.achievementSound,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(achievementSound = enabled) } },
                    )
                    SwitchRow(
                        title = "Aviso de descanso",
                        subtitle = "Suena al empezar el descanso",
                        checked = settings.restChime,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(restChime = enabled) } },
                    )
                    SwitchRow(
                        title = "Pitidos de cuenta atrás",
                        subtitle = "Cuenta atrás y últimos segundos del descanso",
                        checked = settings.countdownSound,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(countdownSound = enabled) } },
                    )
                    TextButton(
                        onClick = {
                            feedback.success(profile = settings.soundProfile, style = settings.soundStyle)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text("Probar sonido de logro")
                    }
                    TextButton(
                        onClick = {
                            feedback.cue(
                                text = "Aviso de prueba de EnForma",
                                sound = true,
                                vibration = true,
                                voice = true,
                                strong = true,
                                profile = settings.soundProfile,
                                style = settings.soundStyle,
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text("Probar sonido, vibración y voz")
                    }
                }
            }

            SectionTitle("Spotify", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    SwitchRow(
                        title = "Integración con Spotify",
                        subtitle = "Permite abrir Spotify desde la app",
                        checked = settings.spotifyEnabled,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(spotifyEnabled = enabled) } },
                    )
                    SwitchRow(
                        title = "Abrir al entrenar",
                        subtitle = "Abre tu búsqueda o enlace al empezar una sesión",
                        checked = settings.spotifyAutoOpen,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(spotifyAutoOpen = enabled) } },
                    )
                    OutlinedTextField(
                        value = settings.spotifyPlaylist,
                        onValueChange = { value -> viewModel.updateSettings { it.copy(spotifyPlaylist = value) } },
                        label = { Text("Búsqueda, lista o enlace de Spotify") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                    Text(
                        "Puedes poner una búsqueda, un URI spotify: o un enlace de open.spotify.com.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 22.dp),
                    )
                    TextButton(
                        onClick = {
                            spotifyStatus = if (!SpotifyManager.isInstalled(context)) {
                                "Spotify no está instalado en este dispositivo"
                            } else if (SpotifyManager.open(context, settings.spotifyPlaylist)) {
                                "Conexión con Spotify correcta"
                            } else {
                                "No se pudo abrir Spotify"
                            }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text("Probar conexión")
                    }
                    if (spotifyStatus.isNotBlank()) {
                        Text(
                            spotifyStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            SectionTitle("Accesibilidad", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    SliderRow(
                        title = "Tamaño de texto",
                        valueText = "${(settings.fontSizeScale * 100).toInt()}%",
                        value = settings.fontSizeScale,
                        onValueChange = { v -> viewModel.updateSettings { it.copy(fontSizeScale = v) } },
                        valueRange = 0.8f..1.4f,
                        steps = 6,
                    )
                    SwitchRow(
                        title = "Reducir movimiento",
                        subtitle = "Menos animaciones",
                        checked = settings.reduceMotion,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(reduceMotion = enabled) } },
                    )
                    SwitchRow(
                        title = "Alto contraste",
                        subtitle = "Mejora la legibilidad",
                        checked = settings.highContrast,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(highContrast = enabled) } },
                    )
                    SwitchRow(
                        title = "Botones grandes",
                        checked = settings.largeButtons,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(largeButtons = enabled) } },
                    )
                    SwitchRow(
                        title = "Modo una mano",
                        subtitle = "Controles al alcance del pulgar",
                        checked = settings.oneHandMode,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(oneHandMode = enabled) } },
                    )
                }
            }

            SectionTitle("Perfil", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    Card(
                        onClick = { showProfile = true },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Datos corporales", fontWeight = FontWeight.Bold)
                            Text(
                                "${formatWeight(settings.weightKg, settings.units)} · ${formatLength(settings.heightCm, settings.units)} · ${settings.age} años",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        FilterChip(
                            selected = settings.units == Units.METRICO,
                            onClick = { viewModel.updateSettings { it.copy(units = Units.METRICO) } },
                            label = { Text("Métrico") },
                        )
                        FilterChip(
                            selected = settings.units == Units.IMPERIAL,
                            onClick = { viewModel.updateSettings { it.copy(units = Units.IMPERIAL) } },
                            label = { Text("Imperial") },
                        )
                    }
                }
            }

            SectionTitle("Recordatorios", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column {
                    SwitchRow(
                        title = "Aviso diario",
                        subtitle = "Recibe una notificación para entrenar",
                        icon = Icons.Filled.Notifications,
                        checked = settings.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.updateSettings { it.copy(remindersEnabled = enabled) }
                        },
                    )
                    TextButton(onClick = { showTimePicker = true }, modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("Hora: %02d:%02d".format(settings.reminderHour, settings.reminderMinute))
                    }
                    Text("Días", modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                        dayNames.forEachIndexed { index, name ->
                            val selected = index in settings.reminderDays
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    viewModel.updateSettings { s ->
                                        s.copy(reminderDays = if (selected) s.reminderDays - index else (s.reminderDays + index).sorted())
                                    }
                                },
                                label = { Text(name) },
                            )
                        }
                    }
                    Text("Inicio de semana", modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                        WeekStart.entries.forEach { start ->
                            FilterChip(
                                selected = settings.weekStart == start,
                                onClick = { viewModel.updateSettings { it.copy(weekStart = start) } },
                                label = {
                                    Text(
                                        when (start) {
                                            WeekStart.LUNES -> "Lunes"
                                            WeekStart.DOMINGO -> "Domingo"
                                        },
                                    )
                                },
                            )
                        }
                    }
                    Text("Vista de calendario", modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 20.dp)) {
                        CalendarView.entries.forEach { view ->
                            FilterChip(
                                selected = settings.calendarView == view,
                                onClick = { viewModel.updateSettings { it.copy(calendarView = view) } },
                                label = {
                                    Text(
                                        when (view) {
                                            CalendarView.MES -> "Mes"
                                            CalendarView.SEMANA -> "Semana"
                                        },
                                    )
                                },
                            )
                        }
                    }
                    TextButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            })
                        } else {
                            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            })
                        }
                    }, modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text("Ajustes de notificaciones del sistema")
                    }
                    TextButton(
                        onClick = {
                            ReminderScheduler.showTest(context)
                            toastMessage = "Notificación de prueba enviada"
                        },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    ) {
                        Text("Probar notificación")
                    }
                    TextButton(
                        onClick = {
                            ReminderScheduler.showHydrationTest(context)
                            toastMessage = "Aviso de hidratación de prueba enviado"
                        },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    ) {
                        Text("Probar aviso de hidratación")
                    }
                }
            }

            SectionTitle("Datos", modifier = Modifier.padding(top = 14.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { exportLauncher.launch("enforma_backup.json") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Text("  Exportar copia de seguridad")
                    }
                    OutlinedButton(onClick = { exportPrettyLauncher.launch("enforma_backup_legible.json") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Text("  Exportar JSON legible")
                    }
                    OutlinedButton(onClick = { exportCsvLauncher.launch("enforma_sesiones.csv") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Text("  Exportar sesiones CSV")
                    }
                    OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.FileUpload, contentDescription = null)
                        Text("  Importar copia de seguridad")
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Papelera", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Rutinas: ${appData.recentlyDeletedRoutines.size} · Plantillas: ${appData.recentlyDeletedTemplates.size} · Ejercicios: ${appData.recentlyDeletedExercises.size} · Archivadas: ${appData.archivedRoutineIds.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (archivedRoutines.isNotEmpty()) {
                                Text(
                                    "Rutinas archivadas",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 6.dp),
                                )
                                archivedRoutines.forEach { routine ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            routine.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TextButton(onClick = { viewModel.restoreRoutine(routine.id) }) {
                                            Text("Restaurar")
                                        }
                                    }
                                }
                            }
                            appData.recentlyDeletedRoutines.forEach { routine ->
                                TextButton(onClick = { viewModel.restoreRoutine(routine.id) }) {
                                    Text("Restaurar rutina borrada: ${routine.name}")
                                }
                            }
                            appData.recentlyDeletedTemplates.forEach { template ->
                                TextButton(onClick = { viewModel.restoreTemplate(template.id) }) {
                                    Text("Restaurar plantilla: ${template.name}")
                                }
                            }
                            appData.recentlyDeletedExercises.forEach { exercise ->
                                TextButton(onClick = { viewModel.restoreExercise(exercise.id) }) {
                                    Text("Restaurar ejercicio: ${exercise.name}")
                                }
                            }
                            OutlinedButton(onClick = { viewModel.emptyTrash() }, modifier = Modifier.fillMaxWidth()) {
                                Text("Vaciar papelera")
                            }
                        }
                    }
                    Button(
                        onClick = { showReset = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null)
                        Text("  Borrar todos los datos")
                    }
                }
            }

            Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("EnForma 1.0 · Entrenamiento en casa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Hora del recordatorio") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateSettings {
                        it.copy(reminderHour = timePickerState.hour, reminderMinute = timePickerState.minute)
                    }
                    showTimePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") } },
        )
    }
    if (showProfile) {
        ProfileDialog(
            settings = settings,
            onDismiss = { showProfile = false },
            onSave = { weight, height, age, sex ->
                viewModel.updateSettings { it.copy(weightKg = weight, heightCm = height, age = age, sex = sex) }
                showProfile = false
            },
        )
    }
    if (showReset) {
        ConfirmDialog(
            title = "Borrar todos los datos",
            message = "Se eliminarán rutinas personalizadas, sesiones, medidas, objetivos, hábitos, tutorial, papelera y ajustes. Esta acción no se puede deshacer.",
            confirmLabel = "Borrar todo",
            onConfirm = { viewModel.resetAll(); showReset = false },
            onDismiss = { showReset = false },
        )
    }
}

private fun writeBackup(context: Context, uri: Uri, content: String) {
    try {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
        }
    } catch (_: Exception) {
    }
}

private fun sessionsCsv(sessions: List<SessionRecord>): String = buildString {
    append("id,routineName,startTime,durationSeconds,calories,exercisesCompleted,totalExercises,mode,note\n")
    sessions.forEach { session ->
        listOf(
            session.id,
            session.routineName,
            session.startTime.toString(),
            session.durationSeconds.toString(),
            session.calories.toString(),
            session.exercisesCompleted.toString(),
            session.totalExercises.toString(),
            session.mode.name,
            session.note,
        ).joinToString(",") { field -> "\"${field.replace("\"", "\"\"")}\"" }
            .let { row -> append(row).append('\n') }
    }
}

@Composable
private fun ProfileDialog(
    settings: com.koalasa.enforma.data.AppSettings,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Int, Sex) -> Unit,
) {
    var weight by remember { mutableStateOf(settings.weightKg.toString()) }
    var height by remember { mutableStateOf(settings.heightCm.toString()) }
    var age by remember { mutableStateOf(settings.age.toString()) }
    var sex by remember { mutableStateOf(settings.sex) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Datos corporales") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Peso (kg)") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Altura (cm)") }, singleLine = true)
                androidx.compose.material3.OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Edad") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Sex.entries.forEach { option ->
                        FilterChip(
                            selected = sex == option,
                            onClick = { sex = option },
                            label = {
                                Text(
                                    when (option) {
                                        Sex.FEMENINO -> "Mujer"
                                        Sex.MASCULINO -> "Hombre"
                                        Sex.OTRO -> "Otro"
                                    },
                                )
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    weight.toDoubleOrNull()?.coerceIn(20.0, 300.0) ?: 70.0,
                    height.toDoubleOrNull()?.coerceIn(100.0, 230.0) ?: 170.0,
                    age.toIntOrNull()?.coerceIn(10, 100) ?: 30,
                    sex,
                )
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
