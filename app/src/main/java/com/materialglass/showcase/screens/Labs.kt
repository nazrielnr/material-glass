package com.materialglass.showcase.screens

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.widthIn
import com.materialglass.showcase.ui.PageMax
import com.materialglass.showcase.ui.GlassSlider
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.GlassBackdrop
import com.materialglass.showcase.glass.GlassButton
import com.materialglass.showcase.glass.GlassStyle
import com.materialglass.showcase.glass.LiquidMerge
import com.materialglass.showcase.glass.LiquidSwitcher
import com.materialglass.showcase.glass.LocalLensHeld
import com.materialglass.showcase.glass.glassBackdrop
import com.materialglass.showcase.glass.liquidGlass
import com.materialglass.showcase.glass.rememberGlassBackdrop
import com.materialglass.showcase.motion.Navigator
import com.materialglass.showcase.motion.Route
import kotlin.math.roundToInt

/** Something colourful and busy, so refraction and blur can be seen at work. */
@Composable
private fun Scenery(modifier: Modifier = Modifier) {
    val colors = listOf(Color(0xFF4C6EF5), Color(0xFFE64980), Color(0xFFFAB005), Color(0xFF12B886), Color(0xFF7950F2))
    Canvas(modifier) {
        drawRect(Color(0xFF1C1E2A))
        val stripe = size.width / 9f
        for (i in 0..16) {
            drawRect(colors[i % colors.size], Offset(i * stripe - size.height * 0.2f, 0f), Size(stripe * 0.45f, size.height))
        }
        for (i in 0..5) {
            drawCircle(colors[(i + 2) % colors.size], size.width * 0.12f, Offset(size.width * (i % 3) / 2f, size.height * i / 5f))
        }
        for (y in 0..12) drawRect(Color.White, Offset(0f, y * size.height / 12f), Size(size.width, 3f))
    }
}

/** A stage with its own backdrop: scenery behind, glass on top. */
@Composable
internal fun Stage(height: Int, content: @Composable BoxScope.(GlassBackdrop) -> Unit) {
    val backdrop = rememberGlassBackdrop()
    Box(Modifier.fillMaxWidth().height(height.dp).clip(MaterialTheme.shapes.large)) {
        Box(Modifier.fillMaxSize().glassBackdrop(backdrop, Color.Black)) { Scenery(Modifier.fillMaxSize()) }
        content(backdrop)
    }
}

@Composable
fun GlassLab() {
    var blur by remember { mutableFloatStateOf(3f) }
    var refraction by remember { mutableFloatStateOf(1.4f) }
    var dispersion by remember { mutableFloatStateOf(0.08f) }
    var zoom by remember { mutableFloatStateOf(1.1f) }
    var at by remember { mutableStateOf(Offset(120f, 120f)) }
    var choice by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 84.dp, bottom = 144.dp)
            .wrapContentWidth()
            .widthIn(max = PageMax),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Demo("Lens: seret kacanya", "AGSL: SDF rounded box, refraksi di bevel, dispersi RGB, zoom.") {
            Stage(280) { backdrop ->
                Box(
                    Modifier
                        .offset { IntOffset(at.x.roundToInt(), at.y.roundToInt()) }
                        .size(180.dp, 130.dp)
                        .pointerInput(Unit) { detectDragGestures { change, drag -> change.consume(); at += drag } }
                        .liquidGlass(
                            backdrop, 48.dp, Color.White.copy(alpha = 0.06f),
                            GlassStyle(blur = blur.dp, bevel = 30.dp, refraction = refraction, dispersion = dispersion, zoom = zoom),
                            light = false
                        ),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.OpenWith, "Seret", tint = Color.White) }
            }
            Knob("Blur ${blur.roundToInt()} dp", blur, 0f..24f) { blur = it }
            Knob("Refraction ${"%.1f".format(refraction)}", refraction, 0f..3f) { refraction = it }
            Knob("Dispersion ${"%.2f".format(dispersion)}", dispersion, 0f..0.3f) { dispersion = it }
            Knob("Zoom ${"%.2f".format(zoom)}", zoom, 1f..1.6f) { zoom = it }
        }
        Demo("Liquid merge", "Smooth union: tarik bulatan mendekati kapsul, keduanya menyatu.") {
            Stage(180) { backdrop ->
                LiquidMerge(backdrop, Icons.Rounded.Star, "Kapsul kaca", Modifier.align(Alignment.Center))
            }
        }
        Demo("Glass button", "Tekan dan tahan: cahaya di bawah jari, rubber band. Hanya satu yang berwarna.") {
            Stage(160) { backdrop ->
                Column(Modifier.align(Alignment.Center), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
                    GlassButton(
                        backdrop, {},
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) { Text("Aksi utama") }
                    GlassButton(backdrop, {}) { Text("Sekunder") }
                }
            }
        }
        Demo("Liquid segmented", "Tap untuk pindah; tahan lalu geser untuk mengangkat lensa.") {
            Stage(140) { backdrop ->
                val names = listOf("Hari", "Minggu", "Bulan")
                LiquidSwitcher(
                    3, choice, { choice = it }, backdrop,
                    Modifier.align(Alignment.Center).padding(horizontal = 20.dp), 52.dp
                ) { i, on ->
                    val ink = when {
                        !on -> MaterialTheme.colorScheme.onSurface
                        LocalLensHeld.current -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onPrimary
                    }
                    Text(names[i], color = ink, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        Demo("Progressive blur", "Terlihat di tepi atas dan bawah setiap halaman: gulir halaman ini.") {}
    }
}

@Composable
private fun Knob(label: String, value: Float, range: ClosedFloatingPointRange<Float>, set: (Float) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        GlassSlider(value, set, label, range = range)
    }
}

@Composable
fun MotionLab(navigator: Navigator) {
    var moved by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 84.dp, bottom = 144.dp)
            .wrapContentWidth()
            .widthIn(max = PageMax),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Demo("iOS push (kanan ke kiri)", "Layar lama bergeser 30% dan meredup. Coba gesture back pelan-pelan: predictive back.") {
            SoftButton(onClick = { navigator.push(Route("detail1")) }) { Text("Push layar") }
        }
        Demo("Modal dari bawah", "Route modal: naik dari bawah, layar di belakang mengecil.") {
            SoftButton(onClick = { navigator.push(Route("modal", modal = true)) }) { Text("Buka modal") }
        }
        Demo("Sheet dengan detent", "Medium (kaca) dan large (solid). Ada di halaman Containment.") {
            SoftButton(onClick = { navigator.push(Route("containment")) }, style = SoftButtonStyle.Tonal) { Text("Ke Containment") }
        }
        Demo("Spring Apple", "Smooth tanpa pantulan, snappy sedikit, bouncy jelas.") {
            val springs = listOf(
                Triple("Smooth", 1f, MaterialTheme.colorScheme.primary),
                Triple("Snappy", 0.82f, MaterialTheme.colorScheme.secondary),
                Triple("Bouncy", 0.6f, MaterialTheme.colorScheme.tertiary)
            )
            springs.forEach { (name, damping, color) ->
                val x by animateDpAsState(if (moved) 220.dp else 0.dp, spring(damping, 320f), label = name)
                Dot(name, x, color)
            }
            SoftButton(onClick = { moved = !moved }, style = SoftButtonStyle.Tonal) { Text("Jalankan") }
        }
    }
}

@Composable
private fun Dot(label: String, x: Dp, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        // A spring overshoots, so the offset can dip below zero for a moment.
        Box(Modifier.offset(x = x).size(40.dp).background(color, CircleShape))
    }
}
