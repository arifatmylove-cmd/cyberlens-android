package com.cyberlens.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scanType: String,
    val target: String,
    val summary: String,
    val resultJson: String,
    val riskLevel: String,
    val timestamp: Long = System.currentTimeMillis()
)
