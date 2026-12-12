package com.montana.sololevelingsystem.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.domain.model.MissionType

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String, val description: String, val type: MissionType,
    val difficulty: String, val status: MissionStatus,
    val rewardXp: Long, val rewardGold: Int
)
