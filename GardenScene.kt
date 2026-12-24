package com.example.ui.scenes

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GardenItem
import com.example.ui.components.BurstParticlesOverlay
import com.example.ui.components.CuteBadgePill
import com.example.ui.components.GlowAuraCircle
import com.example.ui.components.PlayfulActionButton
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.SparkleOverlay
import com.example.ui.components.StoryBubbleCard
import com.example.ui.components.StorySceneBackdrop
import com.example.ui.components.drawFourPointStar
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CherryRed
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamyWhite
import com.example.ui.theme.DeepCherry
import com.example.ui.theme.DeepPine
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.PetalPink
import com.example.ui.theme.PineGreen
import com.example.ui.theme.RoseQuartz
import com.example.ui.theme.SoftCherry
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TwilightPlum
import com.example.ui.theme.WarmGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GardenScene(
    discoveredItems: Set<GardenItem>,
    activeItem: GardenItem?,
    burstTriggerId: Int,
    onSelectItem: (GardenItem) -> Unit,
    onDismissBubble: () -> Unit,
    onFinishExploring: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allFound = discoveredItems.size == GardenItem.entries.size

    val infiniteTransition = rememberInfiniteTransition(label = "gardenWorld")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "starPulse",
    )
    val starSpin by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "starSpin",
    )
    val moonSway by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "moonSway",
    )
    val flowerSway by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "flowerSway",
    )
    val treeJingle by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "treeJingle",
    )
    val giftHop by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "giftHop",
    )
    val fairyBlink by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "fairyBlink",
    )

    Box(modifier = modifier.fillMaxSize()) {
        StorySceneBackdrop(
            drawableRes = R.drawable.img_scene_garden,
            contentDescription = stringResource(R.string.cd_scene_garden),
            imageScale = 1.02f,
            topScrimAlpha = 0.25f,
            bottomScrimAlpha = 0.42f,
        )

        SnowfallOverlay(flakeCount = 40)
        SparkleOverlay(count = 20)

        // Header badge & discovered counter right under the top story bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 62.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CuteBadgePill(
                text = stringResource(R.string.scene3_title),
                backgroundColor = CreamyWhite.copy(alpha = 0.92f),
                contentColor = DeepCherry,
                borderColor = BlushPink,
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (allFound) SoftGold else BlushPink.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, CreamyWhite),
                shadowElevation = 4.dp,
            ) {
                Text(
                    text = if (allFound) {
                        "All 5 surprises found! ✨"
                    } else {
                        stringResource(R.string.scene3_progress, discoveredItems.size)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CocoaInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                )
            }
        }

        // Interactive miniature garden objects laid out fluidly with BoxWithConstraints
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
        ) {
            val w = maxWidth
            val h = maxHeight

            // 1. Glowing Star (upper left sky)
            GardenInteractiveNode(
                item = GardenItem.STAR,
                discovered = GardenItem.STAR in discoveredItems,
                isActive = activeItem == GardenItem.STAR,
                glowColor = SoftGold,
                onClick = { onSelectItem(GardenItem.STAR) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = w * 0.12f, y = h * 0.24f)
                    .graphicsLayer {
                        scaleX = starPulse
                        scaleY = starPulse
                        rotationZ = starSpin
                    },
            ) {
                GlowingStarArt(modifier = Modifier.size(66.dp))
            }

            // 2. Glowing Crescent Moon (upper right sky)
            GardenInteractiveNode(
                item = GardenItem.MOON,
                discovered = GardenItem.MOON in discoveredItems,
                isActive = activeItem == GardenItem.MOON,
                glowColor = SoftGold,
                onClick = { onSelectItem(GardenItem.MOON) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = -w * 0.12f, y = h * 0.22f)
                    .graphicsLayer {
                        rotationZ = moonSway
                    },
            ) {
                CrescentMoonArt(modifier = Modifier.size(68.dp))
            }

            // 3. Blooming Winter Flower (mid-left snowy meadow)
            GardenInteractiveNode(
                item = GardenItem.FLOWER,
                discovered = GardenItem.FLOWER in discoveredItems,
                isActive = activeItem == GardenItem.FLOWER,
                glowColor = SoftCherry,
                onClick = { onSelectItem(GardenItem.FLOWER) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = w * 0.08f, y = h * 0.48f)
                    .graphicsLayer {
                        rotationZ = flowerSway
                        transformOrigin = TransformOrigin(0.5f, 0.9f)
                    },
            ) {
                BloomingFlowerArt(
                    bloomScale = 0.96f + (starPulse - 0.92f) * 0.4f,
                    modifier = Modifier.size(68.dp),
                )
            }

            // 4. Cute Snow-Covered Tree (mid-right snowy meadow)
            GardenInteractiveNode(
                item = GardenItem.TREE,
                discovered = GardenItem.TREE in discoveredItems,
                isActive = activeItem == GardenItem.TREE,
                glowColor = SoftGold,
                onClick = { onSelectItem(GardenItem.TREE) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = -w * 0.07f, y = h * 0.46f)
                    .graphicsLayer {
                        rotationZ = treeJingle
                        transformOrigin = TransformOrigin(0.5f, 0.92f)
                    },
            ) {
                SnowyTreeArt(
                    blink = fairyBlink,
                    modifier = Modifier.size(78.dp),
                )
            }

            // 5. Tiny Red Gift Box (center snowy clearing)
            GardenInteractiveNode(
                item = GardenItem.GIFT,
                discovered = GardenItem.GIFT in discoveredItems,
                isActive = activeItem == GardenItem.GIFT,
                glowColor = BlushPink,
                onClick = { onSelectItem(GardenItem.GIFT) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = h * 0.58f + giftHop.dp),
            ) {
                MiniGiftArt(modifier = Modifier.size(70.dp))
            }
        }

        BurstParticlesOverlay(
            triggerId = burstTriggerId,
            originYFraction = 0.48f,
            intensity = 22,
        )

        // Rounded Popup Bubble when an object is tapped
        AnimatedVisibility(
            visible = activeItem != null,
            enter = fadeIn(tween(180)) + scaleIn(
                initialScale = 0.80f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TwilightPlum.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissBubble,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val item = activeItem ?: return@Box
                StoryBubbleCard(
                    modifier = Modifier
                        .padding(horizontal = 26.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .testTag("garden_message_bubble"),
                    containerColor = CreamyWhite,
                    borderColor = SoftGold,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CuteBadgePill(
                            text = "${item.emoji} ${item.label}",
                            backgroundColor = PetalPink,
                            contentColor = DeepCherry,
                            borderColor = BlushPink,
                        )
                        IconButton(
                            onClick = onDismissBubble,
                            modifier = Modifier.testTag("close_garden_bubble_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close_bubble),
                                tint = CocoaInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(item.messageRes),
                        style = MaterialTheme.typography.headlineSmall,
                        color = CocoaInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
        }

        // Bottom exploration CTA bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!allFound && activeItem == null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = CreamyWhite.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, BlushPink),
                ) {
                    Text(
                        text = stringResource(R.string.scene3_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CocoaInk,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    )
                }
            }
            PlayfulActionButton(
                text = stringResource(R.string.scene3_cta),
                onClick = onFinishExploring,
                useGoldStyle = allFound,
                testTag = "explored_garden_button",
                modifier = Modifier.fillMaxWidth(0.78f),
            )
        }
    }
}

@Composable
private fun GardenInteractiveNode(
    item: GardenItem,
    discovered: Boolean,
    isActive: Boolean,
    glowColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    artwork: @Composable () -> Unit,
) {
    val desc = stringResource(item.contentDescRes)
    val tapScale by animateFloatAsState(
        targetValue = if (isActive) 1.15f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gardenItemScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer {
                scaleX = tapScale
                scaleY = tapScale
            }
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = desc }
            .testTag("garden_item_${item.id}")
            .padding(6.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(86.dp),
        ) {
            GlowAuraCircle(
                color = if (discovered) SoftGold else glowColor,
                modifier = Modifier.size(86.dp),
            )
            artwork()
            if (discovered) {
                Surface(
                    shape = CircleShape,
                    color = WarmGold,
                    border = BorderStroke(1.5.dp, CreamyWhite),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = CocoaInk,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            color = CreamyWhite.copy(alpha = 0.88f),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, if (discovered) WarmGold else BlushPink),
            shadowElevation = 3.dp,
        ) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelMedium,
                color = CocoaInk,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun GlowingStarArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val outerR = size.minDimension * 0.44f
        val innerR = outerR * 0.48f
        val path = Path().apply {
            for (i in 0 until 10) {
                val angle = -PI / 2.0 + i * PI / 5.0
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + cos(angle).toFloat() * r
                val y = cy + sin(angle).toFloat() * r
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(CreamyWhite, SoftGold, WarmGold, HoneyGold),
                center = Offset(cx - outerR * 0.16f, cy - outerR * 0.18f),
                radius = outerR * 1.15f,
            ),
        )
        drawCircle(
            color = CreamyWhite.copy(alpha = 0.8f),
            radius = outerR * 0.16f,
            center = Offset(cx - outerR * 0.15f, cy - outerR * 0.18f),
        )
        drawFourPointStar(
            center = Offset(cx + outerR * 0.65f, cy - outerR * 0.52f),
            outerRadius = outerR * 0.22f,
            color = CreamyWhite,
        )
    }
}

@Composable
private fun CrescentMoonArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.50f
        val cy = h * 0.50f
        val r = size.minDimension * 0.39f
        val crescent = Path().apply {
            moveTo(cx + r * 0.25f, cy - r * 0.94f)
            cubicTo(
                cx - r * 1.15f, cy - r * 0.82f,
                cx - r * 1.12f, cy + r * 0.88f,
                cx + r * 0.32f, cy + r * 0.94f,
            )
            cubicTo(
                cx - r * 0.36f, cy + r * 0.66f,
                cx - r * 0.38f, cy - r * 0.62f,
                cx + r * 0.25f, cy - r * 0.94f,
            )
            close()
        }
        drawPath(
            path = crescent,
            brush = Brush.linearGradient(
                colors = listOf(CreamyWhite, SoftGold, WarmGold),
                start = Offset(cx - r, cy - r),
                end = Offset(cx + r * 0.5f, cy + r),
            ),
        )
        drawFourPointStar(
            center = Offset(cx + r * 0.48f, cy - r * 0.24f),
            outerRadius = r * 0.25f,
            color = SoftGold,
        )
        drawCircle(
            color = BlushPink.copy(alpha = 0.65f),
            radius = r * 0.12f,
            center = Offset(cx - r * 0.38f, cy + r * 0.18f),
        )
    }
}

@Composable
private fun BloomingFlowerArt(bloomScale: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        // Stem
        drawRoundRect(
            color = DeepPine,
            topLeft = Offset(cx - w * 0.045f, h * 0.52f),
            size = Size(w * 0.09f, h * 0.40f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        // Leaves
        val leftLeaf = Path().apply {
            moveTo(cx, h * 0.84f)
            cubicTo(w * 0.14f, h * 0.80f, w * 0.14f, h * 0.58f, cx, h * 0.72f)
            close()
        }
        val rightLeaf = Path().apply {
            moveTo(cx, h * 0.84f)
            cubicTo(w * 0.86f, h * 0.80f, w * 0.86f, h * 0.58f, cx, h * 0.72f)
            close()
        }
        drawPath(leftLeaf, color = PineGreen)
        drawPath(rightLeaf, color = PineGreen)

        // Plump clay tulip petals
        val p = bloomScale
        val petalH = h * 0.38f * p
        val petalCenterY = h * 0.38f
        drawOval(
            color = RoseQuartz,
            topLeft = Offset(cx - w * 0.30f * p, petalCenterY - petalH * 0.42f),
            size = Size(w * 0.34f * p, petalH),
        )
        drawOval(
            color = BlushPink,
            topLeft = Offset(cx - w * 0.04f * p, petalCenterY - petalH * 0.42f),
            size = Size(w * 0.34f * p, petalH),
        )
        drawOval(
            brush = Brush.verticalGradient(listOf(CreamyWhite, BlushPink, SoftCherry)),
            topLeft = Offset(cx - w * 0.19f * p, petalCenterY - petalH * 0.58f),
            size = Size(w * 0.38f * p, petalH * 1.12f),
        )
        drawCircle(
            color = SoftGold,
            radius = w * 0.07f,
            center = Offset(cx, petalCenterY - petalH * 0.14f),
        )
    }
}

@Composable
private fun SnowyTreeArt(blink: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Trunk
        drawRoundRect(
            color = CocoaInk,
            topLeft = Offset(cx - w * 0.09f, h * 0.78f),
            size = Size(w * 0.18f, h * 0.17f),
            cornerRadius = CornerRadius(10f, 10f),
        )

        // Layered rounded clay pine tiers
        fun drawTier(topY: Float, bottomY: Float, halfW: Float, color: Color) {
            val path = Path().apply {
                moveTo(cx, topY)
                lineTo(cx + halfW, bottomY)
                quadraticTo(cx, bottomY + h * 0.07f, cx - halfW, bottomY)
                close()
            }
            drawPath(path, color = color)
            // Fluffy snow cap
            val snow = Path().apply {
                moveTo(cx, topY)
                lineTo(cx + halfW * 0.58f, topY + (bottomY - topY) * 0.46f)
                quadraticTo(cx, topY + (bottomY - topY) * 0.58f, cx - halfW * 0.58f, topY + (bottomY - topY) * 0.46f)
                close()
            }
            drawPath(snow, color = CreamyWhite)
        }

        drawTier(h * 0.44f, h * 0.80f, w * 0.38f, DeepPine)
        drawTier(h * 0.28f, h * 0.60f, w * 0.31f, PineGreen)
        drawTier(h * 0.12f, h * 0.40f, w * 0.22f, PineGreen)

        // Tiny fairy lights
        drawCircle(
            color = SoftGold.copy(alpha = 0.45f + blink * 0.55f),
            radius = w * 0.048f,
            center = Offset(cx - w * 0.14f, h * 0.52f),
        )
        drawCircle(
            color = BlushPink.copy(alpha = 0.45f + (1f - blink) * 0.55f),
            radius = w * 0.045f,
            center = Offset(cx + w * 0.16f, h * 0.64f),
        )
        drawCircle(
            color = WarmGold.copy(alpha = 0.5f + blink * 0.5f),
            radius = w * 0.042f,
            center = Offset(cx - w * 0.06f, h * 0.72f),
        )
        // Cute star topper
        drawFourPointStar(
            center = Offset(cx, h * 0.10f),
            outerRadius = w * 0.12f,
            color = WarmGold,
        )
    }
}

@Composable
private fun MiniGiftArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val boxW = w * 0.68f
        val boxH = h * 0.46f
        val left = (w - boxW) * 0.5f
        val top = h * 0.38f

        // Shadow
        drawOval(
            color = CocoaInk.copy(alpha = 0.24f),
            topLeft = Offset(left - w * 0.04f, top + boxH - h * 0.04f),
            size = Size(boxW + w * 0.08f, h * 0.10f),
        )
        // Box body
        drawRoundRect(
            brush = Brush.linearGradient(listOf(CherryRed, DeepCherry)),
            topLeft = Offset(left, top),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(14f, 14f),
        )
        // Golden ribbon vertical
        val ribW = boxW * 0.20f
        drawRect(
            brush = Brush.verticalGradient(listOf(SoftGold, WarmGold)),
            topLeft = Offset(w * 0.5f - ribW * 0.5f, top),
            size = Size(ribW, boxH),
        )
        // Lid
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SoftCherry, CherryRed)),
            topLeft = Offset(left - w * 0.04f, top - h * 0.10f),
            size = Size(boxW + w * 0.08f, h * 0.16f),
            cornerRadius = CornerRadius(12f, 12f),
        )
        drawRect(
            color = SoftGold,
            topLeft = Offset(w * 0.5f - ribW * 0.5f, top - h * 0.10f),
            size = Size(ribW, h * 0.16f),
        )
        // Bow loops
        val bowY = top - h * 0.10f
        drawOval(
            color = WarmGold,
            topLeft = Offset(w * 0.5f - w * 0.24f, bowY - h * 0.15f),
            size = Size(w * 0.24f, h * 0.17f),
        )
        drawOval(
            color = SoftGold,
            topLeft = Offset(w * 0.5f, bowY - h * 0.15f),
            size = Size(w * 0.24f, h * 0.17f),
        )
        drawCircle(
            color = HoneyGold,
            radius = w * 0.065f,
            center = Offset(w * 0.5f, bowY - h * 0.05f),
        )
    }
}
