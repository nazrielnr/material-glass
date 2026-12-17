@file:OptIn(ExperimentalMaterial3Api::class)

package com.materialglass.showcase.screens

import com.materialglass.showcase.glass.LiquidMinimizingTabBar
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.GlassBackdrop
import com.materialglass.showcase.glass.GlassIconButton
import com.materialglass.showcase.glass.LiquidActionSheet
import com.materialglass.showcase.glass.LiquidAlert
import com.materialglass.showcase.glass.MenuAnchor
import com.materialglass.showcase.glass.menuAnchor
import com.materialglass.showcase.glass.LiquidItem
import com.materialglass.showcase.glass.LiquidRail
import com.materialglass.showcase.glass.LiquidSearchField
import com.materialglass.showcase.glass.LiquidSheet
import com.materialglass.showcase.glass.LiquidSidebar
import com.materialglass.showcase.glass.LiquidTabBar
import com.materialglass.showcase.glass.RailStyle
import com.materialglass.showcase.glass.SheetAction
import com.materialglass.showcase.glass.glassBackdrop
import com.materialglass.showcase.glass.glassTint
import com.materialglass.showcase.glass.liquidGlass
import com.materialglass.showcase.glass.rememberGlassBackdrop
import com.materialglass.showcase.glass.GlassButtonGroup
import com.materialglass.showcase.glass.ToolbarAction
import com.materialglass.showcase.glass.GlassStyle
import com.materialglass.showcase.ui.GlassSegmented
import com.materialglass.showcase.ui.GroupedList
import com.materialglass.showcase.ui.IconTile
import com.materialglass.showcase.ui.ListRow
import com.materialglass.showcase.ui.PageDots
import com.materialglass.showcase.ui.SectionHeader
import com.materialglass.showcase.ui.SmoothShape
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import com.materialglass.showcase.ui.SoftCard

@Composable
fun ContainmentPage(onBack: () -> Unit) {
    var sheet by remember { mutableStateOf(false) }
    var sheetProgress by remember { mutableFloatStateOf(0f) }
    val page = rememberGlassBackdrop()

    // Painted only while the sheet shows it: a page a card opened must have nothing opaque of its own,
    // or it covers the card's surface on the way back.
    val stepped = sheet || sheetProgress > 0f
    Box(Modifier.fillMaxSize().then(if (stepped) Modifier.background(Color.Black) else Modifier)) {
        // The page steps back while the sheet is up, as on iOS.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - 0.06f * sheetProgress
                    scaleX = scale
                    scaleY = scale
                    clip = sheetProgress > 0f
                    shape = RoundedCornerShape(32.dp * sheetProgress)
                }
                .glassBackdrop(page, if (stepped) MaterialTheme.colorScheme.background else Color.Transparent)
        ) {
            ContainmentContent(onBack) { sheet = true }
        }
        LiquidSheet(sheet, { sheet = false }, page, "Bottom sheet", { sheetProgress = it }) {
            Text("Seret atau tap grabber.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            val actions = listOf(
                "Bagikan" to Icons.Rounded.Share, "Duplikat" to Icons.Rounded.ContentCopy, "Pindahkan" to Icons.Rounded.Folder
            )
            GroupedList {
                actions.forEachIndexed { i, (label, icon) ->
                    ListRow(
                        label, first = i == 0, last = i == actions.lastIndex, onClick = {},
                        leading = { IconTile(icon, MaterialTheme.colorScheme.primary) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContainmentContent(onBack: () -> Unit, openSheet: () -> Unit) = GlassPage("Containment", onBack) {
    Demo("Bottom sheet", "Kaca di tinggi medium, solid di large, predictive back.") {
        SoftButton(onClick = openSheet) { Text("Buka sheet") }
    }
    Demo("Alert dialog", "Kartu kaca di tengah dengan dua kapsul.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        SoftButton(onClick = { open = true }, Modifier.menuAnchor(anchor), SoftButtonStyle.Outline) { Text("Buka dialog") }
        LiquidAlert(
            open, "Hapus catatan?", "Catatan ini tidak bisa dikembalikan.", "Hapus",
            onConfirm = { open = false }, onDismiss = { open = false }, destructive = true, anchor = anchor
        )
    }
    Demo("Action sheet", "Pilihan dari bawah, tombol Batal terpisah.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        SoftButton(onClick = { open = true }, Modifier.menuAnchor(anchor), SoftButtonStyle.Tonal) { Text("Buka action sheet") }
        LiquidActionSheet(
            open, "Foto ini",
            listOf(SheetAction("Bagikan") {}, SheetAction("Duplikat") {}, SheetAction("Hapus", destructive = true) {}),
            { open = false }, anchor
        )
    }
    Demo("Card", "Squircle, border tipis, tanpa bayangan. Ada di content layer: solid.") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Masuk" to Icons.Rounded.Savings, "Keluar" to Icons.Rounded.Receipt).forEach { (name, icon) ->
                SoftCard(Modifier.weight(1f), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Column(Modifier.padding(16.dp)) {
                        IconTile(icon, MaterialTheme.colorScheme.primary, shape = CircleShape)
                        Spacer(Modifier.height(12.dp))
                        Text(name, style = MaterialTheme.typography.labelMedium)
                        Text("Rp 120.000", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader("List") { Text("- Rp 73.000", style = MaterialTheme.typography.labelLarge) }
        val rows = listOf(
            Triple("Indomaret", "Belanja", Icons.Rounded.ShoppingBag),
            Triple("Makan siang", "Makan & minum", Icons.Rounded.Restaurant),
            Triple("Ojek", "Transportasi", Icons.Rounded.DirectionsBike)
        )
        GroupedList {
            rows.forEachIndexed { i, (title, note, icon) ->
                ListRow(
                    title, first = i == 0, last = i == rows.lastIndex, subtitle = note, onClick = {},
                    leading = { IconTile(icon, listOf(Color(0xFF3B82F6), Color(0xFFF59E0B), Color(0xFF10B981))[i]) },
                    trailing = {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("- Rp ${listOf(23, 35, 15)[i]}.000", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                            Text("18:20", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }
        }
    }
    Demo("Carousel", "Dengan page control di bawahnya.") {
        val colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.tertiaryContainer
        )
        val state = rememberCarouselState { 8 }
        HorizontalMultiBrowseCarousel(
            state = state,
            preferredItemWidth = 180.dp,
            itemSpacing = 8.dp,
            modifier = Modifier.fillMaxWidth().height(140.dp)
        ) { i ->
            Box(
                Modifier.fillMaxSize().maskClip(SmoothShape(22.dp)).background(colors[i % 3]),
                contentAlignment = Alignment.Center
            ) { Text("${i + 1}", style = MaterialTheme.typography.headlineMedium) }
        }
        PageDots(8, state.currentItem, Modifier.align(Alignment.CenterHorizontally))
    }
}

private val Places = listOf(
    LiquidItem("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
    LiquidItem("Cari", Icons.Outlined.Search, Icons.Rounded.Search),
    LiquidItem("Suka", Icons.Outlined.Favorite, Icons.Rounded.Favorite),
    LiquidItem("Profil", Icons.Outlined.Person, Icons.Rounded.Person)
)

@Composable
fun NavigationPage(onBack: () -> Unit) = GlassPage("Navigation", onBack) {
    var tab by remember { mutableIntStateOf(0) }
    val select: (Int) -> Unit = { tab = it }

    Demo("Navigation bar: dengan teks", "Mengambang; tahan lalu geser untuk mengangkat lensa.") {
        Stage(150) { backdrop ->
            LiquidTabBar(Places, tab, select, backdrop, Modifier.align(Alignment.Center).padding(horizontal = 12.dp))
        }
    }
    Demo("Navigation bar: ikon saja") {
        Stage(130) { backdrop ->
            LiquidTabBar(
                Places, tab, select, backdrop,
                Modifier.align(Alignment.Center).padding(horizontal = 36.dp), labels = false
            )
        }
    }
    Demo("Navigation bar + tombol terpisah", "Pencarian berdiri sendiri di samping kapsul.") {
        Stage(150) { backdrop ->
            Row(
                Modifier.align(Alignment.Center).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidTabBar(Places.filter { it.label != "Cari" }, tab.coerceAtMost(2), select, backdrop, Modifier.weight(1f))
                GlassIconButton(Icons.Rounded.Search, "Cari", backdrop, Modifier.size(58.dp)) {}
            }
        }
    }
    Demo("Bar berubah antar bagian", "Tekan Lanjut: kaca melebar, pecah, dan menyatu; isinya kabur lalu fokus.") {
        SectionBar()
    }
    Demo("Satu tombol jadi tiga", "Tekan Select, lalu Done.") {
        SelectSplit()
    }
    Demo("Kartu jadi kapsul ikon", "Tekan kartunya, lalu tekan tanda tambah.") {
        CardToCapsule()
    }
    Demo("Navigation bar mengecil saat digulir", "Gulir daftar di dalam kotak ke atas, lalu ke bawah.") {
        MinimizingBar(tab, select)
    }
    Demo("Navigation bar + mini player", "Aksesori menempel di atas bar.") {
        Stage(210) { backdrop -> PlayerBar(backdrop, tab, select) }
    }
    Demo("Tabs", "Tab teks jadi segmented control.") {
        GlassSegmented(Places.map { it.label }, tab, select)
    }
    Demo("Navigation rail: ikon saja", "Untuk layar lebar, mengambang di tepi.") {
        Stage(280) { backdrop ->
            LiquidRail(Places, tab, select, backdrop, Modifier.align(Alignment.CenterStart).padding(start = 12.dp))
        }
    }
    Demo("Navigation rail: dengan teks") {
        Stage(310) { backdrop ->
            LiquidRail(
                Places, tab, select, backdrop,
                Modifier.align(Alignment.CenterStart).padding(start = 12.dp), RailStyle.Labelled
            )
        }
    }
    Demo("Navigation drawer: sidebar", "Rail yang melebar. Tekan tombol menu.") {
        var expanded by remember { mutableStateOf(true) }
        Stage(310) { backdrop ->
            LiquidSidebar(
                Places, tab, select, expanded, { expanded = it }, backdrop,
                Modifier.align(Alignment.CenterStart).padding(start = 12.dp)
            )
        }
    }
    Demo("Top app bar", "Judul besar, tombol kanan menyatu jadi pill terbelah, tanpa latar bar.") {
        Stage(140) { backdrop ->
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Judul", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                GlassButtonGroup(
                    listOf(
                        ToolbarAction(Icons.Rounded.Share, "Bagikan") {},
                        ToolbarAction(Icons.Rounded.MoreHoriz, "Lainnya") {}
                    ),
                    backdrop
                )
            }
        }
    }
    Demo("Search bar", "Kapsul kaca.") {
        var query by remember { mutableStateOf("") }
        Stage(120) { backdrop ->
            LiquidSearchField(query, { query = it }, backdrop, Modifier.align(Alignment.Center).padding(horizontal = 16.dp))
        }
    }
}

/**
 * Scrolling down folds the bar into one button holding the current place, and the player comes down
 * into the room it leaves; scrolling back opens it.
 */
@Composable
private fun MinimizingBar(tab: Int, select: (Int) -> Unit) {
    var folded by remember { mutableStateOf(false) }
    val watch = rememberFoldOnScroll { folded = it }
    val backdrop = rememberGlassBackdrop()
    val colors = listOf(Color(0xFF4C6EF5), Color(0xFFE64980), Color(0xFFFAB005), Color(0xFF12B886))
    val down by animateFloatAsState(if (folded) 1f else 0f, spring(dampingRatio = 0.82f, stiffness = 340f), label = "player")
    BoxWithConstraints(Modifier.fillMaxWidth().height(260.dp).graphicsLayer { clip = true; shape = SmoothShape(22.dp) }) {
        LazyColumn(
            Modifier.fillMaxSize().nestedScroll(watch).glassBackdrop(backdrop, MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(24) {
                Box(Modifier.fillMaxWidth().height(44.dp).background(colors[it % 4], SmoothShape(14.dp)))
            }
        }
        // Full width above the bar, then between the folded button and the search button.
        MiniPlayer(
            backdrop,
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp + 62.dp * down, bottom = 84.dp - 70.dp * down)
                .width(maxWidth - 20.dp - 124.dp * down)
        )
        LiquidMinimizingTabBar(
            Places.filter { it.label != "Cari" }, tab.coerceAtMost(2), select, backdrop, folded, { folded = false },
            Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 10.dp).width(maxWidth - 86.dp)
        )
        GlassIconButton(
            Icons.Rounded.Search, "Cari", backdrop,
            Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 14.dp).size(56.dp)
        ) {}
    }
}

@Composable
private fun MiniPlayer(backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    Row(
        modifier.height(56.dp)
            .liquidGlass(backdrop, 28.dp, glassTint(), GlassStyle.Bar)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.MusicNote, null)
        Text(
            "Diputar", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Icon(Icons.Rounded.PlayArrow, "Putar", tint = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun BoxScope.PlayerBar(backdrop: GlassBackdrop, tab: Int, select: (Int) -> Unit) {
    Column(
        Modifier.align(Alignment.BottomCenter).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MiniPlayer(backdrop, Modifier.fillMaxWidth())
        LiquidTabBar(Places, tab, select, backdrop)
    }
}
