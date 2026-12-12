package com.montana.sololevelingsystem.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "shadows")
data class ShadowEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(), // شناسه یکتا
    val name: String,
    val rank: String,
    val extractedFrom: String,
    val isSummoned: Boolean = false,
    val level: Int = 1
)
