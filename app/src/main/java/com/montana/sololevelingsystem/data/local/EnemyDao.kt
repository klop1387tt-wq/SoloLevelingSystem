package com.montana.sololevelingsystem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EnemyDao {
    @Query("SELECT * FROM enemies")
    fun getAllEnemies(): Flow<List<EnemyEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEnemies(enemies: List<EnemyEntity>)
}
