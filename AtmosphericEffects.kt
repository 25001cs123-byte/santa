package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.SurpriseScene
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CherryRed
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamyWhite
import com.example.ui.theme.DeepCherry
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SoftCherry
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TwilightPlum
import com.example.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun StorySceneBackdrop(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    imageScale: Float = 1.0f,
    imageTranslationY: Float = 0f,
    imageAlpha: Float = 1.0f,
    topScrimAlpha: Float = 0.28f,
    bottomScrimAlpha: Float = 0.48f,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize().background(TwilightPlum)) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                    translationY = imageTranslationY
                    alpha = imageAlpha
                },
        )
        // Soft atmospheric blush-twilight edge gradients for high text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to TwilightPlum.copy(alpha = topScrimAlpha),
                        0.26f to Color.Transparent,
                        0.66f to Color.Transparent,
                        1.0f to TwilightPlum.copy(alpha = bottomScrimAlpha),
                    )
                )
        )
    }
}

@Composable
fun TopStoryBar(
    currentScene: SurpriseScene,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = CreamyWhite.copy(alpha = 0.88f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.5.dp, BlushPink),
            shadowElevation = 6.dp,
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = stringResource(R.string.header_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = DeepCherry,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    SurpriseScene.entries.forEach { scene ->
                        val active = scene.index <= currentScene.index
                        val isCurrent = scene == currentScene
                        val dotColor by animateColorAsState(
                            targetValue = if (active) CherryRed else BlushPink,
                            label = "progressDotColor",
                        )
                        val dotWidth by animateFloatAsState(
                            targetValue = if (isCurrent) 18f else 7f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "progressDotWidth",
                        )
                        Box(
                            modifier = Modifier
                                .size(width = dotWidth.dp, height = 6.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = onToggleMute,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = CreamyWhite.copy(alpha = 0.90f),
                contentColor = if (isMuted) CocoaInk.copy(alpha = 0.55f) else CherryRed,
            ),
            modifier = Modifier
                .shadow(6.dp, CircleShape)
                .background(CreamyWhite.copy(alpha = 0.90f), CircleShape)
                .testTag("sound_toggle_button"),
        ) {
            Icon(
                imageVector = if (isMuted) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                contentDescription = stringResource(
                    if (isMuted) R.string.cd_sound_off else R.string.cd_sound_on
                ),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun StoryBubbleCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CreamyWhite.copy(alpha = 0.94f),
    borderColor: Color = BlushPink,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = SoftCherry.copy(alpha = 0.35f),
                spotColor = DeepCherry.copy(alpha = 0.25f),
            ),
        shape = RoundedCornerShape(30.dp),
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun PlayfulActionButton(
    text: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    useGoldStyle: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "buttonPressScale",
    )

    val containerColor = if (useGoldStyle) WarmGold else CherryRed
    val contentColor = if (useGoldStyle) CocoaInk else CreamyWhite
    val borderColor = if (useGoldStyle) CreamyWhite else SoftGold.copy(alpha = 0.85f)

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(2.dp, borderColor),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.55f),
            disabledContentColor = contentColor.copy(alpha = 0.85f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp,
        ),
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .testTag(testTag),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private data class SnowflakeSpec(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val radius: Float,
    val sway: Float,
    val alpha: Float,
)

@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 46,
) {
    val flakes = remember(flakeCount) {
        val rng = Random(2026)
        List(flakeCount) {
            SnowflakeSpec(
                x = rng.nextFloat(),
                phase = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.95f,
                radius = 2.2f + rng.nextFloat() * 5.2f,
                sway = 10f + rng.nextFloat() * 24f,
                alpha = 0.35f + rng.nextFloat() * 0.55f,
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "snowfall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        flakes.forEach { flake ->
            val yNorm = (flake.phase + progress * flake.speed) % 1f
            val y = yNorm * (h + 40f) - 20f
            val x = flake.x * w + sin((yNorm * 4f * PI + flake.phase * 12f)).toFloat() * flake.sway
            drawCircle(
                color = CreamyWhite.copy(alpha = flake.alpha),
                radius = flake.radius,
                center = Offset(x, y),
            )
        }
    }
}

private data class SparkleSpec(
    val x: Float,
    val y: Float,
    val phase: Float,
    val size: Float,
    val isGold: Boolean,
)

@Composable
fun SparkleOverlay(
    modifier: Modifier = Modifier,
    count: Int = 22,
) {
    val sparkles = remember(count) {
        val rng = Random(77)
        List(count) {
            SparkleSpec(
                x = rng.nextFloat(),
                y = 0.05f + rng.nextFloat() * 0.85f,
                phase = rng.nextFloat() * 6.28f,
                size = 6f + rng.nextFloat() * 9f,
                isGold = rng.nextBoolean(),
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "sparkles")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sparkleTime",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        sparkles.forEach { s ->
            val twinkle = ((sin(time + s.phase) + 1f) * 0.5f)
            val alpha = 0.15f + twinkle * 0.78f
            val r = s.size * (0.55f + twinkle * 0.65f)
            val c = if (s.isGold) SoftGold else CreamyWhite
            drawFourPointStar(
                center = Offset(s.x * size.width, s.y * size.height),
                outerRadius = r,
                color = c.copy(alpha = alpha),
            )
        }
    }
}

private data class FloatingHeartSpec(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val size: Float,
    val sway: Float,
    val color: Color,
)

@Composable
fun FloatingHeartsOverlay(
    modifier: Modifier = Modifier,
    heartCount: Int = 18,
) {
    val hearts = remember(heartCount) {
        val rng = Random(314)
        val palette = listOf(SoftCherry, BlushPink, CherryRed, SoftGold, RoseQuartz)
        List(heartCount) { idx ->
            FloatingHeartSpec(
                x = 0.06f + rng.nextFloat() * 0.88f,
                phase = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.85f,
                size = 14f + rng.nextFloat() * 18f,
                sway = 14f + rng.nextFloat() * 26f,
                color = palette[idx % palette.size],
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "floatingHearts")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "floatingHeartsProgress",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        hearts.forEach { heart ->
            val t = (heart.phase + progress * heart.speed) % 1f
            val y = h + 40f - t * (h + 90f)
            val x = heart.x * w + sin(t * 3.5 * PI + heart.phase * 10.0).toFloat() * heart.sway
            val fadeAlpha = when {
                t < 0.12f -> t / 0.12f
                t > 0.82f -> (1f - t) / 0.18f
                else -> 1f
            }.coerceIn(0f, 1f) * 0.78f
            drawHeartShape(
                center = Offset(x, y),
                heartSize = heart.size,
                color = heart.color.copy(alpha = fadeAlpha),
            )
        }
    }
}

private data class BurstParticle(
    val angle: Float,
    val distance: Float,
    val size: Float,
    val isHeart: Boolean,
    val color: Color,
    val spin: Float,
)

@Composable
fun BurstParticlesOverlay(
    triggerId: Int,
    modifier: Modifier = Modifier,
    originYFraction: Float = 0.50f,
    intensity: Int = 26,
) {
    val anim = remember { Animatable(1f) }
    val particles = remember(triggerId, intensity) {
        val rng = Random(triggerId * 997 + 13)
        val colors = listOf(CherryRed, SoftCherry, BlushPink, WarmGold, SoftGold, CreamyWhite)
        List(intensity) { idx ->
            BurstParticle(
                angle = rng.nextFloat() * (2f * PI.toFloat()),
                distance = 0.22f + rng.nextFloat() * 0.48f,
                size = 11f + rng.nextFloat() * 16f,
                isHeart = idx % 2 == 0,
                color = colors[idx % colors.size],
                spin = (rng.nextFloat() - 0.5f) * 360f,
            )
        }
    }

    LaunchedEffect(triggerId) {
        if (triggerId > 0) {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            )
        }
    }

    val p = anim.value
    if (triggerId == 0 || p >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width * 0.5f, size.height * originYFraction)
        val maxSpan = minOf(size.width, size.height) * 0.92f
        val alpha = (1f - p * p).coerceIn(0f, 1f)
        particles.forEach { pt ->
            val r = maxSpan * pt.distance * p
            val gravity = p * p * 120f
            val x = origin.x + cos(pt.angle) * r
            val y = origin.y + sin(pt.angle) * r + gravity
            rotate(degrees = pt.spin * p, pivot = Offset(x, y)) {
                if (pt.isHeart) {
                    drawHeartShape(
                        center = Offset(x, y),
                        heartSize = pt.size * (1f - p * 0.28f),
                        color = pt.color.copy(alpha = alpha),
                    )
                } else {
                    drawFourPointStar(
                        center = Offset(x, y),
                        outerRadius = pt.size * (1f - p * 0.22f),
                        color = pt.color.copy(alpha = alpha),
                    )
                }
            }
        }
    }
}

fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
) {
    val inner = outerRadius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        quadraticTo(center.x + inner * 0.45f, center.y - inner * 0.45f, center.x + outerRadius, center.y)
        quadraticTo(center.x + inner * 0.45f, center.y + inner * 0.45f, center.x, center.y + outerRadius)
        quadraticTo(center.x - inner * 0.45f, center.y + inner * 0.45f, center.x - outerRadius, center.y)
        quadraticTo(center.x - inner * 0.45f, center.y - inner * 0.45f, center.x, center.y - outerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

fun DrawScope.drawHeartShape(
    center: Offset,
    heartSize: Float,
    color: Color,
) {
    val s = heartSize
    val path = Path().apply {
        moveTo(center.x, center.y + s * 0.48f)
        cubicTo(
            center.x - s * 0.92f, center.y - s * 0.08f,
            center.x - s * 0.56f, center.y - s * 0.78f,
            center.x, center.y - s * 0.22f,
        )
        cubicTo(
            center.x + s * 0.56f, center.y - s * 0.78f,
            center.x + s * 0.92f, center.y - s * 0.08f,
            center.x, center.y + s * 0.48f,
        )
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
fun CuteBadgePill(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SoftGold,
    contentColor: Color = CocoaInk,
    borderColor: Color = CreamyWhite,
    iconSpacing: Dp = 0.dp,
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = 4.dp,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 14.dp + iconSpacing, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun GlowAuraCircle(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = 0.65f),
                    color.copy(alpha = 0.22f),
                    Color.Transparent,
                )
            )
        )
    )
}

@Composable
fun AdaptiveStageBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

// Keep HoneyGold referenced neatly for warm accents in future scenes
val AccentHoneyGold: Color = HoneyGold
