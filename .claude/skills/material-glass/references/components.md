# Material components and their Apple forms

Keep the Material component's job, colours, semantics and press behaviour; give floating ones a glass body. Kit names are in `glass/` (floating) and `ui/` (content).

| Material | Use | Where |
|---|---|---|
| Button, filled tonal, outlined | `SoftButton` (Material `Button` with `ButtonDefaults.shapes()` and a rim) | ui |
| Toggle button, button group | M3 `ToggleButton`; `ButtonGroup` with `Modifier.animateWidth` | M3 |
| Icon button | `SoftIconButton`; floating: `GlassIconButton` | ui / glass |
| FAB, extended FAB | `LiquidFab` (tinted glass) | glass |
| FAB menu | `LiquidFab` + `LiquidMenu` | glass |
| Split button | `SoftButton` + chevron `SoftIconButton` opening `LiquidMenu` | both |
| Segmented button, tab row | `GlassSegmented` | ui |
| Floating toolbar | `LiquidToolbar` | glass |
| Navigation bar | `LiquidTabBar` (labels or icons only) | glass |
| Navigation bar, folding on scroll | `LiquidMinimizingTabBar` | glass |
| Controls that change shape or split | `LiquidMorph` + `MorphBody` | glass |
| Navigation rail | `LiquidRail` (`RailStyle.Icons` / `Labelled`) | glass |
| Navigation drawer | `LiquidSidebar` | glass |
| Top app bar | large title under the back button that goes up into the bar on scroll (`GlassPage`, usage.md), no bar background; one action is a `GlassIconButton`, two or more are a `GlassButtonGroup` (split pill: round outside, 8 dp where they meet, 3 dp apart) | glass |
| Search bar | `LiquidSearchField` | glass |
| Bottom sheet | `LiquidSheet`. Draws its own header: grabber, `title` in the middle, a glass close button at the right; do not repeat the title in `content` | glass |
| Alert dialog | `LiquidAlert` | glass |
| A custom sheet that grows out of a button | `LiquidPopover(visible, anchor, onDismiss)`: floats at the foot in the `LiquidSheet` colour; needs an `OverlayHost` | glass |
| Dropdown and exposed dropdown menu, tooltip | `LiquidMenu`. Rows: `LiquidMenuItem(text, icon, checked, destructive, subtitle, chevron)`, a press lights a capsule inset from the card; `LiquidMenuActions(listOf(MenuAction(label, icon, onClick)))` puts up to three side by side on top; `LiquidMenuDivider()` separates groups. `chevron` is only the mark: open the next menu yourself | glass |
| Snackbar | `LiquidToast` (drops from the top) | glass |
| (confirm among several actions) | `LiquidActionSheet` | glass |
| Card, list item | `SoftCard`, `GroupedList` + `ListRow` | ui |
| Carousel | `HorizontalMultiBrowseCarousel` + `PageDots` | M3 + ui |
| Loading indicator, pull to refresh | M3 `LoadingIndicator`, `ContainedLoadingIndicator`, `PullToRefreshDefaults.LoadingIndicator` | M3 |
| Linear and circular progress | M3 `LinearWavyProgressIndicator`, `CircularWavyProgressIndicator` | M3 |
| Floating loading or download status | those indicators inside a glass card or capsule (`liquidGlass`, `GlassStyle.Frosted`) | glass |
| Badge | `BadgedBox` + `Badge` unchanged | M3 |
| Chips | M3 chips with `shape = CircleShape`, `border = softBorder()` | M3 |
| Switch | `GlassSwitch` | ui |
| Checkbox, radio button | `SelectMark` in a `ListRow`, or a trailing check for one-of-many | ui |
| Slider | `GlassSlider` (`steps` as in Material) | ui |
| Range slider | `GlassRangeSlider`: the thumb nearest the finger lifts into the lens; they stop at each other | ui |
| (small counts) | `Stepper` | ui |
| Date picker / time picker | `GlassCalendar` / `WheelPicker` | ui |
| Date range picker | `GlassRangeCalendar`: first tap starts, next ends, a band joins them | ui |
| Swipe actions on a row | `SwipeList(items, key, actions) { ListRow(…) }`: a grouped list of its own. The pulled row rounds off and the rows it parts from round off where they meet it; a flick or a long drag does the last action (put the destructive one last, offer undo in a `LiquidToast`): the row flies out, the list closes and the corners settle to the new first and last. The action must remove the item, or the row returns. For short lists, it composes every row | ui |
| Context menu (press and hold) | `LiquidContextMenu(menu, onClick) { card }`: the card lifts, the page blurs, the menu grows from its edge; needs an `OverlayHost` | glass |
| Reorderable list | `ReorderList(items, onMove)`: rows of 72 dp, dragged by the handle it gives; for short lists, it composes every row | ui |
| Code input (OTP) | `OtpField`: one field behind the boxes, shakes on `error` | ui |
| Avatar, avatar group | `Avatar`, `AvatarStack` | ui |
| Bar or line chart | `SeriesChart(values, labels, unit, line = )`: one series; touch or drag reads a step | ui |
| Empty and error state | `EmptyState(icon, title, text, action = , error = )` in the place of the list | ui |
| Loading skeleton | `Skeleton`, `SkeletonRow`: the size of what is coming, only where the layout is known | ui |
| Photo viewer | recipe: each thumbnail in a `ZoomSource`, both sides `zoomShared("photo")`, on the page pinch, double tap and pull down to close. Code in [recipes.md](recipes.md), "Photo viewer" | motion |
| Search screen | recipe: `LiquidSearchField` floating over the results, recent searches as chips while it is empty, `EmptyState` naming the query when nothing matches. Code in [recipes.md](recipes.md), "Search screen" | glass |
| Text field, secure field | `FormField` rows in a `GroupedList`; put the error text under the group | ui |
| Single field with floating label, unit, helper | `LabeledField` | ui |
| Input bar (chat composer) | `SoftInputBar`, or `ExpressiveInputBar` for the Material 3 `TextField` | ui |

One call of every component is in [usage.md](usage.md). Ready code for the compositions (mini player, separate action, folding bar, morphing controls, floating status) is in [recipes.md](recipes.md).

Assistant and generative AI pieces (prompt bar, voice pop-up, voice panel, glowing buttons) have their own kit in `energy/`: see [energy.md](energy.md).

## One bar for all places

From 600 dp of window width the bar becomes a rail, and from 840 dp a list stands beside what it opens: [tablet.md](tablet.md).

One `LiquidTabBar` (or rail, or sidebar) for the app, a sibling of the place being shown. The places hold no bar of their own.

The skeleton below shows the layers only. For places that are whole screens, put the pager of "Swipeable places" where `Place(tab)` is: that is the default, and the full screen is in [architecture.md](architecture.md), "Places". A plain switch like this one is for a rail or sidebar beside a wide pane.

```kotlin
@Composable
fun MainScreen(places: List<LiquidItem>) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val backdrop = rememberGlassBackdrop()          // what the bar and the overlays sample
    val overlays = remember { OverlayHost() }
    val saved = rememberSaveableStateHolder()       // each place keeps its scroll
    val background = MaterialTheme.colorScheme.background

    CompositionLocalProvider(LocalOverlayHost provides overlays) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().glassBackdrop(backdrop, background)) {
                saved.SaveableStateProvider(tab) { Place(tab) }
            }
            LiquidTabBar(
                places, tab, { tab = it }, backdrop,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
            GlassOverlayLayer(overlays, backdrop)   // after the bar, or menus draw under it
        }
    }
}
```

- A `BackHandler` here (back to the first place) is `enabled = isTop && tab != 0`, or it takes the back press of the page pushed above ([architecture.md](architecture.md), "Back").
- A place keeps its own inner backdrop for its blur edges and glass buttons, as in the skeleton in SKILL.md. It draws no tab bar and no `GlassOverlayLayer`, and pads its end by the height of the bar.
- A `LiquidSheet` belongs at this level too, after the bar; inside a place the bar draws over it.
- A screen pushed over the places (`PushStack`) covers the bar with them; this whole `MainScreen` is one entry of the stack.

## Swipeable places

The default for tabs on a phone: swipe the screen, tap the bar, or hold it and drag, and the screen follows. Tabs that are whole screens go in a `HorizontalPager`, inside the content the backdrop records. The pill rides the pages only while a finger swipes them; after a tap it travels on its own spring, as every other bar's does. So pass `position` only after a drag, and `targetPage` as the selection:

```kotlin
@Composable
fun PagerWithBar(places: List<LiquidItem>, pager: PagerState, backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    var swiped by remember { mutableStateOf(false) }
    LaunchedEffect(dragged) { if (dragged) swiped = true }
    val pages = { pager.currentPage + pager.currentPageOffsetFraction }
    LiquidTabBar(
        places, pager.targetPage,
        {
            swiped = false
            scope.launch { pager.animateScrollToPage(it) }
        },
        backdrop, modifier,
        position = if (swiped) pages else null,
        onDrag = { at -> pager.scrollToPage(at.roundToInt(), at - at.roundToInt()) }   // the pages ride a held pill
    )
}
```

Give the pager `beyondViewportPageCount = places.size - 1`, so a page is never built in the middle of a swipe.

## Floating overlays

A menu, alert, action sheet or banner must be drawn outside the content its backdrop records:

```kotlin
val overlays = remember { OverlayHost() }
Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().glassBackdrop(backdrop, background)) {
        CompositionLocalProvider(LocalOverlayHost provides overlays) { content() }
    }
    GlassOverlayLayer(overlays, backdrop)   // last
}
```

Without a host, `LiquidMenu`, `LiquidAlert`, `LiquidActionSheet` and `LiquidToast` show nothing. A menu needs `Modifier.menuAnchor(anchor)` on its button. Pass the same kind of anchor to `LiquidAlert(anchor = …)` and `LiquidActionSheet(anchor = …)` and they grow out of the button that asked ([motion.md](motion.md), "Popups grow out of their button").

## Glass that moves

`Modifier.liquidGlass` samples when it draws. If a `graphicsLayer` around it moves or scales it, pass `moving = { progress.value }` so it samples again each frame.

## Clear to tinted

Provide `LocalGlassOpacity` (0 clear, 0.5 default, 1 tinted) from a user setting, as iOS 27 does. Kit tints go through `glassFill(color, baseAlpha)`.

## Press morph
`MaterialGlassTheme` uses `MotionScheme.expressive()`, which gives Material's morphs their bounce. Buttons and icon buttons pass `shapes`. A glass control takes its corner from `pressCorner(interactionSource, rest, pressed)` and gives it to `liquidGlass`, `clip` and `liquidTouch` alike. The expressive components need `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`.

## Press lens

While a control is held, its thumb or pill lifts into the same glass droplet as the tab bar's. `glass/LiquidLens.kt` gives the parts:

| Part | Use |
| --- | --- |
| `rememberLift(held)` | 0 to 1 on springs; a quick tap still lifts most of the way; read it while drawing |
| `Modifier.lensSource(backdrop, under)` | records the control, backed by the colour of the surface it lies on |
| `Modifier.lensSourceOver(backdrop, page)` | the same for a control floating over content: what lies past it is the page |
| `LiquidLens(backdrop, lift) { size -> LensShape(rect) }` | draws the droplet, inside the same `Box` |
| `LensPress(interactionSource, under, grow, show) { }` | a lens over a small control: a stepper key, a calendar day; `show` lifts it without a press |

Used by `GlassSwitch` (also draggable), `GlassSlider`, `GlassSegmented` (hold and drag across), `Stepper`, `WheelPicker` and `GlassCalendar`. Buttons keep Material's shape morph instead. Checkbox and radio (`SelectMark`) only dip and spring back: a circle that small looks smeared inside a lens.

Rules: the lens rises by its optics (`draw(lift = ...)` grows zoom, bend, rim and shade from nothing), never by fading, or a magnified copy shows twice over the control; a thumb the lens does not record is drawn above the lens, not under it, at the lens's own size, and thins as `1 - lift` (`thumbAlpha`); whatever else lies behind the control, such as a wheel's band, belongs inside `lensSource`; no ancestor may clip the control's bounds, or the lens is cut; give `lensSource` the colour of the surface the control lies on. Bars and segmented tracks use `GlassStyle.Droplet` and grow well past the control; sliders and the switch use `GlassStyle.Lens` changed so the bend sits at the rim: a slider `refraction = 2.2f, zoom = 1f`, the switch `refraction = 0.5f, zoom = 0.62f`, or its track floods the droplet. A lifted droplet keeps the colour of what it lies over: a faint edge and a soft shade only. No white ring, no milky wash, no rainbow. Its rim must reach past the bar: magnify the middle only and bend the rim outward, or the lens shows nothing but the bar and the background never appears in it. The resting active pill is solid `primary` with `onPrimary` ink; while lifted the ink turns `primary` (`LocalLensHeld`). Fade only the pill; lay the items out twice (own ink on the glass, `onPrimary` clipped to the pill) and drop the second copy once the pill is about half faded, so ink never fades through the colour of its ground. Over content, record the bar with `lensSourceOver(source, page)` so the part hanging outside shows the page. A thumb that fades must cast its shadow from the same `graphicsLayer` with `CompositingStrategy.ModulateAlpha`, or the shadow is cut off mid-fade.

Follow a finger with `snapTo`, not with `animateTo` restarted from a `LaunchedEffect` keyed on the value: each restart begins at zero time, so the thumb stands still for as long as the finger keeps moving. `GlassSlider` snaps while dragged and springs only for a tap, a release or a change of step.
