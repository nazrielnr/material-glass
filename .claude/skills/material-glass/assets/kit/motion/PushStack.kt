package com.materialglass.showcase.motion

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** [modal] routes rise from the bottom; the rest push in from the side. */
data class Route(val key: String, val modal: Boolean = false)

@Stable
class Navigator internal constructor(initial: List<Route>, private val scope: CoroutineScope) {
    var stack by mutableStateOf(initial)
        private set

    /** How far the top screen is from its resting place: 0 shown, 1 gone. */
    internal val away = Animatable(0f, Motion.Fine)

    // A tap or a back press never waits for a transition: it cuts the one under way short. Dropping it
    // instead left a card that lit up under the finger and then did nothing.
    private var motion: Job? = null
    private var leaving = false

    /** Stops the transition under way; a screen already on its way out is gone at once. */
    internal fun settle() {
        motion?.cancel()
        if (leaving) {
            leaving = false
            stack = stack.dropLast(1)
        }
    }

    fun push(route: Route) {
        if (!leaving && stack.last() == route) return
        settle()
        if (stack.last() == route) return
        motion = scope.launch {
            away.snapTo(1f)
            stack = stack + route
            // Composing a new screen takes longer than a frame. Let it finish off screen first, or
            // the spring's clock runs on meanwhile and the slide starts with a jump.
            withFrameNanos {}
            withFrameNanos {}
            away.animateTo(0f, Motion.push())
        }
    }

    fun pop() {
        val cut = leaving
        settle()
        motion = scope.launch {
            if (cut) away.snapTo(0f)
            leave()
        }
    }

    /** Finishes a back gesture from wherever the finger left the screen. */
    internal fun finishPop() {
        motion?.cancel()
        motion = scope.launch { leave() }
    }

    private suspend fun leave() {
        if (stack.size < 2) {
            away.animateTo(0f, Motion.push())
            return
        }
        leaving = true
        away.animateTo(1f, Motion.push())
        leaving = false
        stack = stack.dropLast(1)
        away.snapTo(0f)
    }
}

@Composable
fun rememberNavigator(start: String): Navigator {
    val scope = rememberCoroutineScope()
    return rememberSaveable(
        saver = listSaver(
            save = { nav -> nav.stack.map { (if (it.modal) "^" else "") + it.key } },
            restore = { saved -> Navigator(saved.map { Route(it.removePrefix("^"), it.startsWith("^")) }, scope) }
        )
    ) { Navigator(listOf(Route(start)), scope) }
}

/**
 * The iOS push: the new screen slides over from the right while the one beneath drifts a third of
 * the way left and dims. The system back gesture drives the same animation with the finger, and
 * letting go either finishes it or springs it back. Modal routes do the same from the bottom.
 */
@Composable
fun PushStack(navigator: Navigator, modifier: Modifier = Modifier, screen: @Composable (String) -> Unit) {
    val saved = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val stack = navigator.stack
    val top = stack.last()

    PredictiveBackHandler(enabled = stack.size > 1) { events ->
        try {
            navigator.settle()
            events.collect { navigator.away.snapTo(it.progress * 0.9f) }
            // Runs on the navigator's scope: popping disables this handler, which would cancel it.
            navigator.finishPop()
        } catch (e: CancellationException) {
            scope.launch { navigator.away.animateTo(0f, Motion.push()) }
            throw e
        }
    }

    Box(modifier.fillMaxSize()) {
        // Only the top screen and the one under it are ever composed.
        stack.takeLast(2).forEach { route ->
            val isTop = route == top
            // The dimming is its own layer: drawn on the screen beneath, it would redraw that whole
            // screen, glass and all, on every frame.
            if (isTop && stack.size > 1) {
                key("scrim") {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 0.18f * (1f - navigator.away.value) }
                            .background(Color.Black)
                    )
                }
            }
            key(route.key) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val away = navigator.away.value
                            // While it moves, a screen is one cached picture that only slides.
                            compositingStrategy =
                                if (away > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                            // A screen wholly covered is not drawn.
                            if (!isTop && away == 0f) alpha = 0f
                            if (isTop) {
                                if (route.modal) translationY = away * size.height
                                else translationX = away * size.width
                                if (stack.size > 1 && away > 0f) shadowElevation = 24.dp.toPx()
                            } else if (top.modal) {
                                val scale = 0.93f + 0.07f * away
                                scaleX = scale
                                scaleY = scale
                            } else {
                                translationX = -(1f - away) * size.width * 0.3f
                            }
                        }
                        .background(MaterialTheme.colorScheme.background)
                        // The screen on top takes every touch; none fall through.
                        .pointerInput(Unit) {}
                ) {
                    saved.SaveableStateProvider(route.key) { screen(route.key) }
                }
            }
        }
    }
}
