package com.montana.sololevelingsystem.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montana.sololevelingsystem.data.local.CoreLogEntity
import com.montana.sololevelingsystem.data.repository.CoreRepository
import com.montana.sololevelingsystem.data.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CoreViewModel @Inject constructor(
    private val coreRepository: CoreRepository,
    private val playerRepository: PlayerRepository
) : ViewModel() {

    val coreLogs: StateFlow<List<CoreLogEntity>> = coreRepository.coreLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // شروع تحلیل اولیه سیستم هنگام باز شدن برنامه
            coreRepository.addLog("هسته هوش مرکزی فعال شد.", "SYSTEM")
            
            val player = playerRepository.player.stateIn(viewModelScope).value
            if (player != null) {
                coreRepository.addLog("در حال تحلیل وضعیت بازیکن...", "SYSTEM")
                if (player.level < 10) {
                    coreRepository.addLog("هشدار: بازیکن در مراحل ابتدایی است. تمرکز بر ماموریت‌ها توصیه می‌شود.", "WARNING")
                } else {
                    coreRepository.addLog("سیستم: بازیکن از آستانه عبور کرده است. ماموریت‌های پیشرفته در دسترس‌اند.", "INFO")
                }
            }
        }
    }
}
