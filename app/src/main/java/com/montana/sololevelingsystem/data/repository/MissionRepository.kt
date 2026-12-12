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

    // موتور تولید ماموریت سیستم (بدون نیاز به اینترنت)
    suspend fun generateDailySystemMissions(playerLevel: Int) {
        // ۱. پاک کردن ماموریت‌های قبلی
        missionDao.deleteAllMissions()

        // --- تولید ماموریت جسمی ---
        val physicalActions = listOf("شنا", "دراز و نشست", "طناب زدن", "اسکات", "بارفیکس")
        val physicalAmounts = listOf("۲۰", "۳۰", "۵۰", "۷۰", "۱۰۰")
        val physicalAction = physicalActions.random()
        val physicalAmount = physicalAmounts.random()
        
        val physicalMission = MissionEntity(
            title = "خلق سیستم: تمرین جسمی",
            description = "سیستم دستور می‌دهد: $physicalAmount $physicalAction انجام بده.",
            type = MissionType.DAILY,
            difficulty = if (playerLevel < 5) "E" else "D",
            status = MissionStatus.PENDING,
            rewardXp = 100L,
            rewardGold = 20
        )

        // --- تولید ماموریت ذهنی اول ---
        val mentalActions1 = listOf("مطالعه", "حل پازل", "یادگیری لغت جدید", "تمرین ریاضی")
        val mentalTimes1 = listOf("۱۰ دقیقه", "۱۵ دقیقه", "۲۰ دقیقه", "۳۰ دقیقه")
        val mentalAction1 = mentalActions1.random()
        val mentalTime1 = mentalTimes1.random()

        val mentalMission1 = MissionEntity(
            title = "خلق سیستم: تمرکز ذهنی",
            description = "سیستم دستور می‌دهد: $mentalTime1 $mentalAction1 انجام بده.",
            type = MissionType.DAILY,
            difficulty = "E",
            status = MissionStatus.PENDING,
            rewardXp = 80L,
            rewardGold = 15
        )

        // --- تولید ماموریت ذهنی دوم ---
        val mentalActions2 = listOf("مدیتیشن", "نوشتن افکار", "برنامه‌ریزی روز", "تمرین سکوت")
        val mentalTimes2 = listOf("۵ دقیقه", "۱۰ دقیقه", "۱۵ دقیقه")
        val mentalAction2 = mentalActions2.random()
        val mentalTime2 = mentalTimes2.random()

        val mentalMission2 = MissionEntity(
            title = "خلق سیستم: آرامش ذهن",
            description = "سیستم دستور می‌دهد: $mentalTime2 $mentalAction2 انجام بده.",
            type = MissionType.DAILY,
            difficulty = "E",
            status = MissionStatus.PENDING,
            rewardXp = 60L,
            rewardGold = 10
        )

        // ذخیره ۳ ماموریت تولید شده در دیتابیس
        missionDao.insertMissions(listOf(physicalMission, mentalMission1, mentalMission2))
    }

    suspend fun updateMissionStatus(missionId: Int, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status)
    }
}
