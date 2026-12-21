package com.ansu.anime.ui.components

import androidx.compose.ui.draw.drawBehind
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.sin
import com.ansu.anime.ui.appearance.AppIcon
import com.ansu.anime.ui.appearance.AppIcons
import com.ansu.anime.R
import com.ansu.anime.data.prefs.SeasonalTheme
import com.ansu.anime.ui.theme.AnsuColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** The logo's A, cropped tight, so its width is this much of its height. */
private const val LOGO_ASPECT = 1.0363f

/** The rest of the name, after the logo that stands in for its A. */
private const val WORD = "nisu"

/** Height of the logo's A. The other letters are set a little smaller than it. */
private val LogoHeight = 64.dp

/** The letters are sized so the tops of "n", "s" and "u" sit well under the A and the dot of the "i" just under its tip. */
private const val LETTER_SIZE_PER_LOGO = 1.18f

/** The Christmas hat on the A: its size, and how far above the top of the A it sits (its fur trim lands on the tip). */
private val HatWidth = 40.dp
private val HatHeight = 27.dp
private val HatOffsetY = (-17).dp

/** Each letter starts this much later (of the reveal) than the one before it. */
private const val LETTER_STAGGER = 0.16f

/**
 * The start-up animation: the logo's A fades in alone on black, then slides left as the letters of the name appear
 * one after another to its right, in bold white, and the whole thing fades out into the app. It sits over the app
 * while the app loads underneath, takes every touch while it plays, and is skipped when the system's animations are off.
 */
@Composable
fun StartupAnimation(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    season: SeasonalTheme? = null,
    /** Which launcher icon's look to wear; null reads the one that is on the home screen. */
    icon: AppIcon? = null,
) {
    val context = LocalContext.current
    val appIcon = icon ?: remember { AppIcons.current(context) }
    val themed = iconBackdropColors(appIcon) != null
    val bread = appIcon == AppIcon.BREAD
    // Bread only: the A pops up out of a toaster like a slice of toast (0 = down in the slot, past 1 = the overshoot),
    // then the toast slides away (0 = on the A, 1 = gone) and the letters rise like dough.
    val pop = remember { Animatable(if (bread) 0f else 1f) }
    val toastOut = remember { Animatable(0f) }
    // Kitty only: the cat ears pop onto the top of the A once it is in.
    val earPop = remember { Animatable(0f) }
    // On in the season, with the Christmas icon, or from the Developer options switch.
    val startupFx = christmasFxOn("startup")
    val christmas = season == SeasonalTheme.CHRISTMAS || appIcon == AppIcon.CHRISTMAS || startupFx
    val snowFx = christmas && startupFx
    // The Christmas start-up is always white, whichever launcher icon is on (Midnight's gold would clash with it).
    val nameColor = when {
        christmas -> Color.White
        appIcon == AppIcon.MIDNIGHT -> MidnightGold
        appIcon == AppIcon.BREAD -> BreadCream
        else -> Color.White
    }
    val treeGrow = remember { Animatable(0f) }
    // Christmas only: the Santa hat drops onto the tip of the A once the A is in (0 = above it, 1 = on it).
    val hatDrop = remember { Animatable(if (christmas) 0f else 1f) }
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.82f) }
    val reveal = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        val animationsOff = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
        if (animationsOff) {
            onFinished()
            return@LaunchedEffect
        }
        // The A comes in on its own...
        coroutineScope {
            launch { logoAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
            launch { logoScale.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }
            if (bread) launch { pop.animateTo(1f, spring(0.5f, Spring.StiffnessMediumLow)) }
        }
        if (christmas) launch { hatDrop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        if (appIcon == AppIcon.KITTY) launch { earPop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) }
        delay(200)
        if (bread) launch { toastOut.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
        // ...then the letters follow, which moves the A left because the row stays centred as it grows.
        reveal.animateTo(1f, tween(1000, easing = LinearEasing))
        if (christmas) treeGrow.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        delay(if (christmas) 900 else 450)
        fade.animateTo(0f, tween(300))
        onFinished()
    }

    val density = LocalDensity.current
    val letterSize = with(density) { (LogoHeight.value * LETTER_SIZE_PER_LOGO).dp.toSp() }
    val slidePx = with(density) { 18.dp.toPx() }
    val hatDropPx = with(density) { 30.dp.toPx() }
    val popPx = with(density) { 70.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fade.value }
            // Opaque from the first frame: a themed backdrop fades in from black over this, so the app underneath
            // is never seen through the start of the animation.
            .background(if (themed) Color.Black else AnsuColors.Background)
            // Nothing underneath can be touched while the animation plays.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (christmas) AuroraBackdrop(Modifier.fillMaxSize())
        else if (themed) IconBackdrop(appIcon, Modifier.fillMaxSize())
        Row {
            Box(
                modifier = Modifier
                    .height(LogoHeight)
                    .aspectRatio(LOGO_ASPECT)
                    // The bottom of the A is the line the letters stand on.
                    .alignBy { it.measuredHeight }
                    .graphicsLayer {
                        alpha = logoAlpha.value
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        if (bread) {
                            // The toast is wider than this box. While the alpha is below 1 the default (Auto) draws the
                            // box into an offscreen layer cut to its bounds, which showed the toast as a flat square until
                            // the fade-in ended. ModulateAlpha applies the alpha per drawing call and clips nothing.
                            compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                            translationY = (1f - pop.value) * popPx
                            rotationZ = (1f - pop.value) * -7f
                        }
                    },
            ) {
                if (bread) {
                    // The slice of toast the A pops up in, behind the A; it is wider than the A's own box.
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .requiredSize(LogoHeight * 1.75f)
                            .graphicsLayer {
                                val out = toastOut.value
                                alpha = 1f - out
                                scaleX = 1f - 0.18f * out
                                scaleY = 1f - 0.18f * out
                                translationY = out * 14.dp.toPx()
                            },
                    ) { drawToastSlice() }
                    // Dark A on the toast, which hands over to the white A as the toast slides away.
                    Image(
                        painter = painterResource(R.drawable.splash_logo_a),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - toastOut.value },
                        colorFilter = ColorFilter.tint(BreadInk),
                    )
                    Image(
                        painter = painterResource(R.drawable.splash_logo_a),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = toastOut.value },
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.splash_logo_a),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        colorFilter = if (appIcon == AppIcon.MIDNIGHT && !christmas) ColorFilter.tint(MidnightGold) else null,
                    )
                }
                if (appIcon == AppIcon.KITTY) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(LogoHeight * 0.24f)
                            .offset(y = -(LogoHeight * 0.22f))
                            .graphicsLayer {
                                val p = earPop.value
                                alpha = (p * 3f).coerceIn(0f, 1f)
                                scaleY = 0.4f + 0.6f * p
                                transformOrigin = TransformOrigin(0.5f, 1f)
                            },
                    ) {
                        val w = size.width
                        val h = size.height
                        // The A's flat top runs from about a third to two thirds of its width; an ear sits on each half.
                        val outerLeft = Path().apply { moveTo(0.335f * w, h); lineTo(0.365f * w, 0f); lineTo(0.50f * w, h); close() }
                        val outerRight = Path().apply { moveTo(0.48f * w, h); lineTo(0.615f * w, 0f); lineTo(0.645f * w, h); close() }
                        val innerLeft = Path().apply { moveTo(0.385f * w, h); lineTo(0.388f * w, 0.32f * h); lineTo(0.46f * w, h); close() }
                        val innerRight = Path().apply { moveTo(0.52f * w, h); lineTo(0.592f * w, 0.32f * h); lineTo(0.595f * w, h); close() }
                        drawPath(outerLeft, Color.White)
                        drawPath(outerRight, Color.White)
                        drawPath(innerLeft, Color(0xFFFF96B4))
                        drawPath(innerRight, Color(0xFFFF96B4))
                    }
                }
                if (christmas) {
                    // The same hat the About logo wears, riding on the A's tip so it moves and scales with it.
                    Image(
                        painter = painterResource(R.drawable.ic_emblem_christmas),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = HatOffsetY)
                            .size(width = HatWidth, height = HatHeight)
                            .graphicsLayer {
                                val p = hatDrop.value
                                alpha = (p * 3f).coerceIn(0f, 1f)
                                translationY = (1f - p) * -hatDropPx
                                // "Start-up snow" only: the hat wobbles as it lands, the swing dying out as it settles.
                                if (snowFx) rotationZ = kotlin.math.sin(p * 14f) * (1f - p) * 9f
                            },
                    )
                    if (snowFx) LogoSnow(Modifier.matchParentSize())
                }
            }
            WORD.forEachIndexed { index, letter ->
                RevealLetter(
                    letter = letter,
                    index = index,
                    nameColor = nameColor,
                    reveal = { reveal.value },
                    fontSize = letterSize,
                    slidePx = slidePx,
                    rise = bread,
                    tree = if (christmas && letter == 'i') ({ treeGrow.value }) else null,
                    // A little air between the A and the first letter, inside that letter so the A starts centred.
                    leadingGap = if (index == 0) 6.dp else 0.dp,
                )
            }
        }
    }
}

/** How far letter [index] has come in (0..1) when the whole reveal is at [t]; the letters start one after another. */
private fun letterProgress(t: Float, index: Int): Float {
    val start = index * LETTER_STAGGER
    val span = 1f - (WORD.length - 1) * LETTER_STAGGER
    return FastOutSlowInEasing.transform(((t - start) / span).coerceIn(0f, 1f))
}

/**
 * One letter of the name. It takes up room as it comes in (which is what pushes the A to the left), fades in and slides
 * out from behind its neighbour on the left. [reveal] is read while laying out and drawing only, so the animation never
 * recomposes anything.
 */
@Composable
private fun androidx.compose.foundation.layout.RowScope.RevealLetter(
    letter: Char,
    index: Int,
    nameColor: Color,
    reveal: () -> Float,
    fontSize: TextUnit,
    slidePx: Float,
    leadingGap: androidx.compose.ui.unit.Dp,
    /** Bread: each letter also swells up from the line it stands on, like dough rising. */
    rise: Boolean = false,
    /** Christmas: draw a tree, grown by this much, in place of the letter. */
    tree: (() -> Float)? = null,
) {
    val baseline = androidx.compose.runtime.remember { intArrayOf(0) }
    val em = with(LocalDensity.current) { fontSize.toPx() }
    val treePad = with(LocalDensity.current) { (em * 0.12f).toDp() }
    Text(
        text = letter.toString(),
        color = if (tree != null) Color.Transparent else nameColor,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .alignByBaseline()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
                val p = letterProgress(reveal(), index)
                baseline[0] = placeable[LastBaseline]
                val width = (placeable.width * p).roundToInt()
                // The baseline is passed on, or the row could not stand the letters on the same line as the A.
                layout(width, placeable.height, mapOf(LastBaseline to placeable[LastBaseline])) {
                    placeable.placeRelative(0, 0)
                }
            }
            .graphicsLayer {
                val p = letterProgress(reveal(), index)
                alpha = p
                translationX = (1f - p) * -slidePx
                if (rise) {
                    scaleY = 0.55f + 0.45f * p + 0.1f * sin(p * PI.toFloat())
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
            }
            .drawBehind {
                if (tree != null) drawLetterTree(size.width / 2f, baseline[0].toFloat(), em * 0.82f, tree())
            }
            // The tree is wider than an "i", so it gets a little more room.
            .padding(start = if (tree != null) treePad else leadingGap, end = if (tree != null) treePad else 0.dp),
    )
}

private val BreadInk = Color(0xFF4A2A12)
private val BreadCream = Color(0xFFFFE9C2)
private val ToastCrust = Color(0xFFB9742E)
private val ToastCrumb = Color(0xFFF6DEAE)
private val ToastButter = Color(0xFFFFE77A)

/** The toast slice behind the A in the Bread opening animation: crust, pale crumb and a pat of butter, same as the icon. */
private fun DrawScope.drawToastSlice() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    // The slice spans about +-1.05 across and +-0.85 down in its own units.
    val k = size.minDimension / 2f * 0.98f / 1.05f
    fun toast(sc: Float, dy: Float): Path {
        fun x(v: Float) = cx + v * k * sc
        fun y(v: Float) = cy + (v + dy) * k * sc
        return Path().apply {
            moveTo(x(-0.65f), y(0.85f))
            lineTo(x(0.65f), y(0.85f))
            quadraticTo(x(0.8f), y(0.85f), x(0.8f), y(0.7f))
            lineTo(x(0.8f), y(-0.05f))
            cubicTo(x(1.05f), y(-0.1f), x(1.05f), y(-0.85f), x(0.5f), y(-0.85f))
            lineTo(x(-0.5f), y(-0.85f))
            cubicTo(x(-1.05f), y(-0.85f), x(-1.05f), y(-0.1f), x(-0.8f), y(-0.05f))
            lineTo(x(-0.8f), y(0.7f))
            quadraticTo(x(-0.8f), y(0.85f), x(-0.65f), y(0.85f))
            close()
        }
    }
    drawPath(toast(1f, 0f), ToastCrust)
    drawPath(toast(0.84f, 0.02f), ToastCrumb)
    val bx = cx + 0.5f * k
    val by = cy - 0.6f * k
    rotate(-10f, Offset(bx, by)) {
        drawRoundRect(ToastButter, Offset(bx - 0.28f * k, by - 0.2f * k), Size(0.56f * k, 0.4f * k), CornerRadius(0.08f * k))
    }
}
