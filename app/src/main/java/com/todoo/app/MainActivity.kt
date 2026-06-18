package com.todoo.app

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.todoo.app.data.TodoDatabase
import com.todoo.app.repository.TodoRepository
import com.todoo.app.ui.TodoScreen
import com.todoo.app.ui.TodoViewModel
import com.todoo.app.ui.theme.TodooTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        hideStatusBar()

        val repository = TodoRepository(
            applicationContext,
            TodoDatabase.getInstance(applicationContext).todoDao(),
        )
        val factory = TodoViewModel.Factory(repository)

        setContent {
            TodooTheme {
                val viewModel: TodoViewModel = viewModel(factory = factory)
                val activeTodos by viewModel.activeTodos.collectAsState()
                val doneTodos by viewModel.doneTodos.collectAsState()
                val pendingReminder by viewModel.pendingReminderTodo.collectAsState()

                TodoScreen(
                    activeTodos = activeTodos,
                    doneTodos = doneTodos,
                    pendingReminderTodo = pendingReminder,
                    onAddTodo = viewModel::addTodo,
                    onToggleTodo = viewModel::toggleTodo,
                    onUpdateTodo = viewModel::updateTodo,
                    onDeleteTodo = viewModel::deleteTodo,
                    onSetRepeat = viewModel::setRepeat,
                    onClearRepeat = viewModel::clearRepeat,
                    onConfirmReminder = viewModel::confirmReminder,
                    onSkipReminder = viewModel::skipReminder,
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideStatusBar()
        }
    }

    private fun hideStatusBar() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.statusBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
