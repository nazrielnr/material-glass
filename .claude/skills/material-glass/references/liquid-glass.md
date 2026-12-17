# Liquid glass

## What Apple says it is
From the Human Interface Guidelines, "Materials" (read December 2026): Liquid Glass is a distinct functional layer for controls and navigation that floats above content; do not use it in the content layer (sliders and toggles may take it on only while activated); use it sparingly. Two variants: *regular* blurs and adjusts luminosity so text stays legible (use it for bars, sheets, anything with text); *clear* is highly translucent and only for visually rich backgrounds such as photos and video, with a 35% black dimming layer when that background is bright.

## How Android does it
There is no backdrop filter. The kit (`assets/kit/glass/LiquidGlass.kt`) does this:

1. `Modifier.glassBackdrop` records the content into a `GraphicsLayer` (`layer.record { drawContent() }`).
2. Each glass body records, into its own layer, that backdrop shifted to the body's position.
3. The layer gets a `RenderEffect` chain: blur first, then an AGSL `RuntimeShader` bound to the `content` uniform.

`createChainEffect(outer, inner)`: inner runs first, so the blur is the second argument.

## The optics, in shader order
- **Shape**: a signed distance field of rounded boxes. Bodies are combined with a smooth union, so bodies closer than `merge` pixels grow a neck and flow together.
- **Normal**: the gradient of that field, only within `bevel` of the edge.
- **Refraction (lens)**: the rim is a quarter circle in section, `bend = -n * (1 - sqrt(1 - edge^2)) * strength`. Flat middle, steep edge. This curve is what reads as glass; a linear bend reads as distortion.
- **Dispersion**: red, green and blue sample at slightly different bends.
- **Zoom**: sample at `centre + (xy - centre) / zoom` for a magnifying lens.
- **Vibrancy**: saturation about 1.35, so colour survives the blur.
- **Tint**, then **specular rim** brightest towards the top left and opposite, then on light themes a fine slate hairline, because a white edge vanishes on white.
- Output is premultiplied alpha; pixels outside the field are fully transparent.

## Recipes (`GlassStyle`)

| Style | blur | bevel | refraction | dispersion | zoom | Use |
|---|---|---|---|---|---|---|
| Regular | 1 dp | 20 dp | 1.4 | 0.08 | 1 | icon buttons, short labels |
| Bar | 3 dp | 20 dp | 1.4 | 0.08 | 1 | tab bar with labels |
| Frosted | 10 dp | 18 dp | 0.9 | 0.03 | 1 | sheets, menus |
| Lens | 0 dp | 14 dp | 1.1 | 0.12 | 1.18 | the lifted droplet on a slider or small control |
| Droplet | 0 dp | 18 dp | -0.45 (bends outward) | none when lifted | 1.18 | the droplet over tab bars and segmented tracks, larger than the control |

On light surfaces the renderer weakens refraction to 0.6x and dispersion to 0.4x and adds 14% white (not on a lifted droplet).

## Lifted droplet
`draw(..., lifted = true, lift = 0..1)` is what the press lens uses. It differs from resting glass:
- `lift` grows zoom, bend, vibrancy, rim, hairline and shade from nothing, so at 0 the droplet is exactly what lies under it. Rise and settle with `lift`, not with alpha; alpha only covers the first 15%.
- It magnifies the middle only (zoom falls back to 1 at the rim) and, with negative refraction, shows what lies above and below the control.
- Saturation is 1.3x the style's, dark themes get 28% more brightness, there is no dispersion and no white wash, and it throws a faint 8% shade just below itself (more reads as dirt on white). `LensPress` bends gently (`refraction = 0.25f, zoom = 1.12f`), or small content smears at the rim.

The default is nearly clear: the tint gives the colour and the legibility, not frost. The blur of every style is multiplied by `frostAmount()`, which follows `LocalGlassOpacity`: none at clear, as above by default, five times at fully tinted. Over busy text a clear bar competes with its labels; that is what the tinted end of the setting is for.

## Components
- `Modifier.liquidGlass(backdrop, cornerRadius, tint, style)`: a glass body for any composable. Paint no background on it. `glassTint()` is the tint of bars and buttons; `isLightSurface()` tells which theme the glass is on.
- `Modifier.liquidGlassBodies(backdrop, style) { size -> listOf(GlassShape(rect, radius, tint)) }`: overlapping bodies drawn as one piece of glass, for a body whose corners differ.
- `GlassIconButton`, `GlassButton`: with press light and rubber band.
- `LiquidSwitcher(count, selectedIndex, onSelect, backdrop)`: tab bar, rail or sidebar; tap moves the droplet, hold lifts it into a lens. The lens samples a recording of the page with the control over it (`lensSourceOver`). Its `item` slot is composed twice (see "Press lens" in components.md), so it must have no side effects, and takes its ink from `selected` and `LocalLensHeld`.
- `LiquidMerge`: two bodies and a smooth union; a demo, not a production control.

## Pitfalls
- Glass inside its own backdrop recurses and crashes or draws nothing. Keep them siblings.
- Do not convert dp to pixels inside `layer.record {}` called from a draw scope: it recursed until `StackOverflowError`. Measure outside and capture the value.
- Uniforms are copied when the `RenderEffect` is created: rebuild the effect on every draw that changes a value.
- Read animated values in the draw phase (`drawBehind`, `graphicsLayer {}`), never in composition.
- Guard `RuntimeShader` with `SDK_INT >= TIRAMISU`; `RenderEffect` alone is API 31.
- A shader that fails to compile throws when `RuntimeShader(...)` is constructed, so open every glass screen once.
- `graphicsLayer` transforms do not re-fire `onGloballyPositioned`; compute positions with `localPositionOf` at draw time, as `offsetFrom` does.

## A body of water (`energy/VoiceGlassWave.kt`)

A panel that is solid where the words are and liquid glass along its lower edge. What made it read right:

- Water thin at the sides (22 dp) and thick in the middle (up to about 90 dp). Thick corners read as a wide band, not a drop.
- Nothing shows through above the water: the solid part is fully opaque. A surface at 0.97 still lets dark text ghost through.
- The change from lens to solid is two things together: what is seen through the water loses focus on its way up (a disc of 24 taps, up to 22 dp), and the surface colour comes on over about 64 dp. A short fade over sharp content looks like a curtain.
- Barely blur the lens itself (1.5 dp), bend hard at the rim (bevel 46 dp, factor 2.3), or there is nothing to see refracting.

## Alternatives
`io.github.kyant0:backdrop` (Apache-2.0, github.com/Kyant0/AndroidLiquidGlass) is a library with the same idea for Compose Multiplatform. The kit does not use it. Check its current API before proposing it.

**Past the edge there is nothing to sample.** A lens or a tugged bar near the screen's edge reaches beyond the recording, and those transparent pixels read as black. The shader fills them with the backdrop's `fill` colour (`uFill`), which `glassBackdrop`, `lensSource` and `lensSourceOver` set. Check a bottom bar by holding it and dragging downwards.

