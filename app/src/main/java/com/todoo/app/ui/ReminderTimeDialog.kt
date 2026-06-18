package com.todoo.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.todoo.app.R
import com.todoo.app.data.TodoEntity
import com.todoo.app.reminder.ReminderTimeCalculator
import com.todoo.app.ui.theme.MintPurple
import com.todoo.app.ui.theme.MintPurpleDark
import com.todoo.app.ui.theme.MintYellow
import com.todoo.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private const val AUTO_SKIP_SECONDS = 10

@Composable
fun ReminderTimeDialog(
    todo: TodoEntity,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
) {
    val (defaultHour, defaultMinute) = remember { ReminderTimeCalculator.defaultTime() }
    var hour by remember(todo.id) { mutableIntStateOf(defaultHour) }
    var minute by remember(todo.id) { mutableIntStateOf(defaultMinute) }
    var secondsLeft by remember(todo.id) { mutableIntStateOf(AUTO_SKIP_SECONDS) }

    LaunchedEffect(todo.id) {
        for (remaining in AUTO_SKIP_SECONDS downTo 1) {
            secondsLeft = remaining
            delay(1_000)
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.reminder_dialog_title),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                )
                Text(
                    text = String.format("%02d:%02d", hour, minute),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                TimeStepperRow(
                    label = stringResource(R.string.reminder_hour),
                    value = hour,
                    onDecrease = { if (hour > 0) hour-- else hour = 23 },
                    onIncrease = { if (hour < 23) hour++ else hour = 0 },
                )
                TimeStepperRow(
                    label = stringResource(R.string.reminder_minute),
                    value = minute,
                    onDecrease = { if (minute > 0) minute -= 5 else minute = 55 },
                    onIncrease = { if (minute < 55) minute += 5 else minute = 0 },
                )
                Text(
                    text = stringResource(R.string.reminder_auto_skip, secondsLeft),
                    style = MaterialTheme.typography.labelLarge,
                    color = MintPurpleDark,
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour, minute) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.reminder_skip))
            }
        },
    )
}

@Composable
private fun TimeStepperRow(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepButton("−", onDecrease)
            Text(
                text = value.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleMedium,
            )
            StepButton("+", onIncrease)
        }
    }
}

@Composable
private fun StepButton(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MintYellow.copy(alpha = 0.8f))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
    )
}
