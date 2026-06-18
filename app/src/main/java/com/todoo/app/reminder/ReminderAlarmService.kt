package com.todoo.app.reminder

import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import androidx.core.content.ContextCompat

class ReminderAlarmService : Service() {
    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAlarmPlayback()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val todoId = intent?.getLongExtra(ReminderReceiver.EXTRA_TODO_ID, -1L) ?: -1L
        val title = intent?.getStringExtra(ReminderReceiver.EXTRA_TITLE).orEmpty()
        if (todoId <= 0L || title.isBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        NotificationHelper.createChannel(this)
        startForeground(
            todoId.toInt(),
            NotificationHelper.buildForegroundReminder(this, todoId, title),
        )
        playAlarm()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopAlarmPlayback()
        super.onDestroy()
    }

    private fun playAlarm() {
        stopAlarmPlayback()
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return

        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            setDataSource(this@ReminderAlarmService, uri)
            isLooping = true
            prepare()
            start()
        }
    }

    private fun stopAlarmPlayback() {
        mediaPlayer?.run {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
    }

    companion object {
        const val ACTION_STOP = "com.todoo.app.reminder.STOP"

        fun start(context: Context, todoId: Long, title: String) {
            val intent = Intent(context, ReminderAlarmService::class.java).apply {
                putExtra(ReminderReceiver.EXTRA_TODO_ID, todoId)
                putExtra(ReminderReceiver.EXTRA_TITLE, title)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, ReminderAlarmService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
