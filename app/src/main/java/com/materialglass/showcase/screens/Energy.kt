package com.materialglass.showcase.screens

import androidx.compose.runtime.CompositionLocalProvider
import com.materialglass.showcase.energy.LocalEnergyBackdrop
import com.materialglass.showcase.energy.EnergyButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.materialglass.showcase.glass.MenuAnchor
import com.materialglass.showcase.glass.menuAnchor
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.energy.EnergyAiChip
import com.materialglass.showcase.energy.EnergyDotsLoader
import com.materialglass.showcase.energy.EnergyGenerateDemo
import com.materialglass.showcase.energy.EnergyGlowCard
import com.materialglass.showcase.energy.EnergyPromptBar
import com.materialglass.showcase.energy.EnergyStatusPill
import com.materialglass.showcase.energy.EnergyVisualSearch
import com.materialglass.showcase.energy.EnergyVoiceBar
import com.materialglass.showcase.energy.EnergyVoicePanel
import com.materialglass.showcase.energy.EnergyVoicePopup
import kotlinx.coroutines.delay

private val Statuses = listOf("Meninjau permintaan…", "Memindai kotak masuk…", "Menyusun jawaban…")

@Composable
fun EnergyPage(onBack: () -> Unit) = EnergyContent(onBack)

@Composable
private fun EnergyContent(onBack: () -> Unit) = GlassPage("Energy", onBack) {
    // The control that asked for the assistant: the sheet grows out of it and goes home to it.
    var voice by remember { mutableStateOf(false) }
    val fromButton = remember { MenuAnchor() }
    val fromChip = remember { MenuAnchor() }
    var opener by remember { mutableStateOf(fromButton) }
    EnergyVoicePopup(voice, opener, { voice = false })
    var panel by remember { mutableStateOf(false) }
    EnergyVoicePanel(panel, { panel = false })
    var recording by remember { mutableStateOf(false) }
    var status by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2200)
            status = (status + 1) % Statuses.size
        }
    }
    Demo("Voice pop-up", "Tumbuh dari tombol yang diketuk, mendengar, memberi tahu yang sedang dikerjakan, lalu menjawab. Suaranya simulasi.") {
        EnergyStage(130) {
            EnergyButton(
                { opener = fromButton; voice = true },
                Modifier.menuAnchor(fromButton)
            ) {
                Text("Buka asisten suara", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Panel suara", "Turun dari atas sebagai kaca cair bergelombang, mengumpul jadi tetesan saat berpikir, lalu terbuka lagi dengan jawabannya.") {
        EnergyStage(130) {
            EnergyButton({ panel = true }) {
                Text("Buka panel suara", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Prompt bar", "Cahaya hanya hadir saat mendengar atau berpikir. Ketuk, ketik, lalu kirim.") {
        EnergyStage(130) { EnergyPromptBar() }
    }
    Demo("Voice bar", "Kapsul dikte: halo dan gelombang mengikuti suara. Ketuk mikrofon.") {
        EnergyStage(130) { EnergyVoiceBar(recording, { recording = !recording }) }
    }
    Demo("Pencarian visual", "Lingkari yang ingin dicari. Ketuk gambarnya.") {
        EnergyVisualSearch()
    }
    Demo("Tombol", "Cahaya di tepi tombol berarti aksi ini dikerjakan AI.") {
        // One above the other, so the button can grow without pushing its neighbour.
        EnergyStage(180) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EnergyGenerateDemo()
                EnergyAiChip("Mode AI", { opener = fromChip; voice = true }, Modifier.menuAnchor(fromChip))
            }
        }
    }
    Demo("Status dan loader", "Selalu katakan apa yang sedang terjadi.") {
        EnergyStage(250) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                EnergyStatusPill(Statuses[status])
                EnergyDotsLoader()
            }
        }
    }
    Demo("Glow card", "Menandai isi yang baru saja dibuat untukmu.") {
        EnergyStage(230) { EnergyGlowCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Daftar bawaan", style = MaterialTheme.typography.titleMedium)
            listOf("Jaket tebal", "Sarung tangan", "Kamera", "Botol minum").forEach {
                Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } }
    }
}

/** The stage of the other glass demos, with the pieces on it looking through its scenery. */
@Composable
private fun EnergyStage(height: Int, content: @Composable () -> Unit) = Stage(height) { backdrop ->
    CompositionLocalProvider(LocalEnergyBackdrop provides backdrop) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { content() }
    }
}
