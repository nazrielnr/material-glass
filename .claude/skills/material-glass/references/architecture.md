# The map of an app

Read this first when starting an app or adding its second screen. It says where each thing lives: activity, model, navigation, glass. The code below is one small app that runs as written.

## Files

```
MainActivity.kt     theme and system bars, nothing else
App.kt              the navigator, the overlay host, the toast, the places
data/               model, ViewModel, storage
ui/GlassScreen.kt   the one page scaffold
ui/<Screen>.kt      one file per screen, content only
glass/ motion/ theme/ ui/ energy/   the kit, not edited
```

## Manifest and window

- `android:enableOnBackInvokedCallback="true"` on `<application>`.
- `android:windowSoftInputMode="adjustResize"` on the activity.
- An activity theme whose `windowBackground` equals the scheme's background, in `values` and `values-night`.

## Activity

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val model: AppViewModel = viewModel()
            val state by model.state.collectAsStateWithLifecycle()
            val dark = state.dark ?: isSystemInDarkTheme()
            // The bar icons follow the app's theme, which may differ from the system's.
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(style, style)
            }
            MaterialGlassTheme(dark, state.dynamic) { Surface { App(state, model) } }
        }
    }
}
```

`viewModel()` and `collectAsStateWithLifecycle()` need `androidx.lifecycle:lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`.

## Model

One immutable state, changed only by the ViewModel. Screens receive values and lambdas, never the ViewModel or the store.

```kotlin
@Immutable
data class Order(val id: String, val title: String, val status: String)

@Immutable
data class AppState(
    /** null while loading; empty when there is nothing. They are two different screens. */
    val orders: List<Order>? = null,
    val note: String = "",
    val dark: Boolean? = null,
    val dynamic: Boolean = false
)

class AppViewModel : ViewModel() {
    private val mutable = MutableStateFlow(AppState(orders = listOf(Order("A1", "Wash and fold", "Out for delivery"))))
    val state = mutable.asStateFlow()

    fun setNote(note: String) = mutable.update { it.copy(note = note) }

    fun book() = mutable.update {
        val orders = it.orders.orEmpty()
        it.copy(orders = listOf(Order("A${orders.size + 1}", "Wash and fold", "Pickup booked")) + orders, note = "")
    }
}
```

| State | Where it lives |
|---|---|
| Data, settings, a half-filled form | the ViewModel (persist what must survive a restart) |
| Which place, filter, open step | `rememberSaveable` or the navigator |
| A menu or alert being open | `remember` |

A number or price that appears on two screens comes from one constant or one computed property. A status line ("On track") comes from data or is not shown.

## Navigation: three kinds of move

| Move | Example | How |
|---|---|---|
| Between places | Home, Orders, Profile | one bar above a `HorizontalPager`: swipe the screen, tap the bar, or hold it and drag |
| Deeper | an order, a service | `PushStack`, `nav.push(Route("order/A1"))` |
| Deeper, out of a card | a service card | `ZoomSource` and `Route(key, from = id)`, see [motion.md](motion.md), "A card that becomes the screen" |
| Next step of a task | bag, then schedule | also a route, so back and the back gesture return one step |

Never swap a deeper page or a step with `if`: it appears without a transition and back leaves the whole task.

```kotlin
@Composable
fun App(state: AppState, model: AppViewModel) {
    val nav = rememberNavigator("main")
    val overlays = remember { OverlayHost() }
    var toast by remember { mutableStateOf<String?>(null) }

    CompositionLocalProvider(LocalOverlayHost provides overlays) {
        PushStack(nav) { key ->
            // Only the top screen draws overlays and only it may answer back.
            val isTop = nav.stack.last().key == key
            when {
                key == "main" -> MainScreen(
                    state, isTop,
                    onOrder = { nav.push(Route("order/${it.id}")) },
                    onBook = { nav.push(Route("book")) }
                )
                key == "book" -> BookScreen(state.note, isTop, model::setNote, nav::pop) {
                    model.book()
                    toast = "Pickup booked"
                    nav.pop()
                }
                key.startsWith("order/") -> {
                    val order = state.orders?.firstOrNull { it.id == key.removePrefix("order/") }
                    OrderScreen(order, isTop, nav::pop)
                }
            }
        }
        LiquidToast(toast != null, toast.orEmpty(), { toast = null })
    }
}
```

### Back

The handler added last wins, and the screen under a pushed page stays composed. A `BackHandler` there takes the back press meant for the page above it: the page stays on screen, the tab changes underneath, and the next back closes the app. **Every `BackHandler` in a screen is `enabled = isTop && ...`.**

## Liquid: what sits where

```
root           OverlayHost                                  (provided once)
└ MainScreen   backdrop ─ pager of places                   records
               LiquidTabBar                                 samples it
               GlassOverlayLayer, when on top               last
   └ place     GlassScreen: own backdrop ─ list             records
               top blur, bottom blur, floating glass        sample it
```

Glass samples only what was recorded before it and is never inside the recording it samples.

```kotlin
/** The one page scaffold. Screens pass content; nobody repeats the layering. */
@Composable
fun GlassScreen(
    /** true for a pushed page on top; false for a place, whose layer MainScreen draws. */
    overlays: Boolean,
    underTabBar: Boolean = false,
    /** A back button or other floating control at the top. */
    top: (@Composable BoxScope.(GlassBackdrop) -> Unit)? = null,
    /** A floating primary action. It rides above the keyboard. */
    bottom: (@Composable BoxScope.(GlassBackdrop) -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val backdrop = rememberGlassBackdrop()
    val host = LocalOverlayHost.current
    val background = MaterialTheme.colorScheme.background
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topEdge = if (top != null) 80.dp else 24.dp
    val bottomEdge = if (underTabBar) 128.dp else 48.dp
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().glassBackdrop(backdrop, background).imePadding(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp,
                top = statusBar + topEdge + 4.dp,
                bottom = navigationBar + bottomEdge + if (bottom != null) 80.dp else 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
        ProgressiveBlurEdge(backdrop, background, Modifier.fillMaxWidth().height(statusBar + topEdge))
        ProgressiveBlurEdge(
            backdrop, background,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(navigationBar + bottomEdge),
            fromTop = false
        )
        if (top != null) {
            Box(Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) { top(backdrop) }
        }
        if (bottom != null) {
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) { bottom(backdrop) }
        }
        if (overlays && host != null) GlassOverlayLayer(host, backdrop)
    }
}
```

## Places

Places move under the finger. All three gestures work, and the screen and the droplet stay together:

| Gesture | What happens | What it needs |
|---|---|---|
| Swipe the screen sideways | the next place slides in, the droplet travels with the finger | `position` |
| Tap the bar | the droplet travels on its own spring, the pages slide to it | `selected = pager.targetPage` |
| Hold the bar and drag | the droplet lifts into a lens and **the screen slides along under it** | `onDrag` |

Leave out `onDrag` and `position` and the app still works, but it only answers taps: the held lens moves over a screen that stands still. That reads as stiff. Do not switch places with `if` or `when`.

`position` is passed only after a swipe (`swiped`); passed always, a tap would pin the droplet to the pages instead of letting it travel and settle. A sideways control inside a page (slider, segmented, carousel) keeps its own drag; the pager moves from the rest of the page.

```kotlin
@Composable
fun MainScreen(state: AppState, isTop: Boolean, onOrder: (Order) -> Unit, onBook: () -> Unit) {
    val backdrop = rememberGlassBackdrop()
    val host = LocalOverlayHost.current
    val scope = rememberCoroutineScope()
    val places = listOf(
        LiquidItem("Home", Icons.Outlined.Home, Icons.Rounded.Home),
        LiquidItem("Orders", Icons.Outlined.ShoppingBag, Icons.Rounded.ShoppingBag)
    )
    val pager = rememberPagerState { places.size }   // saved across restarts, as is each page's scroll
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    var swiped by remember { mutableStateOf(false) }
    LaunchedEffect(dragged) { if (dragged) swiped = true }
    val pages = { pager.currentPage + pager.currentPageOffsetFraction }   // read while drawing
    val select: (Int) -> Unit = {
        swiped = false
        scope.launch { pager.animateScrollToPage(it) }
    }
    BackHandler(enabled = isTop && pager.currentPage != 0) { select(0) }

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().glassBackdrop(backdrop, MaterialTheme.colorScheme.background)) {
            // Every place stays composed, so none is built in the middle of a swipe.
            HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = places.size - 1) { page ->
                if (page == 0) HomePlace(state.orders, onOrder, onBook) else OrdersPlace(state.orders, onOrder)
            }
        }
        LiquidTabBar(
            places, pager.targetPage, select, backdrop,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            position = if (swiped) pages else null,
            onDrag = { at -> pager.scrollToPage(at.roundToInt(), at - at.roundToInt()) }   // the pages ride a held pill
        )
        if (isTop && host != null) GlassOverlayLayer(host, backdrop)
    }
}
```

## Screens: content only

```kotlin
@Composable
fun HomePlace(orders: List<Order>?, onOrder: (Order) -> Unit, onBook: () -> Unit) {
    GlassScreen(overlays = false, underTabBar = true) {
        item { Text("Home", style = MaterialTheme.typography.headlineMedium) }
        // What is going on now comes first.
        orders?.firstOrNull()?.let { order ->
            item { ListRow(order.status, subtitle = order.title, first = true, last = true, onClick = { onOrder(order) }) }
        }
        item { SoftButton(onClick = onBook, Modifier.fillMaxWidth()) { Text("Book a pickup") } }
    }
}

@Composable
fun OrdersPlace(orders: List<Order>?, onOrder: (Order) -> Unit) {
    GlassScreen(overlays = false, underTabBar = true) {
        item { Text("Orders", style = MaterialTheme.typography.headlineMedium) }
        when {
            orders == null -> item { Text("Loading your orders") }
            orders.isEmpty() -> item { Text("No orders yet. Book a pickup from Home.") }
            else -> items(orders.size) { i ->
                val order = orders[i]
                SoftCard(Modifier.fillMaxWidth(), onClick = { onOrder(order) }) {
                    Text("${order.title}\n${order.status}", Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun OrderScreen(order: Order?, isTop: Boolean, onBack: () -> Unit) {
    GlassScreen(
        overlays = isTop,
        top = { GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", it, onClick = onBack) }
    ) {
        item { Text(order?.status ?: "Order not found", style = MaterialTheme.typography.headlineMedium) }
        item { Text(order?.title.orEmpty()) }
    }
}

@Composable
fun BookScreen(note: String, isTop: Boolean, onNote: (String) -> Unit, onBack: () -> Unit, onConfirm: () -> Unit) {
    GlassScreen(
        overlays = isTop,
        top = { GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", it, onClick = onBack) },
        bottom = { backdrop ->
            GlassButton(
                backdrop, onConfirm, Modifier.fillMaxWidth(),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Text("Book pickup") }
        }
    ) {
        item { Text("Book a pickup", style = MaterialTheme.typography.headlineMedium) }
        item { FormField("Note", note, onNote, first = true, last = true, placeholder = "Gate code, floor") }
    }
}
```

## Mistakes a generated app made

Found in a real app built with an earlier version of this skill.

| Wrong | What showed | Right |
|---|---|---|
| A tab bar inside every place | the droplet jumps: no travel, no bounce, no settling after a hold | one bar above the switch |
| `BackHandler` in the screen under a pushed page | back on an open order did nothing, the next one closed the app | `enabled = isTop && ...` |
| A second step swapped in with `if` | back left the whole task for the home tab | a route |
| Places switched with `if` or `when` | scroll and filter reset on every tab change, the screen cannot be swiped | a `HorizontalPager` |
| A bar without `position` and `onDrag` | holding the bar moved the lens over a still screen: taps only, stiff | pass both |
| The scaffold copied into every screen | the edges and layers drifted apart | one `GlassScreen` |
| Top blur of the status bar plus 2 dp, no bottom edge | content ran raw under the back button and the tab bar | the heights in `GlassScreen` |
| No keyboard inset (found by reading the code) | edge to edge, the field and the action stay under the keyboard | `imePadding()` and the `ime` union |
| Text links ("Clear", "All orders") as the target | under 48 dp | a button, or 48 dp minimum |
| "Your basket is empty" shown for "no active order" | the screen lies when the bag has items | one message per state |
| A switch kept in `rememberSaveable` | the setting is forgotten after a restart | persist it, or leave it out |
