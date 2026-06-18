package com.todoo.app.reminder

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object ReminderTimeCalculator {
    fun toReminderMillis(hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long {
        val now = ZonedDateTime.now(zone)
        var target = now
            .withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return target.toInstant().toEpochMilli()
    }

    fun defaultTime(): Pair<Int, Int> {
        val now = LocalTime.now()
        val minute = ((now.minute / 5) + 1) * 5
        return if (minute >= 60) {
            ((now.hour + 1) % 24) to 0
        } else {
            now.hour to minute
        }
    }

    fun formatReminderTime(
        reminderAt: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String {
        return Instant.ofEpochMilli(reminderAt)
            .atZone(zone)
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    }
}
