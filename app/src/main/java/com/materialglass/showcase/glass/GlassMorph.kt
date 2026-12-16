package com.materialglass.showcase.glass

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** Where the morph starts and ends, in the pixels of the overlay. */
private data class Ends(val from: Rect = Rect.Zero, val card: Rect = Rect.Zero, val area: Offset = Offset.Zero)

private fun smooth(x: Float): Float = x.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }

/** Progress at which the glass has not yet visibly left the button. */
internal const val Unmoved = 0.001f

/** The first slice of the motion, when the glass still has the button's own shape and they swap. */
internal const val Handoff = 0.12f

/** How far open the card must be before its rows take taps. */
private const val RowsReady = 0.85f

private const val RepeatTapMillis = 400L

/** By here the button's own drawing has blurred away. */
private const val FaceGone = 0.34f


/** A bare anchor has no glass until the drop has clearly outgrown it. */
private const val BareArrives = 0.22f
private const val BareSpan = 0.33f


/** By here the source has gathered into a drop. */
private const val Gather = 0.2f

/** Below this the source's own body is still there, joined to the drop. */
private const val Absorb = 0.46f

/** The round drop the source gathers into before it swells into the card, mostly above the source. */
private fun Ends.drop(start: Rect): Rect {
    val side = maxOf(minOf(card.width, card.height) * 0.46f, start.minDimension)
    val x = lerp(start.center.x, card.center.x, 0.4f)
    val y = lerp(start.center.y, card.center.y, 0.65f)
    return Rect(x - side / 2f, y - side / 2f, x + side / 2f, y + side / 2f)
}

/**
 * The body at progress [p]: a bead inside the source at 0, the drop at [Gather], the card at 1, a
 * little past it while the spring overshoots. It stays round until it is nearly there.
 */
private fun Ends.body(p: Float, corner: Float, push: Offset, opening: Boolean): RoundRect {
    val start = from.translate(push)
    val bead = start.minDimension * 0.3f
    val seed = Rect(start.center.x - bead, start.center.y - bead, start.center.x + bead, start.center.y + bead)
    val drop = drop(start)
    val q = (p - Gather) / (1f - Gather)
    val a = if (p < Gather) seed else drop
    val b = if (p < Gather) drop else card
    // Opening, it hangs as a drop for a moment before it swells; coming home it does not stop.
    val t = when {
        p < Gather -> (p / Gather).coerceAtLeast(0f)
        opening && q < 1f -> q * q * (2f - q)
        else -> q
    }
    val left = lerp(a.left, b.left, t)
    val top = lerp(a.top, b.top, t)
    val right = lerp(a.right, b.right, t)
    val bottom = lerp(a.bottom, b.bottom, t)
    val round = minOf(right - left, bottom - top) / 2f
    val r = lerp(round, minOf(corner, round), smooth((q - 0.55f) / 0.45f))
    return RoundRect(left, top, right, bottom, CornerRadius(r.coerceAtLeast(0f)))
}

/**
 * What is left of the source while the drop is near it. It stays wide under the drop, then draws into
 * a bead and is gone while still touching, so nothing ever pops; coming home it grows back the same way.
 */
private fun Ends.remnant(p: Float, push: Offset): Rect? {
    if (p >= Absorb) return null
    val start = from.translate(push)
    val t = smooth(p / Absorb)
    val high = start.height * (1f - smooth((p / Absorb - 0.3f) / 0.4f))
    val wide = maxOf(lerp(start.width, high, t), high)
    val y = start.center.y
    return Rect(start.center.x - wide / 2f, y - high / 2f, start.center.x + wide / 2f, y + high / 2f)
}

/** How long folding back takes. It runs at an even rate; the shape of the motion is in the tracks below. */
internal const val CloseMillis = 400

/**
 * A value along the closing, read from (millisecond, value) pairs. It runs through them as one curve
 * that never overshoots a pair and eases off at both ends: straight lines between them would change
 * speed with a jerk at every pair.
 */
private fun track(t: Float, vararg keys: Pair<Int, Float>): Float {
    val next = keys.indexOfFirst { it.first >= t }
    if (next == 0) return keys[0].second
    if (next < 0) return keys.last().second
    fun slope(i: Int) = (keys[i + 1].second - keys[i].second) / (keys[i + 1].first - keys[i].first)
    fun tangent(i: Int): Float {
        if (i == 0 || i == keys.lastIndex) return 0f
        val before = slope(i - 1)
        val after = slope(i)
        return if (before * after <= 0f) 0f else 2f * before * after / (before + after)
    }
    val (t0, v0) = keys[next - 1]
    val (t1, v1) = keys[next]
    val span = (t1 - t0).toFloat()
    val u = (t - t0) / span
    val u2 = u * u
    val u3 = u2 * u
    return v0 * (2f * u3 - 3f * u2 + 1f) + tangent(next - 1) * span * (u3 - 2f * u2 + u) +
        v1 * (3f * u2 - 2f * u3) + tangent(next) * span * (u3 - u2)
}

/**
 * The body [t] milliseconds into folding back, traced from iOS: the card shrinks where it is as a
 * rounded card, never a ball, then drops into the source as a column whose foot is the source itself,
 * and the column sinks to a low dome and is gone.
 */
private fun Ends.falling(t: Float, corner: Float, push: Offset): RoundRect {
    val start = from.translate(push)
    if (round) return flying(t, corner, start)
    // The card, a little smaller each moment.
    val wide = card.width * track(t, 0 to 1f, 33 to 0.96f, 67 to 0.86f, 100 to 0.68f, 130 to 0.42f)
    val high = card.height * track(t, 0 to 1f, 33 to 0.96f, 67 to 0.86f, 100 to 0.68f, 130 to 0.42f)
    val travel = track(t, 70 to 0f, 100 to 0.08f, 130 to 0.3f, 165 to 0.6f)
    val x = lerp(card.center.x, start.center.x, travel)
    val y = lerp(card.center.y, start.center.y, travel)
    val small = Rect(x - wide / 2f, y - high / 2f, x + wide / 2f, y + high / 2f)
    val soft = lerp(corner, 0.42f * small.minDimension, smooth(t / 130f))

    // The column, measured in heights of the source.
    val unit = start.height
    val rise = unit * track(t, 165 to 1.7f, 183 to 1.2f, 200 to 0.75f, 217 to 0.48f, 250 to 0.28f, 267 to 0.14f, 295 to 0f)
    val thick = unit * track(t, 165 to 1.5f, 183 to 1.15f, 200 to 0.9f, 217 to 0.8f, 250 to 0.7f, 295 to 0.6f)
    // Toward the card, whichever side of the source that is.
    val up = card.center.y <= start.center.y
    val tip = if (up) start.top - rise else start.bottom + rise
    val column = Rect(
        start.center.x - thick / 2f, minOf(tip, start.center.y),
        start.center.x + thick / 2f, maxOf(tip, start.center.y)
    )

    val k = smooth((t - 130f) / 40f)
    val left = lerp(small.left, column.left, k)
    val top = lerp(small.top, column.top, k)
    val right = lerp(small.right, column.right, k)
    val bottom = lerp(small.bottom, column.bottom, k)
    val round = minOf(right - left, bottom - top)
    val r = minOf(lerp(soft, round * 0.48f, k), round / 2f)
    return RoundRect(left, top, right, bottom, CornerRadius(r.coerceAtLeast(0f)))
}

/** A round button rather than a capsule of several. */
private val Ends.round get() = from.width < from.height * 2f

/**
 * Folding back into a round button: there is no column and no falling. The drop glides straight at the
 * button, whatever side that is, shrinking until it is the button, a touch past it and back.
 */
private fun Ends.flying(t: Float, corner: Float, start: Rect): RoundRect {
    val d = start.minDimension
    fun size(full: Float, a: Float, b: Float, c: Float, e: Float) = track(
        t, 0 to full, 33 to full * 0.96f, 67 to full * 0.88f, 100 to full * 0.7f,
        133 to minOf(d * a, full * 0.6f), 166 to minOf(d * b, full * 0.5f), 183 to d * c, 200 to d * e,
        250 to d * 1.02f, 300 to d * 0.96f, 360 to d
    )
    val wide = size(card.width, 2.5f, 2f, 1.6f, 1.3f)
    val high = size(card.height, 2.1f, 1.75f, 1.65f, 1.45f)
    val travel = travelled(t)
    val x = lerp(card.center.x, start.center.x, travel)
    val y = lerp(card.center.y, start.center.y, travel)
    val half = minOf(wide, high) / 2f
    val r = lerp(minOf(corner, half), half, smooth((t - 60f) / 140f))
    return RoundRect(x - wide / 2f, y - high / 2f, x + wide / 2f, y + high / 2f, CornerRadius(r))
}

/** How far the drop is from the card's centre to the round button's; a little over 1 as it lands. */
private fun travelled(t: Float): Float = track(
    t, 50 to 0f, 100 to 0.2f, 133 to 0.4f, 166 to 0.56f, 183 to 0.74f, 200 to 0.85f,
    233 to 0.94f, 266 to 1.012f, 320 to 1.008f, 390 to 1f
)

/** The source coming back under the column: narrow at first, then widening to its own size. */
private fun Ends.returning(t: Float, push: Offset): Rect? {
    if (t < (if (round) 170f else 145f)) return null
    val start = from.translate(push)
    if (round) {
        // The nose the drop reaches the button with: without it, it would arrive as a plain ball.
        val half = start.minDimension / 2f * track(t, 170 to 0.35f, 216 to 0.7f, 250 to 0.9f, 300 to 1f)
        return Rect(start.center.x - half, start.center.y - half, start.center.x + half, start.center.y + half)
    }
    val high = start.height * track(t, 145 to 0.6f, 175 to 1f)
    val wide = maxOf(start.width * track(t, 135 to 0.36f, 165 to 0.4f, 183 to 0.56f, 200 to 0.72f, 217 to 0.82f, 267 to 0.9f, 300 to 0.96f, 390 to 1f), high)
    return Rect(start.center.x - wide / 2f, start.center.y - high / 2f, start.center.x + wide / 2f, start.center.y + high / 2f)
}

private fun between(a: RoundRect, b: RoundRect, k: Float) = RoundRect(
    lerp(a.left, b.left, k), lerp(a.top, b.top, k), lerp(a.right, b.right, k), lerp(a.bottom, b.bottom, k),
    CornerRadius(lerp(a.topLeftCornerRadius.x, b.topLeftCornerRadius.x, k))
)

/** A rounded window somewhere inside a layer. */
private class Window(private val rect: Rect, private val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rounded(RoundRect(rect, CornerRadius(radius)))
}

/** Flat paint: no bend, no frost. Where a body sets into a button that is not glass. */
private val Painted = GlassStyle(blur = 0.dp, bevel = 1.dp, refraction = 0f, dispersion = 0f, saturation = 1f)

/** How far the glass has turned from the button's into the menu's. */
private fun frosting(p: Float): Float = smooth((p - 0.3f) / 0.6f)

private fun blend(a: GlassStyle?, b: GlassStyle, t: Float): GlassStyle = if (a == null) b else GlassStyle(
    blur = androidx.compose.ui.unit.lerp(a.blur, b.blur, t),
    bevel = androidx.compose.ui.unit.lerp(a.bevel, b.bevel, t),
    refraction = lerp(a.refraction, b.refraction, t),
    dispersion = lerp(a.dispersion, b.dispersion, t),
    saturation = lerp(a.saturation, b.saturation, t),
    zoom = lerp(a.zoom, b.zoom, t)
)

/** [soft] first, then the lens over it; either may be missing. */
private fun lensed(lens: android.graphics.RenderEffect?, soft: RenderEffect?): RenderEffect? = when {
    lens == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> soft
    soft == null -> lens.asComposeRenderEffect()
    else -> android.graphics.RenderEffect.createChainEffect(lens, soft.asAndroidRenderEffect()).asComposeRenderEffect()
}

/**
 * Glass that grows out of [source] into [card] and folds back into it, as iOS menus and popovers do:
 * the source swells into a drop, the drop squares off, and the words on it come into focus last.
 */
@Composable
internal fun GlassMorph(
    backdrop: GlassBackdrop,
    shown: Animatable<Float, AnimationVector1D>,
    /** In window pixels. */
    source: Density.(screen: IntSize) -> Rect,
    corner: Dp,
    tint: Color,
    /** The button the glass came from. Its own drawing rides on the drop, so the two are one body. */
    anchor: MenuAnchor? = null,
    /** False once dismissed: from then on the card lets every touch through. */
    live: Boolean = true,
    /** A second tap on the button's place, soon after opening, is meant for the button. */
    onAgain: (() -> Unit)? = null,
    /** Where the card comes to rest, given where it came from. */
    place: Density.(card: IntSize, screen: IntSize, from: Rect) -> IntOffset,
    card: @Composable () -> Unit
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    var ends by remember { mutableStateOf(Ends()) }
    // What the card looks like. It is drawn from here, so the real card can stand aside while the
    // glass is moving and still show on it.
    val picture = rememberGraphicsLayer()
    val ready by remember(live) { derivedStateOf { live && shown.value >= RowsReady } }
    var early by remember { mutableStateOf(false) }
    LaunchedEffect(live) {
        early = live
        delay(RepeatTapMillis)
        early = false
    }
    val lens = rememberContentLens()
    // How much the motion is the folding-back one. It is all of it for a card that closes from fully
    // open; a change of mind half way blends from one to the other instead of jumping. A bare word has
    // no body to fold into, so it keeps the drop.
    val closing = remember { Animatable(0f) }
    val folds = anchor != null && !anchor.bare
    // A button that is not glass hands its paint to the morphing body itself: one body that starts as
    // the button, turns to the card's glass, and sets back into the button, fill and line included.
    val skin = if (folds && anchor?.glassy != true) anchor?.skin else null
    SideEffect { anchor?.folding = skin != null }
    LaunchedEffect(live, folds) {
        val to = if (live || !folds) 0f else 1f
        if (shown.value > 0.9f) closing.snapTo(to) else closing.animateTo(to, tween(120))
    }
    fun since(p: Float) = (1f - p).coerceIn(0f, 1f) * CloseMillis
    fun Ends.pose(p: Float, corner: Float, push: Offset): RoundRect {
        val w = closing.value
        return when {
            w <= 0f -> body(p, corner, push, live)
            w >= 1f -> falling(since(p), corner, push)
            else -> between(body(p, corner, push, live), falling(since(p), corner, push), w)
        }
    }
    // The lens over the words and icons is at its strongest while the glass is a drop, and is gone
    // when the card lands.
    // How far the body is the button's flat paint rather than glass.
    fun set(p: Float) = lerp(1f - smooth(p / 0.3f), smooth((since(p) - 60f) / 170f), closing.value)
    val bulge = { p: Float -> smooth((p - Handoff * 0.85f) / 0.1f) * smooth((1f - p) / 0.4f) }
    Layout(
        content = {
            val push = { anchor?.nudge?.value ?: Offset.Zero }
            Box(
                Modifier
                    // Out of an anchor the glass is simply there once the button has nearly let go;
                    // with nothing to swap with, it fades.
                    .graphicsLayer {
                        val p = shown.value
                        alpha = when {
                            anchor == null -> (p / 0.3f).coerceIn(0f, 1f)
                            // Around a bare word, a drop the size of the word would box it in.
                            anchor.bare -> smooth((p - BareArrives) / BareSpan)
                            // A button of glass is this very glass from the first moment.
                            anchor.glassy || skin != null -> if (p > Unmoved) 1f else 0f
                            // Takes over from the button, under the button's own drawing: not before
                            // that drawing is on the overlay, above the glass.
                            else -> smooth((p - Handoff * 0.85f) / Handoff)
                        }
                    }
                    .liquidGlassBodies(
                        backdrop,
                        GlassStyle.Frosted,
                        moving = { shown.value + push().y + push().x + (anchor?.bounce?.value ?: 0f) },
                        // Wide near the source, so the drop leaves it and returns through a neck.
                        merge = {
                            val p = shown.value
                            val open = 1.dp.toPx() + 34.dp.toPx() * smooth(p / 0.08f) * (1f - smooth((p - 0.3f) / 0.25f))
                            // Coming home the neck is a fillet, not a bulge, and is gone once the dome is.
                            val home = track(since(p), 110 to 1f, 160 to 22f, 230 to 18f, 280 to 8f, 320 to 1f).dp.toPx()
                            lerp(open, home, closing.value)
                        },
                        // The button's own glass turns into the menu's frosted glass on the way.
                        styleNow = {
                            val glass = blend(anchor?.style, GlassStyle.Frosted, frosting(shown.value))
                            if (skin == null) glass else blend(glass, Painted, set(shown.value))
                        },
                        paint = skin?.let { held ->
                            { set(shown.value).let { k -> k to held.line.copy(alpha = held.line.alpha * k) } }
                        }
                    ) {
                        val own = anchor?.tint?.takeIf { it != Color.Unspecified } ?: tint
                        val now = lerp(own, tint, frosting(shown.value))
                        // A see-through button leaves the card's colour, fading to nothing.
                        val fill = skin?.fill?.let { if (it.alpha == 0f) now.copy(alpha = 0f) else it }
                        // The glass bounces with whatever is on the button, so the swap back is not seen.
                        fun shape(rect: Rect, radius: Float, colour: Color): GlassShape {
                            val at = anchor?.run { landed(rect, ends.from.center) } ?: rect
                            return GlassShape(at.translate(-ends.area.x, -ends.area.y), radius, colour)
                        }
                        var body = ends.pose(shown.value, corner.toPx(), push())
                        // The last of the drop draws in under the button's own outline: lying on it,
                        // the two would swell into a bump.
                        if (skin != null && closing.value >= 0.5f) {
                            val tuck = 4.dp.toPx() * smooth((since(shown.value) - 220f) / 90f)
                            body = RoundRect(
                                body.left + tuck, body.top + tuck,
                                maxOf(body.right - tuck, body.left + tuck), maxOf(body.bottom - tuck, body.top + tuck),
                                body.topLeftCornerRadius
                            )
                        }
                        val left = when {
                            !folds -> null
                            closing.value >= 0.5f -> ends.returning(since(shown.value), push())
                            else -> ends.remnant(shown.value, push())
                        }
                        listOfNotNull(
                            shape(
                                Rect(body.left, body.top, body.right, body.bottom), body.topLeftCornerRadius.x,
                                if (fill == null) now else lerp(now, fill, set(shown.value))
                            ),
                            // What is left of the button keeps its colour, and the two mix where they meet.
                            left?.let { shape(it, it.minDimension / 2f, fill ?: now) }
                        )
                    }
            )
            // The card itself only records its picture. Its rows take touches from a card that has
            // opened; otherwise it waits off screen, where it cannot swallow a tap meant for the button.
            Box(Modifier.drawWithContent { picture.record { this@drawWithContent.drawContent() } }) { card() }
            Box(
                Modifier.graphicsLayer {
                    val p = shown.value
                    val at = ends.card
                    if (at.width < 1f || at.height < 1f) return@graphicsLayer
                    val body = ends.pose(p, corner.toPx(), anchor?.nudge?.value ?: Offset.Zero)
                    // The words keep their shape: they are not squeezed into the drop but seen
                    // through it, near their own size.
                    val grow = (body.width / at.width).coerceIn(0.86f, 1.05f)
                    val cx = (body.left + body.right) / 2f
                    val cy = (body.top + body.bottom) / 2f
                    transformOrigin = TransformOrigin(0f, 0f)
                    translationX = cx - at.width * grow / 2f - at.left
                    translationY = cy - at.height * grow / 2f - at.top
                    scaleX = grow
                    scaleY = grow
                    val inLayer = Rect(
                        (body.left - at.left - translationX) / grow,
                        (body.top - at.top - translationY) / grow,
                        (body.right - at.left - translationX) / grow,
                        (body.bottom - at.top - translationY) / grow
                    )
                    val r = body.topLeftCornerRadius.x / grow
                    shape = Window(inLayer, r)
                    clip = true
                    // Already there, soft and bent, while the glass is still a drop.
                    // Folding back they soften and are gone before the card has become a column.
                    val w = closing.value
                    val t = since(p)
                    alpha = lerp(smooth((p - 0.08f) / 0.5f), 1f - smooth((t - 45f) / 90f), w)
                    val blur = lerp((1f - p).coerceIn(0f, 1f) * 16f, smooth((t - 30f) / 100f) * 10f, w).dp.toPx()
                    val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blur > 0.5f) {
                        BlurEffect(blur, blur, TileMode.Clamp)
                    } else {
                        null
                    }
                    renderEffect = lensed(
                        lens.effect(this, listOf(inLayer to r), bulge(p) * (1f - w * 0.7f), deep = 40.dp, strength = 2.2f), soft
                    )
                }.drawBehind { drawLayer(picture) }
            )
            // The button's own drawing draws in with what is left of its body, and blurs away.
            Box(
                Modifier
                    .graphicsLayer { anchor?.run { landing(Offset(size.width / 2f, size.height / 2f)) } }
                    .graphicsLayer {
                        val p = shown.value
                        val from = ends.from
                        if (from.width < 1f || from.height < 1f) return@graphicsLayer
                        val push = anchor?.nudge?.value ?: Offset.Zero
                        translationX = push.x
                        translationY = push.y
                        val glassy = anchor?.glassy == true
                        val w = closing.value
                        val t = since(p)
                        // A painted button has only its words or icon here: the body is the glass.
                        val painted = skin != null
                        val shrink = 1f - 0.22f * smooth(p / FaceGone) * (1f - w)
                        scaleX = shrink
                        scaleY = shrink
                        // A round button with a fill of its own lies exactly over the drop and takes its
                        // colour over gradually. Its small disc on a bigger white drop read as two things.
                        val wears = w >= 0.5f && ends.round && !glassy && !painted
                        // A painted capsule's words are there as soon as the drop is, seen through it.
                        val back = if (painted && !ends.round) smooth((t - 145f) / 50f) else smooth((t - 140f) / 70f)
                        val gone = if (wears) 1f - smooth((t - 100f) / 160f) else lerp(smooth(p / FaceGone), 1f - back, w)
                        // Coming home it stays to the end, on top of the button drawing itself again.
                        alpha = if (p > (if (glassy || painted || w >= 0.5f) Unmoved else Handoff * 0.85f)) 1f - gone else 0f
                        // A filled disc fades in sharp: blurred, it reads as a smudge of the wrong colour.
                        val blur = if (wears) 0f else lerp(smooth(p / (FaceGone * 0.6f)) * 14f, (1f - smooth((t - 160f) / 80f)) * 8f, w).dp.toPx()
                        // Coming home the drawing is not shrunk: the returning source uncovers it.
                        val window = if (w >= 0.5f && !ends.round && !painted) ends.returning(t, push) else null
                        // (A glass button's words are uncovered by the source growing back. A painted
                        // capsule's are too, bent into the drop's rim by the lens rather than cut off.)
                        // Into a round button the icon does not wait there: it rides the drop home.
                        if (w >= 0.5f && ends.round) {
                            val drop = ends.falling(t, 0f, push)
                            val behind = if (wears) 1f else 1f - track(t, 140 to 0.3f, 183 to 0.68f, 216 to 0.85f, 260 to 1f)
                            // Never squeezed to the drop's outline, or its icon and line go out of shape.
                            if (wears) {
                                val grow = minOf((drop.right - drop.left) / from.width, (drop.bottom - drop.top) / from.height)
                                scaleX = grow
                                scaleY = grow
                            }
                            val home = from.center + push
                            translationX += ((drop.left + drop.right) / 2f - home.x) * behind
                            translationY += ((drop.top + drop.bottom) / 2f - home.y) * behind
                            // And lands with it, a touch past its place.
                            val past = (travelled(t) - 1f).coerceAtLeast(0f)
                            if (!wears) {
                                translationX += (home.x - ends.card.center.x) * past
                                translationY += (home.y - ends.card.center.y) * past
                            }
                        }
                        clip = window != null
                        if (window != null) {
                            shape = Window(window.translate(-from.left - push.x, -from.top - push.y), window.height / 2f)
                        } else {
                            shape = RectangleShape
                        }
                        val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blur > 0.5f) {
                            BlurEffect(blur, blur, TileMode.Decal)
                        } else {
                            null
                        }
                        val round = size.minDimension / 2f
                        // The words of a painted capsule lie in the drop as it widens to both sides,
                        // melted at its rim; the lens lets go once the button is nearly whole.
                        val drop = if (painted && w >= 0.5f && !ends.round) ends.returning(t, push) else null
                        val melted = if (drop == null) {
                            lens.effect(this, listOf(Rect(Offset.Zero, size) to round), bulge(p) * (1f - w))
                        } else {
                            val inside = drop.translate(-from.left - push.x, -from.top - push.y)
                            lens.effect(
                                this, listOf(inside to inside.height / 2f),
                                1f - smooth((t - 220f) / 140f), deep = 12.dp, strength = 0.7f, swell = 0f
                            )
                        }
                        renderEffect = lensed(melted, soft)
                    }
                    .drawBehind {
                        if (skin != null) {
                            // Centred, as a button centres what is on it.
                            anchor?.label?.let {
                                translate((size.width - it.size.width) / 2f, (size.height - it.size.height) / 2f) {
                                    drawLayer(it)
                                }
                            }
                        } else {
                            val own = if (anchor?.glassy == true) anchor.marks else anchor?.face
                            own?.let { drawLayer(it) }
                        }
                    }
            )
            if (early && onAgain != null) {
                Box(Modifier.pointerInput(onAgain) { detectTapGestures { onAgain() } })
            }
        },
        modifier = Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInWindow() }
    ) { measurables, constraints ->
        val screen = IntSize(constraints.maxWidth, constraints.maxHeight)
        val content = measurables[1].measure(constraints.copy(minWidth = 0, minHeight = 0))
        var from = source(screen).translate(-origin.x, -origin.y)
        // The anchor takes in the touch target, which can stand taller than the painted button. The
        // body must set into the paint, or it jumps in by the difference when the button takes over.
        val painted = skin?.height ?: Dp.Unspecified
        if (painted != Dp.Unspecified && from.height <= 48.dp.toPx() + 1f) {
            val inset = ((from.height - painted.toPx()) / 2f).coerceAtLeast(0f)
            from = Rect(from.left, from.top + inset, from.right, from.bottom - inset)
        }
        val size = IntSize(content.width, content.height)
        val at = place(size, screen, from)
        val rest = Rect(Offset(at.x.toFloat(), at.y.toFloat()), Size(size.width.toFloat(), size.height.toFloat()))
        // The glass covers only the ground the drop can cross, with room for the spring to overshoot.
        val room = 32.dp.toPx()
        val left = floor(minOf(from.left, rest.left) - room).roundToInt()
        val top = floor(minOf(from.top, rest.top) - room).roundToInt()
        val right = ceil(maxOf(from.right, rest.right) + room).roundToInt()
        val bottom = ceil(maxOf(from.bottom, rest.bottom) + room).roundToInt()
        ends = Ends(from, rest, Offset(left.toFloat(), top.toFloat()))
        anchor?.let {
            val back = from.center - rest.center
            val far = back.getDistance()
            it.away = if (far > 1f) back / far else Offset(0f, -1f)
        }
        val glass = measurables[0].measure(Constraints.fixed(right - left, bottom - top))
        val visual = measurables[2].measure(Constraints.fixed(content.width, content.height))
        val face = measurables[3].measure(
            Constraints.fixed(from.width.roundToInt().coerceAtLeast(0), from.height.roundToInt().coerceAtLeast(0))
        )
        val again = measurables.getOrNull(4)?.measure(
            Constraints.fixed(from.width.roundToInt().coerceAtLeast(0), from.height.roundToInt().coerceAtLeast(0))
        )
        layout(screen.width, screen.height) {
            glass.place(left, top)
            content.place(if (ready) at else IntOffset(screen.width * 2, at.y))
            visual.place(at)
            face.place(from.left.roundToInt(), from.top.roundToInt())
            again?.place(from.left.roundToInt(), from.top.roundToInt())
        }
    }
}
