package com.todoo.app.ui

import com.todoo.app.data.TodoEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class TodoDayGroup(
    val day: LocalDate,
    val label: String,
    val todos: List<TodoEntity>,
)

data class CombinedDaySection(
    val day: LocalDate,
    val label: String,
    val activeTodos: List<TodoEntity>,
    val doneTodos: List<TodoEntity>,
)

fun formatDayLabel(
    day: LocalDate,
    today: LocalDate,
    todayLabel: String,
    yesterdayLabel: String,
): String {
    return when (day) {
        today -> todayLabel
        today.minusDays(1) -> yesterdayLabel
        else -> day.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
}

fun groupTodosByDay(
    todos: List<TodoEntity>,
    dayTimestamp: (TodoEntity) -> Long,
    dayLabel: (LocalDate) -> String,
): List<TodoDayGroup> {
    val zone = ZoneId.systemDefault()
    return todos
        .groupBy { todo ->
            Instant.ofEpochMilli(dayTimestamp(todo)).atZone(zone).toLocalDate()
        }
        .entries
        .sortedByDescending { it.key }
        .map { (day, items) ->
            TodoDayGroup(
                day = day,
                label = dayLabel(day),
                todos = items.sortedByDescending { it.createdAt },
            )
        }
}

fun buildCombinedDaySections(
    activeTodos: List<TodoEntity>,
    doneTodos: List<TodoEntity>,
    dayLabel: (LocalDate) -> String,
): List<CombinedDaySection> {
    val zone = ZoneId.systemDefault()
    fun toDay(timestamp: Long): LocalDate {
        return Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
    }

    val activeByDay = activeTodos.groupBy { toDay(it.createdAt) }
    val doneByDay = doneTodos.groupBy { toDay(it.createdAt) }
    val allDays = (activeByDay.keys + doneByDay.keys).sortedDescending()

    return allDays.map { day ->
        CombinedDaySection(
            day = day,
            label = dayLabel(day),
            activeTodos = activeByDay[day].orEmpty().sortedByDescending { it.createdAt },
            doneTodos = doneByDay[day].orEmpty().sortedByDescending { it.createdAt },
        )
    }
}
