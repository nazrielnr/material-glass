@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.materialglass.showcase.energy

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ManageSearch
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

internal val SendIcon: ImageVector get() = Icons.Rounded.ArrowUpward

private val Down = (PI / 2).toFloat()

/** A chip that offers the assistant: white, with a multicolour light under its edge. */
@Composable
fun EnergyAiChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val paint = rememberEnergyPaint()
    val clock = rememberSeconds()
    Row(
        modifier
            .height(48.dp)
            // Every few seconds the light runs once round the chip.
            .drawBehind {
                val k = ((clock.floatValue % 3.4f) / 2.2f).coerceAtMost(1f)
                val light = Stretch(tail = ramp(k, 0.22f, 1f), head = ramp(k, 0f, 0.72f))
                with(paint) {
                    comet(
                        Rect(Offset.Zero, size), light.at, light.ahead, light.behind, 0.2f + k * 0.3f,
                        power = ramp(k, 0f, 0.22f) * (1f - ramp(k, 0.55f, 1f))
                    )
                }
                drawRoundRect(scheme.surfaceContainerHigh, cornerRadius = CornerRadius(size.height / 2))
            }
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(20.dp), tint = scheme.onSurface)
        Text(label, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface, softWrap = false)
    }
}

/** Says, in words, what the assistant is doing. A new line pushes the old one up. */
@Composable
fun EnergyStatusPill(status: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.ManageSearch, null, Modifier.size(20.dp), tint = EnergyColor.Blue)
        EnergyRollText(status, MaterialTheme.typography.bodyLarge, EnergyColor.Blue)
    }
}

/** Dots that stream downward, growing, and stretch into bars before they go. */
@Composable
fun EnergyDotsLoader(modifier: Modifier = Modifier) {
    val clock = rememberSeconds()
    Canvas(modifier.size(64.dp, 120.dp)) {
        val now = clock.floatValue
        val count = 7
        repeat(count) { i ->
            val x = (i / count.toFloat() + now * 0.42f) % 1f
            // Slow and close together at the top, quick at the bottom.
            val y = size.height * (0.35f * x + 0.65f * x * x)
            val tall = (3f + 9f * ramp(x, 0f, 0.7f)).dp.toPx()
            val wide = tall + ramp(x, 0.62f, 0.86f) * 24.dp.toPx()
            drawRoundRect(
                androidx.compose.ui.graphics.lerp(EnergyColor.Green, EnergyColor.Cyan, x),
                Offset((size.width - wide) / 2, y - tall / 2),
                Size(wide, tall),
                CornerRadius(tall / 2),
                alpha = ramp(x, 0f, 0.12f) * (1f - ramp(x, 0.88f, 1f))
            )
        }
    }
}

/** A card with light pooled along its lower edge; the light shows it was made for you just now. */
@Composable
fun EnergyGlowCard(
    modifier: Modifier = Modifier,
    power: Float = 0.9f,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val paint = rememberEnergyPaint()
    val clock = rememberSeconds()
    Column(
        modifier
            .clip(RoundedCornerShape(28.dp))
            .background(scheme.surfaceContainerHigh)
            .drawBehind {
                with(paint) {
                    // The colour drifts from blue through lavender to pink and back.
                    val now = clock.floatValue
                    rim(Down + sin(now * 0.8f) * 0.6f, 0.9f + 0.11f * sin(now * 0.6f), 0.12f, power, 28.dp.toPx(), 26.dp.toPx())
                }
            }
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

/** A long task: a shape that keeps morphing while it works, how far it is, and what can be done. */
@Composable
fun EnergyTaskCard(title: String, progress: Float, onStop: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shown by animateFloatAsState(progress, spring(1f, 60f), label = "progress")
    val done = progress >= 1f
    EnergyGlowCard(modifier.fillMaxWidth(), power = if (done) 0.35f else 0.9f) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                if (done) Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(32.dp), tint = EnergyColor.Blue)
                else LoadingIndicator(Modifier.size(56.dp), color = EnergyColor.Blue)
            }
            Column(Modifier.weight(1f)) {
                EnergyRollText(if (done) "Sudah siap" else title, MaterialTheme.typography.titleMedium, scheme.onSurface)
                EnergyRollText("${(shown * 100).toInt().coerceIn(0, 100)}% selesai", MaterialTheme.typography.bodySmall, scheme.onSurfaceVariant)
            }
        }
        Canvas(Modifier.fillMaxWidth().height(6.dp)) {
            val round = CornerRadius(size.height / 2)
            drawRoundRect(scheme.onSurface.copy(alpha = 0.12f), cornerRadius = round)
            drawRoundRect(EnergyColor.Blue, size = Size(size.width * shown.coerceIn(0f, 1f), size.height), cornerRadius = round)
        }
        Box(
            Modifier.align(Alignment.End).clip(CircleShape).clickable(role = Role.Button, onClick = onStop)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) { EnergyRollText(if (done) "Ulangi" else "Hentikan", MaterialTheme.typography.labelLarge, scheme.primary) }
    }
}

/** The answer, plainly, with where it came from underneath. */
@Composable
fun EnergyAnswerCard(answer: String, source: String, from: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(scheme.surfaceContainerLowest.copy(alpha = 0.92f)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EnergyRevealText(answer, MaterialTheme.typography.titleMedium, scheme.onSurface)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(scheme.surfaceContainerHigh).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Email, null, tint = EnergyColor.Red)
            Column(Modifier.weight(1f)) {
                Text(source, style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                Text(from, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            Text("Gmail", style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
        }
    }
}
