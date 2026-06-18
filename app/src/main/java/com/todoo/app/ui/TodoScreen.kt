package com.todoo.app.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.todoo.app.R
import com.todoo.app.data.TodoEntity
import com.todoo.app.data.RepeatUnit
import com.todoo.app.reminder.ReminderTimeCalculator
import com.todoo.app.ui.theme.DoneOverlay
import com.todoo.app.ui.theme.MintPurple
import com.todoo.app.ui.theme.MintPurpleDark
import com.todoo.app.ui.theme.MintYellow
import com.todoo.app.ui.theme.SurfaceCream
import com.todoo.app.ui.theme.TextSecondary
import androidx.core.content.ContextCompat
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodoScreen(
    activeTodos: List<TodoEntity>,
    doneTodos: List<TodoEntity>,
    pendingReminderTodo: TodoEntity?,
    onAddTodo: (String) -> Unit,
    onToggleTodo: (TodoEntity) -> Unit,
    onUpdateTodo: (TodoEntity, String) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onSetRepeat: (TodoEntity, Int, RepeatUnit) -> Unit,
    onClearRepeat: (TodoEntity) -> Unit,
    onConfirmReminder: (Int, Int) -> Unit,
    onSkipReminder: () -> Unit,
) {
    val childLock = rememberChildLock()
    val voiceInput = rememberVoiceInput(
        onAddResult = onAddTodo,
        onEditResult = { todo, title -> onUpdateTodo(todo, title) },
    )

    var repeatDialogTodo by remember { mutableStateOf<TodoEntity?>(null) }

    LaunchedEffect(childLock.isLocked) {
        if (childLock.isLocked && voiceInput.isListening) {
            voiceInput.cancelListening()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCream),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AddTaskBar(
                isLocked = childLock.isLocked,
                isListening = !childLock.isLocked && voiceInput.isListening && voiceInput.target == VoiceTarget.Add,
                onStartVoiceAdd = voiceInput.startAdd,
                onStopListening = voiceInput.stopListening,
                onCancelListening = voiceInput.cancelListening,
            )

            val today = remember { LocalDate.now() }
            val todayLabel = stringResource(R.string.today)
            val yesterdayLabel = stringResource(R.string.yesterday)
            val todoTitle = stringResource(R.string.active_tasks)
            val doneTitle = stringResource(R.string.done_tasks)
            val daySections = remember(activeTodos, doneTodos, today, todayLabel, yesterdayLabel) {
                buildCombinedDaySections(activeTodos, doneTodos) { day ->
                    formatDayLabel(day, today, todayLabel, yesterdayLabel)
                }
            }

            ColumnHeadersRow(
                todoTitle = todoTitle,
                doneTitle = doneTitle,
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .height(0.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
            ) {
                daySections.forEach { section ->
                    stickyHeader(key = "day-${section.day}") {
                        DayHeader(label = section.label)
                    }
                    item(key = "section-${section.day}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 80.dp),
                        ) {
                            DayTodoColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MintYellow.copy(alpha = 0.25f)),
                                todos = section.activeTodos,
                                isLocked = childLock.isLocked,
                                showActions = true,
                                listeningEditId = (voiceInput.target as? VoiceTarget.Edit)?.todo?.id,
                                isListening = voiceInput.isListening,
                                onToggleTodo = onToggleTodo,
                                onStartEdit = voiceInput.startEdit,
                                onDeleteTodo = onDeleteTodo,
                                onConfigureRepeat = { repeatDialogTodo = it },
                                onStopListening = voiceInput.stopListening,
                                onCancelListening = voiceInput.cancelListening,
                            )
                            VerticalDivider(
                                thickness = 3.dp,
                                color = MintPurple.copy(alpha = 0.4f),
                            )
                            DayTodoColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(MintPurple.copy(alpha = 0.12f)),
                                todos = section.doneTodos,
                                isLocked = childLock.isLocked,
                                showActions = false,
                                listeningEditId = null,
                                isListening = false,
                                onToggleTodo = onToggleTodo,
                                onStartEdit = {},
                                onDeleteTodo = {},
                                onConfigureRepeat = {},
                                onStopListening = {},
                                onCancelListening = {},
                            )
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MintPurple.copy(alpha = 0.25f),
                        )
                    }
                }
            }
        }

        ChildLockButton(
            isLocked = childLock.isLocked,
            onToggle = childLock.toggle,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp),
        )

        repeatDialogTodo?.let { todo ->
            RepeatConfigDialog(
                todo = todo,
                onDismiss = { repeatDialogTodo = null },
                onSave = { interval, unit ->
                    onSetRepeat(todo, interval, unit)
                    repeatDialogTodo = null
                },
                onClear = {
                    onClearRepeat(todo)
                    repeatDialogTodo = null
                },
            )
        }

        pendingReminderTodo?.let { todo ->
            ReminderDialogWithPermission(
                todo = todo,
                onDismiss = onSkipReminder,
                onConfirm = onConfirmReminder,
            )
        }
    }
}

@Composable
private fun ReminderDialogWithPermission(
    todo: TodoEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    LaunchedEffect(todo.id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    ReminderTimeDialog(
        todo = todo,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@Composable
private fun ColumnHeadersRow(
    todoTitle: String,
    doneTitle: String,
) {
    Column(
        modifier = Modifier
            .height(60.dp)
            .fillMaxWidth()
            .background(SurfaceCream),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = todoTitle,
                modifier = Modifier
                    .weight(1f)
                    .background(MintYellow.copy(alpha = 0.25f))
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = doneTitle,
                modifier = Modifier
                    .weight(1f)
                    .background(MintPurple.copy(alpha = 0.12f))
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        HorizontalDivider(color = MintPurple.copy(alpha = 0.25f))
    }
}

@Composable
private fun DayTodoColumn(
    modifier: Modifier,
    todos: List<TodoEntity>,
    isLocked: Boolean,
    showActions: Boolean,
    listeningEditId: Long?,
    isListening: Boolean,
    onToggleTodo: (TodoEntity) -> Unit,
    onStartEdit: (TodoEntity) -> Unit,
    onDeleteTodo: (Long) -> Unit,
    onConfigureRepeat: (TodoEntity) -> Unit,
    onStopListening: () -> Unit,
    onCancelListening: () -> Unit,
) {
    Column(modifier = modifier) {
        todos.forEachIndexed { index, todo ->
            TodoRow(
                todo = todo,
                isLocked = isLocked,
                showActions = showActions,
                isListeningEdit = !isLocked && showActions && isListening && listeningEditId == todo.id,
                onToggle = { if (!isLocked) onToggleTodo(todo) },
                onStartEdit = { onStartEdit(todo) },
                onDelete = { onDeleteTodo(todo.id) },
                onConfigureRepeat = { onConfigureRepeat(todo) },
                onStopListening = onStopListening,
                onCancelListening = onCancelListening,
            )
            if (index < todos.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MintPurple.copy(alpha = 0.2f),
                )
            }
        }
    }
}

@Composable
private fun DayHeader(label: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCream),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        HorizontalDivider(color = MintPurple.copy(alpha = 0.2f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TodoRow(
    todo: TodoEntity,
    isLocked: Boolean,
    showActions: Boolean,
    isListeningEdit: Boolean,
    onToggle: () -> Unit,
    onStartEdit: () -> Unit,
    onDelete: () -> Unit,
    onConfigureRepeat: () -> Unit,
    onStopListening: () -> Unit,
    onCancelListening: () -> Unit,
) {
    val rowShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isListeningEdit) {
                    Modifier
                        .border(3.dp, MintPurpleDark, rowShape)
                        .background(MintPurple.copy(alpha = 0.15f), rowShape)
                } else {
                    Modifier
                },
            )
            .padding(vertical = 6.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Checkbox(
                checked = todo.isDone,
                onCheckedChange = { if (!isLocked) onToggle() },
                enabled = !isLocked,
                modifier = Modifier.scale(2f),
                colors = CheckboxDefaults.colors(
                    checkedColor = MintPurpleDark,
                    uncheckedColor = MintPurple,
                    checkmarkColor = SurfaceCream,
                ),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp, end = 8.dp),
        ) {
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (todo.isDone) DoneOverlay else MaterialTheme.colorScheme.onBackground,
                textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
            )
            if (isListeningEdit) {
                Text(
                    text = stringResource(R.string.listening),
                    style = MaterialTheme.typography.labelLarge,
                    color = MintPurpleDark,
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else {
                if (!todo.isDone) {
                    todo.reminderAt?.let { reminderAt ->
                        Text(
                            text = stringResource(
                                R.string.reminder_at,
                                ReminderTimeCalculator.formatReminderTime(reminderAt),
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                if (todo.hasRepeat()) {
                    val unit = todo.repeatUnitEnum()
                    if (unit != null) {
                        Text(
                            text = formatRepeatSummary(todo.repeatInterval ?: 1, unit),
                            style = MaterialTheme.typography.labelLarge,
                            color = MintPurpleDark,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
        if (showActions && !isLocked) {
            if (isListeningEdit) {
                FilledIconButton(
                    onClick = onStopListening,
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MintPurpleDark,
                        contentColor = MintYellow,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = stringResource(R.string.stop_content_description),
                        modifier = Modifier.size(28.dp),
                    )
                }
                IconButton(
                    onClick = onCancelListening,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cancel_content_description),
                        modifier = Modifier.size(28.dp),
                        tint = TextSecondary,
                    )
                }
            } else {
                IconButton(
                    onClick = onConfigureRepeat,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Repeat,
                        contentDescription = stringResource(R.string.repeat_content_description),
                        modifier = Modifier.size(30.dp),
                        tint = if (todo.hasRepeat()) MintPurpleDark else TextSecondary,
                    )
                }
                IconButton(
                    onClick = onStartEdit,
                    modifier = Modifier.size(56.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.edit_content_description),
                        modifier = Modifier.size(32.dp),
                        tint = MintPurpleDark,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = onDelete,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.delete_content_description),
                        modifier = Modifier.size(32.dp),
                        tint = TextSecondary,
                    )
                }
            }
        }
    }
}
