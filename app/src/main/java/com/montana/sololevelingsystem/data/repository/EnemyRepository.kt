package com.montana.sololevelingsystem.data.repository

import com.montana.sololevelingsystem.data.local.EnemyDao
import com.montana.sololevelingsystem.data.local.EnemyEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnemyRepository @Inject constructor(private val enemyDao: EnemyDao) {
    val enemies: Flow<List<EnemyEntity>> = enemyDao.getAllEnemies()

    suspend fun initializeDefaultEnemies() {
        val defaultEnemies = listOf(
            EnemyEntity(name = "گابلین وحشی", rank = "E", maxHp = 100, attack = 10, rewardXp = 50, rewardGold = 10, description = "یک هیولای سبز و ضعیف در غار."),
            EnemyEntity(name = "گرگ سایه", rank = "D", maxHp = 250, attack = 25, rewardXp = 150, rewardGold = 30, description = "گرگی با سرعت بالا و چشمان قرمز.")
        )
        enemyDao.insertEnemies(defaultEnemies)
    }
}
