@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.materialglass.showcase.screens

import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.DocumentScanner
import com.materialglass.showcase.glass.LiquidMenuDivider
import com.materialglass.showcase.glass.LiquidMenuActions
import com.materialglass.showcase.glass.MenuAction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ToggleButton
import com.materialglass.showcase.glass.GlassStyle
import com.materialglass.showcase.glass.glassTint
import com.materialglass.showcase.glass.liquidGlass
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.GlassButton
import com.materialglass.showcase.glass.LiquidFab
import com.materialglass.showcase.glass.LiquidMenu
import com.materialglass.showcase.glass.LiquidMenuItem
import com.materialglass.showcase.glass.LiquidToast
import com.materialglass.showcase.glass.LiquidToolbar
import com.materialglass.showcase.glass.MenuAnchor
import com.materialglass.showcase.glass.ToolbarAction
import com.materialglass.showcase.glass.menuAnchor
import com.materialglass.showcase.ui.GlassSegmented
import com.materialglass.showcase.ui.GlassSlider
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import com.materialglass.showcase.ui.SoftIconButton

@Composable
fun ActionsPage(onBack: () -> Unit) = GlassPage("Actions", onBack) {
    Demo("Button", "Tekan: pill berubah jadi kotak bersudut halus.") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftButton(onClick = {}) { Text("Filled") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Tonal) { Text("Tonal") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Neutral) { Text("Netral") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Outline) { Text("Outlined") }
            SoftButton(onClick = {}, enabled = false) { Text("Nonaktif") }
        }
    }
    Demo("Icon button") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftIconButton(Icons.Rounded.Favorite, "Suka")
            SoftIconButton(Icons.Rounded.Edit, "Ubah", style = SoftButtonStyle.Primary)
            SoftIconButton(Icons.Rounded.Share, "Bagikan", style = SoftButtonStyle.Tonal)
            SoftIconButton(Icons.Rounded.Add, "Tambah", style = SoftButtonStyle.Outline)
        }
    }
    Demo("Button di atas konten", "Tombol yang mengambang di atas gambar memakai kaca.") {
        Stage(150) { backdrop ->
            Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    backdrop, {},
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) { Text("Putar") }
                GlassButton(backdrop, {}) { Text("Simpan") }
            }
        }
    }
    Demo("Segmented button", "Satu track, pill meluncur ke pilihan.") {
        var pick by remember { mutableIntStateOf(0) }
        GlassSegmented(listOf("Hari", "Minggu", "Bulan"), pick, { pick = it })
    }
    Demo("Button group", "Yang ditekan melebar, tetangganya mengalah.") {
        ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
            listOf("Satu", "Dua", "Tiga").forEach { label ->
                customItem(
                    buttonGroupContent = {
                        val source = remember { MutableInteractionSource() }
                        SoftButton(
                            onClick = {},
                            modifier = Modifier.animateWidth(source),
                            style = SoftButtonStyle.Neutral,
                            interactionSource = source
                        ) { Text(label) }
                    },
                    menuContent = { DropdownMenuItem(text = { Text(label) }, onClick = { it.dismiss() }) }
                )
            }
        }
    }
    Demo("Toggle button", "Bentuknya berbeda saat aktif, ditekan, dan mati.") {
        var bold by remember { mutableStateOf(true) }
        var italic by remember { mutableStateOf(false) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleButton(checked = bold, onCheckedChange = { bold = it }) { Icon(Icons.Rounded.FormatBold, "Tebal") }
            ToggleButton(checked = italic, onCheckedChange = { italic = it }) { Icon(Icons.Rounded.FormatItalic, "Miring") }
        }
    }
    Demo("Split button", "Aksi utama dan menu di sebelahnya.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            SoftButton(onClick = {}) { Text("Simpan") }
            SoftIconButton(Icons.Rounded.KeyboardArrowDown, "Opsi simpan", Modifier.menuAnchor(anchor), SoftButtonStyle.Primary) {
                open = true
            }
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Simpan sebagai draf") { open = false }
            LiquidMenuItem("Simpan salinan") { open = false }
        }
    }
    Demo("Menu catatan", "Aksi cepat di atas, baris dengan keterangan dan panah, hapus terpisah.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        SoftIconButton(Icons.Rounded.MoreHoriz, "Opsi catatan", Modifier.menuAnchor(anchor), SoftButtonStyle.Tonal) { open = true }
        LiquidMenu(open, anchor, { open = false }) {
            val close = { open = false }
            LiquidMenuActions(
                listOf(
                    MenuAction("Pindai", Icons.Outlined.DocumentScanner, close),
                    MenuAction("Lepas pin", Icons.Outlined.PushPin, close),
                    MenuAction("Kunci", Icons.Outlined.Lock, close)
                )
            )
            LiquidMenuDivider()
            LiquidMenuItem("Cari di catatan", Icons.Outlined.Search, onClick = close)
            LiquidMenuItem("Pindahkan catatan", Icons.Outlined.Folder, onClick = close)
            LiquidMenuItem("Ringkas", Icons.Outlined.Summarize, onClick = close)
            LiquidMenuItem("Opsi catatan", Icons.Outlined.Tune, chevron = true, onClick = close)
            LiquidMenuItem("Tampilan lampiran", Icons.Outlined.ViewAgenda, subtitle = "Besar", chevron = true, onClick = close)
            LiquidMenuItem("Hasil hitungan", Icons.Outlined.Calculate, subtitle = "Sarankan hasil", chevron = true, onClick = close)
            LiquidMenuDivider()
            LiquidMenuItem("Hapus", Icons.Outlined.Delete, destructive = true, onClick = close)
        }
    }
    Demo("Floating toolbar", "Kapsul kaca; aksi yang aktif diberi lingkaran warna.") {
        var bold by remember { mutableStateOf(true) }
        var italic by remember { mutableStateOf(false) }
        var underline by remember { mutableStateOf(false) }
        Stage(130) { backdrop ->
            LiquidToolbar(
                listOf(
                    ToolbarAction(Icons.Rounded.FormatBold, "Tebal", bold) { bold = !bold },
                    ToolbarAction(Icons.Rounded.FormatItalic, "Miring", italic) { italic = !italic },
                    ToolbarAction(Icons.Rounded.FormatUnderlined, "Garis bawah", underline) { underline = !underline },
                    ToolbarAction(Icons.Rounded.Link, "Tautan") {}
                ),
                backdrop,
                Modifier.align(Alignment.Center)
            )
        }
    }
    Demo("Toolbar jadi menu", "Seluruh kapsul mengumpul jadi tetes, lalu mengembang jadi menu.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Stage(380) { backdrop ->
            LiquidToolbar(
                listOf(
                    ToolbarAction(Icons.Rounded.Edit, "Tulis") {},
                    ToolbarAction(Icons.Rounded.Link, "Lampirkan") { open = true },
                    ToolbarAction(Icons.Rounded.Share, "Bagikan") {}
                ),
                backdrop,
                Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp).menuAnchor(anchor)
            )
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Pindai dokumen", Icons.Rounded.Edit) { open = false }
            LiquidMenuItem("Ambil foto", Icons.Rounded.Favorite) { open = false }
            LiquidMenuItem("Pilih foto", Icons.Rounded.Add) { open = false }
            LiquidMenuItem("Rekam suara", Icons.Rounded.Mail) { open = false }
            LiquidMenuItem("Lampirkan berkas", Icons.Rounded.Link) { open = false }
        }
    }
    Demo("FAB & extended FAB", "Kaca berwarna primary.") {
        Stage(150) { backdrop ->
            Row(
                Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidFab(Icons.Rounded.Add, "Tambah", backdrop, size = 48.dp) {}
                LiquidFab(Icons.Rounded.Add, "Tambah", backdrop) {}
                LiquidFab(Icons.Rounded.Edit, "Tulis", backdrop, text = "Tulis") {}
            }
        }
    }
    Demo("FAB menu", "Menu tumbuh dari tombolnya.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Stage(120) { backdrop ->
            LiquidFab(
                Icons.Rounded.Add, "Menu aksi", backdrop,
                Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).menuAnchor(anchor)
            ) { open = true }
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Pesan", Icons.Rounded.Mail) { open = false }
            LiquidMenuItem("Catatan", Icons.Rounded.Edit) { open = false }
            LiquidMenuItem("Bagikan", Icons.Rounded.Share) { open = false }
        }
    }
}

@Composable
fun CommunicationPage(onBack: () -> Unit) = GlassPage("Communication", onBack) {
    var progress by remember { mutableFloatStateOf(0.6f) }
    Demo("Loading indicator", "Spinner Material: bentuknya berubah-ubah.") {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            LoadingIndicator(Modifier.size(56.dp))
            ContainedLoadingIndicator(Modifier.size(56.dp))
            CircularWavyProgressIndicator(Modifier.size(48.dp))
        }
    }
    Demo("Loading di atas konten", "Indikator Material di dalam kartu kaca, seperti HUD Apple.") {
        Stage(220) { backdrop ->
            Column(
                Modifier.align(Alignment.Center).size(140.dp)
                    .liquidGlass(backdrop, 34.dp, glassTint(), GlassStyle.Frosted),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadingIndicator(Modifier.size(64.dp))
                Text("Memuat", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Wavy progress", "Linear dan circular, determinate dan tidak.") {
        LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        LinearWavyProgressIndicator(Modifier.fillMaxWidth())
        CircularWavyProgressIndicator(progress = { progress }, modifier = Modifier.size(56.dp))
        GlassSlider(progress, { progress = it }, "Ubah progress")
    }
    Demo("Progress di kapsul kaca", "Status unduhan yang mengambang.") {
        Stage(170) { backdrop ->
            Row(
                Modifier.align(Alignment.Center).padding(horizontal = 16.dp).fillMaxWidth().height(72.dp)
                    .liquidGlass(backdrop, 36.dp, glassTint(), GlassStyle.Frosted)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularWavyProgressIndicator(progress = { progress }, modifier = Modifier.size(40.dp))
                Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Mengunduh ${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
    Demo("Badge") {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            BadgedBox(badge = { Badge() }) { Icon(Icons.Rounded.Mail, "Ada pesan baru") }
            BadgedBox(badge = { Badge { Text("12") } }) { Icon(Icons.Rounded.Mail, "12 pesan baru") }
        }
    }
    Demo("Snackbar", "Jadi banner kaca yang turun dari atas.") {
        var shown by remember { mutableStateOf(false) }
        SoftButton(onClick = { shown = true }) { Text("Tampilkan") }
        LiquidToast(shown, "Item dihapus", { shown = false }, action = "Urungkan")
    }
    Demo("Tooltip", "Jadi popover kaca di dekat tombolnya.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Box {
            SoftIconButton(Icons.Rounded.Favorite, "Info favorit", Modifier.menuAnchor(anchor)) { open = true }
        }
        LiquidMenu(open, anchor, { open = false }) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                Text("Favorit", style = MaterialTheme.typography.titleSmall)
                Text("Simpan agar mudah ditemukan lagi.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
