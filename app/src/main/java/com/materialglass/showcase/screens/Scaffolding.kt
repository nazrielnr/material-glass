package com.materialglass.showcase.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import com.materialglass.showcase.ui.SectionHeader
import com.materialglass.showcase.ui.SoftCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import com.materialglass.showcase.glass.GlassOverlayLayer
import com.materialglass.showcase.glass.LocalOverlayHost
import com.materialglass.showcase.glass.OverlayHost
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextMotion
import com.materialglass.showcase.glass.GlassIconButton
import com.materialglass.showcase.glass.ProgressiveBlurEdge
import com.materialglass.showcase.glass.glassBackdrop
import com.materialglass.showcase.glass.rememberGlassBackdrop
import com.materialglass.showcase.motion.zoomContent
import com.materialglass.showcase.motion.zoomShared
import androidx.compose.foundation.layout.BoxWithConstraints
import com.materialglass.showcase.ui.LocalInPane
import com.materialglass.showcase.ui.PageMax
import androidx.compose.ui.unit.max

/** Where the large title rests, under the status bar, and where the middle of the bar is. */
private val TitleTop = 72.dp
private val BarMiddle = 32.dp

/** The title's place beside the back button, measured from its place under it. */
private val TitleAside = 60.dp

/**
 * The layout every page follows, back to front: the content (solid, records the backdrop),
 * the progressive blur under the bar, then the floating glass controls. The title stands large under
 * the back button and, as the page scrolls, goes up into the bar beside it.
 */
@Composable
fun GlassPage(
    title: String,
    onBack: () -> Unit,
    modal: Boolean = false,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val inPane = LocalInPane.current
    val backdrop = rememberGlassBackdrop()
    val overlays = remember { OverlayHost() }
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val large = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, textMotion = TextMotion.Animated)
    // The same words at two sizes are one drawing scaled, so nothing re-wraps or snaps on the way.
    val small = MaterialTheme.typography.titleLarge.fontSize.value / large.fontSize.value
    val tall = with(density) { large.lineHeight.toDp() }
    // How far the page scrolls before the title is in the bar.
    val collapse = with(density) { (TitleTop + tall / 2 - BarMiddle).toPx() }.roundToInt()
    val scroll = rememberScrollState()
    SettleTitle(scroll, collapse)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // A wide window keeps the page a readable column; the back button and title line up with it.
        val side = max(20.dp, (maxWidth - PageMax) / 2)
        Column(
            Modifier
                .fillMaxSize()
                .zoomContent()
                .glassBackdrop(backdrop, background)
                // The keyboard shrinks the page, so the focused field scrolls above it.
                .imePadding()
                .verticalScroll(scroll)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = side, end = side, top = TitleTop, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // The title's room. The title itself is drawn above the blur, and follows the scroll.
            Column {
                Spacer(Modifier.height(tall))
                // Scrolls away under the bar; only the title travels.
                if (subtitle != null) {
                    Text(
                        subtitle,
                        Modifier.zoomContent(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CompositionLocalProvider(LocalOverlayHost provides overlays) { content() }
        }
        ProgressiveBlurEdge(backdrop, background, Modifier.zoomContent().fillMaxWidth().height(statusBar + 80.dp))
        ProgressiveBlurEdge(
            backdrop,
            background,
            Modifier.align(Alignment.BottomCenter).zoomContent().fillMaxWidth().height(navigationBar + 48.dp),
            fromTop = false
        )
        Row(
            Modifier.statusBarsPadding().padding(horizontal = side - 4.dp, vertical = 8.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!inPane) GlassIconButton(
                if (modal) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                if (modal) "Tutup" else "Kembali",
                backdrop,
                Modifier.zoomContent(),
                onClick = onBack
            )
        }
        Text(
            title,
            Modifier
                .statusBarsPadding()
                .padding(start = side, end = side, top = TitleTop)
                // Before zoomShared, which reads where this layer has put the title.
                .graphicsLayer {
                    val f = (scroll.value / collapse.toFloat()).coerceIn(0f, 1f)
                    // Sideways first, so it has cleared the back button before it is level with it.
                    val aside = 1f - (1f - f) * (1f - f) * (1f - f)
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    translationX = if (inPane) 0f else TitleAside.toPx() * aside
                    translationY = -minOf(scroll.value, collapse).toFloat()
                    scaleX = lerp(1f, small, f)
                    scaleY = scaleX
                }
                .zoomShared("title"),
            style = large, maxLines = 1
        )
        GlassOverlayLayer(overlays, backdrop)
    }
}

/** A scroll that stops half way goes on to one end: the title rests large or in the bar. */
@Composable
private fun SettleTitle(scroll: ScrollState, collapse: Int) = LaunchedEffect(scroll, collapse) {
    snapshotFlow { scroll.isScrollInProgress }.collect { moving ->
        if (moving || scroll.value !in 1 until collapse || scroll.maxValue < collapse) return@collect
        try {
            scroll.animateScrollTo(if (scroll.value < collapse / 2) 0 else collapse)
        } catch (taken: CancellationException) {
            // A finger took the scroll over; only the effect's own end stops the watching.
            currentCoroutineContext().ensureActive()
        }
    }
}

/** One demo: its name and rule over a bordered card holding the live component. */
@Composable
fun Demo(name: String, rule: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(name)
        if (rule != null) {
            Text(
                rule,
                Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SoftCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }
}
