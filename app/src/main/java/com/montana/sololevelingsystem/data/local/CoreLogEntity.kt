package com.montana.sololevelingsystem.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "core_logs")
data class CoreLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String,
    val level: String,
    val timestamp: Long = System.currentTimeMillis()
)
