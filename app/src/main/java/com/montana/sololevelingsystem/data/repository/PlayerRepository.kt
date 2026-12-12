package com.montana.sololevelingsystem.data.repository

import com.montana.sololevelingsystem.data.local.PlayerDao
import com.montana.sololevelingsystem.data.local.PlayerEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerRepository @Inject constructor(private val playerDao: PlayerDao) {
    
    val player: Flow<PlayerEntity?> = playerDao.getPlayer()

    suspend fun initializePlayerIfNeeded() {
        val defaultPlayer = PlayerEntity(
            id = 1,
            name = "Player",
            level = 1,
            xp = 0L,
            rank = "E",
            title = "None",
            job = "None",
            statStr = 10,
            statAgi = 10,
            statVit = 10,
            statInt = 10,
            statPer = 10,
            statSen = 10,
            hp = 100,
            maxHp = 100,
            mp = 50,
            maxMp = 50,
            gold = 0,
            skillPoints = 0
        )
        playerDao.insertPlayerIfAbsent(defaultPlayer)
    }

    suspend fun updateProgress(xp: Long, level: Int, rank: String) {
        playerDao.updatePlayerProgress(xp, level, rank)
    }
}
