package com.montana.sololevelingsystem.data.repository

import com.montana.sololevelingsystem.data.local.ShadowDao
import com.montana.sololevelingsystem.data.local.ShadowEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShadowRepository @Inject constructor(private val shadowDao: ShadowDao) {
    val shadows: Flow<List<ShadowEntity>> = shadowDao.getAllShadows()
    
    suspend fun extractShadow(shadow: ShadowEntity) = shadowDao.insertShadow(shadow)
    suspend fun updateSummonStatus(shadowId: String, isSummoned: Boolean) = shadowDao.updateSummonStatus(shadowId, isSummoned)
}
