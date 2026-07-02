package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DashboardDao {
    @Query("SELECT * FROM cached_dashboard WHERE id = :id LIMIT 1")
    fun getCachedDashboard(id: String = "dashboard_data"): Flow<CachedDashboard?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheDashboard(dashboard: CachedDashboard)

    @Query("DELETE FROM cached_dashboard")
    suspend fun clearCache()
}

@Dao
interface InsightsDao {
    @Query("SELECT * FROM cached_insights WHERE id = :id LIMIT 1")
    fun getCachedInsights(id: String = "insights_data"): Flow<CachedInsights?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheInsights(insights: CachedInsights)

    @Query("DELETE FROM cached_insights")
    suspend fun clearCache()
}
