package com.example.psysupport

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.psysupport.reminders.ReminderNotifier
import com.example.psysupport.reminders.ReminderScheduler
import com.example.psysupport.ui.AppRoot
import com.example.psysupport.ui.theme.PsySupportTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Тема у нас всегда светлая, поэтому иконки в статус-баре делаем тёмными
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        // канал уведомлений и будильники напоминаний (на случай, если настройки менялись или телефон перезагружали)
        ReminderNotifier.ensureChannel(this)
        ReminderScheduler.rescheduleAll(this)
        setContent {
            PsySupportTheme {
                AppRoot()
            }
        }
    }
}
