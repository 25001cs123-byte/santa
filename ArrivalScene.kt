package com.example.ui.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BurstParticlesOverlay
import com.example.ui.components.PlayfulActionButton
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.SparkleOverlay
import com.example.ui.components.StoryBubbleCard
import com.example.ui.components.StorySceneBackdrop
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CherryRed
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamyWhite
import com.example.ui.theme.DeepCherry
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmGold
import kotlinx.coroutines.launch

@Composable
fun ArrivalScene(
    doorbellRung: Boolean,
    burstTriggerId: Int,
    onRingDoorbell: () -> Unit,
    onLetSantaIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Santa slowly walks in from the distance on arrival
    val walkProgress = remember { Animatable(0f) }
    val happyHop = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        walkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
        )
    }

    LaunchedEffect(doorbellRung) {
        if (doorbellRung) {
            launch {
                happyHop.animateTo(
                    targetValue = -36f,
                    animationSpec = tween(190, easing = FastOutSlowInEasing),
                )
                happyHop.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "arrivalIdle")
    val gentleBreath by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "santaBreath",
    )
    val bellPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bellPulse",
    )
    val bellWiggle by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bellWiggle",
    )

    val walkScale = 0.94f + walkProgress.value * 0.12f
    val walkShiftY = (1f - walkProgress.value) * -28f + gentleBreath + happyHop.value

    Box(modifier = modifier.fillMaxSize()) {
        StorySceneBackdrop(
            drawableRes = R.drawable.img_scene_arrival,
            contentDescription = stringResource(R.string.cd_scene_arrival),
            imageScale = walkScale,
            imageTranslationY = walkShiftY,
            topScrimAlpha = 0.30f,
            bottomScrimAlpha = 0.56f,
        )

        SnowfallOverlay(flakeCount = 52)
        SparkleOverlay(count = 18)

        BurstParticlesOverlay(
            triggerId = burstTriggerId,
            originYFraction = 0.62f,
            intensity = 24,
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
                    AnimatedContent(
                        targetState = doorbellRung,
                        transitionSpec = {
                            (fadeIn(tween(320)) + scaleIn(initialScale = 0.92f)) togetherWith
                                fadeOut(tween(220))
                        },
                        label = "arrivalMessage",
                    ) { answered ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(
                                    if (answered) R.string.scene1_answered_msg
                                    else R.string.scene1_initial_msg
                                ),
                                style = MaterialTheme.typography.headlineSmall,
                                color = CocoaInk,
                                textAlign = TextAlign.Center,
                            )

                            if (!answered) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(92.dp),
                                ) {
                                    // Glowing expanding ring around doorbell
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .graphicsLayer {
                                                scaleX = bellPulse
                                                scaleY = bellPulse
                                                alpha = (1.28f - bellPulse).coerceIn(0.18f, 0.72f)
                                            }
                                            .clip(CircleShape)
                                            .background(WarmGold)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = CherryRed,
                                        border = BorderStroke(3.dp, SoftGold),
                                        modifier = Modifier
                                            .size(68.dp)
                                            .shadow(10.dp, CircleShape)
                                            .clip(CircleShape)
                                            .clickable(onClick = onRingDoorbell)
                                            .testTag("doorbell_button"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.background(
                                                Brush.radialGradient(
                                                    listOf(CherryRed, DeepCherry)
                                                )
                                            ),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = stringResource(R.string.cd_doorbell),
                                                tint = CreamyWhite,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .graphicsLayer {
                                                        rotationZ = bellWiggle
                                                    },
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = BlushPink.copy(alpha = 0.85f),
                                ) {
                                    Text(
                                        text = stringResource(R.string.scene1_ring_hint),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepCherry,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(4.dp))
                                PlayfulActionButton(
                                    text = stringResource(R.string.scene1_cta),
                                    onClick = onLetSantaIn,
                                    testTag = "let_santa_in_button",
                                    modifier = Modifier.fillMaxWidth(0.86f),
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}
