package com.montana.sololevelingsystem.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.montana.sololevelingsystem.data.local.EnemyEntity
import com.montana.sololevelingsystem.data.local.ShadowEntity
import com.montana.sololevelingsystem.data.repository.EnemyRepository
import com.montana.sololevelingsystem.data.repository.PlayerRepository
import com.montana.sololevelingsystem.data.repository.ShadowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CombatState(
    val activeEnemy: EnemyEntity? = null,
    val enemyCurrentHp: Int = 0,
    val playerCurrentHp: Int = 220,
    val combatLog: List<String> = emptyList(),
    val isVictory: Boolean = false,
    val isDefeat: Boolean = false,
    val canExtract: Boolean = false,
    val extractionDone: Boolean = false
)

@HiltViewModel
class CombatViewModel @Inject constructor(
    private val enemyRepository: EnemyRepository,
    private val playerRepository: PlayerRepository,
    private val shadowRepository: ShadowRepository
) : ViewModel() {

    val enemies = enemyRepository.enemies.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val shadows = shadowRepository.shadows.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _combatState = MutableStateFlow(CombatState())
    val combatState: StateFlow<CombatState> = _combatState

    init {
        viewModelScope.launch { enemyRepository.initializeDefaultEnemies() }
    }

    fun startCombat(enemy: EnemyEntity) {
        _combatState.value = CombatState(
            activeEnemy = enemy,
            enemyCurrentHp = enemy.maxHp,
            playerCurrentHp = 220,
            combatLog = listOf("نبرد با ${enemy.name} آغاز شد!")
        )
    }

    fun attack() {
        val state = _combatState.value
        val enemy = state.activeEnemy ?: return
        if (state.isVictory || state.isDefeat) return

        val playerDamage = 20 + (10..30).random()
        val newEnemyHp = (state.enemyCurrentHp - playerDamage).coerceAtLeast(0)
        val log = mutableListOf("شما $playerDamage آسیب وارد کردید.")

        if (newEnemyHp <= 0) {
            log.add("${enemy.name} شکست خورد!")
            _combatState.value = state.copy(
                enemyCurrentHp = 0, combatLog = state.combatLog + log, 
                isVictory = true, canExtract = true // دکمه استخراج فعال میشه
            )
            viewModelScope.launch {
                val player = playerRepository.player.first() ?: return@launch
                playerRepository.updateProgress(player.xp + enemy.rewardXp, player.level, player.rank)
            }
        } else {
            val enemyDamage = (enemy.attack - 5).coerceAtLeast(1)
            val newPlayerHp = (state.playerCurrentHp - enemyDamage).coerceAtLeast(0)
            log.add("${enemy.name} $enemyDamage آسیب وارد کرد.")

            if (newPlayerHp <= 0) {
                log.add("شما شکست خوردید...")
                _combatState.value = state.copy(enemyCurrentHp = newEnemyHp, playerCurrentHp = 0, combatLog = state.combatLog + log, isDefeat = true)
            } else {
                _combatState.value = state.copy(enemyCurrentHp = newEnemyHp, playerCurrentHp = newPlayerHp, combatLog = state.combatLog + log)
            }
        }
    }

    fun extractShadow() {
        val state = _combatState.value
        val enemy = state.activeEnemy ?: return
        if (!state.canExtract || state.extractionDone) return

        val newShadow = ShadowEntity(
            name = "سایه ${enemy.name}",
            rank = enemy.rank,
            extractedFrom = enemy.name
        )
        viewModelScope.launch {
            shadowRepository.extractShadow(newShadow)
            _combatState.value = state.copy(canExtract = false, extractionDone = true, combatLog = state.combatLog + "سایه با موفقیت استخراج شد! (Arise)")
        }
    }

    fun toggleSummon(shadow: ShadowEntity) {
        viewModelScope.launch {
            shadowRepository.updateSummonStatus(shadow.id, !shadow.isSummoned)
        }
    }

    fun endCombat() {
        _combatState.value = CombatState()
    }
}
