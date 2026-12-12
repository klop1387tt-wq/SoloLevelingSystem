package com.montana.sololevelingsystem.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montana.sololevelingsystem.data.local.MissionEntity
import com.montana.sololevelingsystem.data.local.PlayerEntity
import com.montana.sololevelingsystem.data.repository.MissionRepository
import com.montana.sololevelingsystem.data.repository.PlayerRepository
import com.montana.sololevelingsystem.domain.model.MissionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SystemViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val missionRepository: MissionRepository
) : ViewModel() {

    val playerState: StateFlow<PlayerEntity?> = playerRepository.player
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val missionsState: StateFlow<List<MissionEntity>> = missionRepository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            playerRepository.initializePlayerIfNeeded()
            val currentPlayer = playerRepository.player.first()
            // سیستم در بدو ورود، ۳ ماموریت روزانه میده
            if (missionsState.value.isEmpty()) {
                missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
            }
        }
    }

    fun requestNewMissions() {
        viewModelScope.launch {
            val currentPlayer = playerRepository.player.first()
            missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
        }
    }

    fun acceptMission(missionId: Int) {
        viewModelScope.launch { missionRepository.updateMissionStatus(missionId, MissionStatus.ACTIVE) }
    }

    fun completeMission(mission: MissionEntity) {
        viewModelScope.launch {
            missionRepository.updateMissionStatus(mission.id, MissionStatus.COMPLETED)
            val currentPlayer = playerState.value ?: return@launch
            val newXp = currentPlayer.xp + mission.rewardXp
            var newLevel = currentPlayer.level
            val xpNeeded = 100 * newLevel 
            if (newXp >= xpNeeded) { newLevel++ }
            val newRank = if (newLevel >= 10) "D" else "E"
            playerRepository.updateProgress(newXp, newLevel, newRank)
        }
    }
}
