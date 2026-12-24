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
    Demo("Button", "Press: the pill becomes a soft-cornered square.") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftButton(onClick = {}) { Text("Filled") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Tonal) { Text("Tonal") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Neutral) { Text("Neutral") }
            SoftButton(onClick = {}, style = SoftButtonStyle.Outline) { Text("Outlined") }
            SoftButton(onClick = {}, enabled = false) { Text("Disabled") }
        }
    }
    Demo("Icon button") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SoftIconButton(Icons.Rounded.Favorite, "Like")
            SoftIconButton(Icons.Rounded.Edit, "Edit", style = SoftButtonStyle.Primary)
            SoftIconButton(Icons.Rounded.Share, "Share", style = SoftButtonStyle.Tonal)
            SoftIconButton(Icons.Rounded.Add, "Add", style = SoftButtonStyle.Outline)
        }
    }
    Demo("Buttons over content", "Buttons floating over an image use glass.") {
        Stage(150) { backdrop ->
            Row(Modifier.align(Alignment.Center), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    backdrop, {},
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) { Text("Play") }
                GlassButton(backdrop, {}) { Text("Save") }
            }
        }
    }
    Demo("Segmented button", "One track, a pill slides to the choice.") {
        var pick by remember { mutableIntStateOf(0) }
        GlassSegmented(listOf("Day", "Week", "Month"), pick, { pick = it })
    }
    Demo("Button group", "The pressed one widens, its neighbours give way.") {
        ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
            listOf("One", "Two", "Three").forEach { label ->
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
    Demo("Toggle button", "A different shape when on, pressed and off.") {
        var bold by remember { mutableStateOf(true) }
        var italic by remember { mutableStateOf(false) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleButton(checked = bold, onCheckedChange = { bold = it }) { Icon(Icons.Rounded.FormatBold, "Bold") }
            ToggleButton(checked = italic, onCheckedChange = { italic = it }) { Icon(Icons.Rounded.FormatItalic, "Italic") }
        }
    }
    Demo("Split button", "A main action with a menu beside it.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            SoftButton(onClick = {}) { Text("Save") }
            SoftIconButton(Icons.Rounded.KeyboardArrowDown, "Save options", Modifier.menuAnchor(anchor), SoftButtonStyle.Primary) {
                open = true
            }
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Save as draft") { open = false }
            LiquidMenuItem("Save a copy") { open = false }
        }
    }
    Demo("Note menu", "Quick actions on top, rows with details and arrows, delete set apart.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        SoftIconButton(Icons.Rounded.MoreHoriz, "Note options", Modifier.menuAnchor(anchor), SoftButtonStyle.Tonal) { open = true }
        LiquidMenu(open, anchor, { open = false }) {
            val close = { open = false }
            LiquidMenuActions(
                listOf(
                    MenuAction("Scan", Icons.Outlined.DocumentScanner, close),
                    MenuAction("Unpin", Icons.Outlined.PushPin, close),
                    MenuAction("Lock", Icons.Outlined.Lock, close)
                )
            )
            LiquidMenuDivider()
            LiquidMenuItem("Find in note", Icons.Outlined.Search, onClick = close)
            LiquidMenuItem("Move note", Icons.Outlined.Folder, onClick = close)
            LiquidMenuItem("Summarise", Icons.Outlined.Summarize, onClick = close)
            LiquidMenuItem("Note options", Icons.Outlined.Tune, chevron = true, onClick = close)
            LiquidMenuItem("Attachment view", Icons.Outlined.ViewAgenda, subtitle = "Large", chevron = true, onClick = close)
            LiquidMenuItem("Math results", Icons.Outlined.Calculate, subtitle = "Suggest results", chevron = true, onClick = close)
            LiquidMenuDivider()
            LiquidMenuItem("Delete", Icons.Outlined.Delete, destructive = true, onClick = close)
        }
    }
    Demo("Floating toolbar", "A glass capsule; active actions get a coloured circle.") {
        var bold by remember { mutableStateOf(true) }
        var italic by remember { mutableStateOf(false) }
        var underline by remember { mutableStateOf(false) }
        Stage(130) { backdrop ->
            LiquidToolbar(
                listOf(
                    ToolbarAction(Icons.Rounded.FormatBold, "Bold", bold) { bold = !bold },
                    ToolbarAction(Icons.Rounded.FormatItalic, "Italic", italic) { italic = !italic },
                    ToolbarAction(Icons.Rounded.FormatUnderlined, "Underline", underline) { underline = !underline },
                    ToolbarAction(Icons.Rounded.Link, "Link") {}
                ),
                backdrop,
                Modifier.align(Alignment.Center)
            )
        }
    }
    Demo("Toolbar into menu", "The capsule gathers into a drop, then opens into a menu.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Stage(380) { backdrop ->
            LiquidToolbar(
                listOf(
                    ToolbarAction(Icons.Rounded.Edit, "Write") {},
                    ToolbarAction(Icons.Rounded.Link, "Attach") { open = true },
                    ToolbarAction(Icons.Rounded.Share, "Share") {}
                ),
                backdrop,
                Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp).menuAnchor(anchor)
            )
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Scan document", Icons.Rounded.Edit) { open = false }
            LiquidMenuItem("Take photo", Icons.Rounded.Favorite) { open = false }
            LiquidMenuItem("Choose photo", Icons.Rounded.Add) { open = false }
            LiquidMenuItem("Record audio", Icons.Rounded.Mail) { open = false }
            LiquidMenuItem("Attach file", Icons.Rounded.Link) { open = false }
        }
    }
    Demo("FAB & extended FAB", "Glass tinted with primary.") {
        Stage(150) { backdrop ->
            Row(
                Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidFab(Icons.Rounded.Add, "Add", backdrop, size = 48.dp) {}
                LiquidFab(Icons.Rounded.Add, "Add", backdrop) {}
                LiquidFab(Icons.Rounded.Edit, "Write", backdrop, text = "Write") {}
            }
        }
    }
    Demo("FAB menu", "The menu grows out of its button.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Stage(120) { backdrop ->
            LiquidFab(
                Icons.Rounded.Add, "Action menu", backdrop,
                Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).menuAnchor(anchor)
            ) { open = true }
        }
        LiquidMenu(open, anchor, { open = false }) {
            LiquidMenuItem("Message", Icons.Rounded.Mail) { open = false }
            LiquidMenuItem("Note", Icons.Rounded.Edit) { open = false }
            LiquidMenuItem("Share", Icons.Rounded.Share) { open = false }
        }
    }
}

@Composable
fun CommunicationPage(onBack: () -> Unit) = GlassPage("Communication", onBack) {
    var progress by remember { mutableFloatStateOf(0.6f) }
    Demo("Loading indicator", "Material's spinner, changing shape as it turns.") {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            LoadingIndicator(Modifier.size(56.dp))
            ContainedLoadingIndicator(Modifier.size(56.dp))
            CircularWavyProgressIndicator(Modifier.size(48.dp))
        }
    }
    Demo("Loading over content", "The Material indicator in a glass card, like Apple's HUD.") {
        Stage(220) { backdrop ->
            Column(
                Modifier.align(Alignment.Center).size(140.dp)
                    .liquidGlass(backdrop, 34.dp, glassTint(), GlassStyle.Frosted),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadingIndicator(Modifier.size(64.dp))
                Text("Loading", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    Demo("Wavy progress", "Linear and circular, determinate or not.") {
        LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        LinearWavyProgressIndicator(Modifier.fillMaxWidth())
        CircularWavyProgressIndicator(progress = { progress }, modifier = Modifier.size(56.dp))
        GlassSlider(progress, { progress = it }, "Change progress")
    }
    Demo("Progress in a glass capsule", "A floating download status.") {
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
                        "Downloading ${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LinearWavyProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
    Demo("Badge") {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            BadgedBox(badge = { Badge() }) { Icon(Icons.Rounded.Mail, "New message") }
            BadgedBox(badge = { Badge { Text("12") } }) { Icon(Icons.Rounded.Mail, "12 new messages") }
        }
    }
    Demo("Snackbar", "A glass banner that drops from the top.") {
        var shown by remember { mutableStateOf(false) }
        SoftButton(onClick = { shown = true }) { Text("Show") }
        LiquidToast(shown, "Item deleted", { shown = false }, action = "Undo")
    }
    Demo("Tooltip", "A glass popover beside its button.") {
        var open by remember { mutableStateOf(false) }
        val anchor = remember { MenuAnchor() }
        Box {
            SoftIconButton(Icons.Rounded.Favorite, "About favourites", Modifier.menuAnchor(anchor)) { open = true }
        }
        LiquidMenu(open, anchor, { open = false }) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                Text("Favourites", style = MaterialTheme.typography.titleSmall)
                Text("Save it to find it again easily.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
