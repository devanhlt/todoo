package com.todoo.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.AlarmManagerCompat
import com.todoo.app.data.TodoEntity

object ReminderScheduler {
    private const val REQUEST_CODE_MASK = 100_000

    fun schedule(context: Context, todo: TodoEntity) {
        val reminderAt = todo.reminderAt ?: return
        if (reminderAt <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(context, todo.id, todo.title)
        AlarmManagerCompat.setExactAndAllowWhileIdle(
            alarmManager,
            AlarmManager.RTC_WAKEUP,
            reminderAt,
            pendingIntent,
        )
    }

    fun cancel(context: Context, todoId: Long, title: String = "") {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, todoId, title))
    }

    private fun pendingIntent(context: Context, todoId: Long, title: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TODO_ID, todoId)
            putExtra(ReminderReceiver.EXTRA_TITLE, title)
        }
        return PendingIntent.getBroadcast(
            context,
            (REQUEST_CODE_MASK + todoId).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
