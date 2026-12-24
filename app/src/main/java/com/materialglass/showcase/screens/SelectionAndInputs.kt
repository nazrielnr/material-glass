@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.materialglass.showcase.screens

import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.materialglass.showcase.glass.LiquidMenu
import com.materialglass.showcase.glass.LiquidMenuItem
import com.materialglass.showcase.glass.MenuAnchor
import com.materialglass.showcase.glass.menuAnchor
import com.materialglass.showcase.ui.ExpressiveInputBar
import com.materialglass.showcase.ui.FormField
import com.materialglass.showcase.ui.GlassCalendar
import com.materialglass.showcase.ui.GlassRangeCalendar
import com.materialglass.showcase.ui.GlassRangeSlider
import com.materialglass.showcase.ui.OtpField
import kotlin.math.roundToInt
import com.materialglass.showcase.ui.GlassSlider
import com.materialglass.showcase.ui.GlassSwitch
import com.materialglass.showcase.ui.GroupedList
import com.materialglass.showcase.ui.LabeledField
import com.materialglass.showcase.ui.ListRow
import com.materialglass.showcase.ui.SectionHeader
import com.materialglass.showcase.ui.SelectMark
import com.materialglass.showcase.ui.SoftButton
import com.materialglass.showcase.ui.SoftButtonStyle
import com.materialglass.showcase.ui.SoftInputBar
import com.materialglass.showcase.ui.Stepper
import com.materialglass.showcase.ui.WheelPicker
import com.materialglass.showcase.ui.softBorder
import java.time.LocalDate
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SelectionPage(onBack: () -> Unit) = GlassPage("Selection", onBack) {
    Demo("Switch", "Tekan: thumb terangkat jadi lensa. Bisa digeser.") {
        var on by remember { mutableStateOf(true) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (on) "Aktif" else "Mati", Modifier.weight(1f))
            GlassSwitch(on, { on = it }, "Contoh switch")
        }
    }
    Column("Checkbox", "Lingkaran centang di dalam list.") {
        var checked by remember { mutableStateOf(setOf(0)) }
        val names = listOf("Ingat saya", "Kirim notifikasi")
        GroupedList {
            names.forEachIndexed { i, name ->
                ListRow(
                    name, first = i == 0, last = i == names.lastIndex,
                    onClick = { checked = if (i in checked) checked - i else checked + i },
                    leading = { SelectMark(i in checked) }
                )
            }
        }
    }
    Column("Radio button", "Satu pilihan, tanda di ujung baris.") {
        var pick by remember { mutableIntStateOf(0) }
        val names = listOf("Tunai", "Transfer", "QRIS")
        GroupedList {
            names.forEachIndexed { i, name ->
                ListRow(
                    name, first = i == 0, last = i == names.lastIndex, onClick = { pick = i },
                    trailing = { SelectMark(pick == i) }
                )
            }
        }
    }
    Demo("Slider", "Tekan atau geser: thumb terangkat jadi lensa.") {
        var value by remember { mutableFloatStateOf(0.4f) }
        var stepped by remember { mutableFloatStateOf(0.4f) }
        GlassSlider(value, { value = it }, "Slider halus")
        GlassSlider(stepped, { stepped = it }, "Slider bertahap", steps = 4)
    }
    Demo("Range slider", "Dua thumb; yang terdekat dengan jari yang terambil.") {
        var span by remember { mutableStateOf(20f..70f) }
        Text("Rp${span.start.roundToInt()} rb sampai Rp${span.endInclusive.roundToInt()} rb")
        GlassRangeSlider(span, { span = it }, "Rentang harga", range = 0f..100f)
    }
    Demo("Stepper") {
        var count by remember { mutableIntStateOf(2) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$count porsi", Modifier.weight(1f))
            Stepper(count, { count = it }, range = 1..20)
        }
    }
    Demo("Chips") {
        var filter by remember { mutableStateOf(true) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, shape = CircleShape, border = softBorder(), label = { Text("Assist") }, leadingIcon = { Icon(Icons.Rounded.Star, null, Modifier.size(18.dp)) })
            FilterChip(filter, { filter = !filter }, shape = CircleShape, border = softBorder(), label = { Text("Filter") })
            InputChip(false, {}, shape = CircleShape, border = softBorder(), label = { Text("Input") }, trailingIcon = { Icon(Icons.Rounded.Close, null, Modifier.size(18.dp)) })
            SuggestionChip(onClick = {}, shape = CircleShape, border = softBorder(), label = { Text("Suggestion") })
        }
    }
    Column("Menu & dropdown", "Menu kaca tumbuh dari nilai yang ditekan.") {
        var open by remember { mutableStateOf(false) }
        var currency by remember { mutableStateOf("Rupiah") }
        val anchor = remember { MenuAnchor(bare = true) }
        ListRow(
            "Mata uang", first = true, last = true, onClick = { open = true },
            trailing = {
                Row(Modifier.menuAnchor(anchor), verticalAlignment = Alignment.CenterVertically) {
                    Text(currency, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Rounded.UnfoldMore, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        )
        LiquidMenu(open, anchor, { open = false }) {
            listOf("Rupiah", "Dolar", "Yen").forEach {
                LiquidMenuItem(it, checked = it == currency) { currency = it; open = false }
            }
        }
    }
    Demo("Date picker", "Kalender langsung di kartu.") {
        var date by remember { mutableStateOf(LocalDate.now()) }
        GlassCalendar(date, { date = it })
    }
    Demo("Rentang tanggal", "Ketuk tanggal mulai, lalu tanggal selesai.") {
        var from by remember { mutableStateOf(LocalDate.now()) }
        var to by remember { mutableStateOf<LocalDate?>(LocalDate.now().plusDays(4)) }
        GlassRangeCalendar(from, to, { start, end -> from = start; to = end })
    }
    Demo("Time picker", "Roda gulir.") {
        var hour by remember { mutableIntStateOf(9) }
        var minute by remember { mutableIntStateOf(30) }
        val hours = remember { List(24) { "%02d".format(it) } }
        val minutes = remember { List(60) { "%02d".format(it) } }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
            WheelPicker(hours, hour, { hour = it }, "Jam")
            WheelPicker(minutes, minute, { minute = it }, "Menit")
        }
    }
}

/** What an input bar last sent, so pressing send has a visible result. */
@Composable
private fun SentLine(sent: String) {
    if (sent.isNotEmpty()) {
        Text(
            "Terkirim: $sent", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** A section whose block is its own surface, so it is not wrapped in a card. */
@Composable
private fun Column(title: String, rule: String, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(title)
        Text(
            rule, Modifier.padding(horizontal = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}

@Composable
fun InputsPage(onBack: () -> Unit) = GlassPage("Text inputs", onBack) {
    Demo("Kode OTP", "Satu isian di balik enam kotak. Coba 123456 untuk yang benar.") {
        var code by remember { mutableStateOf("") }
        val wrong = code.length == 6 && code != "123456"
        OtpField(code, { code = it }, error = wrong)
        if (wrong) Text("Kode salah, periksa lagi.", color = MaterialTheme.colorScheme.error)
        if (code == "123456") Text("Kode benar.", color = MaterialTheme.colorScheme.primary)
    }
    Column("Text field", "Baris form berkelompok: nama di kiri, isian di kanan.") {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        val invalid = email.isNotEmpty() && '@' !in email
        GroupedList {
            FormField("Nama", name, { name = it }, first = true, last = false, placeholder = "Nama lengkap")
            FormField("Email", email, { email = it }, first = false, last = false, placeholder = "nama@contoh.com", error = invalid)
            FormField("Sandi", password, { password = it }, first = false, last = true, placeholder = "Kata sandi", secure = true)
        }
        if (invalid) {
            Text(
                "Email harus berisi @", Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error
            )
        }
    }
    Demo("Field berlabel", "Label naik ke garis saat diisi. Satuan di ujung, petunjuk di bawah.") {
        var weight by remember { mutableStateOf("") }
        val wrong = weight.isNotEmpty() && (weight.replace(',', '.').toFloatOrNull() ?: 0f) !in 20f..300f
        LabeledField(
            "Berat badan", weight, { weight = it }, suffix = "kg",
            helper = if (wrong) "Isi angka 20 sampai 300" else "Timbang pagi hari, sebelum sarapan",
            error = wrong,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
    }
    Demo("Input bar", "Gaya proyek: pil bergaris. Tombol kirim muncul saat ada teks.") {
        var sent by remember { mutableStateOf("") }
        SentLine(sent)
        SoftInputBar({ sent = it })
    }
    Demo("Input bar Expressive", "TextField Material 3 Expressive dengan gerak yang sama.") {
        var sent by remember { mutableStateOf("") }
        SentLine(sent)
        ExpressiveInputBar({ sent = it })
    }
    Demo("Pull to refresh", "Tarik daftar di bawah.") {
        var busy by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        val pull = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = busy,
            onRefresh = { busy = true; scope.launch { delay(1500); busy = false } },
            state = pull,
            modifier = Modifier.fillMaxWidth().height(220.dp),
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(pull, busy, Modifier.align(Alignment.TopCenter))
            }
        ) {
            androidx.compose.foundation.layout.Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(top = if (busy) 44.dp else 0.dp)
            ) {
                GroupedList { repeat(6) { ListRow("Item ${it + 1}", first = it == 0, last = it == 5) } }
            }
        }
    }
    Demo("Tombol form") {
        Box(Modifier.fillMaxWidth()) {
            SoftButton(onClick = {}, Modifier.fillMaxWidth()) { Text("Simpan") }
        }
        SoftButton(onClick = {}, Modifier.fillMaxWidth(), SoftButtonStyle.Outline) { Text("Batal") }
    }
}
