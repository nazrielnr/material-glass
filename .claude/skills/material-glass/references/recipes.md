# Recipes

Compositions of kit parts, taken from the showcase. Copy and rename. `backdrop` is the page's `GlassBackdrop`; everything here is a sibling of the recorded content. In an app with several places, the bar and whatever rides on it live in the one `MainScreen` ("One bar for all places" in [components.md](components.md)).

## A bar and one separate action

A capsule of places and, apart from it, the one action.

```kotlin
@Composable
fun BarWithAction(places: List<LiquidItem>, tab: Int, select: (Int) -> Unit, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    Row(
        modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidTabBar(places, tab, select, backdrop, Modifier.weight(1f))
        GlassIconButton(Icons.Rounded.Search, "Search", backdrop, Modifier.size(58.dp)) {}
    }
}
```

## An accessory above the bar (mini player, running order)

```kotlin
@Composable
fun MiniPlayer(title: String, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(
        modifier.height(56.dp).liquidGlass(backdrop, 28.dp, glassTint(), GlassStyle.Bar).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.MusicNote, null, tint = ink)
        Text(
            title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
            color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Icon(Icons.Rounded.PlayArrow, "Play", tint = ink)
    }
}

@Composable
fun BarWithAccessory(places: List<LiquidItem>, tab: Int, select: (Int) -> Unit, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    Column(modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MiniPlayer("Now playing", backdrop, Modifier.fillMaxWidth())
        LiquidTabBar(places, tab, select, backdrop)
    }
}
```

Pad the list's end by both: about 140 dp plus the navigation bar inset.

## The bar folds on scroll and the accessory comes down

Only where the page needs the room (see "The bar that folds away" in [motion.md](motion.md)).

```kotlin
/** True while the list is read downwards, false once it is scrolled back. */
@Composable
fun rememberFoldOnScroll(onFold: (Boolean) -> Unit): NestedScrollConnection {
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

@Composable
fun FoldingBarScreen(places: List<LiquidItem>, tab: Int, select: (Int) -> Unit) {
    var folded by remember(tab) { mutableStateOf(false) }   // a new place starts with the bar open
    val watch = rememberFoldOnScroll { folded = it }
    val backdrop = rememberGlassBackdrop()
    val down by animateFloatAsState(if (folded) 1f else 0f, spring(dampingRatio = 0.82f, stiffness = 340f), label = "player")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().nestedScroll(watch).glassBackdrop(backdrop, MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 160.dp)
        ) {
            items(40) { Text("Row ${it + 1}", Modifier.padding(vertical = 12.dp)) }
        }
        Box(Modifier.fillMaxSize().navigationBarsPadding()) {
            // Full width above the bar, then between the folded button and the action.
            MiniPlayer(
                "Now playing", backdrop,
                Modifier.align(Alignment.BottomStart)
                    .padding(start = 10.dp + 62.dp * down, bottom = 84.dp - 70.dp * down)
                    .width(this@BoxWithConstraints.maxWidth - 20.dp - 124.dp * down)
            )
            LiquidMinimizingTabBar(
                places, tab, select, backdrop, folded, { folded = false },
                Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 10.dp)
                    .width(this@BoxWithConstraints.maxWidth - 86.dp)
            )
            GlassIconButton(
                Icons.Rounded.Search, "Search", backdrop,
                Modifier.align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 14.dp).size(56.dp)
            ) {}
        }
    }
}
```

## Glass that changes what it is

`LiquidMorph(states, state, backdrop, modifier)`. A state is one to three `MorphBody(x, width, y, height, corner)`, placed inside the modifier's size. Give the modifier one fixed size that holds every state. Keys on the bodies:

```kotlin
@Composable
fun MorphKey(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, label, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface) }
}

@Composable
fun MorphWord(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxSize().clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface) }
}
```

### A bar that changes between sections

`section` is the app's own state; the bar follows it.

```kotlin
@Composable
fun SectionBar(section: Int, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    val sections = listOf(
        listOf(
            MorphBody(0.dp, 48.dp) { MorphKey(Icons.Rounded.Person, "Profile") },
            MorphBody(232.dp, 48.dp) { MorphKey(Icons.Rounded.Lightbulb, "Ideas") }
        ),
        listOf(
            MorphBody(0.dp, 48.dp) { MorphKey(Icons.AutoMirrored.Rounded.List, "List") },
            MorphBody(128.dp, 152.dp) {
                Row {
                    MorphKey(Icons.Rounded.FavoriteBorder, "Like")
                    MorphKey(Icons.Rounded.IosShare, "Share")
                    MorphKey(Icons.Rounded.Add, "Add")
                }
            }
        )
    )
    LiquidMorph(sections, section, backdrop, modifier.size(280.dp, 48.dp))
}
```

### One button splits into tools

```kotlin
@Composable
fun SelectSplit(backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    var chosen by remember { mutableIntStateOf(0) }
    val states = listOf(
        listOf(MorphBody(90.dp, 110.dp) { MorphWord("Select") { chosen = 1 } }),
        listOf(
            MorphBody(30.dp, 48.dp) { MorphKey(Icons.Rounded.RadioButtonUnchecked, "Circle") },
            MorphBody(90.dp, 48.dp) { MorphKey(Icons.Rounded.ChangeHistory, "Triangle") },
            MorphBody(150.dp, 100.dp) { MorphWord("Done") { chosen = 0 } }
        )
    )
    LiquidMorph(states, chosen, backdrop, modifier.size(280.dp, 48.dp))
}
```

### A menu card draws into a column of icons

```kotlin
@Composable
fun CardToCapsule(backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    var narrow by remember { mutableIntStateOf(0) }
    val ink = MaterialTheme.colorScheme.onSurface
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
                            Icon(icon, null, Modifier.size(20.dp), tint = ink)
                            Text(name, style = MaterialTheme.typography.titleMedium, color = ink)
                        }
                    }
                }
            }
        ),
        listOf(
            MorphBody(114.dp, 52.dp, 0.dp, 160.dp) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    MorphKey(Icons.Rounded.RadioButtonUnchecked, "Circle")
                    MorphKey(Icons.Rounded.CropSquare, "Square")
                    MorphKey(Icons.Rounded.Add, "Open menu") { narrow = 0 }
                }
            }
        )
    )
    LiquidMorph(states, narrow, backdrop, modifier.size(280.dp, 160.dp))
}
```

## Floating status over content

`glassTint()` is the tint bars and buttons use. `GlassStyle.Frosted` keeps words readable.

```kotlin
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingHud(label: String, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    Column(
        modifier.size(140.dp).liquidGlass(backdrop, 34.dp, glassTint(), GlassStyle.Frosted),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LoadingIndicator(Modifier.size(64.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressCapsule(label: String, progress: () -> Float, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(72.dp)
            .liquidGlass(backdrop, 36.dp, glassTint(), GlassStyle.Frosted)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularWavyProgressIndicator(progress = progress, modifier = Modifier.size(40.dp))
        Text(
            label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
```

## Photo viewer

The thumbnail grows into the picture and goes back into it, predictive back included. The viewer is a pushed route: `"photo0"` shows `PhotoViewer`. `ZoomSource` and the shared names are in [motion.md](motion.md), "A card that becomes the screen".

```kotlin
/** Each thumbnail is a ZoomSource; it and the viewer name the picture "photo". */
@Composable
fun PhotoGrid(navigator: Navigator, count: Int, picture: @Composable (Int, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (0 until count).chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    val id = "photo$i"
                    ZoomSource(navigator, id, Modifier.weight(1f)) {
                        picture(
                            i,
                            Modifier.fillMaxWidth().aspectRatio(4f / 3f).zoomShared("photo")
                                .clip(SmoothShape(14.dp))
                                .clickable { navigator.push(Route(id, from = id)) }
                        )
                    }
                }
            }
        }
    }
}

/** One picture on black: pinch or double tap to look closer, pull down to put it back. */
@Composable
fun PhotoViewer(picture: @Composable (Modifier) -> Unit, onBack: () -> Unit) {
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var pull by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val backdrop = rememberGlassBackdrop()
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().zoomContent().glassBackdrop(backdrop, Color.Black)
                .graphicsLayer { alpha = 1f - (pull / (size.height * 0.5f)).coerceIn(0f, 0.7f) }
                .background(Color.Black)
        )
        Box(
            Modifier.fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = {
                        val from = zoom
                        val to = if (zoom > 1f) 1f else 2.5f
                        val moved = pan
                        scope.launch {
                            animate(0f, 1f) { p, _ ->
                                zoom = from + (to - from) * p
                                pan = moved * (1f - p)
                            }
                        }
                    })
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                            val scale = event.calculateZoom()
                            val move = event.calculatePan()
                            zoom = (zoom * scale).coerceIn(1f, 5f)
                            if (zoom > 1f) {
                                val x = size.width * (zoom - 1f) / 2f
                                val y = size.width * 0.75f * (zoom - 1f) / 2f   // a 4:3 picture
                                pan = Offset((pan.x + move.x).coerceIn(-x, x), (pan.y + move.y).coerceIn(-y, y))
                                pull = 0f
                            } else {
                                pan = Offset.Zero
                                pull = (pull + move.y).coerceAtLeast(0f)
                            }
                            if (move != Offset.Zero || scale != 1f) {
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                        if (pull > with(density) { 120.dp.toPx() }) onBack()
                        else if (pull > 0f) {
                            val from = pull
                            scope.launch { animate(from, 0f) { v, _ -> pull = v } }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            picture(
                Modifier.widthIn(max = 1000.dp).fillMaxWidth().aspectRatio(4f / 3f)
                    // Before zoomShared, which reads where this layer has put the picture.
                    .graphicsLayer {
                        val small = 1f - (pull / (size.height * 4f)).coerceIn(0f, 0.25f)
                        scaleX = zoom * small
                        scaleY = zoom * small
                        translationX = pan.x
                        translationY = pan.y + pull
                    }
                    .zoomShared("photo")
            )
        }
        GlassIconButton(
            Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop,
            Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp).zoomContent(),
            onClick = onBack
        )
    }
}
```

## Search screen

```kotlin
/** Search as a place of its own: the field stays at the top, what it finds scrolls under it. */
@Composable
fun SearchScreen(all: List<String>, recent: List<String>, onPick: (String) -> Unit, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val backdrop = rememberGlassBackdrop()
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val found = all.filter { it.contains(query.trim(), ignoreCase = true) }
    val inPane = LocalInPane.current
    // Beside the list it was chosen from, the keyboard waits to be asked for.
    LaunchedEffect(Unit) { if (query.isEmpty() && !inPane) focus.requestFocus() }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().glassBackdrop(backdrop, background).imePadding()
                .statusBarsPadding().navigationBarsPadding()
                .wrapContentWidth().widthIn(max = PageMax),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 88.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (query.isBlank() && recent.isNotEmpty()) item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recent.take(3).forEach { AssistChip({ query = it }, { Text(it, maxLines = 1) }) }
                }
            }
            if (found.isEmpty()) item {
                EmptyState(
                    Icons.Rounded.SearchOff, "Nothing for \"${query.trim()}\"",
                    "Try a shorter word.", action = "Clear search"
                ) { query = "" }
            }
            items(found.size) { i ->
                ListRow(found[i], first = i == 0, last = i == found.lastIndex, onClick = { onPick(found[i]) })
            }
        }
        ProgressiveBlurEdge(backdrop, background, Modifier.fillMaxWidth().height(statusBar + 80.dp))
        Row(
            Modifier.align(Alignment.TopCenter).statusBarsPadding().widthIn(max = PageMax).fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!inPane) GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop, onClick = onBack)
            LiquidSearchField(query, { query = it }, backdrop, Modifier.weight(1f).focusRequester(focus))
        }
    }
}
```
