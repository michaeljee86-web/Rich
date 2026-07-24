package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppItem
import com.example.data.model.AppReview
import com.example.data.model.SearchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Query("SELECT * FROM apps ORDER BY rating DESC")
    fun getAllApps(): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE isEditorChoice = 1 ORDER BY rating DESC")
    fun getEditorChoiceApps(): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE type = :type ORDER BY rating DESC")
    fun getAppsByType(type: String): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE category = :category ORDER BY rating DESC")
    fun getAppsByCategory(category: String): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE id = :id")
    fun getAppById(id: Int): Flow<AppItem?>

    @Query("SELECT * FROM apps WHERE isInstalled = 1")
    fun getInstalledApps(): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE isInstalled = 1 AND isUpdateAvailable = 1")
    fun getPendingUpdates(): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE isWishlisted = 1")
    fun getWishlistApps(): Flow<List<AppItem>>

    @Query("SELECT * FROM apps WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR developer LIKE '%' || :query || '%'")
    fun searchApps(query: String): Flow<List<AppItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppItem): Long

    @Update
    suspend fun updateApp(app: AppItem)

    @Query("UPDATE apps SET isDownloading = :isDownloading, downloadProgress = :progress WHERE id = :appId")
    suspend fun updateDownloadState(appId: Int, isDownloading: Boolean, progress: Int)

    @Query("UPDATE apps SET isInstalled = :isInstalled, installedVersion = :version, isUpdateAvailable = :isUpdateAvailable, isDownloading = 0, downloadProgress = 100 WHERE id = :appId")
    suspend fun updateInstallState(appId: Int, isInstalled: Boolean, version: String, isUpdateAvailable: Boolean)

    @Query("UPDATE apps SET isWishlisted = :isWishlisted WHERE id = :appId")
    suspend fun setWishlistState(appId: Int, isWishlisted: Boolean)

    // Reviews
    @Query("SELECT * FROM reviews WHERE appId = :appId ORDER BY id DESC")
    fun getReviewsForApp(appId: Int): Flow<List<AppReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: AppReview)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<AppReview>)

    // Search History
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 10")
    fun getSearchHistory(): Flow<List<SearchHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(history: SearchHistory)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    @Query("SELECT COUNT(*) FROM apps")
    suspend fun getAppCount(): Int
}
