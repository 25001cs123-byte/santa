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
import androidx.compose.animation.scaleIn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FinalDeliveryPhase
import com.example.ui.components.BurstParticlesOverlay
import com.example.ui.components.CuteBadgePill
import com.example.ui.components.FloatingHeartsOverlay
import com.example.ui.components.GlowAuraCircle
import com.example.ui.components.PlayfulActionButton
import com.example.ui.components.SnowfallOverlay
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
import com.example.ui.theme.SoftCherry
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold

@Composable
fun FinalDeliveryScene(
    phase: FinalDeliveryPhase,
    burstTriggerId: Int,
    onOpenFinalGift: () -> Unit,
    onWaveGoodbye: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val heartReveal = remember { Animatable(0f) }
    val goodbyeWalk = remember { Animatable(0f) }

    LaunchedEffect(phase) {
        when (phase) {
            FinalDeliveryPhase.WAITING_TO_OPEN -> {
                heartReveal.snapTo(0f)
                goodbyeWalk.snapTo(0f)
            }
            FinalDeliveryPhase.HEART_REVEALED -> {
                heartReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
            FinalDeliveryPhase.SANTA_LEAVING -> {
                goodbyeWalk.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1750, easing = FastOutSlowInEasing),
                )
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "finalHeart")
    val heartPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartPulse",
    )
    val floatBob by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartBob",
    )

    // Smooth walk-away effect into the snowy twilight distance
    val backdropScale = 1.03f - goodbyeWalk.value * 0.14f
    val backdropAlpha = (1f - goodbyeWalk.value * 0.72f).coerceIn(0.28f, 1f)
    val backdropShiftY = -goodbyeWalk.value * 44f

    Box(modifier = modifier.fillMaxSize()) {
        StorySceneBackdrop(
            drawableRes = R.drawable.img_scene_sleigh,
            contentDescription = stringResource(R.string.cd_scene_sleigh),
            imageScale = backdropScale,
            imageTranslationY = backdropShiftY,
            imageAlpha = backdropAlpha,
            topScrimAlpha = 0.25f,
            bottomScrimAlpha = 0.56f,
        )

        SnowfallOverlay(flakeCount = 48)
        SparkleOverlay(count = 24)

        if (phase != FinalDeliveryPhase.WAITING_TO_OPEN) {
            FloatingHeartsOverlay(heartCount = 16)
        }

        // Radiant glowing heart revealed gently in front of the viewer
        if (phase == FinalDeliveryPhase.HEART_REVEALED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 140.dp),
                contentAlignment = Alignment.Center,
            ) {
                GlowAuraCircle(
                    color = SoftGold,
                    modifier = Modifier
                        .size(290.dp)
                        .graphicsLayer {
                            scaleX = heartReveal.value * heartPulse
                            scaleY = heartReveal.value * heartPulse
                            alpha = heartReveal.value * 0.90f
                        },
                )
                GlowingHeartArtwork(
                    modifier = Modifier
                        .size(164.dp)
                        .graphicsLayer {
                            scaleX = heartReveal.value * heartPulse
                            scaleY = heartReveal.value * heartPulse
                            translationY = floatBob - (1f - heartReveal.value) * 60f
                        },
                )
            }
        }

        // Also allow tapping directly near Santa's glowing gift in the center
        if (phase == FinalDeliveryPhase.WAITING_TO_OPEN) {
            val giftDesc = stringResource(R.string.cd_final_gift)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(190.dp)
                    .semantics { contentDescription = giftDesc }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenFinalGift,
                    )
            )
        }

        BurstParticlesOverlay(
            triggerId = burstTriggerId,
            originYFraction = 0.44f,
            intensity = 34,
        )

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
                        text = stringResource(R.string.scene4_title),
                        backgroundColor = BlushPink,
                        contentColor = DeepCherry,
                    )

                    AnimatedContent(
                        targetState = phase,
                        transitionSpec = {
                            (fadeIn(tween(340)) + scaleIn(initialScale = 0.92f)) togetherWith
                                fadeOut(tween(220))
                        },
                        label = "finalDeliveryCard",
                    ) { currentPhase ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            when (currentPhase) {
                                FinalDeliveryPhase.WAITING_TO_OPEN -> {
                                    Text(
                                        text = stringResource(R.string.scene4_prompt),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = CocoaInk,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    PlayfulActionButton(
                                        text = stringResource(R.string.scene4_open_cta),
                                        onClick = onOpenFinalGift,
                                        useGoldStyle = true,
                                        testTag = "open_final_gift_button",
                                        modifier = Modifier.fillMaxWidth(0.86f),
                                    )
                                }

                                FinalDeliveryPhase.HEART_REVEALED -> {
                                    Text(
                                        text = stringResource(R.string.scene4_msg_1),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = DeepCherry,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = stringResource(R.string.scene4_msg_2),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = CocoaInk,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = stringResource(R.string.scene4_msg_3),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = CocoaInk,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    PlayfulActionButton(
                                        text = stringResource(R.string.scene4_wave_cta),
                                        onClick = onWaveGoodbye,
                                        testTag = "wave_goodbye_button",
                                        modifier = Modifier.fillMaxWidth(0.88f),
                                    )
                                }

                                FinalDeliveryPhase.SANTA_LEAVING -> {
                                    Text(
                                        text = stringResource(R.string.scene4_bye_note),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = DeepCherry,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun GlowingHeartArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.52f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CreamyWhite,
                    SoftGold.copy(alpha = 0.72f),
                    BlushPink.copy(alpha = 0.45f),
                    Color.Transparent,
                ),
                center = c,
                radius = w * 0.52f,
            ),
            radius = w * 0.52f,
            center = c,
        )
        drawHeartShape(
            center = c,
            heartSize = size.minDimension * 0.58f,
            color = CherryRed,
        )
        drawHeartShape(
            center = Offset(c.x - w * 0.04f, c.y - h * 0.05f),
            heartSize = size.minDimension * 0.42f,
            color = SoftCherry,
        )
        drawCircle(
            color = CreamyWhite.copy(alpha = 0.78f),
            radius = w * 0.055f,
            center = Offset(c.x - w * 0.14f, c.y - h * 0.12f),
        )
        drawFourPointStar(
            center = Offset(c.x + w * 0.28f, c.y - h * 0.26f),
            outerRadius = w * 0.11f,
            color = CreamyWhite,
        )
        drawFourPointStar(
            center = Offset(c.x - w * 0.30f, c.y + h * 0.16f),
            outerRadius = w * 0.085f,
            color = SoftGold,
        )
    }
}
