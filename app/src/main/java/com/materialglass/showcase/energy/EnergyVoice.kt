package com.materialglass.showcase.energy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay

/** What the assistant is doing; it decides how the light behaves. */
enum class VoiceState { Idle, Speaking, Thinking, Answered }

/** Two waves that never line up, so a simulated voice sounds like speech and not a metronome. */
internal fun fakeVoice(now: Float) = abs(sin(now * 6.3f) * 0.6f + sin(now * 10.7f + 1.3f) * 0.4f)

/**
 * The light along the bottom of a listening surface: it pulses when idle, gathers as a person speaks,
 * drifts while processing and recedes once the answer is ready.
 */
@Composable
fun EnergyListeningGlow(state: VoiceState, modifier: Modifier = Modifier) {
    val paint = rememberEnergyPaint()
    val clock = rememberSeconds()
    val soft = tween<Float>(700, easing = FastOutSlowInEasing)
    val speak by animateFloatAsState(if (state == VoiceState.Speaking) 1f else 0f, soft, label = "speak")
    val think by animateFloatAsState(if (state == VoiceState.Thinking) 1f else 0f, soft, label = "think")
    val done by animateFloatAsState(if (state == VoiceState.Answered) 1f else 0f, soft, label = "done")
    Canvas(modifier) {
        val now = clock.floatValue
        val voice = fakeVoice(now)
        val breath = 0.5f + 0.5f * sin(now * 2f)
        with(paint) {
            aurora(
                shift = 0.82f + 0.05f * sin(now * 0.7f) + think * 0.12f * sin(now * 2.4f),
                spread = 0.22f,
                power = (0.6f + 0.12f * breath + speak * 0.35f) * (1f - done * 0.6f),
                reach = 0.26f + 0.04f * breath + speak * (0.12f + voice * 0.18f) + think * 0.06f - done * 0.12f,
                bowl = 1f
            )
        }
    }
}

private const val QUESTION = "Kapan penerbanganku ke Fairbanks?"

/**
 * The voice pop-up: a card that rises from the bottom, hears a question, says what it is doing and
 * answers. The conversation is simulated; no microphone is used. Place it over the page, filling it.
 */
@Composable
fun EnergyVoicePopup(visible: Boolean, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(visible, onDismiss)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(visible, enter = fadeIn(tween(220)), exit = fadeOut(tween(220))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.36f)).pointerInput(Unit) { detectTapGestures { onDismiss() } })
        }
        AnimatedVisibility(
            visible,
            enter = slideInVertically(spring(0.82f, 320f)) { it } + fadeIn(tween(180)),
            exit = slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(260))
        ) { VoiceCard(onDismiss) }
    }
}

@Composable
private fun VoiceCard(onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // 0 greeting, 1 hearing, 2 reviewing, 3 searching, 4 answer. [round] restarts the exchange.
    var step by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var heard by remember { mutableIntStateOf(0) }
    LaunchedEffect(round) {
        step = 0
        heard = 0
        delay(1500)
        step = 1
        val words = QUESTION.split(" ")
        while (heard < words.size) {
            delay(380)
            heard++
        }
        delay(500)
        step = 2
        delay(1300)
        step = 3
        delay(1500)
        step = 4
    }
    val state = when (step) {
        0 -> VoiceState.Idle
        1 -> VoiceState.Speaking
        4 -> VoiceState.Answered
        else -> VoiceState.Thinking
    }
    val shape = RoundedCornerShape(36.dp)
    Box(
        Modifier
            .navigationBarsPadding()
            .padding(10.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.surfaceContainerLow)
            .pointerInput(Unit) { detectTapGestures { } }
            .semantics { paneTitle = "Asisten suara" }
    ) {
        EnergyListeningGlow(state, Modifier.matchParentSize())
        Column(
            Modifier.fillMaxWidth().animateContentSize(spring(0.85f, 380f)).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.fillMaxWidth().heightIn(min = 188.dp), contentAlignment = Alignment.Center) {
                AnimatedContent(
                    if (step == 3) 2 else step.coerceAtMost(4),
                    transitionSpec = {
                        (fadeIn(tween(360, 140)) + slideInVertically(tween(420, 140)) { it / 10 }) togetherWith fadeOut(tween(220))
                    },
                    label = "exchange"
                ) { at ->
                    Column(
                        Modifier.fillMaxWidth().then(blurThrough()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (at) {
                            0 -> {
                                EnergyRevealText(
                                    "Hai, ada yang bisa dibantu?",
                                    MaterialTheme.typography.headlineSmall,
                                    scheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    perLetter = 22
                                )
                                Text("Mendengarkan", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                            }
                            // The bubble widens as the words come in.
                            1 -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                EnergyRevealText(
                                    QUESTION.split(" ").take(heard).joinToString(" ").ifEmpty { "…" },
                                    MaterialTheme.typography.bodyLarge,
                                    scheme.onSurface,
                                    Modifier.clip(CircleShape).background(scheme.surfaceContainerHighest)
                                        .animateContentSize(spring(0.9f, 500f)).padding(horizontal = 18.dp, vertical = 12.dp),
                                    perLetter = 24
                                )
                            }
                            2 -> EnergyStatusPill(if (step >= 3) "Memindai kotak masuk…" else "Meninjau permintaan…")
                            else -> EnergyAnswerCard(
                                "Penerbanganmu 15 sampai 22 Maret.",
                                "Konfirmasi pemesanan",
                                "Dari maskapai"
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                RoundButton(Icons.Rounded.Mic, "Tanya lagi") { round++ }
                RoundButton(Icons.Rounded.Close, "Tutup", onDismiss)
            }
        }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest.copy(alpha = 0.88f))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, tint = scheme.onSurface) }
}

/**
 * The dictation capsule: stop on the left, send on the right, the voice drawn between them and a halo
 * that swells with it. Tap the middle button to start or stop. The voice is simulated.
 */
@Composable
fun EnergyVoiceBar(recording: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val paint = rememberEnergyPaint()
    val clock = rememberSeconds()
    val live by animateFloatAsState(if (recording) 1f else 0f, spring(0.8f, 200f), label = "live")
    // One sweep when recording starts: it blooms on the left, runs over the top and leaves on the right.
    val sweep = remember { Animatable(1f) }
    LaunchedEffect(recording) {
        if (recording) sweep.snapTo(0f)
        // Stopping part way lets the sweep run out rather than cutting it off.
        sweep.animateTo(1f, tween((1600 * (1f - sweep.value)).toInt(), easing = LinearEasing))
    }
    Box(modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val now = clock.floatValue
            val inset = 16.dp.toPx()
            val tall = 60.dp.toPx()
            val top = (size.height - tall) / 2
            val capsule = androidx.compose.ui.geometry.Rect(Offset(inset, top), Size(size.width - inset * 2, tall))
            val s = sweep.value
            // The head crosses to the right cap first; the tail follows it in.
            val light = Stretch(
                tail = -0.1f + 0.62f * ramp(s, 0.25f, 1f),
                head = 0.08f + 0.5f * ramp(s, 0f, 0.85f)
            )
            with(paint) {
                comet(
                    capsule, light.at, light.ahead, light.behind,
                    hue = 0.04f + 0.34f * s,
                    power = ramp(s, 0f, 0.25f) * (1f - ramp(s, 0.5f, 1f)),
                    soft = 1.5f
                )
            }
            drawRoundRect(scheme.surfaceContainerHigh, capsule.topLeft, capsule.size, CornerRadius(tall / 2))
            val start = capsule.left + 64.dp.toPx()
            val end = capsule.right - 64.dp.toPx()
            val step = 6.dp.toPx()
            val bars = ((end - start) / step).toInt()
            for (i in 0..bars) {
                val x = start + i * step
                val across = i / bars.toFloat()
                // Loudest a little right of the middle, quiet toward the ends, like the voice travelling.
                // Loudest a little right of the middle; it opens out from there once the sweep has passed.
                val wide = 0.08f + 0.34f * ramp(sweep.value, 0.35f, 1f)
                val loud = (1f - abs(across - 0.6f) / wide).coerceAtLeast(0f)
                val talk = live * loud * 30.dp.toPx() * (0.35f + 0.65f * abs(sin(now * 8f + i * 1.7f))) * (0.3f + 0.7f * fakeVoice(now + i * 0.05f))
                val height = 3.dp.toPx() + talk
                drawRoundRect(
                    lerp(EnergyColor.Blue, EnergyColor.Violet, across),
                    Offset(x - 1.5.dp.toPx(), size.height / 2 - height / 2),
                    Size(3.dp.toPx(), height),
                    CornerRadius(1.5.dp.toPx()),
                    alpha = 0.45f + 0.55f * live.coerceIn(0f, 1f)
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 26.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(scheme.surfaceContainerLowest)
                    .clickable(role = Role.Button, onClickLabel = if (recording) "Berhenti" else "Mulai", onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (recording) Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(scheme.onSurface))
                else Icon(Icons.Rounded.Mic, "Mulai merekam", Modifier.size(20.dp), tint = scheme.onSurface)
            }
            Box(
                Modifier.size(40.dp).graphicsLayer { alpha = 0.4f + 0.6f * live.coerceIn(0f, 1f) }
                    .clip(CircleShape).background(EnergyColor.Blue)
                    .clickable(enabled = recording, role = Role.Button, onClick = onToggle),
                contentAlignment = Alignment.Center
            ) { Icon(SendIcon, "Kirim", Modifier.size(20.dp), tint = Color.White) }
        }
    }
}
