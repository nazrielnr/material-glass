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
