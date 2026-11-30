package com.koalasa.enforma

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.koalasa.enforma.data.StartScreen
import com.koalasa.enforma.ui.calendar.CalendarScreen
import com.koalasa.enforma.ui.exercises.ExerciseDetailScreen
import com.koalasa.enforma.ui.exercises.ExercisesScreen
import com.koalasa.enforma.ui.generator.GeneratorScreen
import com.koalasa.enforma.ui.home.HomeScreen
import com.koalasa.enforma.ui.profile.ProfileScreen
import com.koalasa.enforma.ui.player.IntervalSetupScreen
import com.koalasa.enforma.ui.player.IntervalTimerScreen
import com.koalasa.enforma.ui.player.WorkoutPlayerScreen
import com.koalasa.enforma.ui.progress.HistoryScreen
import com.koalasa.enforma.ui.progress.ProgressScreen
import com.koalasa.enforma.ui.routines.RoutineDetailScreen
import com.koalasa.enforma.ui.routines.RoutineEditorScreen
import com.koalasa.enforma.ui.routines.RoutinesScreen
import com.koalasa.enforma.ui.routines.TemplateDetailScreen
import com.koalasa.enforma.ui.routines.TemplateEditorScreen
import com.koalasa.enforma.ui.routines.TemplatesScreen
import com.koalasa.enforma.ui.settings.OnboardingScreen
import com.koalasa.enforma.ui.settings.ReleaseNotesDialog
import com.koalasa.enforma.ui.settings.SettingsScreen
import com.koalasa.enforma.ui.theme.EnFormaTheme
import com.koalasa.enforma.ui.theme.LocalLargeButtons
import com.koalasa.enforma.ui.train.TrainScreen
import com.koalasa.enforma.ui.tutorial.TutorialScreen
import com.koalasa.enforma.util.releaseNotes
import com.koalasa.enforma.util.unseenReleaseNotes

object Routes {
    const val ONBOARDING = "onboarding"
    const val TUTORIAL = "tutorial"
    const val HOME = "home"
    const val TRAIN = "train"
    const val ROUTINES = "routines"
    const val TEMPLATES = "templates"
    const val CALENDAR = "calendar"
    const val EXERCISES = "exercises"
    const val PROGRESS = "progress"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ROUTINE_DETAIL = "routine_detail/{routineId}"
    const val ROUTINE_EDITOR = "routine_editor/{routineId}"
    const val TEMPLATE_DETAIL = "template_detail/{templateId}"
    const val TEMPLATE_EDITOR = "template_editor/{templateId}"
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val PLAYER = "player/{routineId}"
    const val GENERATOR = "generator"
    const val INTERVALS = "intervals"
    const val INTERVAL_TIMER = "interval_timer/{presetId}"
    const val HISTORY = "history"

    fun routineDetail(id: String) = "routine_detail/$id"
    fun routineEditor(id: String) = "routine_editor/$id"
    fun templateDetail(id: String) = "template_detail/$id"
    fun templateEditor(id: String) = "template_editor/$id"
    fun exerciseDetail(id: String) = "exercise_detail/$id"
    fun player(id: String) = "player/$id"
    fun intervalTimer(id: String) = "interval_timer/$id"
}

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Inicio", Icons.Filled.Home),
    BottomItem(Routes.TRAIN, "Entrenar", Icons.Filled.FitnessCenter),
    BottomItem(Routes.CALENDAR, "Calendario", Icons.Filled.CalendarToday),
    BottomItem(Routes.STATS, "Estadísticas", Icons.AutoMirrored.Filled.ShowChart),
    BottomItem(Routes.PROFILE, "Perfil", Icons.Filled.Person),
)

@Composable
fun EnFormaApp(viewModel: MainViewModel = viewModel()) {
    val appData by viewModel.appData.collectAsState()
    val showReleaseNotes by viewModel.showReleaseNotes.collectAsState()
    val unseenNotes = unseenReleaseNotes(appData.lastSeenVersion)
    LaunchedEffect(appData.onboardingDone, appData.settings.tutorialEnabled, appData.tutorialDone, unseenNotes.size) {
        if (appData.onboardingDone &&
            (!appData.settings.tutorialEnabled || appData.tutorialDone) &&
            unseenNotes.isNotEmpty()
        ) {
            viewModel.markVersionSeen()
            viewModel.requestReleaseNotes()
        }
    }
    EnFormaTheme(settings = appData.settings) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route.orEmpty()
        val showBottomBar = currentRoute in bottomItems.map { it.route }
        val largeButtons = LocalLargeButtons.current
        val oneHandMode = appData.settings.oneHandMode
        val tutorialEnabled = appData.settings.tutorialEnabled
        val startRoute = when (appData.settings.startScreen) {
            StartScreen.INICIO -> Routes.HOME
            StartScreen.ENTRENAR -> Routes.TRAIN
            StartScreen.CALENDARIO -> Routes.CALENDAR
            StartScreen.ESTADISTICAS -> Routes.STATS
            StartScreen.PERFIL -> Routes.PROFILE
            StartScreen.RUTINAS -> Routes.ROUTINES
            StartScreen.PROGRESO -> Routes.PROGRESS
        }
        val motionDuration = if (appData.settings.reduceMotion) 1 else 220

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomItems.forEach { item ->
                            NavigationBarItem(
                                modifier = if (largeButtons) {
                                    Modifier.padding(vertical = 10.dp).heightIn(min = 72.dp)
                                } else Modifier,
                                selected = currentRoute == item.route,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(startRoute) { inclusive = false }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = if (oneHandMode) null else ({ Text(item.label) }),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = when {
                    !appData.onboardingDone -> Routes.ONBOARDING
                    tutorialEnabled && !appData.tutorialDone -> Routes.TUTORIAL
                    else -> startRoute
                },
                modifier = Modifier.padding(padding),
                enterTransition = {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(motionDuration))
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(motionDuration))
                },
                popEnterTransition = {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(motionDuration))
                },
                popExitTransition = {
                    slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(motionDuration))
                },
            ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        viewModel = viewModel,
                        onFinished = {
                            val next = if (!tutorialEnabled || appData.tutorialDone) startRoute else Routes.TUTORIAL
                            navController.navigate(next) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                    )
                }
                composable(Routes.TUTORIAL) {
                    TutorialScreen(
                        navController = navController,
                        viewModel = viewModel,
                        startRoute = startRoute,
                    )
                }
                composable(Routes.HOME) { HomeScreen(navController, viewModel) }
                composable(Routes.TRAIN) { TrainScreen(navController, viewModel) }
                composable(Routes.ROUTINES) { RoutinesScreen(navController, viewModel) }
                composable(Routes.TEMPLATES) { TemplatesScreen(navController, viewModel) }
                composable(Routes.CALENDAR) { CalendarScreen(navController, viewModel) }
                composable(Routes.EXERCISES) { ExercisesScreen(navController, viewModel) }
                composable(Routes.PROGRESS) { ProgressScreen(navController, viewModel) }
                composable(Routes.STATS) { ProgressScreen(navController, viewModel, title = "Estadísticas") }
                composable(Routes.PROFILE) { ProfileScreen(navController, viewModel) }
                composable(Routes.SETTINGS) { SettingsScreen(navController, viewModel) }
                composable(Routes.HISTORY) { HistoryScreen(navController, viewModel) }
                composable(
                    Routes.ROUTINE_DETAIL,
                    arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    RoutineDetailScreen(
                        navController = navController,
                        viewModel = viewModel,
                        routineId = backStackEntry.arguments?.getString("routineId").orEmpty(),
                    )
                }
                composable(
                    Routes.ROUTINE_EDITOR,
                    arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    RoutineEditorScreen(
                        navController = navController,
                        viewModel = viewModel,
                        routineId = backStackEntry.arguments?.getString("routineId").orEmpty(),
                    )
                }
                composable(
                    Routes.TEMPLATE_DETAIL,
                    arguments = listOf(navArgument("templateId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    TemplateDetailScreen(
                        navController = navController,
                        viewModel = viewModel,
                        templateId = backStackEntry.arguments?.getString("templateId").orEmpty(),
                    )
                }
                composable(
                    Routes.TEMPLATE_EDITOR,
                    arguments = listOf(navArgument("templateId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    TemplateEditorScreen(
                        navController = navController,
                        viewModel = viewModel,
                        templateId = backStackEntry.arguments?.getString("templateId").orEmpty(),
                    )
                }
                composable(
                    Routes.EXERCISE_DETAIL,
                    arguments = listOf(navArgument("exerciseId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    ExerciseDetailScreen(
                        navController = navController,
                        viewModel = viewModel,
                        exerciseId = backStackEntry.arguments?.getString("exerciseId").orEmpty(),
                    )
                }
                composable(
                    Routes.PLAYER,
                    arguments = listOf(navArgument("routineId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    WorkoutPlayerScreen(
                        navController = navController,
                        mainViewModel = viewModel,
                        routineId = backStackEntry.arguments?.getString("routineId").orEmpty(),
                    )
                }
                composable(Routes.GENERATOR) { GeneratorScreen(navController, viewModel) }
                composable(Routes.INTERVALS) { IntervalSetupScreen(navController, viewModel) }
                composable(
                    Routes.INTERVAL_TIMER,
                    arguments = listOf(navArgument("presetId") { type = NavType.StringType }),
                ) { backStackEntry ->
                    IntervalTimerScreen(
                        navController = navController,
                        mainViewModel = viewModel,
                        presetId = backStackEntry.arguments?.getString("presetId").orEmpty(),
                    )
                }
            }
        }
        if (showReleaseNotes) {
            ReleaseNotesDialog(
                notes = if (unseenNotes.isNotEmpty()) unseenNotes else releaseNotes,
                onDismiss = { viewModel.dismissReleaseNotes() },
            )
        }
    }
}
