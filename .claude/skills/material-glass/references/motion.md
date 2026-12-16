# Motion

Surfaces (screens, sheets) move like iOS: springs that barely overshoot, following the finger. Controls answer a press like Material 3 Expressive, through `MaterialTheme.motionScheme`.

## Springs

| Kit spec | damping | stiffness | For |
|---|---|---|---|
| `Motion.push()` | 1.0 | 320 | screens |
| `Motion.sheet()` | 0.86 | 300 | sheets |

The press lens rises on `spring(0.6f, 380f)` and settles on `spring(1f, 700f)`.

Chosen by feel, not from an Apple document. In content, `spring(1f)` smooth, `spring(0.82f)` snappy, `spring(0.6f)` bouncy.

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

**Everything that can be held bounces with the finger.** `Modifier.liquidTug(vertical, maxX, maxY, grab)` goes first in the chain, around the control's own gesture: once held (150 ms) or dragged along itself, the whole body follows on a rubber band, the end it is pulled towards travelling further so it stretches, and springs home (damping 0.62, stiffness 500). The navigation bars (tab bar, rail, sidebar: 14 × 12 dp) bounce this way too, droplet and all. A bar over swipeable pages gives `position` only while the pages are dragged, and `selected` the pager's `targetPage`; after a tap the droplet then travels on its own spring, like every other bar. Controls with their own drag (segmented, slider: 8 × 6 dp; switch: 6 × 5) leave `grab` false; plain buttons, toolbars and `LensPress` pass `grab = true`. A lens that lifts while the body under it stays nailed down reads as broken, so a new holdable control gets this too. Read the pointer outside the layer it moves, or the motion feeds back.

## Popups grow out of their button

`GlassMorph` draws menus, anchored alerts and action sheets, and the toast. The rules that make the button and the card read as one body:

- **Handoff (first 0.12 of progress).** The glass holds the button's own shape there. The button reads progress while drawing and stops in the frame it passes 0.12; the glass starts at 0.85 of that and becomes solid over the next 0.16, under the button's drawing, so no frame is blank.
- **The button's drawing rides on the glass.** `menuAnchor` records the button into a `GraphicsLayer`; `GlassMorph` replays it stretched with the drop (one side never more than 1.15 times the other, or words look pulled), blurred and gone by 0.42. Replayed at its own size it shows as a second, smaller button inside the drop. The card's content fades in from 0.2.
- **A bare anchor** (a word or icon with no body): `MenuAnchor(bare = true)`. No glass below 0.22, or a capsule boxes the word in as it lands.
- **Shape.** All four edges move together, eased near the button. Corners stay fully round until 0.45, then square off.
- **Springs.** Open: damping 0.72, stiffness 320. Close: damping 1, stiffness 420.
- **Push, not bounce.** The button is shoved about 3 dp (150 dp/s into a damping 1, stiffness 260 spring): towards the card as it leaves, away from it when the card lands (progress 0.3). The glass starts from the pushed place. Never scale the button after the close has finished: it reads as a late, separate hop.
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

This replaces any older account of `GlassMorph` above. Open: the whole button, or the whole capsule it sits in, gathers into a round drop (about 0.46 of the card) part way to the card, hangs there a moment, swells past the card by about 4% and settles; spring damping 0.72, stiffness 210. Close: not a spring. It runs 400 ms at an even rate and reads its shape from tracks by millisecond (`Ends.falling`, `Ends.returning`): the card shrinks as a rounded card (0.68 at 100 ms, 0.42 at 130 ms, never a ball), the drop falls into the source, the source comes back narrow (from 145 ms) and widens to full by 390 ms, the dome sinks and is gone by 300 ms. The words are gone by 135 ms.

- The words are never squeezed: near their own size, clipped to the glass, soft and bent hard at the rim by `ContentLens` while the glass is small.
- A button of glass must hand over as the same glass. `menuAnchor` provides itself to the glass under it (a modifier local); that glass reports its tint and recipe and records its contents apart. The menu starts from those and turns into frosted glass on the way. Replaying the whole button on the drop doubles the glass and shows a second, brighter capsule.
- Put `menuAnchor` on the whole capsule, not on one icon in it.
- A source in the middle of the screen opens a centred card; one to a side opens from that side.
- Start the spring two frames after composing the overlay, or the slow first frames skip the drop.
- A round button is different (`Ends.flying`): no column. The drop glides straight at the button, diagonally for a corner one, shrinking until it is the button, about 1% past and back, and the icon rides on the drop from 140 ms to 260 ms instead of waiting in place. Traced from a corner menu; do not reuse the capsule path for it.
- Run the tracks as one monotone curve, not straight lines between keys (jerks at every key).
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
- Do not take the boing (overshoot, stretch) out of one bar to calm it: the user found that bar sluggish and unlike the rest. All bars share one motion.
- Put the lens at the rim: no middle zoom on thin tracks, a hard bend (2.2) for a 6 dp slider track. A switch track nearly fills the droplet, so there the middle is drawn smaller (zoom 0.62, bend 0.5); a hard bend floods it with colour.
