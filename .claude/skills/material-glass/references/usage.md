# Usage: every component and the app around it

One call of each, taken from the showcase. `backdrop` is the page's `GlassBackdrop`. Menus, alerts, action sheets and toasts need an `OverlayHost` on the screen ([components.md](components.md)). Bars, morphs and floating status are in [recipes.md](recipes.md).

## Actions

```kotlin
@Composable
fun ActionsUsage(backdrop: GlassBackdrop) {
    // Over content: glass. Only the main one is tinted.
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassButton(
            backdrop, {},
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Text("Play") }
        GlassButton(backdrop, {}) { Text("Save") }
    }
    LiquidFab(Icons.Rounded.Add, "Add", backdrop, size = 48.dp) {}
    LiquidFab(Icons.Rounded.Edit, "Write", backdrop, text = "Write") {}

    var bold by remember { mutableStateOf(true) }
    LiquidToolbar(
        listOf(
            ToolbarAction(Icons.Rounded.FormatBold, "Bold", bold) { bold = !bold },   // on: tinted circle
            ToolbarAction(Icons.Rounded.Link, "Link") {}
        ),
        backdrop
    )
    // Two or more actions of a top bar: one split pill.
    GlassButtonGroup(
        listOf(
            ToolbarAction(Icons.Rounded.Share, "Share") {},
            ToolbarAction(Icons.Rounded.MoreHoriz, "More") {}
        ),
        backdrop
    )
}

@Composable
fun MenuUsage() {
    var open by remember { mutableStateOf(false) }
    val anchor = remember { MenuAnchor() }
    val close = { open = false }
    SoftIconButton(Icons.Rounded.MoreHoriz, "Note options", Modifier.menuAnchor(anchor), SoftButtonStyle.Tonal) { open = true }
    LiquidMenu(open, anchor, close) {
        LiquidMenuActions(
            listOf(
                MenuAction("Scan", Icons.Outlined.DocumentScanner, close),
                MenuAction("Lock", Icons.Outlined.Lock, close)
            )
        )
        LiquidMenuDivider()
        LiquidMenuItem("Search", Icons.Outlined.Search, onClick = close)
        LiquidMenuItem("Attachments", Icons.Outlined.ViewAgenda, subtitle = "Large", chevron = true, onClick = close)
        LiquidMenuDivider()
        LiquidMenuItem("Delete", Icons.Outlined.Delete, destructive = true, onClick = close)
    }
}
```

A toolbar becomes a menu the same way: put `Modifier.menuAnchor(anchor)` on the `LiquidToolbar` and open the menu from one of its actions. A split button is a `SoftButton` beside a `SoftIconButton` that carries the anchor. A tooltip is a `LiquidMenu` holding a title and a line of text instead of rows. A value picked from a list uses `MenuAnchor(bare = true)` on the value itself, and `LiquidMenuItem(text, checked = ...)` rows.

## Messages and decisions

```kotlin
@Composable
fun DecisionUsage() {
    var toast by remember { mutableStateOf(false) }
    SoftButton(onClick = { toast = true }) { Text("Delete item") }
    LiquidToast(toast, "Item deleted", { toast = false }, action = "Undo", onAction = {})

    var alert by remember { mutableStateOf(false) }
    val fromAlert = remember { MenuAnchor() }
    SoftButton(onClick = { alert = true }, Modifier.menuAnchor(fromAlert), SoftButtonStyle.Outline) { Text("Delete note") }
    LiquidAlert(
        alert, "Delete note?", "It cannot be brought back.", "Delete",
        onConfirm = { alert = false }, onDismiss = { alert = false },
        destructive = true, cancel = "Cancel", anchor = fromAlert
    )

    var choices by remember { mutableStateOf(false) }
    val fromChoices = remember { MenuAnchor() }
    SoftButton(onClick = { choices = true }, Modifier.menuAnchor(fromChoices), SoftButtonStyle.Tonal) { Text("Photo") }
    LiquidActionSheet(
        choices, "This photo",
        listOf(SheetAction("Share") {}, SheetAction("Delete", destructive = true) {}),
        { choices = false }, fromChoices
    )
}
```

## Sheet, with the page stepping back

```kotlin
@Composable
fun PageWithSheet() {
    var sheet by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    val page = rememberGlassBackdrop()
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - 0.06f * progress
                    scaleX = scale
                    scaleY = scale
                    clip = progress > 0f
                    shape = RoundedCornerShape(32.dp * progress)
                }
                .glassBackdrop(page, MaterialTheme.colorScheme.background)
        ) {
            SoftButton(onClick = { sheet = true }, Modifier.align(Alignment.Center)) { Text("Open sheet") }
        }
        LiquidSheet(sheet, { sheet = false }, page, "Share", onProgress = { progress = it }) {
            GroupedList {
                ListRow(
                    "Send a copy", first = true, last = true, onClick = {},
                    leading = { IconTile(Icons.Rounded.Share, MaterialTheme.colorScheme.primary) }
                )
            }
        }
    }
}
```

## Navigation for wide screens, and search

```kotlin
@Composable
fun NavigationUsage(places: List<LiquidItem>, tab: Int, select: (Int) -> Unit, backdrop: GlassBackdrop) {
    LiquidRail(places, tab, select, backdrop)
    LiquidRail(places, tab, select, backdrop, style = RailStyle.Labelled)
    var expanded by remember { mutableStateOf(true) }
    LiquidSidebar(places, tab, select, expanded, { expanded = it }, backdrop)
    var query by remember { mutableStateOf("") }
    LiquidSearchField(query, { query = it }, backdrop, placeholder = "Search")
}
```

`LiquidItem(label, icon, filled)`: outlined icon at rest, filled when selected.

## Selection

```kotlin
@Composable
fun SelectionUsage() {
    var on by remember { mutableStateOf(true) }
    GlassSwitch(on, { on = it }, "Notifications")

    var value by remember { mutableFloatStateOf(0.4f) }
    GlassSlider(value, { value = it }, "Volume")
    GlassSlider(value, { value = it }, "Level", range = 0f..1f, steps = 4)

    var pick by remember { mutableIntStateOf(0) }
    GlassSegmented(listOf("Day", "Week", "Month"), pick, { pick = it })

    var count by remember { mutableIntStateOf(2) }
    Stepper(count, { count = it }, range = 1..20)

    // Checkbox: the mark leads the row. Radio: the mark trails it.
    var checked by remember { mutableStateOf(false) }
    SectionHeader("Options") { Text("2", style = MaterialTheme.typography.labelLarge) }
    GroupedList {
        ListRow("Remember me", first = true, last = false, onClick = { checked = !checked }, leading = { SelectMark(checked) })
        ListRow("Cash", first = false, last = true, onClick = { pick = 0 }, trailing = { SelectMark(pick == 0) })
    }

    var date by remember { mutableStateOf(LocalDate.now()) }
    GlassCalendar(date, { date = it })
    var hour by remember { mutableIntStateOf(9) }
    WheelPicker(List(24) { "%02d".format(it) }, hour, { hour = it }, "Hour")
}
```

## Text fields

| Need | Use |
|---|---|
| Several answers in one form | `FormField` rows in a `GroupedList` |
| One field on its own, or one that needs a unit or a helper line | `LabeledField` |
| Writing and sending messages, in the kit's look | `SoftInputBar` |
| The same, where Material 3's own `TextField` is wanted | `ExpressiveInputBar` |

Both bars grow to four lines and show the send button only when there is text. Always pass `onAttach`, or the add button does nothing. Their own words are English (`Message`, `Attach`, `Send`): pass `placeholder` and change the two button descriptions in `ui/InputBar.kt` for another language. A page with any of these needs `imePadding()` on its scrolling content.

```kotlin
@Composable
fun FieldsUsage() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val invalid = email.isNotEmpty() && '@' !in email
    GroupedList {
        FormField("Email", email, { email = it }, first = true, last = false, placeholder = "name@example.com", error = invalid)
        FormField("Password", password, { password = it }, first = false, last = true, secure = true)
    }
    if (invalid) Text("Email needs an @", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun SingleFieldUsage(onSend: (String) -> Unit, onAttach: () -> Unit) {
    var weight by remember { mutableStateOf("") }
    val wrong = weight.isNotEmpty() && (weight.toFloatOrNull() ?: 0f) !in 20f..300f
    LabeledField(
        "Weight", weight, { weight = it }, suffix = "kg",
        helper = if (wrong) "Enter a number from 20 to 300" else "Weigh yourself before breakfast",
        error = wrong,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
    SoftInputBar(onSend, placeholder = "Message", onAttach = onAttach)
    ExpressiveInputBar(onSend, placeholder = "Message", onAttach = onAttach)
}
```

## Material parts in their Apple form

```kotlin
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MaterialParts() {
    // Button group: the pressed one widens and its neighbours give way.
    ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
        listOf("One", "Two", "Three").forEach { label ->
            customItem(
                buttonGroupContent = {
                    val source = remember { MutableInteractionSource() }
                    SoftButton(
                        onClick = {}, modifier = Modifier.animateWidth(source),
                        style = SoftButtonStyle.Neutral, interactionSource = source
                    ) { Text(label) }
                },
                menuContent = { DropdownMenuItem(text = { Text(label) }, onClick = { it.dismiss() }) }
            )
        }
    }
    var bold by remember { mutableStateOf(true) }
    ToggleButton(checked = bold, onCheckedChange = { bold = it }) { Icon(Icons.Rounded.FormatBold, "Bold") }

    var filter by remember { mutableStateOf(true) }
    FilterChip(filter, { filter = !filter }, shape = CircleShape, border = softBorder(), label = { Text("Filter") })

    val state = rememberCarouselState { 8 }
    HorizontalMultiBrowseCarousel(state, preferredItemWidth = 180.dp, itemSpacing = 8.dp, modifier = Modifier.height(140.dp)) { i ->
        Box(
            Modifier.fillMaxSize().maskClip(SmoothShape(22.dp)).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) { Text("${i + 1}") }
    }
    PageDots(8, state.currentItem)

    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val pull = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = busy,
        onRefresh = { busy = true; scope.launch { delay(1500); busy = false } },
        state = pull,
        modifier = Modifier.fillMaxWidth().height(220.dp),
        indicator = { PullToRefreshDefaults.LoadingIndicator(pull, busy, Modifier.align(Alignment.TopCenter)) }
    ) {
        // While it loads, the list steps down so the indicator does not cover the first row.
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = if (busy) 44.dp else 0.dp)) {
            GroupedList { repeat(6) { ListRow("Item ${it + 1}", first = it == 0, last = it == 5) } }
        }
    }
    BadgedBox(badge = { Badge { Text("12") } }) { Icon(Icons.Rounded.Mail, "12 new messages") }
}
```

## The app around them

### Look: theme, Material You, glass density

Held at the top of the activity, changed from a menu. The system bar icons follow the app's theme, not the system's.

```kotlin
@Composable
fun ComponentActivity.AppLook(content: @Composable (menu: @Composable () -> Unit) -> Unit) {
    val system = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(system) }
    var dynamic by rememberSaveable { mutableStateOf(false) }
    var glass by rememberSaveable { mutableFloatStateOf(0.5f) }
    LaunchedEffect(dark) {
        val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(style, style)
    }
    MaterialGlassTheme(dark, dynamic) {
        CompositionLocalProvider(LocalGlassOpacity provides glass) {
            Surface {
                content {   // the rows of the appearance menu, for a LiquidMenu
                    LiquidMenuItem("Light", Icons.Outlined.LightMode, checked = !dark) { dark = false }
                    LiquidMenuItem("Dark", Icons.Outlined.DarkMode, checked = dark) { dark = true }
                    LiquidMenuItem("Material You colours", checked = dynamic) { dynamic = !dynamic }
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        Text("Glass: clear to tinted", style = MaterialTheme.typography.labelMedium)
                        GlassSlider(glass, { glass = it }, "Glass density")
                    }
                }
            }
        }
    }
}
```

### A pushed page, or a modal one

The title stands large under the back button and, as the page scrolls, goes up into the bar beside it, like Android's large top app bar with iOS's large title. One `Text`, scaled and moved by a layer that follows the scroll, so it never re-wraps; a scroll that stops half way goes on to one end. A page opened from a card takes the travelling title at whichever place it is in. Use this for every pushed or modal page.

```kotlin
/** Where the large title rests, under the status bar, and where the middle of the bar is. */
private val TitleTop = 72.dp
private val BarMiddle = 32.dp

/** The title's place beside the back button, measured from its place under it. */
private val TitleAside = 60.dp

/**
 * The layout every page follows, back to front: the content (solid, records the backdrop),
 * the progressive blur under the bar, then the floating glass controls. The title stands large under
 * the back button and, as the page scrolls, goes up into the bar beside it.
 */
@Composable
fun GlassPage(
    title: String,
    onBack: () -> Unit,
    modal: Boolean = false,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val inPane = LocalInPane.current
    val backdrop = rememberGlassBackdrop()
    val overlays = remember { OverlayHost() }
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val large = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, textMotion = TextMotion.Animated)
    // The same words at two sizes are one drawing scaled, so nothing re-wraps or snaps on the way.
    val small = MaterialTheme.typography.titleLarge.fontSize.value / large.fontSize.value
    val tall = with(density) { large.lineHeight.toDp() }
    // How far the page scrolls before the title is in the bar.
    val collapse = with(density) { (TitleTop + tall / 2 - BarMiddle).toPx() }.roundToInt()
    val scroll = rememberScrollState()
    SettleTitle(scroll, collapse)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // A wide window keeps the page a readable column; the back button and title line up with it.
        val side = max(20.dp, (maxWidth - PageMax) / 2)
        Column(
            Modifier
                .fillMaxSize()
                .zoomContent()
                .glassBackdrop(backdrop, background)
                // The keyboard shrinks the page, so the focused field scrolls above it.
                .imePadding()
                .verticalScroll(scroll)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = side, end = side, top = TitleTop, bottom = 64.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // The title's room. The title itself is drawn above the blur, and follows the scroll.
            Column {
                Spacer(Modifier.height(tall))
                if (subtitle != null) {
                    Text(
                        subtitle,
                        Modifier.zoomContent(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            CompositionLocalProvider(LocalOverlayHost provides overlays) { content() }
        }
        ProgressiveBlurEdge(backdrop, background, Modifier.zoomContent().fillMaxWidth().height(statusBar + 80.dp))
        ProgressiveBlurEdge(
            backdrop,
            background,
            Modifier.align(Alignment.BottomCenter).zoomContent().fillMaxWidth().height(navigationBar + 48.dp),
            fromTop = false
        )
        Row(
            Modifier.statusBarsPadding().padding(horizontal = side - 4.dp, vertical = 8.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!inPane) GlassIconButton(
                if (modal) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                if (modal) "Close" else "Back",
                backdrop,
                Modifier.zoomContent(),
                onClick = onBack
            )
        }
        Text(
            title,
            Modifier
                .statusBarsPadding()
                .padding(start = side, end = side, top = TitleTop)
                // Before zoomShared, which reads where this layer has put the title.
                .graphicsLayer {
                    val f = (scroll.value / collapse.toFloat()).coerceIn(0f, 1f)
                    // Sideways first, so it has cleared the back button before it is level with it.
                    val aside = 1f - (1f - f) * (1f - f) * (1f - f)
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    translationX = if (inPane) 0f else TitleAside.toPx() * aside
                    translationY = -minOf(scroll.value, collapse).toFloat()
                    scaleX = lerp(1f, small, f)
                    scaleY = scaleX
                }
                .zoomShared("title"),
            style = large, maxLines = 1
        )
        GlassOverlayLayer(overlays, backdrop)
    }
}

/** A scroll that stops half way goes on to one end: the title rests large or in the bar. */
@Composable
private fun SettleTitle(scroll: ScrollState, collapse: Int) = LaunchedEffect(scroll, collapse) {
    snapshotFlow { scroll.isScrollInProgress }.collect { moving ->
        if (moving || scroll.value !in 1 until collapse || scroll.maxValue < collapse) return@collect
        try {
            scroll.animateScrollTo(if (scroll.value < collapse / 2) 0 else collapse)
        } catch (taken: CancellationException) {
            // A finger took the scroll over; only the effect's own end stops the watching.
            currentCoroutineContext().ensureActive()
        }
    }
}
```

## Extras

```kotlin
@Composable
fun ExtrasUsage(backdrop: GlassBackdrop, listening: Boolean) {
    // Two glass bodies flowing into one; a demo, not a production control.
    LiquidMerge(backdrop, Icons.Rounded.Star, "Glass capsule")
    // The light on all four screen edges, for an assistant of your own. The pop-up draws its own.
    val shown by animateFloatAsState(if (listening) 1f else 0f, label = "glow")
    if (listening || shown > 0f) EnergyScreenGlow(VoiceState.Speaking, { shown })
}
```

## Lists, states and small parts

What each does is in [components.md](components.md). The kit's own few strings (screen reader names, the empty chart) are English: translate them for an app in another language.

```kotlin
@Composable
fun ListActions(names: List<String>, onDelete: (String) -> Unit) {
    var removed by remember { mutableStateOf<String?>(null) }
    SwipeList(
        names,
        key = { it },
        actions = { name ->
            listOf(RowAction("Delete", Icons.Rounded.Delete, Color(0xFFEF4444)) {
                removed = name
                onDelete(name)          // take it out of the list, or the row comes back
            })
        }
    ) { name ->
        // The list gives the row its corners, so first and last are not read here.
        ListRow(name, first = false, last = false, leading = { Avatar(name) })
    }
    LiquidToast(removed != null, "$removed deleted", { removed = null }, "Undo") { removed = null }
}

/** Needs an OverlayHost, as a menu does. */
@Composable
fun HeldCard(onShare: () -> Unit, onOpen: () -> Unit) {
    LiquidContextMenu(
        menu = { close -> LiquidMenuItem("Share", Icons.Rounded.Share) { close(); onShare() } },
        onClick = onOpen
    ) {
        SoftCard { Text("Order #1042", Modifier.padding(16.dp)) }
    }
}

@Composable
fun SortableSteps() {
    var order by remember { mutableStateOf(listOf("Wash", "Dry", "Iron")) }
    ReorderList(order, { from, to -> order = order.toMutableList().apply { add(to, removeAt(from)) } }) { step, handle ->
        SoftCard {
            Row(Modifier.padding(24.dp)) {
                Text(step, Modifier.weight(1f))
                handle()
            }
        }
    }
}

@Composable
fun PickersAndCodes() {
    var code by remember { mutableStateOf("") }
    OtpField(code, { code = it }, error = code.length == 6 && code != "123456")
    var price by remember { mutableStateOf(20f..70f) }
    GlassRangeSlider(price, { price = it }, "Price", range = 0f..100f)
    var from by remember { mutableStateOf(LocalDate.now()) }
    var to by remember { mutableStateOf<LocalDate?>(null) }
    GlassRangeCalendar(from, to, { start, end -> from = start; to = end })
}

@Composable
fun FeedStates(loading: Boolean, failed: Boolean, orders: List<String>, onRetry: () -> Unit, onNew: () -> Unit) {
    when {
        loading -> GroupedList { repeat(3) { SkeletonRow(it == 0, it == 2) } }
        failed -> EmptyState(
            Icons.Rounded.Inbox, "Orders did not load", "Check the connection, then try again.",
            action = "Try again", error = true, onAction = onRetry
        )
        orders.isEmpty() -> EmptyState(
            Icons.Rounded.Inbox, "No orders yet", "Orders you make appear here.",
            action = "New order", onAction = onNew
        )
    }
}

@Composable
fun PeopleAndNumbers() {
    Avatar("Rani Puspita", online = true)
    AvatarStack(listOf("Sinta Maharani", "Dimas Aji", "Lia Kusuma", "Yoga Pratama", "Nadia Sari"))
    SeriesChart(listOf(18f, 24f, 15f), listOf("Mon", "Tue", "Wed"), "kg")
    SeriesChart(listOf(310f, 420f, 380f), listOf("Jul", "Aug", "Sep"), "orders", line = true)
    Text("Empty says so", color = MaterialTheme.colorScheme.onSurfaceVariant)
    SeriesChart(emptyList(), emptyList(), "kg")
}
```

## Energy

One call of each. The behaviour in them is simulated ([energy.md](energy.md), "These are demos until you wire them").

```kotlin
@Composable
fun EnergyPieces(backdrop: GlassBackdrop) {
    var voice by remember { mutableStateOf(false) }
    val fromChip = remember { MenuAnchor() }
    var panel by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    // The pieces look through this backdrop: a picture or wallpaper, so the glass has something to bend.
    CompositionLocalProvider(LocalEnergyBackdrop provides backdrop) {
        EnergyAiChip("AI mode", { voice = true }, Modifier.menuAnchor(fromChip))
        EnergyButton({ panel = true }) { Text("Ask") }
        EnergyButton({}, busy = true) { Text("Working") }
        EnergyGenerateDemo()
        EnergyPromptBar()
        EnergyVoiceBar(recording, { recording = !recording })
        EnergyStatusPill("Reading your inbox…")
        EnergyDotsLoader()
        EnergyGlowCard(power = 1.15f) { Text("Just made for you") }
        EnergyAnswerCard("Your parcel arrives today.", "Order shipped", "Shop")
        EnergyRevealText("Text arriving", MaterialTheme.typography.titleMedium, MaterialTheme.colorScheme.onSurface)
        EnergyRollText("Text replaced", MaterialTheme.typography.titleMedium, MaterialTheme.colorScheme.onSurface)
        EnergyVisualSearch()
        EnergyListeningGlow(VoiceState.Speaking, Modifier.fillMaxWidth().height(120.dp))
    }
    // Both need an OverlayHost above them.
    EnergyVoicePopup(voice, fromChip, { voice = false })
    EnergyVoicePanel(panel, { panel = false })
}
```

## Lenses of your own, and the popover

```kotlin
/** A small control that lifts into a lens while pressed. */
@Composable
fun LensKey(onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    LensPress(source) {
        Box(
            Modifier.size(48.dp).clickable(source, null, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) { Text("1") }
    }
}

/** The same parts by hand: record the control, then draw the droplet over it. */
@Composable
fun LensRow() {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val lift = rememberLift(pressed)
    val lens = rememberGlassBackdrop()
    val under = MaterialTheme.colorScheme.surfaceContainer
    Box(Modifier.size(120.dp, 48.dp).clickable(source, null, onClick = {})) {
        Box(Modifier.matchParentSize().lensSource(lens, under), contentAlignment = Alignment.Center) { Text("Hold") }
        LiquidLens(lens, lift) { size -> LensShape(Rect(Offset.Zero, size)) }
    }
}

@Composable
fun CardAndPopover() {
    var open by remember { mutableStateOf(false) }
    val anchor = remember { MenuAnchor() }
    SoftCard(Modifier.fillMaxWidth(), onClick = {}) { Text("A card", Modifier.padding(16.dp)) }
    SoftButton(onClick = { open = true }, Modifier.menuAnchor(anchor)) { Text("Options") }
    LiquidPopover(open, anchor, { open = false }) {
        Column(Modifier.padding(20.dp)) { Text("A sheet of your own") }
    }
}
```

`LiquidSwitcher(count, selectedIndex, onSelect, backdrop) { index, selected -> ... }` is the body under every bar; use it for items the bars cannot draw. Ink: `onSurface` at rest, `onPrimary` on the pill, `primary` while `LocalLensHeld.current`.

```kotlin
@Composable
fun CustomSwitcher(backdrop: GlassBackdrop) {
    var choice by remember { mutableIntStateOf(0) }
    val names = listOf("Day", "Week", "Month")
    LiquidSwitcher(names.size, choice, { choice = it }, backdrop, height = 52.dp) { i, selected ->
        val ink = when {
            !selected -> MaterialTheme.colorScheme.onSurface
            LocalLensHeld.current -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onPrimary
        }
        Text(names[i], color = ink, style = MaterialTheme.typography.labelLarge)
    }
}
```
