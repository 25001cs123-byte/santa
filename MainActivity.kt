package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.SurpriseScene
import com.example.ui.components.TopStoryBar
import com.example.ui.scenes.ArrivalScene
import com.example.ui.scenes.DeliveryScene
import com.example.ui.scenes.EndingScene
import com.example.ui.scenes.FinalDeliveryScene
import com.example.ui.scenes.GardenScene
import com.example.ui.theme.SantasDeliveryTheme
import com.example.viewmodel.SurpriseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        setContent {
            SantasDeliveryTheme {
                SantasSecretDeliveryApp()
            }
        }
    }
}

@Composable
fun SantasSecretDeliveryApp(
    viewModel: SurpriseViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.currentScene != SurpriseScene.ARRIVAL || state.activeGardenItem != null) {
        viewModel.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.currentScene,
            transitionSpec = {
                (fadeIn(tween(620)) + scaleIn(initialScale = 1.04f, animationSpec = tween(620))) togetherWith
                    (fadeOut(tween(420)) + scaleOut(targetScale = 0.96f, animationSpec = tween(420)))
            },
            label = "sceneTransition",
            modifier = Modifier.fillMaxSize(),
        ) { scene ->
            when (scene) {
                SurpriseScene.ARRIVAL -> ArrivalScene(
                    doorbellRung = state.doorbellRung,
                    burstTriggerId = state.burstTriggerId,
                    onRingDoorbell = viewModel::ringDoorbell,
                    onLetSantaIn = viewModel::letSantaIn,
                )

                SurpriseScene.DELIVERY -> DeliveryScene(
                    unwrapPhase = state.unwrapPhase,
                    burstTriggerId = state.burstTriggerId,
                    onUnwrapGift = viewModel::unwrapGift,
                )

                SurpriseScene.GARDEN -> GardenScene(
                    discoveredItems = state.discoveredGardenItems,
                    activeItem = state.activeGardenItem,
                    burstTriggerId = state.burstTriggerId,
                    onSelectItem = viewModel::selectGardenItem,
                    onDismissBubble = viewModel::dismissGardenBubble,
                    onFinishExploring = viewModel::finishGarden,
                )

                SurpriseScene.FINAL_DELIVERY -> FinalDeliveryScene(
                    phase = state.finalDeliveryPhase,
                    burstTriggerId = state.burstTriggerId,
                    onOpenFinalGift = viewModel::openFinalGift,
                    onWaveGoodbye = viewModel::waveGoodbye,
                )

                SurpriseScene.ENDING -> EndingScene(
                    burstTriggerId = state.burstTriggerId,
                    onReplay = viewModel::replaySurprise,
                )
            }
        }

        TopStoryBar(
            currentScene = state.currentScene,
            isMuted = state.isMuted,
            onToggleMute = viewModel::toggleMute,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}
