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

    suspend fun generateMissionsForPlayer(playerLevel: Int) {
        missionDao.deleteAllMissions()

        val missionBank = listOf(
            MissionEntity(title = "آماده‌سازی ذهن", description = "۱۰ دقیقه مدیتیشن و تمرکز.", type = MissionType.DAILY, difficulty = "E", status = MissionStatus.PENDING, rewardXp = 50, rewardGold = 10),
            MissionEntity(title = "تمرین بدنی", description = "۵۰ شنا و ۵۰ دراز و نشست.", type = MissionType.DAILY, difficulty = "D", status = MissionStatus.PENDING, rewardXp = 100, rewardGold = 20),
            MissionEntity(title = "مطالعه عمیق", description = "۳۰ دقیقه مطالعه بدون گوشی.", type = MissionType.DAILY, difficulty = "C", status = MissionStatus.PENDING, rewardXp = 150, rewardGold = 30),
            MissionEntity(title = "نظم شخصی", description = "مرتب کردن میز کار و اتاق.", type = MissionType.SIDE, difficulty = "E", status = MissionStatus.PENDING, rewardXp = 40, rewardGold = 5)
        )

        val selectedMissions = mutableListOf<MissionEntity>()
        
        if (playerLevel < 5) {
            selectedMissions.add(missionBank[0]) 
            selectedMissions.add(missionBank[3]) 
        } else {
            selectedMissions.add(missionBank[1]) 
            selectedMissions.add(missionBank[2]) 
        }

        missionDao.insertMissions(selectedMissions)
    }

    suspend fun updateMissionStatus(missionId: Int, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status)
    }
}
