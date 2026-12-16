package com.materialglass.showcase.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChangeHistory
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.LiquidMorph
import com.materialglass.showcase.glass.MorphBody
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle

/** Reports true while a list is being read downwards, false once it is scrolled back. */
@Composable
internal fun rememberFoldOnScroll(onFold: (Boolean) -> Unit): NestedScrollConnection {
    val fold by rememberUpdatedState(onFold)
    return remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -2f) fold(true)
                if (available.y > 2f) fold(false)
                return Offset.Zero
            }
        }
    }
}

/** One tappable icon on a morphing body. */
@Composable
private fun Key(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface) }
}

@Composable
private fun Word(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxSize().clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface) }
}

/** The bottom bar of an app as it moves from one section to the next. */
@Composable
internal fun SectionBar() {
    var section by remember { mutableIntStateOf(0) }
    val sections = listOf(
        listOf(
            MorphBody(0.dp, 48.dp) { Key(Icons.Rounded.Person, "Profil") },
            MorphBody(232.dp, 48.dp) { Key(Icons.Rounded.Lightbulb, "Ide") }
        ),
        listOf(
            MorphBody(0.dp, 48.dp) { Key(Icons.AutoMirrored.Rounded.List, "Daftar") },
            MorphBody(128.dp, 152.dp) {
                Row {
                    Key(Icons.Rounded.FavoriteBorder, "Suka")
                    Key(Icons.Rounded.IosShare, "Bagikan")
                    Key(Icons.Rounded.Add, "Tambah")
                }
            }
        ),
        listOf(
            MorphBody(0.dp, 48.dp) { Key(Icons.Rounded.Search, "Cari") },
            MorphBody(232.dp, 48.dp) { Key(Icons.Rounded.Add, "Tambah") }
        ),
        listOf(
            MorphBody(0.dp, 48.dp) { Key(Icons.Rounded.Search, "Cari") },
            MorphBody(128.dp, 96.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("1", Modifier.padding(horizontal = 8.dp), color = MaterialTheme.colorScheme.onSurface)
                    Key(Icons.Rounded.Add, "Tambah")
                }
            },
            MorphBody(232.dp, 48.dp) { Key(Icons.Rounded.ShoppingBag, "Keranjang") }
        )
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Stage(110) { backdrop ->
            LiquidMorph(sections, section, backdrop, Modifier.align(Alignment.Center).size(280.dp, 48.dp))
        }
        SoftButton(onClick = { section = (section + 1) % sections.size }, style = SoftButtonStyle.Tonal) { Text("Lanjut") }
    }
}

/** "Select" swells, stretches and drips apart into two tools and "Done". */
@Composable
internal fun SelectSplit() {
    var chosen by remember { mutableIntStateOf(0) }
    val states = listOf(
        listOf(MorphBody(90.dp, 110.dp) { Word("Select") { chosen = 1 } }),
        listOf(
            MorphBody(30.dp, 48.dp) { Key(Icons.Rounded.RadioButtonUnchecked, "Lingkaran") },
            MorphBody(90.dp, 48.dp) { Key(Icons.Rounded.ChangeHistory, "Segitiga") },
            MorphBody(150.dp, 100.dp) { Word("Done") { chosen = 0 } }
        )
    )
    Stage(120) { backdrop ->
        LiquidMorph(states, chosen, backdrop, Modifier.align(Alignment.Center).size(280.dp, 48.dp))
    }
}

/** A menu card draws itself up into a column of icons, and opens back into the card. */
@Composable
internal fun CardToCapsule() {
    var narrow by remember { mutableIntStateOf(0) }
    val rows = listOf(
        Icons.Rounded.RadioButtonUnchecked to "One",
        Icons.Rounded.ChangeHistory to "Two",
        Icons.Rounded.CropSquare to "Three"
    )
    val states = listOf(
        listOf(
            MorphBody(50.dp, 180.dp, 8.dp, 144.dp, 30.dp) {
                Column(Modifier.fillMaxSize().clickable(role = Role.Button) { narrow = 1 }.padding(horizontal = 24.dp)) {
                    rows.forEach { (icon, name) ->
                        Row(
                            Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                            Text(name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        ),
        listOf(
            MorphBody(114.dp, 52.dp, 0.dp, 160.dp) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Key(Icons.Rounded.RadioButtonUnchecked, "Lingkaran")
                    Key(Icons.Rounded.CropSquare, "Kotak")
                    Key(Icons.Rounded.Add, "Buka menu") { narrow = 0 }
                }
            }
        )
    )
    Stage(200) { backdrop ->
        LiquidMorph(states, narrow, backdrop, Modifier.align(Alignment.Center).size(280.dp, 160.dp))
    }
}
