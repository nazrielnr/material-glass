# Energy: the AI style

Light that says a machine is listening, thinking or answering, and then gets out of the way. The kit is in `energy/`. It follows Google's published AI visual language (design.google/library/google-ai-era-visual-identity, .../gemini-ai-visual-design); Google publishes no colour or motion tokens, so the values were read off its launch film by eye. No Google logos are used; do not add any.

Use it only where an assistant or a generative action is involved. Its controls and cards are liquid glass with a lens, the same as the other glass buttons; the light carries the meaning and lives **on the edge**, never as a wash across the body.

## Components

| Need | Use |
| --- | --- |
| Ask a question by typing | `EnergyPromptBar()` |
| Ask by voice, full exchange | `EnergyVoicePopup(visible, anchor, onDismiss)` |
| Voice panel from the top, with a lens of water under it | `EnergyVoicePanel(visible, onDismiss)` |
| Dictate | `EnergyVoiceBar(recording, onToggle)` |
| Search part of a picture | `EnergyVisualSearch()` |
| An action the AI does | `EnergyButton(onClick, busy = ...) { }`; `EnergyGenerateDemo()` shows the busy form |
| Offer the assistant | `EnergyAiChip(label, onClick)` |
| Say what it is doing | `EnergyStatusPill(status)`, `EnergyDotsLoader()` |
| Mark something just made | `EnergyGlowCard { }` |
| Light round the edge of a listening surface of your own | `EnergyListeningGlow(state, modifier)`, `state` a `VoiceState` |
| Answer with its source | `EnergyAnswerCard(answer, source, from)` |
| Text arriving | `EnergyRevealText(text, style, color)` |
| Text replacing text | `EnergyRollText(text, style, color)` |
| Your own surface | `rememberEnergyPaint()`: `aurora`, `comet`, `rim` inside a `DrawScope`; time from `rememberSeconds()` |

## Glass under the light

`energy/EnergyGlass.kt` holds it. Each piece records its own light on a layer (`energyUnder`) and lays glass over it (`energyGlass`), so the glass can bend the light.

- **Give it something to see.** On a plain page the glass is nearly invisible. Put it over a picture or wallpaper, record that with `glassBackdrop`, and provide it: `CompositionLocalProvider(LocalEnergyBackdrop provides backdrop) { ... }`.
- **Comets melt into the pill.** The prompt bar, chip and voice bar use thinner glass (`MeltBase`, `meltStyle()`) and draw the comet a second time inside the capsule (`MeltPower`, `MeltSpread`). Glass alone hides almost all of it.
- **Buttons carry a tail of light.** `EnergyButton` draws its `rim` on top of the glass, 10 dp deep: wide and soft along the lower edge, thin elsewhere. Cards use 3 dp.
- **Bend less on dark themes** (`energyStyle()`). At full strength the lens draws what lies behind a small capsule as two more capsules inside it.
- **No shade over a scene.** `glassBed` paints nothing when there is a backdrop; its shade would show as a second outline.
- **No glass on glass.** Small controls sitting on glass use `energyFilm`.

## The voice pop-up

`EnergyVoicePopup(visible, anchor, onDismiss)`. It needs an `OverlayHost` above it. `anchor` is a `MenuAnchor`: `val anchor = remember { MenuAnchor() }`, then `Modifier.menuAnchor(anchor)` on the button that opens it. The sheet is a `LiquidPopover`: the same colour as the bottom sheet (`surfaceContainerLow`), floating at the foot, grown out of the button and poured back into it as one body. Do not hide the button or scale the page yourself.

While it is up, `EnergyScreenGlow` lights all four edges of the screen at once, following the phone's rounded corners; it flares on arrival, swells with the voice and dims once answered.

## The voice panel

`EnergyVoicePanel(visible, onDismiss)` comes down from the top, gathers into a drop with a status pill while it thinks, and opens again with the answer. Its lower edge is `VoiceGlassWave`, a real lens: it bends the page behind, so keep words and buttons clear above it. Saving asks first, in a `LiquidSheet`. Its glass buffers are expensive to resize; keep the height in steps, never per frame.

## Choreography

What each piece does in time. The waits between stages stand in for real work: drive the stages from real events and keep the movements.

### Voice panel

| Stage | What moves |
|---|---|
| Opening | out of a point at the top centre (300 ms) while the droplet opens into the panel (`spring(1f, 420f)`); words appear only once it is nearly open |
| Listening | the words arrive one by one; the water below swells with the voice (`spring(1f, 200f)`) and its wave loops every 2.4 s |
| Thinking | the panel gathers into a droplet (`spring(0.86f, 340f)`), its words drawn up into it; 140 ms later a loading shape pops into the drop (`spring(0.55f, 260f)`) |
| A status | the drop stretches sideways into a pill (`spring(0.85f, 380f)`), as wide as the words (`spring(0.9f, 600f)`); a new status slides up as the old one leaves upwards |
| Answer | the pill draws in and the droplet opens again (`spring(0.9f, 560f)`); the answer arrives word by word, 70 ms apart, then its bars grow |
| Something to save | the pill draws in; 500 ms later the loading shape shrinks away (200 ms), a tick is drawn (230 ms), it holds 240 ms, the drop flies off the top (220 ms, accelerating), and only then the confirm sheet rises |
| Closing | the pill draws in, everything shrinks back into the point at the top centre (340 ms) and fades over the last part; the overlay stays 440 ms |

The words change place with the stage (`spring(1f, 520f)`), one scene fades and blurs into the next, and the height follows (`EnergySpring.snappy()`).

### Voice pop-up

Greeting, hearing (word by word), reviewing, searching, answer. Each new scene fades in after 90 ms, grows from 0.86 with a bounce and rises an eighth of its height; the old one fades in 200 ms and shrinks to 0.92. The sheet's height follows on `snappy()`; never jump it. Reviewing and searching are one scene whose status line changes. The screen glow flares on arrival (900 ms) and loses 45% once answered.

### The rest

- **Prompt bar.** On focus a line of light writes itself in (1.1 s) and laps the bar, faster while thinking; it leaves in 1.1 s with its tail catching its head. The send button takes no room until there is text, then grows in with a bounce, turning from -90°.
- **`EnergyButton`.** Pressed, it grows 5% and gathers its light; `busy` eases in over 600 ms and keeps the light circling. In `EnergyGenerateDemo` the loading shape pops in from 0.3 while the button widens for it, and leaves the same way.
- **Status pill.** The new line rolls over the old one; the icon stays still.
- **Dots loader.** Seven dots stream down, slow and close at the top, quick at the bottom; each grows, stretches into a bar near the end and fades. One pass takes about 2.4 s.
- **Changing icons** (`EnergyGlass.kt`). The old one shrinks out of focus as the new one comes, scaling from 0.4 with a bounce.
- **Visual search.** A tap draws a ring round the subject (1 s), the ring squares off into four corners (`spring(0.7f, 180f)`), and 1.2 s later the result is named.
- **Voice bar.** On recording, one sweep of light blooms on the left, runs over the top and leaves on the right (1.6 s); stopping part way lets it finish. The halo then swells with the voice.

## These are demos until you wire them

The motion is finished; the behaviour is simulated, and the strings are Indonesian and hard-coded. Before shipping, say so and replace:

- `EnergyPromptBar` "answers" after a fixed delay and takes no callback.
- `EnergyVoicePopup` and `EnergyVoicePanel` use no microphone and save nothing; questions, statuses, answers and sources are fixed in `EnergyVoice.kt` and `EnergyVoicePanel.kt`.
- `EnergyVoiceBar` draws `fakeVoice`; feed it real amplitude.
- `EnergyVisualSearch` draws its own picture and result.
- `EnergyAnswerCard` labels the source "Gmail".
- The buttons carry Indonesian labels.

## Motion rules

- **The light on a capsule never stops.** It laps the outline, quick round the caps and slower across the middle. Do not give it a resting pose.
- **It never just fades.** It writes itself in from the bottom edge, and leaves by its tail catching up with its head while both keep moving.
- **Both ends taper.** Zero slope at the tips, and a short stretch is faint all over. A bright stub reads as a clipped shadow.
- **Drive an endless rotation by adding up time.** `spin += dt * speed`, never `now * speed`: a changing speed multiplied by a large clock throws the light somewhere else, which looks like flicker when a button is tapped repeatedly.
- **Arriving text** comes letter by letter out of a blue blur. **Replaced text rolls**: every letter turns over, shared ones too, and the width glides in one movement. At each place the old letter is gone before the new one shows, or the two lines smear over each other on a dark ground.
- **Blur only what moves.** One value per letter drives its offset, blur and alpha. A separate edge blur that fades on its own timing appears and vanishes out of step with the text.
- **Put a gap inside the thing that expands** (padding within `AnimatedVisibility`), not in `Arrangement.spacedBy`, or the width jumps when the child is added or removed.
- **Status icons stay still.** The changing words are the motion.

## Limits

- The light is AGSL (Android 13+). Older versions get a plain outline or gradient; text and popup blur need Android 12+. The fallbacks have not been looked at on a device.
- `comet` draws up to 24 dp outside the capsule: give it that margin and no ancestor that clips.
- `EnergyRollText` is one line and lays out letter by letter, so it does not wrap, kern or suit joined scripts such as Arabic. Keep it to short labels.

## Checking motion

Record on a release build and look frame by frame: `adb shell screenrecord`, then extract frames with ffmpeg. Watch the arrival, the leaving, a press repeated quickly, and each text change in both directions.

## One voice pop-up, several buttons

The pop-up grows out of one anchor and closes back into it. With more than one button that opens it, give each its own `MenuAnchor` and remember which one asked.

```kotlin
@Composable
fun TwoOpeners() {
    var voice by remember { mutableStateOf(false) }
    val fromButton = remember { MenuAnchor() }
    val fromChip = remember { MenuAnchor() }
    var opener by remember { mutableStateOf(fromButton) }
    EnergyButton({ opener = fromButton; voice = true }, Modifier.menuAnchor(fromButton)) { Text("Ask") }
    EnergyAiChip("AI mode", { opener = fromChip; voice = true }, Modifier.menuAnchor(fromChip))
    EnergyVoicePopup(voice, opener, { voice = false })
}
```
