# Tablets and wide windows

Decide by the width of the **window** (`windowWidth()` in `ui/Adaptive.kt`), not by the device: split screen makes a tablet narrow.

| Window | Places | A list and what it opens |
|---|---|---|
| under 600 dp (`RailFrom`) | `LiquidTabBar` at the bottom | the page is pushed over the list |
| 600 to 839 dp | `LiquidRail` at the left, centred vertically | pushed |
| 840 dp and up (`TwoPanesFrom`) | the same rail | side by side: list 340 dp, the page in a rounded, lined pane beside it |

## The rail

- A column in this order: the app-wide action that sat in the top bar (look, account), the `LiquidRail(style = RailStyle.Labelled)`, then the FAB. It takes a 112 dp strip (`padding(start = 12.dp)`), and the content is padded by that.
- The pager of places keeps its state but stops swiping (`userScrollEnabled = false`): the rail runs up and down.
- No progressive blur along the bottom: there is no bar there to sit under.

```kotlin
/** Inside the screen's root Box, beside the recorded content. `top` and `action` are the app's own. */
@Composable
fun BoxScope.SideRail(
    places: List<LiquidItem>, tab: Int, onSelect: (Int) -> Unit, backdrop: GlassBackdrop,
    top: @Composable () -> Unit, action: @Composable () -> Unit
) {
    Column(
        Modifier.align(Alignment.CenterStart).statusBarsPadding().navigationBarsPadding()
            .padding(start = 12.dp).width(RailStyle.Labelled.width),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        top()
        LiquidRail(places, tab, onSelect, backdrop, style = RailStyle.Labelled)
        action()
    }
}
```

## Two panes

```kotlin
@Composable
fun ListAndPage(selected: String, list: @Composable (Modifier) -> Unit, page: @Composable (String) -> Unit) {
    val saved = rememberSaveableStateHolder()      // each page keeps its scroll
    val shape = SmoothShape(28.dp)
    Row(Modifier.fillMaxSize()) {
        list(Modifier.width(340.dp))
        Box(
            Modifier.weight(1f).fillMaxHeight().statusBarsPadding().navigationBarsPadding()
                .padding(top = 8.dp, end = 12.dp, bottom = 8.dp)
                .border(softBorder(), shape).clip(shape)
        ) {
            saved.SaveableStateProvider(selected) {
                CompositionLocalProvider(LocalInPane provides true) { page(selected) }
            }
        }
    }
}
```

- Tapping a row selects it (`ListRow(selected = true)` paints it); it does not navigate. A card that would zoom into a page only selects too.
- `LocalInPane` tells the page it has nothing to go back to: `GlassPage` hides the back button and keeps the title at the start of the bar. A page of your own reads it the same way, and does not take the keyboard unasked.
- The header over the list, and its blur, stop at the list's edge; the page has a bar of its own.
- Sheets, alerts and menus opened from a pane stay inside it, because the pane has its own `OverlayHost`.

## One readable column

A pushed or modal page on a wide window is not stretched: its content, back button and title share margins so the column is at most 680 dp (`PageMax`). `GlassPage` does it with `val side = max(20.dp, (maxWidth - PageMax) / 2)`. A screen of your own adds `.wrapContentWidth().widthIn(max = PageMax)` after its paddings. `LiquidSheet` is at most 640 dp wide and centred; menus, popovers and toasts already have a width.
