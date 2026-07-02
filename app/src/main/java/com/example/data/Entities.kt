package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_dashboard")
data class CachedDashboard(
    @PrimaryKey val id: String = "dashboard_data",
    val jsonContent: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_insights")
data class CachedInsights(
    @PrimaryKey val id: String = "insights_data",
    val jsonContent: String,
    val lastUpdated: Long = System.currentTimeMillis()
)
