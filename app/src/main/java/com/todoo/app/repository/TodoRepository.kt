package com.todoo.app.repository

import android.content.Context
import com.todoo.app.data.RepeatUnit
import com.todoo.app.data.TodoDao
import com.todoo.app.data.TodoEntity
import com.todoo.app.reminder.ReminderScheduler
import com.todoo.app.reminder.ReminderTimeCalculator
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TodoRepository(
    private val appContext: Context,
    private val dao: TodoDao,
) {
    private val context = appContext.applicationContext

    val activeTodos: Flow<List<TodoEntity>> = dao.observeActive()
    val doneTodos: Flow<List<TodoEntity>> = dao.observeDone()

    suspend fun addTodo(title: String): TodoEntity {
        val now = System.currentTimeMillis()
        val trimmed = title.trim()
        val id = dao.insert(
            TodoEntity(
                title = trimmed,
                createdAt = now,
                modifiedAt = now,
            ),
        )
        return TodoEntity(
            id = id,
            title = trimmed,
            createdAt = now,
            modifiedAt = now,
        )
    }

    suspend fun toggleTodo(todo: TodoEntity) {
        val isDone = !todo.isDone
        if (isDone) {
            ReminderScheduler.cancel(context, todo.id, todo.title)
        }
        val updated = todo.copy(
            isDone = isDone,
            reminderAt = if (isDone) null else todo.reminderAt,
            modifiedAt = System.currentTimeMillis(),
        )
        dao.update(updated)
        if (!isDone && updated.reminderAt != null) {
            ReminderScheduler.schedule(context, updated)
        }
    }

    suspend fun updateTitle(todo: TodoEntity, title: String) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        dao.update(
            todo.copy(
                title = trimmed,
                modifiedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun setReminder(todo: TodoEntity, hour: Int, minute: Int) {
        val reminderAt = ReminderTimeCalculator.toReminderMillis(hour, minute)
        val updated = todo.copy(
            reminderAt = reminderAt,
            modifiedAt = System.currentTimeMillis(),
        )
        dao.update(updated)
        ReminderScheduler.schedule(context, updated)
    }

    suspend fun setRepeat(todo: TodoEntity, interval: Int, unit: RepeatUnit) {
        val now = System.currentTimeMillis()
        dao.update(
            todo.copy(
                repeatInterval = interval,
                repeatUnit = unit.name,
                repeatConfiguredAt = now,
                lastRepeatedAt = null,
                modifiedAt = now,
            ),
        )
        processRepeats()
    }

    suspend fun clearRepeat(todo: TodoEntity) {
        dao.update(
            todo.copy(
                repeatInterval = null,
                repeatUnit = null,
                repeatConfiguredAt = null,
                lastRepeatedAt = null,
                modifiedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteTodo(id: Long) {
        ReminderScheduler.cancel(context, id)
        dao.deleteById(id)
    }

    suspend fun processRepeats() {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val templates = dao.getRepeatTemplates()

        for (template in templates) {
            var current = template
            val dueDates = dueRepeatDates(current, today, zone)
            for (dueDate in dueDates) {
                val now = System.currentTimeMillis()
                dao.insert(
                    TodoEntity(
                        title = current.title,
                        createdAt = now,
                        modifiedAt = now,
                    ),
                )
                val dueMillis = dueDate.atStartOfDay(zone).toInstant().toEpochMilli()
                current = current.copy(lastRepeatedAt = dueMillis)
                dao.update(current)
            }
        }
    }

    private fun dueRepeatDates(
        todo: TodoEntity,
        today: LocalDate,
        zone: ZoneId,
    ): List<LocalDate> {
        val interval = todo.repeatInterval ?: return emptyList()
        val unit = todo.repeatUnitEnum() ?: return emptyList()
        val configuredAt = todo.repeatConfiguredAt ?: return emptyList()

        val configuredDate = Instant.ofEpochMilli(configuredAt).atZone(zone).toLocalDate()
        if (today.isBefore(configuredDate)) return emptyList()

        val lastFiredDate = todo.lastRepeatedAt?.let {
            Instant.ofEpochMilli(it).atZone(zone).toLocalDate()
        }

        val dueDates = mutableListOf<LocalDate>()
        var index = 1L
        while (index <= 365) {
            val occurrenceDate = when (unit) {
                RepeatUnit.DAY -> configuredDate.plusDays(interval.toLong() * index)
                RepeatUnit.WEEK -> configuredDate.plusWeeks(interval.toLong() * index)
                RepeatUnit.MONTH -> configuredDate.plusMonths(interval.toLong() * index)
                RepeatUnit.YEAR -> configuredDate.plusYears(interval.toLong() * index)
            }
            if (occurrenceDate.isAfter(today)) break
            if (occurrenceDate.isAfter(configuredDate) &&
                (lastFiredDate == null || occurrenceDate.isAfter(lastFiredDate))
            ) {
                dueDates.add(occurrenceDate)
            }
            index++
        }
        return dueDates
    }
}
