package com.montana.sololevelingsystem.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enemies")
data class EnemyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rank: String,
    val maxHp: Int,
    val attack: Int,
    val rewardXp: Long,
    val rewardGold: Int,
    val description: String
)
