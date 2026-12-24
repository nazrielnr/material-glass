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
    Demo("Switch", "Press: the thumb lifts into a lens. It can be dragged.") {
        var on by remember { mutableStateOf(true) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (on) "On" else "Off", Modifier.weight(1f))
            GlassSwitch(on, { on = it }, "Sample switch")
        }
    }
    Column("Checkbox", "Round checks inside a list.") {
        var checked by remember { mutableStateOf(setOf(0)) }
        val names = listOf("Remember me", "Send notifications")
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
    Column("Radio button", "One choice, marked at the end of the row.") {
        var pick by remember { mutableIntStateOf(0) }
        val names = listOf("Cash", "Bank transfer", "Card")
        GroupedList {
            names.forEachIndexed { i, name ->
                ListRow(
                    name, first = i == 0, last = i == names.lastIndex, onClick = { pick = i },
                    trailing = { SelectMark(pick == i) }
                )
            }
        }
    }
    Demo("Slider", "Press or drag: the thumb lifts into a lens.") {
        var value by remember { mutableFloatStateOf(0.4f) }
        var stepped by remember { mutableFloatStateOf(0.4f) }
        GlassSlider(value, { value = it }, "Continuous slider")
        GlassSlider(stepped, { stepped = it }, "Stepped slider", steps = 4)
    }
    Demo("Range slider", "Two thumbs; the one nearest your finger moves.") {
        var span by remember { mutableStateOf(20f..70f) }
        Text("\$${span.start.roundToInt()} to \$${span.endInclusive.roundToInt()}")
        GlassRangeSlider(span, { span = it }, "Price range", range = 0f..100f)
    }
    Demo("Stepper") {
        var count by remember { mutableIntStateOf(2) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$count servings", Modifier.weight(1f))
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
    Column("Menu & dropdown", "A glass menu grows from the value you press.") {
        var open by remember { mutableStateOf(false) }
        var currency by remember { mutableStateOf("Dollar") }
        val anchor = remember { MenuAnchor(bare = true) }
        ListRow(
            "Currency", first = true, last = true, onClick = { open = true },
            trailing = {
                Row(Modifier.menuAnchor(anchor), verticalAlignment = Alignment.CenterVertically) {
                    Text(currency, color = MaterialTheme.colorScheme.primary)
                    Icon(Icons.Rounded.UnfoldMore, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        )
        LiquidMenu(open, anchor, { open = false }) {
            listOf("Dollar", "Euro", "Yen").forEach {
                LiquidMenuItem(it, checked = it == currency) { currency = it; open = false }
            }
        }
    }
    Demo("Date picker", "A calendar right in the card.") {
        var date by remember { mutableStateOf(LocalDate.now()) }
        GlassCalendar(date, { date = it })
    }
    Demo("Date range", "Tap the start date, then the end date.") {
        var from by remember { mutableStateOf(LocalDate.now()) }
        var to by remember { mutableStateOf<LocalDate?>(LocalDate.now().plusDays(4)) }
        GlassRangeCalendar(from, to, { start, end -> from = start; to = end })
    }
    Demo("Time picker", "Scroll wheels.") {
        var hour by remember { mutableIntStateOf(9) }
        var minute by remember { mutableIntStateOf(30) }
        val hours = remember { List(24) { "%02d".format(it) } }
        val minutes = remember { List(60) { "%02d".format(it) } }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
            WheelPicker(hours, hour, { hour = it }, "Hour")
            WheelPicker(minutes, minute, { minute = it }, "Minute")
        }
    }
}

/** What an input bar last sent, so pressing send has a visible result. */
@Composable
private fun SentLine(sent: String) {
    if (sent.isNotEmpty()) {
        Text(
            "Sent: $sent", style = MaterialTheme.typography.bodyMedium,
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
    Demo("One-time code", "One field behind six boxes. Try 123456 for the right code.") {
        var code by remember { mutableStateOf("") }
        val wrong = code.length == 6 && code != "123456"
        OtpField(code, { code = it }, error = wrong)
        if (wrong) Text("Wrong code, check again.", color = MaterialTheme.colorScheme.error)
        if (code == "123456") Text("Correct code.", color = MaterialTheme.colorScheme.primary)
    }
    Column("Text field", "Grouped form rows: label on the left, input on the right.") {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        val invalid = email.isNotEmpty() && '@' !in email
        GroupedList {
            FormField("Name", name, { name = it }, first = true, last = false, placeholder = "Full name")
            FormField("Email", email, { email = it }, first = false, last = false, placeholder = "name@example.com", error = invalid)
            FormField("Password", password, { password = it }, first = false, last = true, placeholder = "Password", secure = true)
        }
        if (invalid) {
            Text(
                "Email must contain @", Modifier.padding(horizontal = 4.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error
            )
        }
    }
    Demo("Labelled field", "The label rises to the outline when filled. Unit at the end, hint below.") {
        var weight by remember { mutableStateOf("") }
        val wrong = weight.isNotEmpty() && (weight.replace(',', '.').toFloatOrNull() ?: 0f) !in 20f..300f
        LabeledField(
            "Body weight", weight, { weight = it }, suffix = "kg",
            helper = if (wrong) "Enter a number from 20 to 300" else "Weigh in the morning, before breakfast",
            error = wrong,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
    }
    Demo("Input bar", "Outlined pill. The send button appears when there is text.") {
        var sent by remember { mutableStateOf("") }
        SentLine(sent)
        SoftInputBar({ sent = it })
    }
    Demo("Input bar Expressive", "Material 3 Expressive TextField with the same motion.") {
        var sent by remember { mutableStateOf("") }
        SentLine(sent)
        ExpressiveInputBar({ sent = it })
    }
    Demo("Pull to refresh", "Pull the list below.") {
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
    Demo("Form buttons") {
        Box(Modifier.fillMaxWidth()) {
            SoftButton(onClick = {}, Modifier.fillMaxWidth()) { Text("Save") }
        }
        SoftButton(onClick = {}, Modifier.fillMaxWidth(), SoftButtonStyle.Outline) { Text("Cancel") }
    }
}
