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

    // وضعیت تایمر (ثانیه‌های باقی‌مانده)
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

            if (lastMissionDate != today) {
                val currentPlayer = playerRepository.player.first()
                missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
                prefs.edit().putString("last_mission_date", today).apply()
                prefs.edit().putLong("mission_start_time", System.currentTimeMillis()).apply()
            }
            
            startTimer()
        }
    }

    private fun startTimer() {
        viewModelScope.launch {
            val prefs = context.getSharedPreferences("solo_prefs", Context.MODE_PRIVATE)
            var startTime = prefs.getLong("mission_start_time", System.currentTimeMillis())
            val targetTime = startTime + TimeUnit.HOURS.toMillis(24) // ۲۴ ساعت بعد

            while (true) {
                val currentTime = System.currentTimeMillis()
                val diff = targetTime - currentTime

                if (diff > 0) {
                    _timeLeft.value = diff / 1000 // تبدیل به ثانیه
                } else {
                    _timeLeft.value = 0
                    // زمان تموم شد، مجازات اعمال میشه
                    if (!_penaltyActive.value) {
                        applyPenalty()
                    }
                    break
                }
                delay(1000) // هر ثانیه یک بار آپدیت میشه
            }
        }
    }

    private suspend fun applyPenalty() {
        // بررسی میکنیم آیا ماموریت‌های امروز تکمیل شدن یا نه
        val currentMissions = missionsState.value
        val incompleteMissions = currentMissions.filter { it.status != MissionStatus.COMPLETED }

        if (incompleteMissions.isNotEmpty()) {
            _penaltyActive.value = true
            // ساخت ماموریت مجازات
            val penaltyMission = MissionEntity(
                title = "مجازات سیستم (Penalty)",
                description = "شما ماموریت‌های خود را تکمیل نکردید! سیستم دستور می‌دهد ۳۰ کیلومتر بدوید.",
                type = MissionType.MAIN,
                difficulty = "S",
                status = MissionStatus.PENDING,
                rewardXp = 0,
                rewardGold = 0
            )
            // برای سادگی، فعلاً مجازات رو در لاگ سیستم ثبت می‌کنیم
            // در فازهای بعدی به دیتابیس وصل میشه
        }
    }

    fun requestNewMissions() {
        viewModelScope.launch {
            val currentPlayer = playerRepository.player.first()
            missionRepository.generateDailySystemMissions(currentPlayer?.level ?: 1)
            // ریست کردن تایمر
            context.getSharedPreferences("solo_prefs", Context.MODE_PRIVATE)
                .edit().putLong("mission_start_time", System.currentTimeMillis()).apply()
            startTimer()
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
