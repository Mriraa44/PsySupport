package com.example.psysupport.navigation

import com.example.psysupport.data.prefs.SettingsStore
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.psysupport.data.mood.MoodSlot
import com.example.psysupport.data.exercises.ExerciseStore
import com.example.psysupport.data.messages.MessageRepositories
import com.example.psysupport.data.notes.NoteStore
import com.example.psysupport.reminders.ReminderScheduler
import com.example.psysupport.data.mood.MoodStore
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.psysupport.ui.screens.breathing.BreathingScreen
import com.example.psysupport.ui.screens.emergency.EmergencyScreen
import com.example.psysupport.ui.screens.emergency.SupportScreen
import com.example.psysupport.ui.screens.exercises.AfterExerciseScreen
import com.example.psysupport.ui.screens.exercises.ExerciseResultScreen
import com.example.psysupport.ui.screens.exercises.ExerciseRunScreen
import com.example.psysupport.ui.screens.exercises.ExercisesScreen
import com.example.psysupport.ui.screens.exercises.SkipScreen
import com.example.psysupport.ui.screens.login.LoginScreen
import com.example.psysupport.ui.screens.messages.MessagesScreen
import com.example.psysupport.ui.screens.mood.MoodCheckinScreen
import com.example.psysupport.ui.screens.mood.MoodHistoryScreen
import com.example.psysupport.ui.screens.notes.NotesScreen
import com.example.psysupport.ui.screens.onboarding.OnboardingScreen
import com.example.psysupport.ui.screens.profile.NotificationsScreen
import com.example.psysupport.ui.screens.profile.ProfileScreen
import com.example.psysupport.ui.screens.today.TodayScreen

/** Переход на раздел нижней панели (с сохранением состояния разделов). */
fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.TODAY) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = remember { SettingsStore(context) }
    // читаем один раз при запуске, чтобы граф не перестраивался во время входа и выхода
    val start = remember { if (settings.isLoggedIn) Routes.TODAY else Routes.ONBOARDING }
    val openSupport: () -> Unit = {
        navController.navigate(Routes.SUPPORT) { launchSingleTop = true }
    }

    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinish = {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            })
        }
        composable(Routes.LOGIN) {
            LoginScreen(onLogin = {
                settings.isLoggedIn = true
                ReminderScheduler.rescheduleAll(context)
                navController.navigate(Routes.TODAY) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            })
        }

        // ----- разделы нижней панели -----
        composable(Routes.TODAY) {
            TodayScreen(
                onOpenMoodCheckin = { slot, score ->
                    navController.navigate(Routes.moodCheckin(slot, score))
                },
                onOpenExercises = { navController.navigateToTab(Routes.EXERCISES) },
                onOpenMessages = { navController.navigateToTab(Routes.MESSAGES) }
            )
        }
        composable(Routes.EXERCISES) {
            ExercisesScreen(
                onOpenBreathing = { navController.navigate(Routes.BREATHING) },
                onOpenExercise = { id -> navController.navigate(Routes.exerciseRun(id)) },
                onOpenRun = { runId -> navController.navigate(Routes.exerciseResult(runId)) },
                onRateRun = { runId -> navController.navigate(Routes.afterExercise(runId)) }
            )
        }
        composable(Routes.MOOD_HISTORY) {
            MoodHistoryScreen(
                onAddMood = { navController.navigate(Routes.moodCheckin()) },
                onOpenNotes = { navController.navigate(Routes.NOTES) }
            )
        }
        composable(Routes.MESSAGES) {
            MessagesScreen(
                onOpenHelp = { navController.navigate(Routes.EMERGENCY) { launchSingleTop = true } },
                onTrigger = openSupport
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                onOpenNotes = { navController.navigate(Routes.NOTES) },
                onOpenHelp = { navController.navigate(Routes.EMERGENCY) { launchSingleTop = true } },
                onLogout = {
                    // по постановке локальные данные очищаются при выходе из аккаунта
                    MoodStore(context).clear()
                    ExerciseStore(context).clear()
                    NoteStore(context).clear()
                    MessageRepositories.create(context).clear()
                    ReminderScheduler.cancelAll(context)
                    // TODO: очистить остальные локальные данные (настройки)
                    settings.isLoggedIn = false
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.TODAY) { inclusive = true }
                    }
                }
            )
        }

        // ----- вложенные экраны -----
        composable(
            route = Routes.EXERCISE_RESULT_PATTERN,
            arguments = listOf(navArgument("run") { type = NavType.LongType; defaultValue = 0L })
        ) { entry ->
            ExerciseResultScreen(
                runId = entry.arguments?.getLong("run") ?: 0L,
                onClose = { navController.popBackStack() },
                onOpenHelp = { navController.navigate(Routes.EMERGENCY) { launchSingleTop = true } }
            )
        }
        composable(
            route = Routes.SKIP_PATTERN,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { entry ->
            SkipScreen(
                onTrigger = openSupport,
                exerciseId = entry.arguments?.getString("id").orEmpty(),
                // после сохранения возвращаемся в список упражнений, минуя экран знакомства
                onDone = { navController.popBackStack(Routes.EXERCISES, inclusive = false) }
            )
        }
        composable(
            route = Routes.MOOD_CHECKIN_PATTERN,
            arguments = listOf(
                navArgument("slot") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("score") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { entry ->
            val slot = entry.arguments?.getString("slot")
                ?.let { name -> MoodSlot.values().firstOrNull { it.name == name } }
            val score = entry.arguments?.getInt("score") ?: 0
            MoodCheckinScreen(
                onTrigger = openSupport,
                slot = slot,
                initialScore = score.takeIf { it in 1..5 },
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.AFTER_EXERCISE_PATTERN,
            arguments = listOf(navArgument("run") { type = NavType.LongType; defaultValue = 0L })
        ) { entry ->
            AfterExerciseScreen(
                onTrigger = openSupport,
                runId = entry.arguments?.getLong("run") ?: 0L,
                onDone = { navController.popBackStack(Routes.EXERCISES, inclusive = false) }
            )
        }
        composable(Routes.NOTES) {
            NotesScreen(onTrigger = openSupport)
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen()
        }

        // ----- полноэкранные -----
        composable(
            route = Routes.EXERCISE_RUN_PATTERN,
            arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            ExerciseRunScreen(
                onTrigger = openSupport,
                exerciseId = id,
                onExit = { navController.popBackStack() },
                onSkip = { navController.navigate(Routes.skip(id)) },
                onFinished = { runId ->
                    // обратно в упражнение вернуться нельзя: оно уже сохранено
                    navController.navigate(Routes.afterExercise(runId)) {
                        popUpTo(Routes.EXERCISE_RUN_PATTERN) { inclusive = true }
                    }
                },
                onOpenHelp = { navController.navigate(Routes.EMERGENCY) { launchSingleTop = true } }
            )
        }
        composable(Routes.BREATHING) {
            BreathingScreen(onClose = { navController.popBackStack() })
        }
        composable(Routes.EMERGENCY) {
            EmergencyScreen(
                onClose = { navController.popBackStack() },
                onContactSpecialist = {
                    navController.popBackStack()
                    navController.navigateToTab(Routes.MESSAGES)
                },
                onOpenBreathing = { navController.navigate(Routes.BREATHING) }
            )
        }
        composable(Routes.SUPPORT) {
            SupportScreen(
                onContactSpecialist = {
                    navController.popBackStack()
                    navController.navigateToTab(Routes.MESSAGES)
                },
                onOpenBreathing = { navController.navigate(Routes.BREATHING) },
                onClose = { navController.popBackStack() }
            )
        }
    }
}
