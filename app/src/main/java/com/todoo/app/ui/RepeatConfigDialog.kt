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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.todoo.app.R
import com.todoo.app.data.RepeatUnit
import com.todoo.app.data.TodoEntity
import com.todoo.app.ui.theme.MintPurple
import com.todoo.app.ui.theme.MintPurpleDark
import com.todoo.app.ui.theme.MintYellow
import com.todoo.app.ui.theme.TextSecondary

@Composable
fun RepeatConfigDialog(
    todo: TodoEntity,
    onDismiss: () -> Unit,
    onSave: (Int, RepeatUnit) -> Unit,
    onClear: () -> Unit,
) {
    var interval by remember(todo.id) {
        mutableStateOf((todo.repeatInterval ?: 1).coerceIn(1, 999))
    }
    var selectedUnit by remember(todo.id) {
        mutableStateOf(todo.repeatUnitEnum() ?: RepeatUnit.DAY)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.repeat_dialog_title),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                ) {
                    StepButton(label = "−") {
                        if (interval > 1) interval--
                    }
                    Text(
                        text = interval.toString(),
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    StepButton(label = "+") {
                        if (interval < 999) interval++
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RepeatUnit.entries.forEach { unit ->
                        UnitChip(
                            label = repeatUnitLabel(unit),
                            selected = selectedUnit == unit,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedUnit = unit },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(interval, selectedUnit) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (todo.hasRepeat()) {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.repeat_clear))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        },
    )
}

@Composable
private fun StepButton(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MintYellow.copy(alpha = 0.8f))
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun UnitChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) {
                    Modifier.background(MintPurpleDark)
                } else {
                    Modifier
                        .border(1.dp, MintPurple.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .background(MintPurple.copy(alpha = 0.08f))
                },
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MintYellow else MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun repeatUnitLabel(unit: RepeatUnit): String {
    return stringResource(
        when (unit) {
            RepeatUnit.DAY -> R.string.repeat_unit_day
            RepeatUnit.WEEK -> R.string.repeat_unit_week
            RepeatUnit.MONTH -> R.string.repeat_unit_month
            RepeatUnit.YEAR -> R.string.repeat_unit_year
        },
    )
}

@Composable
fun formatRepeatSummary(interval: Int, unit: RepeatUnit): String {
    return stringResource(R.string.repeat_summary, interval, repeatUnitLabel(unit))
}
