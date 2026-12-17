# The UI standard

Every screen built with this skill meets this page. It is complete on its own: no other design skill is needed. Where a general habit (especially a web one) disagrees with the glass, type, springs and touch response of this skill, this skill wins.

## 1. Before drawing

Answer each in one line and keep the answers in view:

1. Who opens this screen, and what did they come to do?
2. What do they see first?
3. What is the one primary action? It gets the one tinted body.
4. What can be removed? Remove it before styling the rest.
5. What tone is the product (calm, playful, dense, editorial)? Colour, corner, motion and copy follow it.
6. What is the one thing someone remembers about it? Do that one well instead of decorating everything.

Restraint and boldness both work when chosen on purpose. Take the accent from the product's subject, let one colour dominate and keep the second rare.

## 2. AI slop: never ship these

| Sign of a generated screen | Do instead |
|---|---|
| Landing-page hero inside an app: slogan, paragraph, selling-point chips | What is live now ([surfaces.md](surfaces.md), "Home") |
| Purple-to-blue gradients, gradient headlines, glow on everything | One product colour on neutral surfaces; glow only where an AI is working ([energy.md](energy.md)) |
| Glass on every card | Glass for the floating layer only (SKILL.md, "The layer rule") |
| Every section the same card with icon, title and grey line | Shape follows content: tiles for places, grouped rows for lists, one large figure for the number that matters |
| Three equal feature boxes | Size by importance |
| Card inside card inside card | One level; separate with space and a section header |
| Emoji as icons; outlined and filled mixed at random | One icon family; filled only for the selected place |
| Everything centred | Start-aligned; centre only a lone message or a number |
| "Lorem", "User", "Item 1", round numbers | Believable names, amounts, dates, and some long ones |
| Unnamed progress dashes, unlabelled charts | Named steps, units and totals |
| Decoration that means nothing: blobs, random sparkles, badges saying "New" | Nothing |
| Every element animating in | Motion on the one or two things that changed |

## 3. Hierarchy, space, shape

- Three or four text roles carry a screen: large title, body, a quiet label, and one large figure when a number matters. Use Material type roles, not sizes invented per place.
- Rank by size, weight and space. Colour alone ranks nothing.
- Weights: titles SemiBold or Bold, body Regular, labels Medium.
- Space in steps of 4 dp: 8 dp or less inside a group, 24 dp between sections, 20 dp page margin. Closeness is what says "these belong together".
- Nested corners are concentric: outer radius = inner radius + padding. Past 24 dp of padding, treat them as separate.
- Depth comes from the 1 dp line and the surface colour, and from glass above content. No drop shadows.
- Align by eye: a play triangle or arrow in a circle may need 1 or 2 dp. A button with a trailing icon takes 2 dp less padding on the icon side.
- Pictures get a 1 dp outline of black 10% (light) or white 10% (dark), never a tinted grey, and a reserved size so nothing jumps when they arrive.
- Colours come from the theme's roles (`primary`, `surface`, `onSurfaceVariant`, `error`), not hex values in screens. Design light and dark together.

## 4. Text on screen

- Figures that change or stack use tabular numbers:

```kotlin
@Composable
fun Amount(text: String) = Text(text, style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"))
```

- Dates, times, numbers and money are formatted for the locale (`java.time`, `NumberFormat`), never assembled by hand.
- Text follows the system font size. Test at 1.3x: rows grow, nothing clips.
- Every text in a `Row` can shrink: `Modifier.weight(1f)`, `maxLines`, `TextOverflow.Ellipsis`. Try an empty, a typical and a very long value.
- Strings live in string resources; brand names are marked `translatable="false"`.
- Words follow [writing.md](writing.md).

## 5. States

| State | Show |
|---|---|
| Loading | Keep the layout; `LoadingIndicator` where content will be. Nothing for waits under 300 ms |
| Empty | What will appear here, and the action that fills it |
| Error | What failed and how to recover, with retry. Keep what was typed. Say when a request timed out |
| Partial or offline | What arrived, and what is missing |
| Success | Brief and in place: a tick, a `LiquidToast` |
| Full | Long names, large amounts, hundreds of rows in a lazy list |

## 6. Touch and interaction

- Targets 48 dp, 8 dp apart, clear of system bars, cutouts and the gesture area (`WindowInsets`). Targets never overlap.
- Every press answers within 100 ms (the kit's light and swell). Pressed and selected look clearly stronger than rest.
- Every gesture has a visible control that does the same. Do not take over system gestures.
- Slow work disables its button and shows progress on it (`EnergyButton(busy = true)` for AI work).
- A destructive action is red, set apart from the primary one, and either asks first (`LiquidAlert`) or offers "Undo" (`LiquidToast`). Ask before closing over unsaved input.

## 7. Motion

- Motion shows cause and effect: a menu comes from its button, a pushed screen from the side, a sheet from below, and each goes back the way it came.
- Use the kit's springs ([motion.md](motion.md)). No linear movement, no new durations per screen.
- Anything moving can be interrupted by a tap, and touch is never blocked while it moves.
- Animate transforms and alpha in `graphicsLayer`, not size or padding per frame.
- One or two things move at once. A list does not stagger in every time it is opened.
- Endless light or waves only while something is happening.
- Compose's springs follow the system animation scale; loops written with `withFrameNanos` (the Energy light, the water) do not. In those, hold still when the scale is 0.

## 8. Forms

- A visible name on every field; a placeholder is an example, not a name.
- The right keyboard type, IME action and autofill hint. Never block paste. Passwords can be shown.
- Check when the person leaves the field, not on each key. The error sits under its group and says how to fix it; after a failed submit, focus the first wrong field.
- One primary button at the end, enabled until the request starts. Label and check box are one target.
- Long forms keep a draft. Complex options appear when needed.

## 9. Navigation

- Three to five places in the bar, each with icon and label; one bar for all of them ([components.md](components.md)). Rail or sidebar on wide screens. Do not mix bar and drawer at one level.
- Back is predictable and restores scroll, filters and typed text. State survives rotation and process death (`rememberSaveable`).
- Modals are for self-contained tasks, not for moving through the app, and always show how to close.
- Delete and sign out sit apart from ordinary rows. Badges are rare and clear once seen.

## 10. Numbers and charts

- Pick the form by the question: trend is a line, comparison is bars, one value is a large figure. No pie past five parts.
- Label axes, units and values; never colour alone; give a sentence that states the finding for TalkBack.
- Empty and loading charts say so instead of showing an empty frame.

## 11. Access

- Contrast 4.5:1 for text (3:1 large text and graphics), measured on glass over the busiest content, both themes.
- Colour is never the only signal: add a word or icon.
- Icon-only buttons have a `contentDescription`; decorative icons have `null`. Use real Material roles before custom semantics. Toasts and late errors are announced politely (`liveRegion`) without taking focus.
- Status and navigation bar icons follow the app's theme.

## 12. Review before done

Take screenshots, light and dark, at large text, with long content. Then ask:

1. Where does the eye land first, and is that the answer to question 2?
2. What can still be removed?
3. Which row of section 2 does it come closest to? Fix it.
4. With the logo covered, could this be any app? If so, the content and colour are not yet this product's.
5. Loading, empty and error: seen on screen?
6. Then the checklist in SKILL.md.

Report what was checked and what was not.
