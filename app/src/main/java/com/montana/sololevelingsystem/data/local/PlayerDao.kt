package com.montana.sololevelingsystem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player WHERE id = 1")
    fun getPlayer(): Flow<PlayerEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlayerIfAbsent(player: PlayerEntity)

    @Query("UPDATE player SET xp = :xp, level = :level, rank = :rank WHERE id = 1")
    suspend fun updatePlayerProgress(xp: Long, level: Int, rank: String)

    @Query("UPDATE player SET gold = gold + :amount WHERE id = 1")
    suspend fun addGold(amount: Int)

    @Query("UPDATE player SET gold = gold - :amount WHERE id = 1 AND gold >= :amount")
    suspend fun deductGold(amount: Int): Int
}
