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
        "lists" -> ListsPage(back)
        "content" -> ContentPage(back)
        "gallery" -> GalleryPage(navigator, back)
        "search" -> SearchPage(back)
        "modal" -> GlassPage("Modal", back, modal = true, subtitle = "Step 2 of 2") {
            Demo("Modal presentation", "For a self-contained task. Close with X or the back gesture.") {
                Text("This page rose from the bottom.")
            }
        }
        else -> if (key.startsWith("photo")) PhotoPage(key.removePrefix("photo").toInt(), back) else {
            val level = key.removePrefix("detail").toIntOrNull() ?: 1
            GlassPage("Level $level", back) {
                repeat(8) {
                    Demo("Row ${it + 1}", "Scroll up to see progressive blur under the title.") {
                        if (it == 0) SoftButton(onClick = { navigator.push(Route("detail${level + 1}")) }) { Text("Push again") }
                    }
                }
            }
        }
    }
}
