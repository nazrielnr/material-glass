---
name: material-glass
description: Design and build Android UI in Jetpack Compose with Material 3 components in Apple-style Liquid Glass forms, with screens and words that do not look generated. Use when creating, restyling or reviewing Compose screens, cards, lists, buttons, text fields, chat input bars, navigation bars, sheets or transitions, swipe actions, context menus, pickers, charts, photo viewers, search or tablet layouts, when writing app copy or removing AI slop from it, or when the request mentions liquid glass, lens or refraction, AGSL shaders, progressive blur, Material You, iOS-like motion, predictive back, or AI and assistant UI (glowing prompt bar, voice pop-up, liquid voice panel, screen-edge glow).
license: Apache-2.0
compatibility: Jetpack Compose with material3 1.5.0 (compileSdk 37.2, AGP 9.5, Gradle 9.9). Liquid glass and progressive blur shaders need Android 13 (API 33); older versions get translucent fills.
metadata:
  version: "2.6"
---

# Material Glass

**Theme, component set and touch interaction come from Material 3. Surface material, layout and screen transitions come from Apple.** Keep every basic Material component a screen needs and give it its Apple form ([references/components.md](references/components.md)); colours and type always come from `MaterialTheme`, including Material You. Keep Material 3 Expressive interaction: the press morph from pill to rounded rectangle with its bounce, button groups, toggle buttons, the morphing loading indicator and wavy progress. Glass controls morph the same way (`pressCorner`). Holding a switch, slider, segmented button, tab bar, stepper key or calendar day lifts a glass lens off it ("Press lens" in components.md).

## Non-negotiable: no AI slop

These hold for every screen and every string, asked for or not. The full standard is [references/ui-quality.md](references/ui-quality.md); read it before drawing, and [references/writing.md](references/writing.md) before writing.

1. Know the one thing the person sees first and the one primary action. Cut what serves neither.
2. No landing-page hero inside an app, no purple gradients or glow for decoration, no glass on every card, no row of identical icon cards, no emoji as icons.
3. Believable content, including long values. Loading, empty and error states exist.
4. Targets 48 dp, contrast 4.5:1 in both themes, large text works, colour is never the only signal.
5. Motion shows where something came from and can be interrupted.
6. Buttons say what happens, errors say how to fix it, no slogans, filler or "Oops".
7. Look at screenshots before calling it done, and report what was not checked.

## The layer rule

| Layer | What goes there | Material |
|---|---|---|
| Content | cards, lists, fields, buttons in the page, chips, switches, sliders, pickers | solid, Material colours, bordered squircles and capsules; glass only as the press lens while held |
| Scroll edge | strip under the top bar and above the bottom edge | progressive blur plus thin tint |
| Functional (floating) | tab bar, back and toolbar buttons, one primary floating action, rails and sidebars, menus, alerts, action sheets, banners, sheets at medium height | Liquid Glass |

- On a light theme everything filled has a 1 dp line, or it melts into the white card under it.
- Solid is not stock Material: surfaces take a 1 dp line and squircle corners, lists are grouped blocks, no shadows ([references/surfaces.md](references/surfaces.md)).
- Never put glass on cards, list rows or anything that scrolls with the content.
- Never stack glass on glass. Text or icons on a glass body are plain, not a second body.
- Use glass sparingly: a screen with many glass bodies loses its hierarchy and costs GPU time.
- Colour at most one glass body per screen (the primary action). The rest stay clear.

## Screen skeleton

Order matters: glass samples what was recorded before it, and must not be inside it.

```kotlin
val backdrop = rememberGlassBackdrop()
val background = MaterialTheme.colorScheme.background
val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
Box(Modifier.fillMaxSize()) {
    // 1. Content: records the backdrop. Padding at each end is at least the blur height there.
    LazyColumn(Modifier.fillMaxSize().glassBackdrop(backdrop, background), contentPadding = ...) { }
    // 2. Scroll edges. Include the system bar in the height, or content shows raw behind the clock.
    ProgressiveBlurEdge(backdrop, background, Modifier.fillMaxWidth().height(statusBar + 80.dp))
    ProgressiveBlurEdge(backdrop, background,
        Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(navigationBar + 48.dp), fromTop = false)
    // 3. Floating glass, siblings of the content.
    GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", backdrop,
        Modifier.statusBarsPadding().padding(16.dp), onClick = onBack)
}
```

**Places behind a tab bar share one bar.** The skeleton above is one page. An app with several places keeps the bar, the rail or the sidebar *above* the switch between them, never inside a place: a bar that is rebuilt with the page starts with its droplet already at the new place, so a tap jumps instead of travelling, and a droplet lifted by a hold vanishes instead of settling down. Write it as in "One bar for all places" ([references/components.md](references/components.md)).

## Workflow

0. A new app, or a second screen: follow [references/architecture.md](references/architecture.md) for the activity, the model, navigation and where each glass layer goes. Its "Mistakes a generated app made" table is the first thing to check in a review.
1. Sort every element of the screen into the three layers above.
2. Copy the kit into the project: `python scripts/install-kit.py <java-source-root> <base.package>` (run from this skill's folder). It writes `glass/`, `motion/`, `theme/`, `ui/`, `energy/` and the font in `res/font/`.
3. Set the manifest flag `android:enableOnBackInvokedCallback="true"` and call `enableEdgeToEdge()`.
4. Wrap the app in `MaterialGlassTheme`, build content from the kit and Material 3, add glass last. Menus, alerts and banners need an `OverlayHost` on the screen ([references/components.md](references/components.md)).
5. Check the list below on a device or emulator, in light and dark.

## Which reference to read

- Activity, model, navigation, page scaffold, back, keyboard: [references/architecture.md](references/architecture.md)
- What goes on a screen, states, review, what looks generated: [references/ui-quality.md](references/ui-quality.md)
- App copy and prose without slop: [references/writing.md](references/writing.md)
- Cards, lists, buttons, icons, spacing: [references/surfaces.md](references/surfaces.md)
- Glass, lens, refraction, merging, AGSL: [references/liquid-glass.md](references/liquid-glass.md)
- Blur under bars: [references/progressive-blur.md](references/progressive-blur.md)
- Springs, push, modal, sheet, predictive back, touch response: [references/motion.md](references/motion.md)
- Each Material component and its Apple form: [references/components.md](references/components.md)
- Tablets, split screen, rail and two panes: [references/tablet.md](references/tablet.md)
- One call of every component, the page scaffolds and the appearance setup: [references/usage.md](references/usage.md)
- Ready code for compositions (bar with mini player or action, folding bar, morphing controls, floating status, photo viewer, search screen): [references/recipes.md](references/recipes.md)
- AI and assistant screens (prompt bar, voice, glow, rolling text): [references/energy.md](references/energy.md)
- Versions and build setup: [references/setup.md](references/setup.md)

## Check before calling it done

- Text on every glass body is readable over the busiest content that can pass under it, in both themes. If not, raise blur or tint; do not add shadows behind the text.
- At rest, at the very top and the very bottom of the scroll, nothing is blurred or hidden under a bar.
- Scrolled, there is no hard line at the edge of a blur.
- The status bar strip is covered by the scroll edge.
- Touch targets are at least 48 dp; icon-only controls have a content description.
- Places of a bottom bar are a `HorizontalPager`: swipe the screen, then hold the bar and drag; the screen follows both ([architecture.md](references/architecture.md), "Places").
- A card that opens a screen grows into it (`ZoomSource`), and back closes it into the card; check the title mid-way and at the landing.
- A pushed or modal page has its title large under the back button, going up into the bar on scroll (`GlassPage`, [usage.md](references/usage.md)): scroll slowly, the title never touches the button and never rests half way.
- On a window 600 dp or wider: the bar is a rail, pages are not stretched, and from 840 dp a list and its page stand side by side ([tablet.md](references/tablet.md)).
- A drag or hold gesture has a plain tap or accessibility-action equivalent.
- Back (button and gesture) reverses exactly the transition that opened the screen. Open a page from a place that is not the first and press back: the page closes, the place stays. A `BackHandler` under a pushed page is `enabled = isTop && ...`.
- A screen with a text field was tried with the keyboard up.
- Screenshots were looked at. A successful build proves nothing about glass.
- Every press lens was recorded while rising and settling and looked at frame by frame: no doubled icon or label, no frame where the ink vanishes into its ground, no leftover shade. `adb shell settings put global animator_duration_scale 4` with `screenrecord` makes this visible; delete the setting afterwards.
- Between places, the bar is the same instance: a tap makes the droplet travel and bounce, and a hold released on another place settles down into it. If either jumps, the bar is inside the page.
- Loading, empty and error states exist, and the screen was looked at with long names and large text.
- No string is stock ("Submit", "Oops!", a slogan as a title).
- A home screen shows what is going on now within the first half of the screen ([references/surfaces.md](references/surfaces.md)).
- A closing popup is one body all the way into its button: no second drop, column or leftover shape.
- The last frames of every transition were looked at: nothing jumps as it lands (see motion.md).
- Smoothness is judged on a release build.

## Not covered by the kit

Say so when it matters instead of implying it works: no reduce-motion or reduce-transparency switch, no nested scrolling inside `LiquidSheet`, tablet layouts stop at the rail and two panes of [references/tablet.md](references/tablet.md) (portrait was not checked on a device), `SwipeList` and `ReorderList` compose every row so they suit short lists. The layout of `LiquidSheet` assumes short content.
