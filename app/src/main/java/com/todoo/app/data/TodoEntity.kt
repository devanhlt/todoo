package com.todoo.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis(),
    val repeatInterval: Int? = null,
    val repeatUnit: String? = null,
    val repeatConfiguredAt: Long? = null,
    val lastRepeatedAt: Long? = null,
    val reminderAt: Long? = null,
) {
    fun repeatUnitEnum(): RepeatUnit? = RepeatUnit.fromStored(repeatUnit)

    fun hasRepeat(): Boolean = repeatInterval != null && repeatUnit != null
}
