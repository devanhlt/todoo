package com.todoo.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.todoo.app.R
import com.todoo.app.ui.theme.MintPurpleDark
import com.todoo.app.ui.theme.MintYellowDark
import com.todoo.app.ui.theme.TextSecondary

@Composable
fun AddTaskBar(
    isLocked: Boolean,
    isListening: Boolean,
    onStartVoiceAdd: () -> Unit,
    onStopListening: () -> Unit,
    onCancelListening: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 40.dp, end = 40.dp, top = 24.dp, bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = when {
                isLocked -> stringResource(R.string.child_lock_active)
                isListening -> stringResource(R.string.listening)
                else -> stringResource(R.string.add_task_hint)
            },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = when {
                isLocked -> MintPurpleDark
                isListening -> MintPurpleDark
                else -> TextSecondary
            },
        )
        if (!isLocked) {
            if (isListening) {
                FilledIconButton(
                    onClick = onStopListening,
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MintPurpleDark,
                        contentColor = MintYellowDark,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = stringResource(R.string.stop_content_description),
                        modifier = Modifier.size(32.dp),
                    )
                }
                IconButton(
                    onClick = onCancelListening,
                    modifier = Modifier.size(64.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cancel_content_description),
                        modifier = Modifier.size(32.dp),
                        tint = TextSecondary,
                    )
                }
            } else {
                FilledIconButton(
                    onClick = onStartVoiceAdd,
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MintPurpleDark,
                        contentColor = MintYellowDark,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = stringResource(R.string.mic_content_description),
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }
    }
}
