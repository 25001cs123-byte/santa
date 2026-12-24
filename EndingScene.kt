package com.example.ui.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BurstParticlesOverlay
import com.example.ui.components.CuteBadgePill
import com.example.ui.components.FloatingHeartsOverlay
import com.example.ui.components.PlayfulActionButton
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.SparkleOverlay
import com.example.ui.components.StoryBubbleCard
import com.example.ui.components.StorySceneBackdrop
import com.example.ui.theme.CherryRed
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamyWhite
import com.example.ui.theme.DeepCherry
import com.example.ui.theme.SoftGold

@Composable
fun EndingScene(
    burstTriggerId: Int,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardPop = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        cardPop.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "endingMood")
    val gentleBounce by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "penguinBounce",
    )
    val warmZoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "penguinZoom",
    )

    Box(modifier = modifier.fillMaxSize()) {
        StorySceneBackdrop(
            drawableRes = R.drawable.img_scene_penguin,
            contentDescription = stringResource(R.string.cd_scene_penguin),
            imageScale = warmZoom,
            imageTranslationY = gentleBounce,
            topScrimAlpha = 0.24f,
            bottomScrimAlpha = 0.48f,
        )

        SnowfallOverlay(flakeCount = 46)
        SparkleOverlay(count = 24)
        FloatingHeartsOverlay(heartCount = 22)

        BurstParticlesOverlay(
            triggerId = burstTriggerId,
            originYFraction = 0.46f,
            intensity = 32,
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
                modifier = Modifier.graphicsLayer {
                    scaleX = 0.88f + cardPop.value * 0.12f
                    scaleY = 0.88f + cardPop.value * 0.12f
                    alpha = cardPop.value.coerceIn(0f, 1f)
                },
                borderColor = SoftGold,
            ) {
                CuteBadgePill(
                    text = stringResource(R.string.scene5_badge),
                    backgroundColor = CherryRed,
                    contentColor = CreamyWhite,
                    borderColor = SoftGold,
                )

                Text(
                    text = stringResource(R.string.scene5_msg),
                    style = MaterialTheme.typography.headlineSmall,
                    color = CocoaInk,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = stringResource(R.string.scene5_signature),
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepCherry,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))

                PlayfulActionButton(
                    text = stringResource(R.string.scene5_replay),
                    onClick = onReplay,
                    useGoldStyle = true,
                    testTag = "replay_button",
                    modifier = Modifier.fillMaxWidth(0.84f),
                )
            }
        }
    }
}
