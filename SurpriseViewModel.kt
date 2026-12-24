package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.model.FinalDeliveryPhase
import com.example.model.GardenItem
import com.example.model.SurpriseScene
import com.example.model.SurpriseUiState
import com.example.model.UnwrapPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SurpriseViewModel : ViewModel() {
    private val soundEffects = SoundEffects()
    private val _uiState = MutableStateFlow(SurpriseUiState())
    val uiState: StateFlow<SurpriseUiState> = _uiState.asStateFlow()

    private var transitionJob: Job? = null

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        soundEffects.isMuted = nextMuted
        _uiState.update { it.copy(isMuted = nextMuted) }
        if (!nextMuted) {
            soundEffects.playButtonPop()
        }
    }

    fun ringDoorbell() {
        if (_uiState.value.doorbellRung) return
        soundEffects.playDoorbell()
        _uiState.update {
            it.copy(
                doorbellRung = true,
                burstTriggerId = it.burstTriggerId + 1,
            )
        }
    }

    fun letSantaIn() {
        soundEffects.playButtonPop()
        _uiState.update {
            it.copy(
                currentScene = SurpriseScene.DELIVERY,
                unwrapPhase = UnwrapPhase.WRAPPED,
            )
        }
    }

    fun unwrapGift() {
        if (_uiState.value.unwrapPhase != UnwrapPhase.WRAPPED) return
        soundEffects.playUnwrapMagic()
        transitionJob?.cancel()
        transitionJob = viewModelScope.launch {
            _uiState.update { it.copy(unwrapPhase = UnwrapPhase.UNTYING) }
            delay(850L)
            _uiState.update {
                it.copy(
                    unwrapPhase = UnwrapPhase.BURSTING,
                    burstTriggerId = it.burstTriggerId + 1,
                )
            }
            delay(1550L)
            _uiState.update {
                it.copy(
                    currentScene = SurpriseScene.GARDEN,
                    activeGardenItem = null,
                )
            }
        }
    }

    fun selectGardenItem(item: GardenItem) {
        val pitchShift = when (item) {
            GardenItem.STAR -> 1.18
            GardenItem.MOON -> 0.94
            GardenItem.FLOWER -> 1.06
            GardenItem.TREE -> 1.00
            GardenItem.GIFT -> 1.25
        }
        soundEffects.playGardenSparkle(pitchShift)
        _uiState.update {
            it.copy(
                activeGardenItem = item,
                discoveredGardenItems = it.discoveredGardenItems + item,
                burstTriggerId = it.burstTriggerId + 1,
            )
        }
    }

    fun dismissGardenBubble() {
        _uiState.update { it.copy(activeGardenItem = null) }
    }

    fun finishGarden() {
        soundEffects.playButtonPop()
        _uiState.update {
            it.copy(
                currentScene = SurpriseScene.FINAL_DELIVERY,
                activeGardenItem = null,
                finalDeliveryPhase = FinalDeliveryPhase.WAITING_TO_OPEN,
            )
        }
    }

    fun openFinalGift() {
        if (_uiState.value.finalDeliveryPhase != FinalDeliveryPhase.WAITING_TO_OPEN) return
        soundEffects.playHeartReveal()
        _uiState.update {
            it.copy(
                finalDeliveryPhase = FinalDeliveryPhase.HEART_REVEALED,
                burstTriggerId = it.burstTriggerId + 1,
            )
        }
    }

    fun waveGoodbye() {
        if (_uiState.value.finalDeliveryPhase == FinalDeliveryPhase.SANTA_LEAVING) return
        soundEffects.playGoodbyeChime()
        transitionJob?.cancel()
        transitionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(finalDeliveryPhase = FinalDeliveryPhase.SANTA_LEAVING)
            }
            delay(1850L)
            _uiState.update {
                it.copy(
                    currentScene = SurpriseScene.ENDING,
                    burstTriggerId = it.burstTriggerId + 1,
                )
            }
        }
    }

    fun replaySurprise() {
        transitionJob?.cancel()
        soundEffects.playButtonPop()
        _uiState.update { state ->
            SurpriseUiState(
                currentScene = SurpriseScene.ARRIVAL,
                isMuted = state.isMuted,
            )
        }
    }

    fun navigateBack() {
        transitionJob?.cancel()
        val current = _uiState.value
        val previous = when (current.currentScene) {
            SurpriseScene.ARRIVAL -> return
            SurpriseScene.DELIVERY -> SurpriseScene.ARRIVAL
            SurpriseScene.GARDEN -> {
                if (current.activeGardenItem != null) {
                    dismissGardenBubble()
                    return
                }
                SurpriseScene.DELIVERY
            }
            SurpriseScene.FINAL_DELIVERY -> SurpriseScene.GARDEN
            SurpriseScene.ENDING -> SurpriseScene.FINAL_DELIVERY
        }
        _uiState.update {
            it.copy(
                currentScene = previous,
                unwrapPhase = UnwrapPhase.WRAPPED,
                finalDeliveryPhase = if (previous == SurpriseScene.FINAL_DELIVERY) {
                    FinalDeliveryPhase.HEART_REVEALED
                } else {
                    FinalDeliveryPhase.WAITING_TO_OPEN
                },
            )
        }
    }
}
