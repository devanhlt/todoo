package com.todoo.app.data

enum class RepeatUnit {
    DAY,
    WEEK,
    MONTH,
    YEAR,
    ;

    companion object {
        fun fromStored(value: String?): RepeatUnit? {
            return value?.let { runCatching { valueOf(it) }.getOrNull() }
        }
    }
}
