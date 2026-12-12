package com.montana.sololevelingsystem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CoreDao {
    @Query("SELECT * FROM core_logs ORDER BY timestamp DESC LIMIT 50")
    fun getLatestLogs(): Flow<List<CoreLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CoreLogEntity)
}
