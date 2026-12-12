package com.montana.sololevelingsystem.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val level: Int,
    val xp: Long,
    val rank: String,
    val title: String,
    val job: String,
    val statStr: Int,
    val statAgi: Int,
    val statVit: Int,
    val statInt: Int,
    val statPer: Int,
    val statSen: Int,
    val hp: Int,
    val maxHp: Int,
    val mp: Int,
    val maxMp: Int,
    val gold: Int,
    val skillPoints: Int
)
