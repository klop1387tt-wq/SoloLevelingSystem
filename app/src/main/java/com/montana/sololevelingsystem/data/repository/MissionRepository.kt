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

    suspend fun generateDailySystemMissions(playerLevel: Int) {
        missionDao.deleteAllMissions() // پاک کردن ماموریت‌های قبلی

        val physicalActions = listOf("شنا", "دراز و نشست", "طناب زدن", "اسکات", "بارفیکس")
        val physicalAmounts = listOf("۲۰", "۳۰", "۵۰", "۷۰", "۱۰۰")
        
        val physicalMission = MissionEntity(
            title = "خلق سیستم: تمرین جسمی",
            description = "سیستم دستور می‌دهد: ${physicalAmounts.random()} ${physicalActions.random()} انجام بده.",
            type = MissionType.DAILY, difficulty = if (playerLevel < 5) "E" else "D",
            status = MissionStatus.PENDING, rewardXp = 100L, rewardGold = 20
        )

        val mentalActions1 = listOf("مطالعه", "حل پازل", "یادگیری لغت جدید", "تمرین ریاضی")
        val mentalTimes1 = listOf("۱۰ دقیقه", "۱۵ دقیقه", "۲۰ دقیقه", "۳۰ دقیقه")
        
        val mentalMission1 = MissionEntity(
            title = "خلق سیستم: تمرکز ذهنی",
            description = "سیستم دستور می‌دهد: ${mentalTimes1.random()} ${mentalActions1.random()} انجام بده.",
            type = MissionType.DAILY, difficulty = "E",
            status = MissionStatus.PENDING, rewardXp = 80L, rewardGold = 15
        )

        val mentalActions2 = listOf("مدیتیشن", "نوشتن افکار", "برنامه‌ریزی روز", "تمرین سکوت")
        val mentalTimes2 = listOf("۵ دقیقه", "۱۰ دقیقه", "۱۵ دقیقه")
        
        val mentalMission2 = MissionEntity(
            title = "خلق سیستم: آرامش ذهن",
            description = "سیستم دستور می‌دهد: ${mentalTimes2.random()} ${mentalActions2.random()} انجام بده.",
            type = MissionType.DAILY, difficulty = "E",
            status = MissionStatus.PENDING, rewardXp = 60L, rewardGold = 10
        )

        missionDao.insertMissions(listOf(physicalMission, mentalMission1, mentalMission2))
    }

    suspend fun insertSingleMission(mission: MissionEntity) {
        missionDao.insertSingleMission(mission)
    }

    suspend fun updateMissionStatus(missionId: Int, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status)
    }
}
