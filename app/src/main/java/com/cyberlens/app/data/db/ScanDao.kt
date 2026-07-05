package com.cyberlens.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Insert
    suspend fun insert(scan: ScanEntity): Long

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAll(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scan_history WHERE scanType = :type ORDER BY timestamp DESC")
    fun getByType(type: String): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scan_history WHERE target LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun search(query: String): Flow<List<ScanEntity>>

    @Delete
    suspend fun delete(scan: ScanEntity)

    @Query("DELETE FROM scan_history")
    suspend fun clearAll()
}
