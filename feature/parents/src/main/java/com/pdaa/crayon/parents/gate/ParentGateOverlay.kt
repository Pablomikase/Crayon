package com.pdaa.crayon.parents.gate

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pdaa.crayon.parents.R
import kotlin.math.roundToInt

private const val SHAKE_DURATION_MS = 50
private const val SHAKE_LARGE = 20f
private const val SHAKE_MEDIUM = 15f
private const val MAX_INPUT_LENGTH = 4

@Composable
fun ParentGateOverlay(
    onPass: () -> Unit,
    onShow: () -> Unit,
    onFail: () -> Unit,
    onPassWithAttempts: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var challenge by remember { mutableStateOf(MathChallenge.generate()) }
    var userInput by rememberSaveable { mutableStateOf("") }
    var attempts by rememberSaveable { mutableIntStateOf(0) }
    var showError by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }
    val currentOnShow by rememberUpdatedState(onShow)

    LaunchedEffect(Unit) { currentOnShow() }

    LaunchedEffect(showError) {
        if (showError) {
            shakeOffset.animateTo(SHAKE_LARGE, tween(SHAKE_DURATION_MS))
            shakeOffset.animateTo(-SHAKE_LARGE, tween(SHAKE_DURATION_MS))
            shakeOffset.animateTo(SHAKE_MEDIUM, tween(SHAKE_DURATION_MS))
            shakeOffset.animateTo(-SHAKE_MEDIUM, tween(SHAKE_DURATION_MS))
            shakeOffset.animateTo(0f, tween(SHAKE_DURATION_MS))
            showError = false
        }
    }

    fun submit() {
        val answer = userInput.trim().toIntOrNull()
        if (answer == challenge.answer) {
            attempts++
            onPassWithAttempts(attempts)
            onPass()
        } else {
            attempts++
            onFail()
            showError = true
            userInput = ""
            challenge = MathChallenge.generate()
        }
    }

    GateCardContent(
        challenge = challenge,
        userInput = userInput,
        onInputChange = { newValue ->
            if (newValue.all { it.isDigit() } && newValue.length <= MAX_INPUT_LENGTH) {
                userInput = newValue
            }
        },
        onSubmit = { submit() },
        shakeOffset = shakeOffset.value,
        modifier = modifier,
    )
}

@Composable
private fun GateCardContent(
    challenge: MathChallenge,
    userInput: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    shakeOffset: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(24.dp)
                .offset { IntOffset(shakeOffset.roundToInt(), 0) },
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            GateForm(challenge = challenge, userInput = userInput, onInputChange = onInputChange, onSubmit = onSubmit)
        }
    }
}

@Composable
private fun GateForm(
    challenge: MathChallenge,
    userInput: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = "🔒 👨‍👩‍👧‍👦", fontSize = 48.sp, textAlign = TextAlign.Center)
        Text(
            text = stringResource(R.string.parent_gate_instruction),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = challenge.displayText,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        OutlinedTextField(
            value = userInput,
            onValueChange = onInputChange,
            label = { Text(stringResource(R.string.parent_gate_input_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(
                text = "✅ ${stringResource(R.string.parent_gate_submit)}",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
