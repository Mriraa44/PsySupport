package com.example.psysupport.ui

import com.example.psysupport.ui.theme.SupportBg
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.psysupport.navigation.AppNavGraph
import com.example.psysupport.navigation.Routes
import com.example.psysupport.navigation.navigateToTab
import com.example.psysupport.ui.components.AppBottomBar
import com.example.psysupport.ui.components.AppTopBar
import com.example.psysupport.ui.theme.BreathingBg
import com.example.psysupport.ui.theme.CrisisBg

/**
 * Корень приложения: общий Scaffold с верхней панелью (кнопка «Помощь»)
 * и нижней панелью (5 разделов). Внутри — граф навигации.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    // у экранов с необязательными аргументами в route есть «?...», отрезаем его
    val route = backStackEntry?.destination?.route?.substringBefore('?')
    // пока открыта клавиатура (например, в переписке), нижняя панель не мешает полю ввода
    val imeVisible = WindowInsets.isImeVisible

    Scaffold(
        // на экране экстренной помощи фон тёплый, как в макете
        containerColor = when (route) {
            Routes.EMERGENCY -> CrisisBg
            Routes.BREATHING -> BreathingBg
            Routes.SUPPORT -> SupportBg
            else -> MaterialTheme.colorScheme.background
        },
        topBar = {
            if (route !in Routes.withoutTopBar) {
                AppTopBar(
                    title = Routes.titleOf(route),
                    showBack = route in Routes.withBackArrow,
                    onBack = { navController.popBackStack() },
                    onHelp = {
                        navController.navigate(Routes.EMERGENCY) { launchSingleTop = true }
                    }
                )
            }
        },
        bottomBar = {
            if (route in Routes.withBottomBar && !imeVisible) {
                AppBottomBar(
                    currentRoute = route,
                    onTabClick = { tab -> navController.navigateToTab(tab.route) }
                )
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
