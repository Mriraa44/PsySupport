package com.example.psysupport.ui.screens.login

import androidx.compose.runtime.Composable
import com.example.psysupport.ui.components.PlaceholderAction
import com.example.psysupport.ui.components.PlaceholderScreen

/** Вход по трём контрольным вопросам. */
@Composable
fun LoginScreen(onLogin: () -> Unit) {
    PlaceholderScreen(
        title = "Вход",
        description = "Три контрольных вопроса. Пока сервера нет — проверка по тестовым ответам.",
        actions = listOf(PlaceholderAction("Войти", onLogin))
    )
}
