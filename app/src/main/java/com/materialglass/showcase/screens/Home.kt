package com.materialglass.showcase.screens

import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.runtime.LaunchedEffect
import com.materialglass.showcase.glass.LiquidTabBar
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.materialglass.showcase.glass.GlassOverlayLayer
import com.materialglass.showcase.glass.LiquidFab
import com.materialglass.showcase.glass.LiquidItem
import com.materialglass.showcase.glass.LiquidMenu
import com.materialglass.showcase.glass.LiquidMenuItem
import com.materialglass.showcase.glass.LocalOverlayHost
import com.materialglass.showcase.glass.MenuAnchor
import com.materialglass.showcase.glass.OverlayHost
import com.materialglass.showcase.glass.menuAnchor
import com.materialglass.showcase.ui.GlassSlider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.SwipeLeft
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.text.font.FontWeight
import com.materialglass.showcase.glass.GlassIconButton
import com.materialglass.showcase.glass.ProgressiveBlurEdge
import com.materialglass.showcase.glass.glassBackdrop
import com.materialglass.showcase.glass.rememberGlassBackdrop
import com.materialglass.showcase.motion.Navigator
import com.materialglass.showcase.motion.Route
import com.materialglass.showcase.motion.ZoomSource
import com.materialglass.showcase.motion.zoomShared
import com.materialglass.showcase.ui.GroupedList
import com.materialglass.showcase.ui.IconTile
import com.materialglass.showcase.ui.ListRow
import com.materialglass.showcase.ui.SectionHeader
import com.materialglass.showcase.ui.SoftCard
import com.materialglass.showcase.ui.LocalInPane
import com.materialglass.showcase.ui.PageMax
import com.materialglass.showcase.ui.RailFrom
import com.materialglass.showcase.ui.TwoPanesFrom
import com.materialglass.showcase.ui.windowWidth
import com.materialglass.showcase.ui.SmoothShape
import com.materialglass.showcase.ui.softBorder
import com.materialglass.showcase.glass.LiquidRail
import com.materialglass.showcase.glass.RailStyle
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder

private class Entry(val key: String, val title: String, val note: String, val icon: ImageVector, val color: Color)

private val Featured = listOf(
    Entry("actions", "Actions", "Button, FAB", Icons.Rounded.TouchApp, Color(0xFF3B82F6)),
    Entry("containment", "Containment", "Sheet, card, list", Icons.Rounded.Dashboard, Color(0xFF10B981))
)

private val Categories = listOf(
    Entry("communication", "Communication", "Loading, progress, badge, banner", Icons.Rounded.Notifications, Color(0xFFF59E0B)),
    Entry("navigation", "Navigation", "Tab bar, rail, sidebar, search", Icons.Rounded.Explore, Color(0xFF8B5CF6)),
    Entry("selection", "Selection", "Switch, slider, chip, menu, tanggal", Icons.Rounded.Checklist, Color(0xFFF43F5E)),
    Entry("inputs", "Text inputs", "Text field, input bar, refresh", Icons.Rounded.Keyboard, Color(0xFF06B6D4)),
    Entry("energy", "Energy", "Voice pop-up, prompt bar, tombol AI", Icons.Rounded.AutoAwesome, Color(0xFF3186FF)),
    Entry("lists", "Daftar", "Geser, tekan tahan, urutkan", Icons.Rounded.SwipeLeft, Color(0xFF14B8A6)),
    Entry("content", "Konten", "Kosong, skeleton, avatar, grafik", Icons.Rounded.BarChart, Color(0xFF84CC16)),
    Entry("gallery", "Foto", "Grid dan penampil foto", Icons.Rounded.Photo, Color(0xFFEC4899)),
    Entry("search", "Cari", "Halaman pencarian penuh", Icons.Rounded.Search, Color(0xFFF97316))
)

/** The strip the rail floats in, and the width of the list beside an open page. */
private val RailSpace = 112.dp
private val ListPane = 340.dp

/** The app's look, set from the menu on the home screen. */
class Appearance(
    val dark: Boolean,
    val setDark: (Boolean) -> Unit,
    val dynamic: Boolean,
    val setDynamic: (Boolean) -> Unit,
    val glass: Float,
    val setGlass: (Float) -> Unit
)

@Composable
fun HomeScreen(navigator: Navigator, appearance: Appearance) {
    // The three places are pages side by side: swipe between them, tap the bar, or hold it and drag.
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    val tab = pager.currentPage
    val backdrop = rememberGlassBackdrop()
    val scheme = MaterialTheme.colorScheme
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val titles = listOf("Komponen", "Glass Lab", "Motion")
    val overlays = remember { OverlayHost() }
    var menu by remember { mutableStateOf(false) }
    val anchor = remember { MenuAnchor() }
    // The droplet rides the pages only while a finger swipes them. After a tap it travels on its own
    // spring, as every other bar's does.
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    var swiped by remember { mutableStateOf(false) }
    LaunchedEffect(dragged) { if (dragged) swiped = true }
    // Outlined at rest, filled when selected.
    val places = listOf(
        LiquidItem(titles[0], Icons.Outlined.Widgets, Icons.Rounded.Widgets),
        LiquidItem(titles[1], Icons.Outlined.BlurOn, Icons.Rounded.BlurOn),
        LiquidItem(titles[2], Icons.Outlined.Animation, Icons.Rounded.Animation)
    )

    val width = windowWidth()
    val wide = width >= RailFrom
    val twoPanes = width >= TwoPanesFrom
    val start = if (wide) RailSpace else 0.dp
    var selected by rememberSaveable { mutableStateOf("actions") }

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().glassBackdrop(backdrop, scheme.background)) {
            // All three stay composed, so a page is never built in the middle of a swipe. Beside a rail
            // there is no swiping: the rail runs up and down.
            HorizontalPager(
                pager, Modifier.fillMaxSize().padding(start = start),
                beyondViewportPageCount = 2, userScrollEnabled = !wide
            ) { page ->
                when (page) {
                    0 -> if (twoPanes) ListAndPage(navigator, selected) { selected = it }
                    else ComponentList(navigator) { navigator.push(Route(it)) }
                    1 -> GlassLab()
                    else -> MotionLab(navigator)
                }
            }
        }
        // Beside an open page the header covers the list only: the page has a bar of its own.
        val header = if (twoPanes && tab == 0) Modifier.width(start + ListPane) else Modifier.fillMaxWidth()
        ProgressiveBlurEdge(backdrop, scheme.background, header.height(statusBar + 80.dp))
        if (!wide) ProgressiveBlurEdge(
            backdrop,
            scheme.background,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(navigationBar + 128.dp),
            fromTop = false
        )
        Row(
            Modifier.statusBarsPadding().padding(start = start)
                .padding(horizontal = 20.dp, vertical = 10.dp).fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titles[tab], Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
            if (!wide) GlassIconButton(Icons.Outlined.Palette, "Tampilan", backdrop, Modifier.menuAnchor(anchor)) { menu = true }
        }
        // A wide window: the places in a rail at the side, the look above them and the one action below.
        if (wide) Column(
            Modifier.align(Alignment.CenterStart).statusBarsPadding().navigationBarsPadding()
                .padding(start = 12.dp).width(RailStyle.Labelled.width),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GlassIconButton(Icons.Outlined.Palette, "Tampilan", backdrop, Modifier.menuAnchor(anchor)) { menu = true }
            LiquidRail(
                places, pager.targetPage, { scope.launch { pager.animateScrollToPage(it) } },
                backdrop, style = RailStyle.Labelled
            )
            LiquidFab(Icons.Rounded.Add, "Buka modal", backdrop) { navigator.push(Route("modal", modal = true)) }
        }
        // The capsule of places and, apart from it, the squircle of the one action.
        else Row(
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The bar stays whole while the pages scroll.
            val pages = { pager.currentPage + pager.currentPageOffsetFraction }
            LiquidTabBar(
                places, pager.targetPage,
                {
                    swiped = false
                    scope.launch { pager.animateScrollToPage(it) }
                },
                backdrop, Modifier.weight(1f),
                position = if (swiped) pages else null,
                onDrag = { at ->
                    val page = at.roundToInt()
                    pager.scrollToPage(page, at - page)
                }
            )
            LiquidFab(Icons.Rounded.Add, "Buka modal", backdrop) { navigator.push(Route("modal", modal = true)) }
        }
        // Emitted beside the recorded content, so the menu can sample all of it.
        CompositionLocalProvider(LocalOverlayHost provides overlays) {
            LiquidMenu(menu, anchor, { menu = false }) {
                LiquidMenuItem("Terang", Icons.Outlined.LightMode, checked = !appearance.dark) { appearance.setDark(false) }
                LiquidMenuItem("Gelap", Icons.Outlined.DarkMode, checked = appearance.dark) { appearance.setDark(true) }
                LiquidMenuItem("Warna Material You", checked = appearance.dynamic) { appearance.setDynamic(!appearance.dynamic) }
                Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                    Text("Kaca: bening ke pekat", style = MaterialTheme.typography.labelMedium)
                    GlassSlider(appearance.glass, appearance.setGlass, "Kepekatan kaca")
                }
            }
        }
        GlassOverlayLayer(overlays, backdrop)
    }
}

/** The list stays; what it opens stands beside it. */
@Composable
private fun ListAndPage(navigator: Navigator, selected: String, select: (String) -> Unit) {
    val saved = rememberSaveableStateHolder()
    val shape = SmoothShape(28.dp)
    Row(Modifier.fillMaxSize()) {
        ComponentList(navigator, Modifier.width(ListPane), selected, select)
        Box(
            Modifier.weight(1f).fillMaxHeight().statusBarsPadding().navigationBarsPadding()
                .padding(top = 8.dp, end = 12.dp, bottom = 8.dp)
                .border(softBorder(), shape).clip(shape)
        ) {
            saved.SaveableStateProvider(selected) {
                CompositionLocalProvider(LocalInPane provides true) { PageScreen(selected, navigator) }
            }
        }
    }
}

@Composable
private fun ComponentList(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    selected: String? = null,
    open: (String) -> Unit
) {
    LazyColumn(
        modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().wrapContentWidth().widthIn(max = PageMax),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 84.dp, bottom = 144.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("Sering dipakai") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Featured.forEach { entry ->
                    // The card itself becomes the page; its title becomes the page's title.
                    val id = "featured/${entry.key}"
                    ZoomSource(navigator, id, Modifier.weight(1f)) {
                        SoftCard(
                            onClick = {
                                // Beside an open page the card only chooses it; alone, it becomes it.
                                if (selected != null) open(entry.key) else navigator.push(Route(entry.key, from = id))
                            }
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                IconTile(entry.icon, entry.color, shape = CircleShape)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    entry.title, Modifier.zoomShared("title"),
                                    // The header's weight, so nothing changes as it travels. Animated: letters
                                    // scale with the title instead of snapping to the pixel grid.
                                    style = MaterialTheme.typography.titleMedium
                                        .copy(fontWeight = FontWeight.Bold, textMotion = TextMotion.Animated),
                                    maxLines = 1
                                )
                                Text(
                                    entry.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            SectionHeader("Semua kategori", Modifier.padding(top = 12.dp)) {
                Text(
                    "${Categories.size} grup",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            GroupedList {
                Categories.forEachIndexed { index, entry ->
                    ListRow(
                        entry.title,
                        first = index == 0,
                        last = index == Categories.lastIndex,
                        subtitle = entry.note,
                        onClick = { open(entry.key) },
                        selected = entry.key == selected,
                        leading = { IconTile(entry.icon, entry.color) },
                        trailing = {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
        }
    }
}
