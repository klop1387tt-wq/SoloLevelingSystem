package com.montana.sololevelingsystem.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.domain.model.MissionType

class Converters {
    @TypeConverter fun fromMissionType(value: MissionType) = value.name
    @TypeConverter fun toMissionType(value: String) = MissionType.valueOf(value)
    @TypeConverter fun fromMissionStatus(value: MissionStatus) = value.name
    @TypeConverter fun toMissionStatus(value: String) = MissionStatus.valueOf(value)
}

@Database(
    entities = [PlayerEntity::class, MissionEntity::class, CoreLogEntity::class, EnemyEntity::class, ShadowEntity::class], 
    version = 6, 
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun missionDao(): MissionDao
    abstract fun coreDao(): CoreDao
    abstract fun enemyDao(): EnemyDao
    abstract fun shadowDao(): ShadowDao
}
