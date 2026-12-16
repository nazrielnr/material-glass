# Energy: the AI style

Light that says a machine is listening, thinking or answering, and then gets out of the way. The kit is in `energy/`. It follows Google's published AI visual language (design.google/library/google-ai-era-visual-identity, .../gemini-ai-visual-design); Google publishes no colour or motion tokens, so the values were read off its launch film by eye. No Google logos are used; do not add any.

Use it only where an assistant or a generative action is involved. It is content and controls, not glass: surfaces stay neutral and the light carries the meaning.

## Components

| Need | Use |
| --- | --- |
| Ask a question by typing | `EnergyPromptBar()` |
| Ask by voice, full exchange | `EnergyVoicePopup(visible, onDismiss)`, placed over the page, filling it |
| Dictate | `EnergyVoiceBar(recording, onToggle)` |
| Search part of a picture | `EnergyVisualSearch()` |
| An action the AI does | `EnergyButton(onClick, busy = ...) { }`; `EnergyGenerateDemo()` shows the busy form |
| Offer the assistant | `EnergyAiChip(label, onClick)` |
| Say what it is doing | `EnergyStatusPill(status)`, `EnergyDotsLoader()` |
| Long job | `EnergyTaskCard(title, progress, onStop)` |
| Mark something just made | `EnergyGlowCard { }` |
| Answer with its source | `EnergyAnswerCard(answer, source, from)` |
| Text arriving | `EnergyRevealText(text, style, color)` |
| Text replacing text | `EnergyRollText(text, style, color)` |
| Your own surface | `rememberEnergyPaint()`: `aurora`, `comet`, `rim` inside a `DrawScope`; time from `rememberSeconds()` |

## These are demos until you wire them

The motion is finished; the behaviour is simulated, and the strings are Indonesian and hard-coded. Before shipping, say so and replace:

- `EnergyPromptBar` "answers" after a fixed delay and takes no callback.
- `EnergyVoicePopup` uses no microphone; its question, statuses, answer and source are fixed in `EnergyVoice.kt`.
- `EnergyVoiceBar` draws `fakeVoice`; feed it real amplitude.
- `EnergyVisualSearch` draws its own picture and result.
- `EnergyAnswerCard` labels the source "Gmail".
- `EnergyTaskCard` and the buttons carry Indonesian labels.

## Motion rules

- **The light on a capsule never stops.** It laps the outline, quick round the caps and slower across the middle. Do not give it a resting pose.
- **It never just fades.** It writes itself in from the bottom edge, and leaves by its tail catching up with its head while both keep moving.
- **Both ends taper.** Zero slope at the tips, and a short stretch is faint all over. A bright stub reads as a clipped shadow.
- **Drive an endless rotation by adding up time.** `spin += dt * speed`, never `now * speed`: a changing speed multiplied by a large clock throws the light somewhere else, which looks like flicker when a button is tapped repeatedly.
- **Arriving text** comes letter by letter out of a blue blur. **Replaced text rolls**: every letter turns over, shared ones too, and the width glides in one movement.
- **Blur only what moves.** One value per letter drives its offset, blur and alpha. A separate edge blur that fades on its own timing appears and vanishes out of step with the text.
- **Put a gap inside the thing that expands** (padding within `AnimatedVisibility`), not in `Arrangement.spacedBy`, or the width jumps when the child is added or removed.
- **Status icons stay still.** The changing words are the motion.

## Limits

- The light is AGSL (Android 13+). Older versions get a plain outline or gradient; text and popup blur need Android 12+. The fallbacks have not been looked at on a device.
- `comet` draws up to 24 dp outside the capsule: give it that margin and no ancestor that clips.
- `EnergyRollText` is one line and lays out letter by letter, so it does not wrap, kern or suit joined scripts such as Arabic. Keep it to short labels.

## Checking motion

Record on a release build and look frame by frame: `adb shell screenrecord`, then extract frames with ffmpeg. Watch the arrival, the leaving, a press repeated quickly, and each text change in both directions.
