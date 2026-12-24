package com.materialglass.showcase.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.GlassIconButton
import com.materialglass.showcase.glass.LiquidContextMenu
import com.materialglass.showcase.glass.LiquidMenuDivider
import com.materialglass.showcase.glass.LiquidMenuItem
import com.materialglass.showcase.glass.LiquidSearchField
import com.materialglass.showcase.glass.LiquidToast
import com.materialglass.showcase.glass.ProgressiveBlurEdge
import com.materialglass.showcase.glass.glassBackdrop
import com.materialglass.showcase.glass.rememberGlassBackdrop
import com.materialglass.showcase.motion.Navigator
import com.materialglass.showcase.motion.Route
import com.materialglass.showcase.motion.ZoomSource
import com.materialglass.showcase.motion.zoomContent
import com.materialglass.showcase.motion.zoomShared
import com.materialglass.showcase.ui.Avatar
import com.materialglass.showcase.ui.AvatarStack
import com.materialglass.showcase.ui.EmptyState
import com.materialglass.showcase.ui.GroupedList
import com.materialglass.showcase.ui.ListRow
import com.materialglass.showcase.ui.LocalInPane
import com.materialglass.showcase.ui.PageMax
import com.materialglass.showcase.ui.ReorderList
import com.materialglass.showcase.ui.RowAction
import com.materialglass.showcase.ui.SeriesChart
import com.materialglass.showcase.ui.SkeletonRow
import com.materialglass.showcase.ui.SmoothShape
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import com.materialglass.showcase.ui.SoftCard
import com.materialglass.showcase.ui.SwipeList
import kotlinx.coroutines.launch

private class Mail(val from: String, val line: String)

private val Inbox = listOf(
    Mail("Rani Puspita", "Cucian kiloan sudah bisa diambil sore ini."),
    Mail("Bagas Wirawan", "Jadwal jemput besok jam 9, ya."),
    Mail("Sinta Maharani", "Nota bulan lalu aku kirim ulang.")
)

@Composable
fun ListsPage(onBack: () -> Unit) = GlassPage("Daftar", onBack) {
    var mails by remember { mutableStateOf(Inbox) }
    var removed by remember { mutableStateOf<Pair<Int, Mail>?>(null) }
    var order by remember { mutableStateOf(listOf("Cuci", "Keringkan", "Setrika", "Antar")) }
    var last by remember { mutableStateOf("Tahan kartu di bawah ini.") }
    fun take(mail: Mail) {
        removed = mails.indexOf(mail) to mail
        mails = mails - mail
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Geser baris ke kiri", style = MaterialTheme.typography.titleMedium)
        if (mails.isEmpty()) {
            EmptyState(
                Icons.Rounded.Inbox, "Kotak masuk kosong", "Pesan baru akan muncul di sini.",
                action = "Isi lagi"
            ) { mails = Inbox }
        }
        SwipeList(
            mails,
            key = { it.from },
            actions = { mail ->
                listOf(
                    RowAction("Arsipkan", Icons.Rounded.Archive, Color(0xFF3B82F6)) { take(mail) },
                    RowAction("Hapus", Icons.Rounded.Delete, Color(0xFFEF4444)) { take(mail) }
                )
            }
        ) { mail ->
            ListRow(
                mail.from, first = false, last = false, subtitle = mail.line,
                leading = { Avatar(mail.from, online = mail == Inbox.first()) }
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tekan tahan", style = MaterialTheme.typography.titleMedium)
        LiquidContextMenu(
            menu = { close ->
                LiquidMenuItem("Sematkan", Icons.Rounded.PushPin) { last = "Disematkan."; close() }
                LiquidMenuItem("Salin", Icons.Rounded.ContentCopy) { last = "Disalin."; close() }
                LiquidMenuItem("Bagikan", Icons.Rounded.Share) { last = "Dibagikan."; close() }
                LiquidMenuDivider()
                LiquidMenuItem("Hapus", Icons.Rounded.Delete, destructive = true) { last = "Dihapus."; close() }
            }
        ) {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Scenery(2, Modifier.fillMaxWidth().aspectRatio(2.4f).clip(SmoothShape(16.dp)))
                    Text("Pesanan #1042", style = MaterialTheme.typography.titleMedium)
                    Text(last, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Susun ulang", style = MaterialTheme.typography.titleMedium)
        ReorderList(order, { from, to -> order = order.toMutableList().apply { add(to, removeAt(from)) } }) { step, handle ->
            SoftCard(shape = SmoothShape(22.dp)) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(step, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    handle()
                }
            }
        }
    }

    LiquidToast(
        removed != null, "${removed?.second?.from ?: ""} dipindahkan", { removed = null }, "Urungkan"
    ) {
        removed?.let { (at, mail) ->
            mails = mails.toMutableList().apply { add(at.coerceAtMost(size), mail) }
        }
        removed = null
    }
}

private enum class Feed { Loading, Empty, Error }

@Composable
fun ContentPage(onBack: () -> Unit) = GlassPage("Konten", onBack) {
    var feed by remember { mutableStateOf(Feed.Loading) }

    Demo("Memuat, kosong, gagal", "Ketiganya menempati tempat daftar yang sama.") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Feed.entries.forEach {
                SoftButton(
                    onClick = { feed = it },
                    style = if (it == feed) SoftButtonStyle.Primary else SoftButtonStyle.Neutral
                ) { Text(listOf("Memuat", "Kosong", "Gagal")[it.ordinal]) }
            }
        }
        when (feed) {
            Feed.Loading -> GroupedList { repeat(3) { SkeletonRow(it == 0, it == 2) } }
            Feed.Empty -> EmptyState(
                Icons.Rounded.Inbox, "Belum ada pesanan", "Pesanan yang kamu buat akan tampil di sini.",
                action = "Buat pesanan"
            ) { feed = Feed.Loading }
            Feed.Error -> EmptyState(
                Icons.Rounded.CloudOff, "Gagal memuat pesanan", "Periksa sambungan internet, lalu coba lagi.",
                action = "Coba lagi", error = true
            ) { feed = Feed.Loading }
        }
    }
    Demo("Avatar", "Inisial di atas warna yang tetap milik orangnya.") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar("Rani Puspita", online = true)
            Avatar("Bagas Wirawan")
            AvatarStack(listOf("Sinta Maharani", "Dimas Aji", "Lia Kusuma", "Yoga Pratama", "Nadia Sari", "Eko Susilo"))
        }
    }
    Demo("Grafik batang", "Sentuh atau geser untuk membaca hari lain.") {
        SeriesChart(
            listOf(18f, 24f, 15f, 31f, 27f, 42f, 36f),
            listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"), "kg"
        )
    }
    Demo("Grafik garis") {
        SeriesChart(
            listOf(310f, 420f, 380f, 510f, 470f, 640f),
            listOf("Jul", "Agu", "Sep", "Okt", "Nov", "Des"), "pesanan", line = true
        )
    }
}

private val Sceneries = listOf("Bukit pagi", "Senja di laut", "Malam berbulan", "Padang hijau", "Fajar ungu", "Siang cerah")

/** A small landscape drawn in code, so the demo carries no picture files. */
@Composable
fun Scenery(index: Int, modifier: Modifier = Modifier) {
    val skies = listOf(
        0xFF7DB7F0 to 0xFFFFD9A8, 0xFF3B2E7E to 0xFFFF8A65, 0xFF0B1030 to 0xFF2B3A6B,
        0xFF5FC3E4 to 0xFFDFF5C9, 0xFF54307A to 0xFFF2A6C2, 0xFF2F80ED to 0xFFB6E3FF
    )
    val lands = listOf(0xFF3F7D5A, 0xFF1D2A4D, 0xFF101A33, 0xFF4F9A3E, 0xFF3A2550, 0xFF2E7D6B)
    val (top, low) = skies[index % skies.size]
    val land = Color(lands[index % lands.size])
    Canvas(modifier.semantics { contentDescription = Sceneries[index % Sceneries.size] }) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(top), Color(low))))
        drawCircle(
            Color.White.copy(alpha = 0.85f), h * 0.11f,
            Offset(w * (0.2f + 0.12f * (index % 6)), h * 0.28f)
        )
        fun hill(base: Float, rise: Float, shift: Float, color: Color) = drawPath(
            Path().apply {
                moveTo(0f, h * base)
                cubicTo(w * (0.25f + shift), h * (base - rise), w * (0.45f + shift), h * (base + rise), w * 0.7f, h * base)
                cubicTo(w * 0.85f, h * (base - rise), w * 0.95f, h * base, w, h * (base - rise * 0.5f))
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color
        )
        hill(0.66f, 0.22f, 0.02f * index, land.copy(alpha = 0.6f))
        hill(0.8f, 0.16f, -0.03f * index, land)
    }
}

@Composable
fun GalleryPage(navigator: Navigator, onBack: () -> Unit) = GlassPage("Foto", onBack) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Sceneries.indices.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    val id = "photo$i"
                    ZoomSource(navigator, id, Modifier.weight(1f)) {
                        Scenery(
                            i,
                            Modifier.fillMaxWidth().aspectRatio(4f / 3f).zoomShared("photo")
                                .clip(SmoothShape(14.dp))
                                .clickable(onClickLabel = Sceneries[i]) { navigator.push(Route(id, from = id)) }
                        )
                    }
                }
            }
        }
    }
}

/** One picture on black: pinch or double-tap to look closer, pull down to put it back. */
@Composable
fun PhotoPage(index: Int, onBack: () -> Unit) {
    var zoom by remember { mutableStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var pull by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()
    val rest = androidx.compose.ui.platform.LocalDensity.current
    val backdrop = rememberGlassBackdrop()
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().zoomContent().glassBackdrop(backdrop, Color.Black)
                .graphicsLayer { alpha = 1f - (pull / (size.height * 0.5f)).coerceIn(0f, 0.7f) }
                .background(Color.Black)
        )
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = {
                        val from = zoom
                        val to = if (zoom > 1f) 1f else 2.5f
                        val moved = pan
                        scope.launch {
                            androidx.compose.animation.core.animate(0f, 1f) { p, _ ->
                                zoom = from + (to - from) * p
                                pan = moved * (1f - p)
                            }
                        }
                    })
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val scale = event.calculateZoom()
                            val move = event.calculatePan()
                            zoom = (zoom * scale).coerceIn(1f, 5f)
                            if (zoom > 1f) {
                                val x = size.width * (zoom - 1f) / 2f
                                val y = size.width * 0.75f * (zoom - 1f) / 2f
                                pan = Offset((pan.x + move.x).coerceIn(-x, x), (pan.y + move.y).coerceIn(-y, y))
                                pull = 0f
                            } else {
                                pan = Offset.Zero
                                pull = (pull + move.y).coerceAtLeast(0f)
                            }
                            if (move != Offset.Zero || scale != 1f) {
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                        if (pull > with(rest) { 120.dp.toPx() }) onBack()
                        else if (pull > 0f) {
                            val from = pull
                            scope.launch { androidx.compose.animation.core.animate(from, 0f) { v, _ -> pull = v } }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Scenery(
                index,
                Modifier.widthIn(max = 1000.dp).fillMaxWidth().aspectRatio(4f / 3f)
                    // Before zoomShared, which reads where these layers have put the picture.
                    .graphicsLayer {
                        val small = 1f - (pull / (size.height * 4f)).coerceIn(0f, 0.25f)
                        scaleX = zoom * small
                        scaleY = zoom * small
                        translationX = pan.x
                        translationY = pan.y + pull
                    }
                    .zoomShared("photo")
            )
        }
        GlassIconButton(
            Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", backdrop,
            Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp).zoomContent(),
            onClick = onBack
        )
    }
}

private val Catalog = listOf(
    "Cuci kering lipat", "Cuci setrika", "Setrika saja", "Cuci sepatu", "Cuci tas", "Cuci bed cover",
    "Cuci karpet", "Cuci boneka", "Dry clean jas", "Antar jemput", "Paket kilat 3 jam", "Paket bulanan"
)

/** Search as a place of its own: the field stays at the top, what it finds scrolls under it. */
@Composable
fun SearchPage(onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var recent by remember { mutableStateOf(listOf("Cuci sepatu", "Bed cover")) }
    val focus = remember { FocusRequester() }
    val backdrop = rememberGlassBackdrop()
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val found = Catalog.filter { it.contains(query.trim(), ignoreCase = true) }
    val inPane = LocalInPane.current
    // Beside the list it was chosen from, the keyboard waits to be asked for.
    LaunchedEffect(Unit) { if (query.isEmpty() && !inPane) focus.requestFocus() }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().glassBackdrop(backdrop, background).imePadding()
                .statusBarsPadding().navigationBarsPadding()
                .wrapContentWidth().widthIn(max = PageMax),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 88.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (query.isBlank() && recent.isNotEmpty()) item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recent.take(3).forEach { AssistChip({ query = it }, { Text(it, maxLines = 1) }) }
                }
            }
            if (found.isEmpty()) item {
                EmptyState(
                    Icons.Rounded.SearchOff, "Tidak ada \"${query.trim()}\"",
                    "Coba kata yang lebih pendek, misalnya cuci.", action = "Hapus pencarian"
                ) { query = "" }
            }
            items(found.size) { i ->
                ListRow(
                    found[i], first = i == 0, last = i == found.lastIndex,
                    onClick = { recent = (listOf(found[i]) + recent).distinct() },
                    leading = if (found[i] in recent) {
                        { androidx.compose.material3.Icon(Icons.Rounded.History, "Pernah dicari") }
                    } else null
                )
            }
        }
        ProgressiveBlurEdge(backdrop, background, Modifier.fillMaxWidth().height(statusBar + 80.dp))
        Row(
            Modifier.align(Alignment.TopCenter).statusBarsPadding().widthIn(max = PageMax).fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!inPane) GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", backdrop, onClick = onBack)
            LiquidSearchField(query, { query = it }, backdrop, Modifier.weight(1f).focusRequester(focus))
        }
    }
}
