package com.materialglass.showcase.screens

import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.materialglass.showcase.motion.Navigator
import com.materialglass.showcase.motion.Route

@Composable
fun PageScreen(key: String, navigator: Navigator) {
    val back = { navigator.pop() }
    when (key) {
        "actions" -> ActionsPage(back)
        "communication" -> CommunicationPage(back)
        "containment" -> ContainmentPage(back)
        "navigation" -> NavigationPage(back)
        "selection" -> SelectionPage(back)
        "inputs" -> InputsPage(back)
        "energy" -> EnergyPage(back)
        "modal" -> GlassPage("Modal", back, modal = true) {
            Demo("Presentasi modal", "Untuk tugas yang berdiri sendiri. Tutup dengan X atau gesture back.") {
                Text("Halaman ini naik dari bawah.")
            }
        }
        else -> {
            val level = key.removePrefix("detail").toIntOrNull() ?: 1
            GlassPage("Level $level", back) {
                repeat(8) {
                    Demo("Baris ${it + 1}", "Gulir ke atas untuk melihat progressive blur di bawah judul.") {
                        if (it == 0) SoftButton(onClick = { navigator.push(Route("detail${level + 1}")) }) { Text("Push lagi") }
                    }
                }
            }
        }
    }
}
