package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.model.AppItem
import com.example.data.model.AppReview
import com.example.data.model.SearchHistory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val appDao: AppDao) {

    val allApps: Flow<List<AppItem>> = appDao.getAllApps()
    val editorChoiceApps: Flow<List<AppItem>> = appDao.getEditorChoiceApps()
    val installedApps: Flow<List<AppItem>> = appDao.getInstalledApps()
    val pendingUpdates: Flow<List<AppItem>> = appDao.getPendingUpdates()
    val wishlistApps: Flow<List<AppItem>> = appDao.getWishlistApps()
    val searchHistory: Flow<List<SearchHistory>> = appDao.getSearchHistory()

    fun getAppsByType(type: String): Flow<List<AppItem>> = appDao.getAppsByType(type)

    fun getAppsByCategory(category: String): Flow<List<AppItem>> = appDao.getAppsByCategory(category)

    fun getAppById(id: Int): Flow<AppItem?> = appDao.getAppById(id)

    fun searchApps(query: String): Flow<List<AppItem>> = appDao.searchApps(query)

    fun getReviewsForApp(appId: Int): Flow<List<AppReview>> = appDao.getReviewsForApp(appId)

    suspend fun recordSearch(query: String) {
        if (query.isNotBlank()) {
            appDao.insertSearchHistory(SearchHistory(query = query.trim()))
        }
    }

    suspend fun clearSearchHistory() {
        appDao.clearSearchHistory()
    }

    suspend fun toggleWishlist(appId: Int, isWishlisted: Boolean) {
        appDao.setWishlistState(appId, isWishlisted)
    }

    suspend fun submitReview(appId: Int, userName: String, rating: Int, comment: String) {
        val review = AppReview(
            appId = appId,
            userName = if (userName.isBlank()) "Anonymous User" else userName,
            rating = rating,
            comment = comment,
            date = "Just now"
        )
        appDao.insertReview(review)
    }

    suspend fun submitNewApp(
        title: String,
        developer: String,
        category: String,
        type: String,
        description: String,
        size: String
    ): Long {
        val newApp = AppItem(
            title = title,
            developer = developer,
            category = category,
            type = type,
            iconDrawable = "img_app_icon",
            description = description,
            size = if (size.isBlank()) "25 MB" else size,
            rating = 5.0f,
            reviewCount = 1,
            downloads = "New",
            isInstalled = false,
            isEditorChoice = false
        )
        return appDao.insertApp(newApp)
    }

    suspend fun startDownloadAndInstall(appId: Int, targetVersion: String? = null) {
        // Step 1: Set downloading state
        appDao.updateDownloadState(appId, isDownloading = true, progress = 5)

        // Step 2: Simulate realistic download progress sequence
        val progressSteps = listOf(15, 35, 60, 85, 98)
        for (p in progressSteps) {
            delay(250)
            appDao.updateDownloadState(appId, isDownloading = true, progress = p)
        }

        delay(300)

        // Step 3: Complete installation
        val app = appDao.getAppById(appId).first()
        val versionToSet = targetVersion ?: app?.latestVersion ?: "1.0.0"
        appDao.updateInstallState(
            appId = appId,
            isInstalled = true,
            version = versionToSet,
            isUpdateAvailable = false
        )
    }

    suspend fun uninstallApp(appId: Int) {
        appDao.updateInstallState(
            appId = appId,
            isInstalled = false,
            version = "1.0.0",
            isUpdateAvailable = false
        )
    }

    suspend fun updateAllPendingApps() {
        val pendingList = pendingUpdates.first()
        for (app in pendingList) {
            startDownloadAndInstall(app.id, app.latestVersion)
        }
    }
}
