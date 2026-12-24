package com.example.ui.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UnwrapPhase
import com.example.ui.components.BurstParticlesOverlay
import com.example.ui.components.CuteBadgePill
import com.example.ui.components.GlowAuraCircle
import com.example.ui.components.PlayfulActionButton
import com.example.ui.components.SparkleOverlay
import com.example.ui.components.StoryBubbleCard
import com.example.ui.components.StorySceneBackdrop
import com.example.ui.components.drawFourPointStar
import com.example.ui.components.drawHeartShape
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CherryRed
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamyWhite
import com.example.ui.theme.DeepCherry
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.SoftCherry
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold

@Composable
fun DeliveryScene(
    unwrapPhase: UnwrapPhase,
    burstTriggerId: Int,
    onUnwrapGift: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val untieProgress = remember { Animatable(0f) }
    val lidProgress = remember { Animatable(0f) }

    LaunchedEffect(unwrapPhase) {
        when (unwrapPhase) {
            UnwrapPhase.WRAPPED -> {
                untieProgress.snapTo(0f)
                lidProgress.snapTo(0f)
            }
            UnwrapPhase.UNTYING -> {
                untieProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                )
            }
            UnwrapPhase.BURSTING -> {
                untieProgress.snapTo(1f)
                lidProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "deliveryGlow")
    val softZoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "deliveryZoom",
    )
    val giftWiggle by infiniteTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "giftWiggle",
    )

    val burstOverlayAlpha = lidProgress.value.coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize()) {
        StorySceneBackdrop(
            drawableRes = R.drawable.img_scene_delivery,
            contentDescription = stringResource(R.string.cd_scene_delivery),
            imageScale = softZoom + (lidProgress.value * 0.08f),
            topScrimAlpha = 0.25f,
            bottomScrimAlpha = 0.56f,
        )

        SparkleOverlay(count = 26)

        // Interactive animated gift overlay during unwrapping/bursting
        if (unwrapPhase != UnwrapPhase.WRAPPED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (untieProgress.value * 1.4f).coerceIn(0f, 1f) },
                contentAlignment = Alignment.Center,
            ) {
                GlowAuraCircle(
                    color = SoftGold,
                    modifier = Modifier.size(340.dp),
                )
                AnimatedUnwrappingGift(
                    untieProgress = untieProgress.value,
                    lidProgress = lidProgress.value,
                    modifier = Modifier
                        .size(230.dp)
                        .graphicsLayer {
                            if (unwrapPhase == UnwrapPhase.UNTYING) {
                                rotationZ = giftWiggle * 2.5f
                            }
                        },
                )
            }
        }

        // Golden transition glow blooming outward as gift bursts open
        if (burstOverlayAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = burstOverlayAlpha * 0.42f },
                contentAlignment = Alignment.Center,
            ) {
                GlowAuraCircle(
                    color = BlushPink,
                    modifier = Modifier.size(560.dp),
                )
            }
        }

        BurstParticlesOverlay(
            triggerId = burstTriggerId,
            originYFraction = 0.48f,
            intensity = 42,
        )

        // Tap anywhere near the gift box in the room to unwrap it too
        if (unwrapPhase == UnwrapPhase.WRAPPED) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(240.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onUnwrapGift,
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StoryBubbleCard(
                content = {
                    CuteBadgePill(
                        text = stringResource(R.string.scene2_title),
                        backgroundColor = SoftGold,
                        contentColor = CocoaInk,
                    )

                    AnimatedContent(
                        targetState = unwrapPhase == UnwrapPhase.WRAPPED,
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                        label = "deliveryCopy",
                    ) { isWrapped ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (isWrapped) {
                                Text(
                                    text = stringResource(R.string.scene2_msg_1),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = CocoaInk,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(R.string.scene2_msg_2),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = DeepCherry,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                PlayfulActionButton(
                                    text = stringResource(R.string.scene2_cta),
                                    onClick = onUnwrapGift,
                                    testTag = "unwrap_gift_button",
                                    modifier = Modifier.fillMaxWidth(0.86f),
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.scene2_unwrapping),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = DeepCherry,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun AnimatedUnwrappingGift(
    untieProgress: Float,
    lidProgress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val boxW = w * 0.64f
        val boxH = h * 0.44f
        val boxLeft = (w - boxW) * 0.5f
        val boxTop = h * 0.44f

        // Soft shadow
        drawOval(
            color = CocoaInk.copy(alpha = 0.25f),
            topLeft = Offset(boxLeft - w * 0.04f, boxTop + boxH - h * 0.04f),
            size = Size(boxW + w * 0.08f, h * 0.09f),
        )

        // Inner radiant glow visible when lid opens
        if (lidProgress > 0.02f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CreamyWhite,
                        SoftGold.copy(alpha = 0.85f * lidProgress),
                        SoftCherry.copy(alpha = 0.35f * lidProgress),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, boxTop + h * 0.02f),
                    radius = w * (0.28f + lidProgress * 0.24f),
                ),
                center = Offset(w * 0.5f, boxTop + h * 0.02f),
                radius = w * (0.28f + lidProgress * 0.24f),
            )
        }

        // Box body (deep cherry red)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(CherryRed, DeepCherry),
                start = Offset(boxLeft, boxTop),
                end = Offset(boxLeft + boxW, boxTop + boxH),
            ),
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(24f, 24f),
        )

        // Vertical golden ribbon (splits and loosens as untieProgress -> 1)
        val ribbonSpread = untieProgress * w * 0.11f
        val ribbonAlpha = (1f - untieProgress * 0.72f).coerceIn(0f, 1f)
        val ribbonW = boxW * 0.15f
        drawRect(
            brush = Brush.verticalGradient(listOf(SoftGold, WarmGold, HoneyGold)),
            topLeft = Offset(w * 0.5f - ribbonW * 0.5f - ribbonSpread, boxTop),
            size = Size(ribbonW * 0.55f, boxH),
            alpha = ribbonAlpha,
        )
        drawRect(
            brush = Brush.verticalGradient(listOf(SoftGold, WarmGold, HoneyGold)),
            topLeft = Offset(w * 0.5f + ribbonSpread - ribbonW * 0.05f, boxTop),
            size = Size(ribbonW * 0.55f, boxH),
            alpha = ribbonAlpha,
        )

        // Emerging floating heart & stars from inside the open box
        if (lidProgress > 0.08f) {
            val rise = lidProgress * h * 0.34f
            drawHeartShape(
                center = Offset(w * 0.5f, boxTop - rise * 0.72f),
                heartSize = 36f * lidProgress + 16f,
                color = SoftCherry,
            )
            drawFourPointStar(
                center = Offset(w * 0.34f, boxTop - rise * 0.95f),
                outerRadius = 18f * lidProgress,
                color = SoftGold,
            )
            drawFourPointStar(
                center = Offset(w * 0.66f, boxTop - rise * 0.85f),
                outerRadius = 15f * lidProgress,
                color = CreamyWhite,
            )
        }

        // Gift lid (tilts and lifts off smoothly)
        val lidW = boxW + w * 0.07f
        val lidH = h * 0.13f
        val lidLeft = (w - lidW) * 0.5f
        val lidTop = boxTop - lidH * 0.52f - lidProgress * h * 0.36f
        val lidAngle = -lidProgress * 32f
        val lidShiftX = -lidProgress * w * 0.14f

        rotate(degrees = lidAngle, pivot = Offset(lidLeft + lidShiftX, lidTop + lidH * 0.5f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(SoftCherry, CherryRed, DeepCherry)),
                topLeft = Offset(lidLeft + lidShiftX, lidTop),
                size = Size(lidW, lidH),
                cornerRadius = CornerRadius(18f, 18f),
            )
            drawRect(
                brush = Brush.horizontalGradient(listOf(HoneyGold, SoftGold, WarmGold)),
                topLeft = Offset(w * 0.5f - ribbonW * 0.5f + lidShiftX, lidTop),
                size = Size(ribbonW, lidH),
                alpha = ribbonAlpha,
            )
        }

        // Golden bow (jumps off spinning upward!)
        val bowJumpY = untieProgress * h * 0.42f + lidProgress * h * 0.16f
        val bowJumpX = untieProgress * w * 0.22f
        val bowSpin = untieProgress * 220f
        val bowAlpha = (1f - lidProgress * 0.9f).coerceIn(0f, 1f)
        val bowCenter = Offset(w * 0.5f + bowJumpX, boxTop - lidH * 0.55f - bowJumpY)

        rotate(degrees = bowSpin, pivot = bowCenter) {
            val leftLoop = Path().apply {
                moveTo(bowCenter.x, bowCenter.y)
                cubicTo(
                    bowCenter.x - w * 0.22f, bowCenter.y - h * 0.18f,
                    bowCenter.x - w * 0.26f, bowCenter.y + h * 0.04f,
                    bowCenter.x, bowCenter.y,
                )
                close()
            }
            val rightLoop = Path().apply {
                moveTo(bowCenter.x, bowCenter.y)
                cubicTo(
                    bowCenter.x + w * 0.22f, bowCenter.y - h * 0.18f,
                    bowCenter.x + w * 0.26f, bowCenter.y + h * 0.04f,
                    bowCenter.x, bowCenter.y,
                )
                close()
            }
            drawPath(leftLoop, color = WarmGold.copy(alpha = bowAlpha))
            drawPath(rightLoop, color = SoftGold.copy(alpha = bowAlpha))
            drawCircle(
                color = HoneyGold.copy(alpha = bowAlpha),
                radius = w * 0.052f,
                center = bowCenter,
            )
        }
    }
}
