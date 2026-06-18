package com.todoo.app.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

private const val PREFS_NAME = "todoo_prefs"
private const val KEY_CHILD_LOCK = "child_lock"

private fun readChildLock(context: Context): Boolean {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_CHILD_LOCK, false)
}

private fun writeChildLock(context: Context, locked: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_CHILD_LOCK, locked)
        .apply()
}

@Composable
fun rememberChildLock(): ChildLockState {
    val context = LocalContext.current
    var isLocked by remember { mutableStateOf(readChildLock(context)) }

    return ChildLockState(
        isLocked = isLocked,
        toggle = {
            isLocked = !isLocked
            writeChildLock(context, isLocked)
        },
    )
}

class ChildLockState(
    val isLocked: Boolean,
    val toggle: () -> Unit,
)
