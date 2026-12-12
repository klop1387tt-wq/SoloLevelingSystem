package com.montana.sololevelingsystem.data.repository

import com.montana.sololevelingsystem.data.local.MissionDao
import com.montana.sololevelingsystem.data.local.MissionEntity
import com.montana.sololevelingsystem.domain.model.MissionStatus
import com.montana.sololevelingsystem.domain.model.MissionType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MissionRepository @Inject constructor(private val missionDao: MissionDao) {

    val missions: Flow<List<MissionEntity>> = missionDao.getAllMissions()

    suspend fun initializeMissionsIfNeeded() {
        val defaultMissions = listOf(
            MissionEntity(title = "آماده‌سازی ذهن", description = "۱۰ دقیقه مدیتیشن.", type = MissionType.DAILY, difficulty = "E", status = MissionStatus.PENDING, rewardXp = 50, rewardGold = 10),
            MissionEntity(title = "تمرین بدنی", description = "۵۰ شنا و ۵۰ دراز و نشست.", type = MissionType.DAILY, difficulty = "D", status = MissionStatus.PENDING, rewardXp = 100, rewardGold = 20)
        )
        missionDao.insertMissions(defaultMissions)
    }

    suspend fun updateMissionStatus(missionId: Int, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status)
    }
}
