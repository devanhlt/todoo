package com.todoo.app.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.todoo.app.R
import com.todoo.app.ui.theme.MintPurple
import com.todoo.app.ui.theme.MintPurpleDark
import com.todoo.app.ui.theme.SurfaceCream
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HOLD_MS = 5000L
private val LockRed = Color(0xFFE53935)

@Composable
fun ChildLockButton(
    isLocked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var holdProgress by remember { mutableFloatStateOf(0f) }

    Surface(
        modifier = modifier
            .padding(bottom = 12.dp)
            .size(56.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        coroutineScope {
                            val progressJob = launch {
                                val steps = 50
                                repeat(steps) { step ->
                                    delay(HOLD_MS / steps)
                                    holdProgress = (step + 1) / steps.toFloat()
                                }
                                onToggle()
                                holdProgress = 0f
                            }
                            tryAwaitRelease()
                            progressJob.cancel()
                            holdProgress = 0f
                        }
                    },
                )
            },
        shape = CircleShape,
        color = if (isLocked) LockRed else SurfaceCream,
        shadowElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (holdProgress > 0f) {
                CircularProgressIndicator(
                    progress = { holdProgress },
                    modifier = Modifier.size(52.dp),
                    color = if (isLocked) Color.White else MintPurpleDark,
                    trackColor = if (isLocked) Color.White.copy(alpha = 0.35f) else MintPurple.copy(alpha = 0.2f),
                    strokeWidth = 4.dp,
                )
            }
            Icon(
                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = stringResource(R.string.child_lock_content_description),
                modifier = Modifier.size(28.dp),
                tint = if (isLocked) Color.White else MintPurple.copy(alpha = 0.7f),
            )
        }
    }
}
