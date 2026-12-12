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

    // سیستم خودش تصمیم می‌گیره چه ماموریت‌هایی بده (۱ جسمی، ۲ ذهنی)
    suspend fun generateDailySystemMissions(playerLevel: Int) {
        missionDao.deleteAllMissions()

        val physicalMissions = listOf(
            "۵۰ شنا و ۵۰ دراز و نشست",
            "۳۰ دقیقه دویدن در هوای آزاد",
            "۱۰۰ طناب زدن",
            "۲۰ دقیقه پیاده‌روی سریع"
        )
        
        val mentalMissions = listOf(
            "۳۰ دقیقه مطالعه عمیق بدون گوشی",
            "۱۰ دقیقه مدیتیشن و تمرکز",
            "نوشتن ۳ صفحه از افکار روزانه",
            "حل ۳ پازل فکری یا منطقی"
        )

        val selected = mutableListOf<MissionEntity>()

        // ۱. ماموریت جسمی
        selected.add(
            MissionEntity(
                title = "ماموریت جسمی سیستم",
                description = physicalMissions.random(),
                type = MissionType.DAILY,
                difficulty = if(playerLevel < 5) "E" else "D",
                status = MissionStatus.PENDING,
                rewardXp = 100L,
                rewardGold = 20
            )
        )

        // ۲. ماموریت ذهنی اول
        selected.add(
            MissionEntity(
                title = "ماموریت ذهنی سیستم",
                description = mentalMissions.random(),
                type = MissionType.DAILY,
                difficulty = "E",
                status = MissionStatus.PENDING,
                rewardXp = 80L,
                rewardGold = 15
            )
        )

        // ۳. ماموریت ذهنی دوم
        selected.add(
            MissionEntity(
                title = "ماموریت ذهنی سیستم",
                description = mentalMissions.random(),
                type = MissionType.DAILY,
                difficulty = "D",
                status = MissionStatus.PENDING,
                rewardXp = 120L,
                rewardGold = 25
            )
        )

        missionDao.insertMissions(selected)
    }

    suspend fun updateMissionStatus(missionId: Int, status: MissionStatus) {
        missionDao.updateMissionStatus(missionId, status)
    }
}
