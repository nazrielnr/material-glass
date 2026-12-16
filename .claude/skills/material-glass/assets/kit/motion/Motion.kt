package com.materialglass.showcase.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring

/**
 * Two motion families, each with its own job.
 * Spatial moves of whole surfaces (push, sheet) use iOS-like springs that barely overshoot.
 * Things inside the content layer use ordinary Compose springs.
 */
object Motion {
    /**
     * Where a 0..1 spring may stop. These values are scaled to whole screens, and a spring ends by
     * snapping to its target: at the default, 0.01, that is a jump of ~19 px. The threshold must be
     * on the spec; the one on an Animatable is ignored once a spec is passed to animateTo.
     */
    const val Fine = 0.0002f

    /** Screen push and pop: critically damped, no bounce at the screen edge. */
    fun push(): FiniteAnimationSpec<Float> = spring(dampingRatio = 1f, stiffness = 320f, visibilityThreshold = Fine)

    /** Sheets: settles fast with a hair of overshoot. */
    fun sheet(): FiniteAnimationSpec<Float> = spring(dampingRatio = 0.86f, stiffness = 300f, visibilityThreshold = Fine)
}
