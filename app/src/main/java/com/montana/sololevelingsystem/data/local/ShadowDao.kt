package com.montana.sololevelingsystem.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShadowDao {
    @Query("SELECT * FROM shadows")
    fun getAllShadows(): Flow<List<ShadowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShadow(shadow: ShadowEntity)

    @Query("UPDATE shadows SET isSummoned = :isSummoned WHERE id = :shadowId")
    suspend fun updateSummonStatus(shadowId: String, isSummoned: Boolean)
}
