package com.montana.sololevelingsystem.data.repository

import com.montana.sololevelingsystem.data.local.CoreDao
import com.montana.sololevelingsystem.data.local.CoreLogEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoreRepository @Inject constructor(private val coreDao: CoreDao) {
    val coreLogs: Flow<List<CoreLogEntity>> = coreDao.getLatestLogs()

    suspend fun addLog(message: String, level: String = "INFO") {
        coreDao.insertLog(CoreLogEntity(message = message, level = level))
    }
}
