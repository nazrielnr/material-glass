package com.materialglass.showcase.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.runtime.remember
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

/**
 * The layout every page follows, back to front: the content (solid, records the backdrop),
 * the progressive blur under the bar, then the floating glass controls.
 */
@Composable
fun GlassPage(
    title: String,
    onBack: () -> Unit,
    modal: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val backdrop = rememberGlassBackdrop()
    val overlays = remember { OverlayHost() }
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .zoomContent()
                .glassBackdrop(backdrop, background)
                // The keyboard shrinks the page, so the focused field scrolls above it.
                .imePadding()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 84.dp, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) { CompositionLocalProvider(LocalOverlayHost provides overlays) { content() } }
        ProgressiveBlurEdge(backdrop, background, Modifier.zoomContent().fillMaxWidth().height(statusBar + 80.dp))
        ProgressiveBlurEdge(
            backdrop,
            background,
            Modifier.align(Alignment.BottomCenter).zoomContent().fillMaxWidth().height(navigationBar + 48.dp),
            fromTop = false
        )
        Row(
            Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconButton(
                if (modal) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                if (modal) "Tutup" else "Kembali",
                backdrop,
                Modifier.zoomContent(),
                onClick = onBack
            )
            Text(
                title, Modifier.padding(start = 16.dp).zoomShared("title"),
                style = MaterialTheme.typography.titleLarge.copy(textMotion = TextMotion.Animated), maxLines = 1
            )
        }
        GlassOverlayLayer(overlays, backdrop)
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
