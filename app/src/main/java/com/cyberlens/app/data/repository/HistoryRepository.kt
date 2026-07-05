package com.cyberlens.app.data.repository

import com.cyberlens.app.data.db.ScanDao
import com.cyberlens.app.data.db.ScanEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HistoryRepository @Inject constructor(
    private val scanDao: ScanDao
) {
    fun getAll(): Flow<List<ScanEntity>> = scanDao.getAll()

    fun search(query: String): Flow<List<ScanEntity>> =
        if (query.isBlank()) scanDao.getAll() else scanDao.search(query)

    suspend fun record(scanType: String, target: String, summary: String, resultJson: String, riskLevel: String) {
        scanDao.insert(
            ScanEntity(
                scanType = scanType,
                target = target,
                summary = summary,
                resultJson = resultJson,
                riskLevel = riskLevel
            )
        )
    }

    suspend fun delete(scan: ScanEntity) = scanDao.delete(scan)

    suspend fun clearAll() = scanDao.clearAll()
}
