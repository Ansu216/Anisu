package com.ansu.anime.ui.components

import com.ansu.anime.ui.tv.isTv
import com.ansu.anime.ui.tv.tvAutoFocus
import com.ansu.anime.ui.tv.tvTrapFocus
import com.ansu.anime.core.util.tx
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ansu.anime.R
import com.ansu.anime.ui.theme.AnsuColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TELEGRAM_URL = "https://t.me/anisu_anime_app"
private const val DISCORD_URL = "https://discord.gg/FNdncUGUK"

private const val REPO_URL = "https://github.com/Ansu216/Anisu"

private const val CHRISTMAS_TITLE = "Merry Christmas from Anisu \uD83C\uDF84"

/** The Christmas card's message. */
private const val CHRISTMAS_MESSAGE =
    "Ho ho ho! \uD83C\uDF85 Santa checked his list, and you've been very good (we didn't check your watch history).\n\nYour mission today: eat too much, nap proudly, and say \"just one more episode\" at least seven times. \uD83C\uDF6A\n\nMay your snacks be endless and your buffering be zero! \u2744\uFE0F"

/**
 * The one-time welcome card: an [ErrorGlassCard]-style frosted card in the middle of the screen over a
 * dimmed scrim, with the app logo on a slowly rotating Material shape at the top centre, a short
 * message, and the "Anisu Team" sign-off at the end.
 *
 * [onShowingChange] tells the caller when it is up so it can blur the screen behind it (Android 12+;
 * older versions just get a darker scrim). The card is closed only by its button, so a stray tap
 * outside never throws the welcome away; [onDismiss] is where the caller records that it was seen.
 *
 * Give it the full screen as [modifier]; the card centres itself.
 */
@Composable
fun WelcomeOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    christmas: Boolean = false,
) {
    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(220)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.40f else 0.80f))
                    // The scrim swallows taps so nothing underneath can be pressed while the card is up.
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                WelcomeGlassCard(
                    onDismiss = onDismiss,
                    christmas = christmas,
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .animateEnterExit(
                            enter = scaleIn(tween(300), initialScale = 0.92f) + fadeIn(tween(300)),
                            exit = scaleOut(tween(220), targetScale = 0.96f) + fadeOut(tween(220)),
                        ),
                )
            }
        }
    }
}

@Composable
private fun WelcomeGlassCard(
    onDismiss: () -> Unit,
    christmas: Boolean,
    modifier: Modifier = Modifier,
) {
    HeavyGlassCard(
        modifier = modifier.fillMaxWidth().tvTrapFocus(),
        shape = RoundedCornerShape(32.dp),
        tintAlpha = 0.88f,
        overlay = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                // Same wash as the error card, in the accent colour instead of red.
                .background(
                    Brush.verticalGradient(
                        0f to AnsuColors.Accent.copy(alpha = 0.20f),
                        0.65f to AnsuColors.Accent.copy(alpha = 0f),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Left off on TV: the screen is short, and the title must still show with Close focused.
                val context = androidx.compose.ui.platform.LocalContext.current
                if (!remember { context.isTv() }) RotatingLogoBadge(hat = christmas)
                Text(
                    text = if (christmas) CHRISTMAS_TITLE else tx(R.string.ui_b_221),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AnsuColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 22.dp),
                )
                Text(
                    text = if (christmas) CHRISTMAS_MESSAGE else "Hey, and thank you for being here! Anisu is made by anime fans, for anime fans, and we put a lot of care into every corner of it. Sign in with AniList to sync your lists, add sources to start streaming, and make the app yours in Settings.\n\nFound a bug or got an idea? Come hang out with us on Telegram, your feedback shapes what Anisu becomes. Now grab some snacks and enjoy the watch! \uD83C\uDF7F",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AnsuColors.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 10.dp),
                )
                Text(
                    text = if (christmas) "- Team Anisu \uD83C\uDF81" else tx(R.string.ui_b_223),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = AnsuColors.TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 18.dp),
                )
                val uriHandler = LocalUriHandler.current
                if (christmas) {
                    // Just the two logos, side by side; the big button below is for the star.
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 20.dp)) {
                        listOf(
                            Triple(R.drawable.ic_telegram, tx(R.string.ui_b_224), TELEGRAM_URL),
                            Triple(R.drawable.ic_discord, tx(R.string.ui_b_225), DISCORD_URL),
                        ).forEach { (logo, label, url) ->
                            OutlinedButton(
                                onClick = { runCatching { uriHandler.openUri(url) } },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AnsuColors.TextPrimary),
                                modifier = Modifier.size(48.dp),
                            ) {
                                androidx.compose.foundation.Image(painterResource(logo), contentDescription = label, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { runCatching { uriHandler.openUri(TELEGRAM_URL) } },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AnsuColors.TextPrimary),
                        modifier = Modifier
                            .padding(top = 22.dp)
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(
                            text = if (christmas) tx(R.string.ui_b_226) else tx(R.string.ui_b_224),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedButton(
                        onClick = { runCatching { uriHandler.openUri(DISCORD_URL) } },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AnsuColors.TextPrimary),
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text(
                            text = if (christmas) tx(R.string.ui_b_227) else tx(R.string.ui_b_225),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (christmas) {
                    OutlinedButton(
                        onClick = { runCatching { uriHandler.openUri(REPO_URL) } },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AnsuColors.TextPrimary),
                        modifier = Modifier.padding(top = 12.dp).fillMaxWidth().height(52.dp),
                    ) {
                        Text(
                            text = tx(R.string.ui_b_228),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = AnsuColors.TextPrimary,
                    ),
                    // The remote starts here, so a press of OK closes the card instead of opening a link.
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .height(58.dp)
                        .tvAutoFocus(),
                ) {
                    Text(
                        text = if (christmas) tx(R.string.ui_b_229) else tx(R.string.ui_b_230),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/** The logo's "A" centred on a Material cookie shape that turns slowly, in place of the error card's badge. */
@Composable
private fun RotatingLogoBadge(hat: Boolean = false) {
    val turn by rememberInfiniteTransition(label = "welcomeShape").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16_000, easing = LinearEasing), RepeatMode.Restart),
        label = "welcomeShapeTurn",
    )
    val shape = remember { cookiePath() }
    val accent = AnsuColors.Accent

    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f - 2.dp.toPx()
            val strokeWidth = 1.5.dp.toPx()
            rotate(degrees = turn, pivot = center) {
                withTransform({
                    translate(center.x, center.y)
                    scale(radius, radius, Offset.Zero)
                }) {
                    drawPath(shape, accent.copy(alpha = 0.30f))
                    drawPath(shape, accent.copy(alpha = 0.60f), style = Stroke(width = strokeWidth / radius))
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.splash_logo_a),
            contentDescription = "Anisu",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(44.dp),
        )
        if (hat) {
            // The Christmas hat from About, riding on the tip of the A.
            Image(
                painter = painterResource(R.drawable.ic_emblem_christmas),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 9.dp)
                    .size(width = 39.dp, height = 26.dp),
            )
        }
    }
}

/** A circle with soft scallops (the Material "cookie"), scaled so its farthest point sits at radius 1. */
private fun cookiePath(): Path {
    val steps = 180
    val radii = FloatArray(steps) { 1f + 0.09f * cos(9f * (it * 2 * PI / steps).toFloat()) }
    val maxR = radii.max()
    return Path().apply {
        for (i in 0 until steps) {
            val a = (i * 2 * PI / steps).toFloat()
            val x = cos(a) * radii[i] / maxR
            val y = sin(a) * radii[i] / maxR
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
