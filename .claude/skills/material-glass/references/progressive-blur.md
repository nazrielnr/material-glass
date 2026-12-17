# Progressive blur (scroll edge effect)

Apple's HIG calls this the scroll edge effect: background content is blurred and faded as it passes under a floating bar. The bar itself has no solid background and no divider.

`ProgressiveBlurEdge(backdrop, tint, modifier, radius = 6.dp * frostAmount(), fromTop = true)`

- The blur radius is full for the first 35% from the screen edge, then `smoothstep`s to zero.
- Two separable passes (across, then down) of 17 taps each, much cheaper than a 2D kernel.
- A tint gradient lies over it: 0.88, 0.58, 0 alpha. Without blur (below Android 13) it rises to 0.98, 0.85, 0.
- The shader returns transparent outside its box, or the recorded page smears outwards.

Sizing:
- Top: `status bar inset + 80.dp` under a floating top control, `+ 24.dp` on a page without one (a strip of 2 dp is a hard line). Do not use `statusBarsPadding()` on it; that leaves the clock over raw content.
- Bottom with a floating tab bar: `navigation bar inset + 128.dp`. Without a bar: 48 dp.

## Mistakes that showed on screen
- End padding smaller than the blur height: the last card stays blurred although the list cannot scroll further. Pad by the blur height plus a little (top: status bar + 84 dp; bottom: 64 dp, or 144 dp above a tab bar, after the inset padding).
- A bottom edge without `align(BottomCenter)` and `fromTop = false` lands on top of the first edge and draws a hard line across the header.

Do not use it over content that does not scroll, and do not use it as a general frosted panel; that is `GlassStyle.Frosted`.
