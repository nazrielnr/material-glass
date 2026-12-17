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
