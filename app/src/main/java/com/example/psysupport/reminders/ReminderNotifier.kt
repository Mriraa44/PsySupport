package com.example.psysupport.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.psysupport.MainActivity

/** Показ уведомлений-напоминаний. Содержание на экране блокировки скрыто. */
object ReminderNotifier {

    private const val CHANNEL_ID = "reminders"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Напоминания", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Напоминания об отметках настроения и упражнениях" }
            )
        }
    }

    @SuppressLint("MissingPermission") // разрешение проверяем вручную ниже
    /** Возвращает true, если уведомление отправлено системе. */
    fun show(context: Context, kind: ReminderKind): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return false

        ensureChannel(context)
        val (title, text) = when (kind) {
            ReminderKind.EXERCISES -> "Время для упражнения" to "Загляни в раздел «Упражнения»."
            ReminderKind.MOOD_DAY -> "Дневная отметка" to "Как ты сейчас? Это займёт минуту."
            ReminderKind.MOOD_EVENING -> "Вечерняя отметка" to "Как прошёл день? Отметь настроение."
        }
        // системная иконка: адаптивную иконку приложения как маленькую для уведомления часть телефонов не показывает
        val icon = android.R.drawable.ic_popup_reminder

        val open = PendingIntent.getActivity(
            context,
            100 + kind.ordinal,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // на заблокированном экране виден только нейтральный текст
        val publicVersion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle("Напоминание")
            .build()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .build()

        NotificationManagerCompat.from(context).notify(1000 + kind.ordinal, notification)
        return true
    }
}
