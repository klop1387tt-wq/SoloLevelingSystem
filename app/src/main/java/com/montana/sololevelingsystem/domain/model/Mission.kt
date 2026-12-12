package com.montana.sololevelingsystem.domain.model

enum class MissionType(val displayName: String) {
    DAILY("روزانه"), WEEKLY("هفتگی"), MAIN("اصلی"), SIDE("فرعی")
}

enum class MissionStatus {
    PENDING, ACTIVE, COMPLETED
}

data class Mission(
    val id: Int = 0, val title: String, val description: String,
    val type: MissionType, val difficulty: String, val status: MissionStatus,
    val rewardXp: Long, val rewardGold: Int
)
