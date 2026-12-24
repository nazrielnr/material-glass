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

private val Statuses = listOf("Reviewing your request…", "Scanning your inbox…", "Writing an answer…")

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
    Demo("Voice pop-up", "Grows from the button you tap, listens, says what it is doing, then answers. The voice is simulated.") {
        EnergyStage(130) {
            EnergyButton(
                { opener = fromButton; voice = true },
                Modifier.menuAnchor(fromButton)
            ) {
                Text("Open voice assistant", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Voice panel", "Pours from the top as rippling liquid glass, gathers into a droplet while thinking, then opens with the answer.") {
        EnergyStage(130) {
            EnergyButton({ panel = true }) {
                Text("Open voice panel", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Prompt bar", "Light appears only while listening or thinking. Tap, type and send.") {
        EnergyStage(130) { EnergyPromptBar() }
    }
    Demo("Voice bar", "Dictation capsule: halo and wave follow your voice. Tap the mic.") {
        EnergyStage(130) { EnergyVoiceBar(recording, { recording = !recording }) }
    }
    Demo("Visual search", "Circle what you want to find. Tap the picture.") {
        EnergyVisualSearch()
    }
    Demo("Buttons", "A glowing edge means AI does this action.") {
        // One above the other, so the button can grow without pushing its neighbour.
        EnergyStage(180) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EnergyGenerateDemo()
                EnergyAiChip("AI mode", { opener = fromChip; voice = true }, Modifier.menuAnchor(fromChip))
            }
        }
    }
    Demo("Status and loaders", "Always say what is happening.") {
        EnergyStage(250) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                EnergyStatusPill(Statuses[status])
                EnergyDotsLoader()
            }
        }
    }
    Demo("Glow card", "Marks content just made for you.") {
        EnergyStage(230) { EnergyGlowCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text("Packing list", style = MaterialTheme.typography.titleMedium)
            listOf("Warm jacket", "Gloves", "Camera", "Water bottle").forEach {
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
