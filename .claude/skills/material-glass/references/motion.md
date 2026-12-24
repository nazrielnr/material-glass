# Motion

Surfaces (screens, sheets) move like iOS: springs that barely overshoot, following the finger. Controls answer a press like Material 3 Expressive, through `MaterialTheme.motionScheme`.

## Springs

| Kit spec | damping | stiffness | For |
|---|---|---|---|
| `Motion.push()` | 1.0 | 320 | screens |
| `Motion.sheet()` | 0.86 | 300 | sheets |

The press lens rises on `spring(0.6f, 380f)` and settles on `spring(1f, 700f)`.

Chosen by feel, not from an Apple document. The Energy pieces name three of their own in `EnergySpring`: `smooth()` = `spring(1f, 220f)`, `snappy()` = `spring(0.82f, 380f)`, `bouncy()` = `spring(0.64f, 300f)`.

## Two mistakes that showed on screen

**The jump at the end.** A spring stops at its visibility threshold and snaps to the target. For a 0..1 value scaled to a screen, the default 0.01 is a ~19 px jump in the last frame. Put the threshold on the spec: `spring(..., visibilityThreshold = Motion.Fine)`. A threshold given to `Animatable` is ignored once a spec is passed to `animateTo`.

**The stutter at the start and on the way.**
- Compose the new screen before starting its spring (two `withFrameNanos {}` after adding it to the stack).
- Never draw per-frame effects, such as a dimming rect, inside the moving or covered screen: it redraws the whole screen with all its glass. Use a separate layer.
- While a screen slides, set `CompositingStrategy.Offscreen` on its layer; stop drawing a wholly covered screen (`alpha = 0f`).
- Measure with a release build and `adb shell dumpsys gfxinfo <package>`. On the kit's emulator, debug had 5% janky frames and release 1.25%.

## Which transition

| Situation | Transition |
|---|---|
| Going deeper in a hierarchy | push from the right; previous screen drifts left 30% and dims 18% |
| Self-contained task | modal from the bottom; previous screen scales to 93% |
| Short task or choices about this screen | sheet with detents |
| Sibling tabs | the droplet moves; content swaps in place |

## Kit API

```kotlin
val navigator = rememberNavigator("home")
PushStack(navigator) { key -> /* screen for key */ }
navigator.push(Route("detail"))
navigator.push(Route("compose", modal = true))
navigator.pop()
```

A push or back asked for while a transition is still running cuts that one short and goes on. Never drop it: the card under the finger lights up and then nothing happens.

`PushStack` is small on purpose: string keys, no arguments, no deep links. In an app with Navigation Compose, keep it and pass `enterTransition`, `exitTransition`, `popEnterTransition`, `popExitTransition` built from `slideInHorizontally` / `slideOutHorizontally` with the same springs; Navigation Compose 2.8+ drives the pop ones with the predictive back gesture.

## Predictive back

- Manifest: `android:enableOnBackInvokedCallback="true"` (needed on Android 13 and 14).
- In-app: `PredictiveBackHandler { events -> events.collect { e -> /* e.progress 0..1 */ }; /* commit */ }`; `CancellationException` means the user let go early: spring back and rethrow.
- Run the commit animation in a scope outside the handler. Popping the screen disables the handler, which cancels its coroutine.
- Do not intercept back on the root screen, or the system back-to-home animation is lost.
- `ModalBottomSheet`, `SearchBar` and navigation drawers already support it.
- Testing needs gesture navigation on the device; with three-button navigation the progress events never arrive.

## Sheet (`LiquidSheet`)

Apple HIG, "Sheets": detents are resting heights, medium (about half) and large; include a grabber on a resizable sheet; support swipe to dismiss; confirm before discarding unsaved changes; show only one sheet at a time.

Kit behaviour: medium 52%, large 92%; nearly solid at medium (surface at 0.98, only the rim reads as glass: more clear than that and the page behind muddies the words), solid at large; on release the velocity is projected 0.18 s ahead and the nearest detent wins; past large the drag gives 15%; the page behind scales to 94% through `onProgress`. It is an overlay in the same window, so it can sample the backdrop; a `Dialog` cannot.

## Touch response

`Modifier.liquidTouch(shape, pull)`: a light wells up under the finger (90 ms in, 260 ms out) and the control swells 5%. Held for 150 ms, it follows the finger on a rubber band (at most 12 dp), taking the finger from the click and the list, then springs home. Moving off before that is a scroll and is left alone. Floating glass uses `pull = true`; clickable cards use `pull = false` (light only).

**Holding the bar moves the screen.** After 150 ms, or as soon as the finger passes touch slop, the droplet lifts into a lens and rides under the finger (spring 0.8 / 700). With `onDrag` the pager is scrolled to the lens every frame, so the screen follows; letting go picks the place under it and the pages settle there. Wiring: [architecture.md](architecture.md), "Places".

**Everything that can be held bounces with the finger.** `Modifier.liquidTug(vertical, maxX, maxY, grab)` goes first in the chain, around the control's own gesture: once held (150 ms) or dragged along itself, the whole body follows on a rubber band, the end it is pulled towards travelling further so it stretches, and springs home (damping 0.62, stiffness 500). The navigation bars (tab bar, rail, sidebar: 14 × 12 dp) bounce this way too, droplet and all. A bar over swipeable pages gives `position` only while the pages are dragged, and `selected` the pager's `targetPage`; after a tap the droplet then travels on its own spring, like every other bar. Controls with their own drag (segmented, slider: 8 × 6 dp; switch: 6 × 5) leave `grab` false; plain buttons, toolbars and `LensPress` pass `grab = true`. A lens that lifts while the body under it stays nailed down reads as broken, so a new holdable control gets this too. Read the pointer outside the layer it moves, or the motion feeds back.

## Popups grow out of their button

`GlassMorph` draws menus, anchored alerts and action sheets, and the toast. Shape, springs and hand-over are in "A menu out of its button" below. Also:

- **A bare anchor** (a word or icon with no body): `MenuAnchor(bare = true)`. Opening, no glass below 0.22. Closing, the card folds all the way back into the word, as it does into a button: the glass lasts until it is on the word, the word rides on it and sharpens, and the glass lets go there. A drop that fades out on the way, with the word reappearing by itself, reads as two unrelated things.
- **Spam safe.** The card records its picture and stays off screen until it is 0.85 open, so a tap on the button is never swallowed; a closing scrim takes no touches; for 400 ms after opening, a tap on the button's place closes again.
- **Check every frame,** both ways, at `animator_duration_scale` 6, for each kind of anchor: round, wide, filled and bare. Look for a second outline inside the drop, a blank drop, stretched words and a leftover capsule.

## Glass that changes what it is

`LiquidMorph(states, state, backdrop)` (`glass/LiquidMorph.kt`): each state lists one to three `MorphBody` (place, size, corner, content). Use it for a bar taking another section's actions, a button splitting into tools, a menu card drawing into a column of icons.

- Bodies spring (damping 0.76, stiffness 300); a body with no partner flows into the last one, so it splits out of it and merges back.
- Old contents blur away over the first 35% of 460 ms, new ones come into focus from 40%; the glass flashes lightly towards white in between.
- The merge distance comes on gently and is 1 px at rest, so bodies neck while moving and have clean outlines when still. Bodies lying well over one another are drawn as one, or melting them together swells them.
- While a body changes, what lies on it goes through a lens (`glass/ContentLens.kt`): icons and words bend at the rim. Only the contents; the glass is left alone, as a second lens over the glass doubles its rim. Menus from `GlassMorph` use the same lens. Off the glass the shader returns nothing, or edge pixels smear across the screen.

## The sidebar widening

- Icons keep their place: rail 64 dp, menu button and every icon centred on 32 dp.
- Names are wiped in from their first letter behind a soft front (offscreen layer, `BlendMode.DstIn`), sliding 10 dp, each row 0.12 behind the one above; they leave together in 140 ms. Measure them unbounded so the changing width never cuts them.

## The bar that folds away

Only where the page needs the room: the showcase's own main bar stays whole while pages scroll.

`LiquidMinimizingTabBar(..., folded, onExpand)`: scrolling down draws the tab bar into a round button holding the current place; scrolling up opens it. Drive `folded` from a `NestedScrollConnection` and reset it on a change of tab. An accessory such as a mini player comes down into the freed room. The chosen icon heads straight for the corner the button will sit in, never by way of the middle, and the capsule draws in ahead of it. The selected pill fades where it is, as under a released finger, and the ink on it changes over once, half way.

A held or pressed glass body also washes white all over (`liquidTouch`).

## A menu out of its button, as traced frame by frame

Open: the whole button, or the whole capsule it sits in, gathers into a round drop (about 0.46 of the card) part way to the card, hangs there a moment, swells past the card by about 4% and settles; spring damping 0.72, stiffness 210. Close: one body and nothing else (`Ends.gathered`). The card draws in and travels straight into the button, its height leading its width and its corners rounding more on the way; spring damping 0.8, stiffness 190. No column, separate drop, dome or remnant: two shapes read as two things. The button's face rides on the centre of the body and comes clear as it lands, and the glass changes from the card's recipe to the button's gradually (`material()`), not at a switch.

- The words are never squeezed: near their own size, clipped to the glass, soft and bent hard at the rim by `ContentLens` while the glass is small.
- A button of glass must hand over as the same glass. `menuAnchor` provides itself to the glass under it (a modifier local); that glass reports its tint and recipe and records its contents apart. The menu starts from those and turns into frosted glass on the way. Replaying the whole button on the drop doubles the glass and shows a second, brighter capsule.
- Put `menuAnchor` on the whole capsule, not on one icon in it.
- A source in the middle of the screen opens a centred card; one to a side opens from that side.
- Start the spring two frames after composing the overlay, or the slow first frames skip the drop.
- Round buttons, capsules and corner buttons all close the same way.
- A button that is not glass (filled, tonal, outlined) is not replayed as a picture over the glass. It hands its paint to the morphing body (`Modifier.anchorSkin(fill, line)`) and keeps only its words or icon apart (`Modifier.anchorLabel()`). One body then does everything: tinted the button's colour where the button is and the card's where the card is, mixing where they meet; turned flat (`uSolid`: no bend, no frost) with the button's own 1 dp line along the liquid outline; identical to the button at the last frame. Two things (white drop plus button picture) always show a seam: a second outline, or a button that is suddenly whole while the glass still pours in.
- The body must set into the painted bounds, not the anchor's: a 44 dp button sits in a 48 dp touch target, and a body 2 dp taller at each end jumps in on the last frame (`AnchorSkin.height`).
- Into a capsule, the drop comes first, small, then widens to both sides; the words are there from about 145 ms, seen only through the drop and bent gently at its rim (`ContentLens`, 12 dp, 0.7). Stronger than that turns end letters into black blots. Fading the whole label in at full size reads as a different, broken animation.
- No ripple on glass buttons (`indication = null`): a menu anchor records the button's drawing while it is pressed, and the grey press shade comes back with it. The glass already answers the finger.
- Landing bounces like a switch thumb (`MenuAnchor.land`, damping 0.38, stiffness 520), started about 190 ms into the close, as the drop touches; later than that reads as a stop and then a bounce. Scale the glass, the face and the real button by the same value about the button centre, so the hand-over is not seen. Scale the glass as geometry (`MenuAnchor.landed`), never with a transform on its layer: that moves the sampled backdrop by tens of pixels, and an edge from behind (a card's border) crosses the button as a line.
- `ContentLens` does not split colours. On words and filled buttons the split reads as a yellow or rainbow fringe.
- `LiquidMorph` follows the menu: each change pinches the bodies toward the group centre (34% narrower, 22% lower, rounder) in 120 ms and lets go on a spring (0.6, 230). Contents stay near their own size and the content lens stays shallow (14 dp, 1.4): on small bodies a deep bend turns icons into black blots.
- Three things that glitch in `LiquidMorph` if undone: (1) no swell in the content lens (`swell = 0`), and let its lift ease to zero at the end, or words grow during the change and snap smaller as it goes; (2) scale contents by time (0.9 → 1), never by the glass's size, whose springs overshoot and set text trembling; (3) bodies overlapping by 0.75 of their height are drawn as one rounded box, and the merge reach fades out on the way there, or the pair bulges and its rim bend runs across the middle.

## A droplet lifting off and settling

- The thumb or pill is the lens's own size all the way up and down, and thins as `1 - lift`. A thumb that keeps its size under a growing lens, or pops back late, reads as stiff.
- Thumbs travel on the tab bar's springs (0.8 damping; 700 behind a finger, 300 to rest) and draw out with their speed. Lift down: damping 1, stiffness 700.
- Take the draw-out through `stretchOf`: velocity is not observed state, so a droplet placed by something else (the pages) rests drawn out if it is read bare.
- Do not take the boing (overshoot, stretch) out of one bar to calm it: that bar then feels sluggish and unlike the rest. All bars share one motion.
- Put the lens at the rim: no middle zoom on thin tracks, a hard bend (2.2) for a 6 dp slider track. A switch track nearly fills the droplet, so there the middle is drawn smaller (zoom 0.62, bend 0.5); a hard bend floods it with colour.

## Assistant motion

- **Text that rolls in a pill**: widening starts at once, narrowing waits until the old letters have left, or they stick out past the pill. Keep the exit stagger short.
- **Screen-edge glow**: lights all four edges at once, never sweeping round. It flares wide on arrival (900 ms), swells with the voice and dims when answered.
- **Voice panel**: one shape throughout. It opens out of a point at the top centre, gathers into a droplet that stretches into a status pill, then opens again with the answer, and closes back into the point. Words in the pill are `titleLarge`, regular weight, in a box tall enough for descenders. Step by step: [energy.md](energy.md).

## Opening, dismissing and leaving overlays

| Overlay | Page behind darkens to | A tap outside | Back | Leaves by itself |
|---|---|---|---|---|
| `LiquidMenu` | 8% | closes | closes | no |
| `LiquidPopover` | 32% | closes | closes | no |
| `LiquidAlert` | 30% | does nothing: a decision is asked for | answers "no" | no |
| `LiquidActionSheet` | 30%, or 12% out of an anchor | closes | closes | no |
| `LiquidSheet` | 32% at medium | closes | the gesture draws it down by up to 12% as it goes, then closes; let go early and it springs back | no |
| `LiquidToast` | not at all | passes through to the page | | after 3.2 s, or when its action is tapped |
| `EnergyVoicePanel` | 42% (200 ms in, 300 ms out) | closes | closes | no |

The scrim follows the overlay's own progress. An overlay stays composed until it has finished leaving: keep the call in the tree and flip `visible`.

## Lists that move

- **Swipe row (`SwipeList`).** Corners follow the drag, not a threshold: the pulled row goes from 6 to 22 dp as it opens, so do the corners of the neighbours that face it, and a cancelled swipe takes them all back. A flick or a long drag does not stop at the open position: the row flies past the edge in 180 ms while the round buttons fade, then its height closes in 220 ms. Do the action only after that, so the list never jumps.
- **Context menu (`LiquidContextMenu`).** The card is drawn twice, in place and lifted in the overlay. The one in place is hidden only after the lifted copy has drawn a frame with a real size; hiding it on the press leaves one empty frame, which reads as a blink.
- **Reorder (`ReorderList`).** The held row follows the finger and the others slide out of its way; it settles into its slot on release.

## Small controls

| Control | Motion |
|---|---|
| Switch | thumb on `spring(0.72f, 420f)`, or under the finger while dragged; the track colour fades across |
| Slider | follows the finger; a tap or release springs (0.8 damping, 300) |
| Segmented track | pill on `spring(0.8f, 420f)`; while held it follows at stiffness 700 |
| `SelectMark` | on a change, dips to 0.8 and returns on `spring(0.45f, 500f)` |
| `PageDots` | the current dot widens from 7 to 18 dp |

## No haptics

The kit does not vibrate anywhere. If an app wants haptics, add them as a feature of its own and say so; do not describe them as part of the kit.

## Input bars and the labelled field

- **`SoftInputBar`, `ExpressiveInputBar`.** The send button takes no room until there is something to send: its slot widens from nothing while the button scales and fades in on the bouncy spring (0.64, 300), and it leaves faster. The body grows line by line, up to four, on a spring (0.75, 500), with the buttons staying at the bottom. The body gives under a held finger (`liquidTug`, 8 x 6 dp); the expressive send button can also be grabbed.
- **`LabeledField`.** On focus, or with a value, the label rides from inside the field up into the border on one spring (0.72, 500), shrinking to three quarters. The gap in the border opens from its middle only once the label is halfway. The border thickens from 1 to 2 dp and takes `primary`, or `error`; the suffix fades in with the label.

## A card that becomes the screen

The card grows to the window and the window shrinks back into it, with its title travelling to the page's large title. **The default is the title alone**: the header carries no icon, and the card's icon and description stay part of the card and fade with it. To send them to the header as well, see "With the icon and description". `motion/Zoom.kt` and `motion/PushStack.kt`.

```kotlin
@Composable
fun ServiceCard(navigator: Navigator, key: String, title: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    val id = "card/$key"   // one per card, even when two cards lead to the same screen
    ZoomSource(navigator, id, modifier) {
        SoftCard(onClick = { navigator.push(Route(key, from = id)) }) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                IconTile(icon, color, shape = CircleShape)
                Spacer(Modifier.height(16.dp))
                Text(
                    title, Modifier.zoomShared("title"),
                    // the header's weight, so nothing changes on the way
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, textMotion = TextMotion.Animated),
                    maxLines = 1
                )
            }
        }
    }
}

// GlassPage (usage.md) already holds the large title as a shared part and fades everything else.
@Composable
fun ServiceScreen(title: String, onBack: () -> Unit) = GlassPage(title, onBack) { Text("Details") }
```

| Part | How it moves |
|---|---|
| Window | the card's rect to the whole display, same squircle, corners 22 to 32 dp, square at rest |
| Colour | the card's surface to the page background, over most of the way, never a switch |
| Card's other words | the card's own picture, drawn still where the card is, only in the last fifth of the way home |
| Title | a straight line and a straight change of size between the card and where the page has it, large under the back button or small in the bar: it never passes its size or place and returns |
| Title at the card | turns into the card's own drawing of it between 45% and 85% of the way home |
| Open | `spring(1f, 340f)`, stopping at 0.001: no overshoot, or the words arrive, pass their place and return |
| Close | `spring(1f, 420f)`, stopping at 0.001: a finer stop crawls for pixels that show in small type |
| Back gesture | the screen is held at up to 86% and leans with the finger; released it flies to its card, cancelled it springs back |

Rules that keep it smooth:

- A screen opened this way has **nothing opaque outside `zoomContent()`**, or it covers the card's surface on the way back.
- A screen of your own keeps the shared parts outside its list and outside any `zoomContent()`. A layer that moves or resizes a shared part goes **before** `zoomShared` in the chain, or the part travels from the wrong place.
- A shared text is one line, the same words on both sides. Size and colour may differ.
- Each shared text has the **same weight** on the card and on the page, with `textMotion = TextMotion.Animated`. A weight that changes on the way lays the text out again mid-flight and it shivers.
- No separate curve, delay or spring for a shared part: it then moves on its own instead of with its card.
- The card is a `SoftCard` in its default colour and 22 dp squircle; change those two values in `PushStack.kt` for another card.
- A card scrolled out of the list by the time of closing has nowhere to return to: the screen shrinks to the middle and fades.

### With the icon and description

Only when the header really shows them. Name each part with `zoomShared` on **both** sides with the same name; nothing else changes.

```kotlin
@Composable
fun ServiceCardFull(navigator: Navigator, key: String, title: String, note: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    val id = "card/$key"
    ZoomSource(navigator, id, modifier) {
        SoftCard(onClick = { navigator.push(Route(key, from = id)) }) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                IconTile(icon, color, Modifier.zoomShared("icon"), shape = CircleShape)
                Spacer(Modifier.height(16.dp))
                Text(
                    title, Modifier.zoomShared("title"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, textMotion = TextMotion.Animated),
                    maxLines = 1
                )
                Text(
                    note, Modifier.zoomShared("note"),
                    style = MaterialTheme.typography.bodySmall.copy(textMotion = TextMotion.Animated),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
                )
            }
        }
    }
}

/** A header row of your own instead of the large title: back, then the same three parts, side by side. */
@Composable
fun ServiceHeaderFull(title: String, note: String, icon: ImageVector, color: Color, backdrop: GlassBackdrop, onBack: () -> Unit) {
    Row(
        Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop, Modifier.zoomContent(), onClick = onBack)
        IconTile(icon, color, Modifier.padding(start = 12.dp).zoomShared("icon"), shape = CircleShape)
        Column(Modifier.padding(start = 12.dp)) {
            Text(
                title, Modifier.zoomShared("title"),
                style = MaterialTheme.typography.titleLarge.copy(textMotion = TextMotion.Animated), maxLines = 1
            )
            Text(
                note, Modifier.zoomShared("note"),
                style = MaterialTheme.typography.bodyMedium.copy(textMotion = TextMotion.Animated),
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
            )
        }
    }
}
```

What it looks like:

| Part | Opening | Closing |
|---|---|---|
| Icon | from the card's corner up to its place beside the back button, same size all the way if both use `IconTile` | the same line back |
| Title and description | stay one under the other, travelling together, each scaling from its card size to its header size | the same, turning into the card's own drawing before they land |
| Back button and body | fade in | fade out first |

- The card stacks the icon over the words and the header sets them side by side, so half way the icon's corner brushes the first letters. It passes in a few frames; leave the straight lines alone. A curve to avoid it made the text look detached from the card, and it was removed. If it bothers, share the icon or the text, not both.
- Use the same `IconTile` shape and size on both sides.
- A description that wraps to two lines on the card, or is cut with an ellipsis, is **not** shared: it would be scaled by a width that means something else. Leave it in the card's picture and let the screen write its own.

