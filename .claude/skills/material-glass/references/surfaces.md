# Surfaces, buttons, icons and layout

The content layer uses Material 3 components and colours but not their default look. Stock cards, tonal fills and shadows read as "basic Material". Use these instead (`assets/kit/ui/`).

## Surfaces
- Every card, row, field, chip and menu has a 1 dp line: `softBorder()` (outlineVariant at 0.6). No drop shadows.
- Light theme: anything with a fill of its own needs that line too, or it has no edge on a white card: segmented and switch tracks, calendar day cells, the wheel band, pale buttons in alerts, status pills, speech bubbles and films on glass (`energyFilm` draws `outlineVariant` there).
- Corners are squircles: `SmoothShape(radius)`. Cards and grouped blocks 22 dp, fields, menus and FABs 18 dp, icon tiles 13 dp, sheets and dialogs 28 dp. Pills and circles stay round.
- Lists are grouped blocks, not separate cards: `GroupedList` with `ListRow(first, last)`. Rows sit 2 dp apart, 22 dp outside, 6 dp where they meet.
- Card colour differs from the page: white on slate (light), `#1E2023` on `#121316` (dark). A card inside a card uses `surfaceContainerHigh`.

## Buttons
- `SoftButton(onClick, style = Primary | Tonal | Neutral | Outline)`: bordered pill that morphs to a rounded rectangle while pressed. Primary and Tonal have a light rim; one Primary per section.
- `SoftIconButton(icon, description, style = ...)`: 48 dp bordered circle.
- FABs: `SmoothShape`, `Modifier.border(softBorder(), shape)`, `elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)`. A shadow also leaves a visible cut where it passes under a progressive blur.
- Toggle, segmented, split and chip composables take `border = softBorder()`.

## Icons
- A row or tile leads with `IconTile(icon, color)`: the icon on a 16% wash of its own colour. Squircle in rows, circle in tiles.
- One colour per category, kept everywhere that category appears.
- Tab bar: outlined icon at rest, filled when selected, label below.
- A row that opens something ends with a chevron; a row with a value ends with the value, right aligned.

## Layout
- Page margin 20 dp. Between sections 24 dp, header to block 8 dp.
- The section name sits outside the card (`SectionHeader`), with a count or total at the far end.
- Home screen: large title and one glass button on top; two tiles for the most used places, then a grouped list for the rest.
- Bottom chrome: a glass capsule for places and, apart from it, a squircle glass button for the one action.
- Typeface Plus Jakarta Sans; titles SemiBold or Bold.
