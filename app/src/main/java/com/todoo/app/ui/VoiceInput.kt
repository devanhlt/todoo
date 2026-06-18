package com.todoo.app.ui

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.todoo.app.R
import com.todoo.app.data.TodoEntity

sealed interface VoiceTarget {
    data object Add : VoiceTarget
    data class Edit(val todo: TodoEntity) : VoiceTarget
}

class VoiceInputHandle(
    val isListening: Boolean,
    val target: VoiceTarget?,
    val startAdd: () -> Unit,
    val startEdit: (TodoEntity) -> Unit,
    val stopListening: () -> Unit,
    val cancelListening: () -> Unit,
)

private const val SILENCE_COMPLETE_MS = 1800L
private const val SILENCE_POSSIBLE_MS = 1200L
private const val SPEECH_MIN_MS = 400L

@Composable
fun rememberVoiceInput(
    onAddResult: (String) -> Unit,
    onEditResult: (TodoEntity, String) -> Unit,
): VoiceInputHandle {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<VoiceTarget?>(null) }
    var pendingTarget by remember { mutableStateOf<VoiceTarget?>(null) }
    var cancelled by remember { mutableStateOf(false) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    fun finishListening() {
        isListening = false
        target = null
        cancelled = false
    }

    fun handleResult(spoken: String) {
        when (val current = target) {
            VoiceTarget.Add -> onAddResult(spoken)
            is VoiceTarget.Edit -> onEditResult(current.todo, spoken)
            null -> Unit
        }
        finishListening()
    }

    fun buildIntent(prompt: String): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, SILENCE_COMPLETE_MS)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, SILENCE_POSSIBLE_MS)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, SPEECH_MIN_MS)
        }
    }

    fun startListening(nextTarget: VoiceTarget) {
        val recognizer = speechRecognizer ?: return
        val prompt = when (nextTarget) {
            VoiceTarget.Add -> context.getString(R.string.voice_prompt_add)
            is VoiceTarget.Edit -> context.getString(R.string.voice_prompt_edit)
        }

        cancelled = false
        target = nextTarget
        isListening = true
        recognizer.cancel()
        recognizer.startListening(buildIntent(prompt))
    }

    fun stopListening() {
        cancelled = false
        speechRecognizer?.stopListening()
    }

    fun cancelListening() {
        cancelled = true
        speechRecognizer?.cancel()
        finishListening()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val next = pendingTarget
        pendingTarget = null
        if (granted && next != null) {
            startListening(next)
        } else {
            finishListening()
        }
    }

    fun requestStart(nextTarget: VoiceTarget) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startListening(nextTarget)
        } else {
            pendingTarget = nextTarget
            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) = Unit

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                if (!cancelled) {
                    finishListening()
                }
            }

            override fun onResults(results: Bundle?) {
                if (cancelled) return
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (spoken.isNotBlank()) {
                    handleResult(spoken)
                } else {
                    finishListening()
                }
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        onDispose {
            speechRecognizer?.destroy()
        }
    }

    return VoiceInputHandle(
        isListening = isListening,
        target = target,
        startAdd = { requestStart(VoiceTarget.Add) },
        startEdit = { todo -> requestStart(VoiceTarget.Edit(todo)) },
        stopListening = { stopListening() },
        cancelListening = { cancelListening() },
    )
}
