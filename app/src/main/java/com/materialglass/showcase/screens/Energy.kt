package com.materialglass.showcase.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.materialglass.showcase.energy.EnergyTaskCard
import com.materialglass.showcase.energy.EnergyVisualSearch
import com.materialglass.showcase.energy.EnergyVoiceBar
import com.materialglass.showcase.energy.EnergyVoicePopup
import com.materialglass.showcase.ui.SoftButton
import kotlinx.coroutines.delay

private val Statuses = listOf("Meninjau permintaan…", "Memindai kotak masuk…", "Menyusun jawaban…")

@Composable
fun EnergyPage(onBack: () -> Unit) {
    var popup by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        EnergyContent(onBack) { popup = true }
        EnergyVoicePopup(popup, { popup = false })
    }
}

@Composable
private fun EnergyContent(onBack: () -> Unit, openVoice: () -> Unit) = GlassPage("Energy", onBack) {
    var recording by remember { mutableStateOf(false) }
    var status by remember { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0.1f) }
    var run by remember { mutableIntStateOf(0) }
    var stopped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2200)
            status = (status + 1) % Statuses.size
        }
    }
    LaunchedEffect(run, stopped) {
        while (!stopped && progress < 1f) {
            delay(700)
            progress = (progress + 0.08f).coerceAtMost(1f)
        }
    }

    Demo("Voice pop-up", "Naik dari bawah, mendengar, memberi tahu yang sedang dikerjakan, lalu menjawab. Suaranya simulasi.") {
        SoftButton(onClick = openVoice, modifier = Modifier.fillMaxWidth()) { Text("Buka asisten suara") }
    }
    Demo("Prompt bar", "Cahaya hanya hadir saat mendengar atau berpikir. Ketuk, ketik, lalu kirim.") {
        EnergyPromptBar()
    }
    Demo("Voice bar", "Kapsul dikte: halo dan gelombang mengikuti suara. Ketuk mikrofon.") {
        EnergyVoiceBar(recording, { recording = !recording })
    }
    Demo("Pencarian visual", "Lingkari yang ingin dicari. Ketuk gambarnya.") {
        EnergyVisualSearch()
    }
    Demo("Tombol", "Cahaya di tepi tombol berarti aksi ini dikerjakan AI.") {
        // One above the other, so the button can grow without pushing its neighbour.
        Column(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EnergyGenerateDemo()
            EnergyAiChip("Mode AI", openVoice)
        }
    }
    Demo("Status dan loader", "Selalu katakan apa yang sedang terjadi.") {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { EnergyStatusPill(Statuses[status]) }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { EnergyDotsLoader() }
    }
    Demo("Task card", "Untuk pekerjaan panjang: bentuk yang terus berubah, progres, dan jalan keluar.") {
        EnergyTaskCard("Menyusun rencana…", progress, {
            if (progress >= 1f) {
                progress = 0f
                stopped = false
                run++
            } else stopped = !stopped
        })
    }
    Demo("Glow card", "Menandai isi yang baru saja dibuat untukmu.") {
        EnergyGlowCard(Modifier.fillMaxWidth()) {
            Text("Daftar bawaan", style = MaterialTheme.typography.titleMedium)
            listOf("Jaket tebal", "Sarung tangan", "Kamera", "Botol minum").forEach {
                Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
