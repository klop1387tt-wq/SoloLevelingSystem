package com.montana.sololevelingsystem.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montana.sololevelingsystem.data.local.MissionEntity
import com.montana.sololevelingsystem.data.local.PlayerEntity
import com.montana.sololevelingsystem.data.repository.MissionRepository
import com.montana.sololevelingsystem.data.repository.PlayerRepository
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.domain.model.MissionType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SystemViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playerRepository: PlayerRepository,
    private val missionRepository: MissionRepository
) : ViewModel() {

    val playerState: StateFlow<PlayerEntity?> = playerRepository.player
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val missionsState: StateFlow<List<MissionEntity>> = missionRepository.missions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _timeLeft = MutableStateFlow(0L)
    val timeLeft: StateFlow<Long> = _timeLeft

    private val _penaltyActive = MutableStateFlow(false)
    val penaltyActive: StateFlow<Boolean> = _penaltyActive

    init {
        viewModelScope.launch {
            playerRepository.initializePlayerIfNeeded()
            
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val prefs = context.getSharedPreferences("solo_prefs", Context.MODE_PRIVATE)
            val lastMissionDate = prefs.getString("last_mission_date", "")
            val isPenaltySaved = prefs.getBoolean("is_penalty", false)

            // اگر روز عوض شده و در حالت مجازات نیستیم، ماموریت جدید بده
            if (lastMissionDate != today && !isPenaltySaved) {
                val currentPlayer = playerRepository.player.first()
                missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
                prefs.edit().putString("last_mission_date", today).apply()
                prefs.edit().putLong("mission_start_time", System.currentTimeMillis()).apply()
            }
            
            _penaltyActive.value = isPenaltySaved
            startTimer()
        }
    }

    private fun startTimer() {
        viewModelScope.launch {
            val prefs = context.getSharedPreferences("solo_prefs", Context.MODE_PRIVATE)
            
            while (true) {
                val currentTime = System.currentTimeMillis()
                val isPenalty = prefs.getBoolean("is_penalty", false)
                
                if (!isPenalty) {
                    // فاز اول: ۲۴ ساعت برای ماموریت‌های روزانه
                    val startTime = prefs.getLong("mission_start_time", currentTime)
                    val targetTime = startTime + TimeUnit.HOURS.toMillis(24)
                    val diff = targetTime - currentTime
                    
                    if (diff > 0) {
                        _timeLeft.value = diff / 1000
                    } else {
                        // پایان زمان! مجازات فعال میشه
                        _timeLeft.value = 0
                        _penaltyActive.value = true
                        applyPenalty()
                        prefs.edit().putBoolean("is_penalty", true)
                            .putLong("penalty_start_time", currentTime).apply()
                    }
                } else {
                    // فاز دوم: ۴ ساعت زمان مجازات
                    _penaltyActive.value = true
                    val penaltyStart = prefs.getLong("penalty_start_time", currentTime)
                    val penaltyTarget = penaltyStart + TimeUnit.HOURS.toMillis(4)
                    val diff = penaltyTarget - currentTime
                    
                    if (diff > 0) {
                        _timeLeft.value = diff / 1000
                    } else {
                        // پایان زمان مجازات! روز بعد شروع میشه
                        _timeLeft.value = 0
                        _penaltyActive.value = false
                        prefs.edit().putBoolean("is_penalty", false).apply()
                        
                        val currentPlayer = playerRepository.player.first()
                        missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
                        
                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        prefs.edit().putString("last_mission_date", today)
                            .putLong("mission_start_time", currentTime).apply()
                    }
                }
                delay(1000)
            }
        }
    }

    private suspend fun applyPenalty() {
        val existingMissions = missionRepository.missions.first()
        if (existingMissions.any { it.title == "مجازات سیستم (Penalty)" }) return

        val penaltyMission = MissionEntity(
            title = "مجازات سیستم (Penalty)",
            description = "شما ماموریت‌ها را تکمیل نکردید! سیستم دستور می‌دهد ۳۰ کیلومتر بدوید. (۴ ساعت فرصت دارید)",
            type = MissionType.MAIN,
            difficulty = "S",
            status = MissionStatus.PENDING,
            rewardXp = 0,
            rewardGold = 0
        )
        missionRepository.insertSingleMission(penaltyMission)
    }

    fun requestNewMissions() {
        viewModelScope.launch {
            val currentPlayer = playerRepository.player.first()
            missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
            context.getSharedPreferences("solo_prefs", Context.MODE_PRIVATE)
                .edit().putLong("mission_start_time", System.currentTimeMillis()).apply()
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
