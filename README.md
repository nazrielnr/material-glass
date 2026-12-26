# Material Glass

**Material 3 components in Apple-style Liquid Glass, for Jetpack Compose.** An [Agent Skill](https://agentskills.io/specification) that teaches your coding agent to build them, plus the app that shows every one.

[![skills.sh](https://skills.sh/b/nazrielnr/material-glass)](https://skills.sh/nazrielnr/material-glass)
[![CI](https://github.com/nazrielnr/material-glass/actions/workflows/ci.yml/badge.svg)](https://github.com/nazrielnr/material-glass/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

| Glass tab bar and lens | Screen transitions | Sheets and dialogs |
|:---:|:---:|:---:|
| <img src="docs/media/glass.webp" width="260" alt="A glass lens lifts off the tab bar and is dragged between tabs, then a lens refracts a striped picture"> | <img src="docs/media/transitions.webp" width="260" alt="The app opens, a card grows into a page, screens push and pop, and a modal rises from the bottom"> | <img src="docs/media/sheets.webp" width="260" alt="A glass bottom sheet is dragged to full height and back, followed by an alert dialog and an action sheet"> |

| Shapes that merge and split | Swipe and long press | Liquid voice panel |
|:---:|:---:|:---:|
| <img src="docs/media/morph.webp" width="260" alt="Glass buttons split into three and join again, and a menu folds into an icon capsule"> | <img src="docs/media/lists.webp" width="260" alt="A row is swiped to show its actions, and a long press opens a context menu"> | <img src="docs/media/voice.webp" width="260" alt="A voice panel pours down as liquid glass, gathers into a drop while thinking, then answers"> |

<sub>Recorded from the showcase app on an Android emulator. The status bar is drawn over the recording; the assistant's voice and answers are simulated.</sub>

## Install

```bash
npx skills add nazrielnr/material-glass
```

In Claude Code you can also install it as a plugin:

```text
/plugin marketplace add nazrielnr/material-glass
/plugin install material-glass@nazrielnr
```

Then ask your agent, for example:

> Use material-glass to build the home screen.

To install by hand, copy `.claude/skills/material-glass/` to `~/.claude/skills/` (all projects) or `<project>/.claude/skills/` (one project).

## What is in it

The theme, component set and touch feedback come from Material 3. Surface material, layout and screen transitions come from Apple.

- **Glass surfaces:** tab bar, rail, sidebar, toolbar, FAB, sheets, alerts, menus, context menus, toasts, search field.
- **Glass that moves:** a press lens on switches, sliders and tabs, shapes that merge and split, progressive blur.
- **Everyday components:** cards, grouped lists, swipe actions, reorderable lists, pickers, calendars, OTP field, charts, empty states, skeletons.
- **Motion:** iOS-style push with predictive back, modal stack, card-to-page zoom, spring presets.
- **AI interface pieces:** prompt bar, voice pop-up, liquid voice panel, screen-edge glow.
- **Writing and UI standard:** rules that keep screens and copy from looking generated.

Colours and type always come from `MaterialTheme`, so Material You works.

## Requirements

| | |
|---|---|
| UI toolkit | Jetpack Compose, `material3` 1.5.0 |
| Build | compileSdk 37.2, AGP 9.5, Gradle 9.9 |
| Glass and progressive blur | Android 13 (API 33) or newer. Older versions get translucent fills. |
| Showcase app `minSdk` | 26 |

## Run the showcase app

Download the APK from the [latest release](https://github.com/nazrielnr/material-glass/releases/latest), or build it yourself:

```bash
git clone https://github.com/nazrielnr/material-glass.git
cd material-glass
./gradlew installRelease
```

Judge motion on the release build; Compose debug builds stutter. A local release build is signed with the debug key; the published APKs are signed with the project's own key. Remove a self-built copy before installing a published one.

## Layout

| Path | Contents |
|---|---|
| [`.claude/skills/material-glass/`](.claude/skills/material-glass) | The skill. Start at `SKILL.md`. |
| `.claude/skills/material-glass/assets/kit/` | Kotlin kit the skill copies into your project |
| `.claude/skills/material-glass/references/` | Guides for components, motion, glass, tablets and writing |
| `app/` | Showcase app |

The kit is a copy of the app's `glass/`, `motion/`, `theme/`, `ui/`, `energy/` and `res/font/`. When you change the app, copy the change into the kit.

## License

Code is under the [Apache License 2.0](LICENSE).

The bundled Plus Jakarta Sans font is under the [SIL Open Font License 1.1](licenses/PlusJakartaSans-OFL.txt). Sources for the writing and UI rules are listed in [CREDITS.md](.claude/skills/material-glass/CREDITS.md).

This is an independent project, not affiliated with Google or Apple.
