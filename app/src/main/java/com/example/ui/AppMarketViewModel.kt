package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AppItem
import com.example.data.model.AppReview
import com.example.data.model.SearchHistory
import com.example.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppMarketTab(val title: String, val icon: String) {
    DISCOVER("Discover", "explore"),
    GAMES("Games", "sports_esports"),
    APPS("Apps", "grid_view"),
    MY_APPS("Updates", "system_update"),
    WISHLIST("Wishlist", "bookmark")
}

class AppMarketViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = AppRepository(database.appDao())
    }

    // UI Navigation State
    private val _selectedTab = MutableStateFlow(AppMarketTab.DISCOVER)
    val selectedTab: StateFlow<AppMarketTab> = _selectedTab.asStateFlow()

    private val _selectedAppId = MutableStateFlow<Int?>(null)
    val selectedAppId: StateFlow<Int?> = _selectedAppId.asStateFlow()

    private val _previewAppId = MutableStateFlow<Int?>(null)
    val previewAppId: StateFlow<Int?> = _previewAppId.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    // Dialog States
    private val _showSubmitAppDialog = MutableStateFlow(false)
    val showSubmitAppDialog: StateFlow<Boolean> = _showSubmitAppDialog.asStateFlow()

    private val _showAiDialog = MutableStateFlow(false)
    val showAiDialog: StateFlow<Boolean> = _showAiDialog.asStateFlow()

    private val _aiQuery = MutableStateFlow("")
    val aiQuery: StateFlow<String> = _aiQuery.asStateFlow()

    private val _aiRecommendationResult = MutableStateFlow<String?>(null)
    val aiRecommendationResult: StateFlow<String?> = _aiRecommendationResult.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Repository Flows as StateFlows
    val allApps: StateFlow<List<AppItem>> = repository.allApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val editorChoiceApps: StateFlow<List<AppItem>> = repository.editorChoiceApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val games: StateFlow<List<AppItem>> = repository.getAppsByType("Game")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val apps: StateFlow<List<AppItem>> = repository.getAppsByType("App")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val installedApps: StateFlow<List<AppItem>> = repository.installedApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingUpdates: StateFlow<List<AppItem>> = repository.pendingUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistApps: StateFlow<List<AppItem>> = repository.wishlistApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistory>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedApp: StateFlow<AppItem?> = _selectedAppId.flatMapLatest { id ->
        if (id != null) repository.getAppById(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val previewApp: StateFlow<AppItem?> = _previewAppId.flatMapLatest { id ->
        if (id != null) repository.getAppById(id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedAppReviews: StateFlow<List<AppReview>> = _selectedAppId.flatMapLatest { id ->
        if (id != null) repository.getReviewsForApp(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<AppItem>> = _searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList()) else repository.searchApps(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered lists by Category
    val filteredGames: StateFlow<List<AppItem>> = combine(games, _selectedCategory) { list, category ->
        if (category == "All") list else list.filter { it.category.equals(category, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredApps: StateFlow<List<AppItem>> = combine(apps, _selectedCategory) { list, category ->
        if (category == "All") list else list.filter { it.category.equals(category, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun selectTab(tab: AppMarketTab) {
        _selectedTab.value = tab
        _selectedAppId.value = null
        _isSearchActive.value = false
    }

    fun selectApp(appId: Int?) {
        _selectedAppId.value = appId
    }

    fun previewApp(appId: Int?) {
        _previewAppId.value = appId
    }

    fun navigateFromPreviewToFullDetail(appId: Int) {
        _selectedAppId.value = appId
        _previewAppId.value = null
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            viewModelScope.launch {
                repository.recordSearch(query)
            }
        }
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            repository.clearSearchHistory()
        }
    }

    fun toggleWishlist(appId: Int, isWishlisted: Boolean) {
        viewModelScope.launch {
            repository.toggleWishlist(appId, isWishlisted)
        }
    }

    fun downloadAndInstall(appId: Int) {
        viewModelScope.launch {
            repository.startDownloadAndInstall(appId)
        }
    }

    fun uninstallApp(appId: Int) {
        viewModelScope.launch {
            repository.uninstallApp(appId)
        }
    }

    fun updateAllPendingApps() {
        viewModelScope.launch {
            repository.updateAllPendingApps()
        }
    }

    fun submitReview(appId: Int, userName: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.submitReview(appId, userName, rating, comment)
        }
    }

    fun setSubmitAppDialogVisible(visible: Boolean) {
        _showSubmitAppDialog.value = visible
    }

    fun setAiDialogVisible(visible: Boolean) {
        _showAiDialog.value = visible
        if (!visible) {
            _aiRecommendationResult.value = null
            _aiQuery.value = ""
        }
    }

    fun setAiQuery(query: String) {
        _aiQuery.value = query
    }

    fun submitNewApp(
        title: String,
        developer: String,
        category: String,
        type: String,
        description: String,
        size: String
    ) {
        viewModelScope.launch {
            repository.submitNewApp(title, developer, category, type, description, size)
            _showSubmitAppDialog.value = false
        }
    }

    fun generateAiRecommendation() {
        val query = _aiQuery.value.trim()
        if (query.isBlank()) return

        viewModelScope.launch {
            _isAiLoading.value = true
            _aiRecommendationResult.value = null
            delay(1000) // Realistic AI generation delay

            val currentApps = allApps.value
            val matches = currentApps.filter { app ->
                app.title.contains(query, ignoreCase = true) ||
                        app.description.contains(query, ignoreCase = true) ||
                        app.category.contains(query, ignoreCase = true)
            }

            val resultText = if (matches.isNotEmpty()) {
                val topMatch = matches.first()
                "🤖 **AI Store Assistant Suggestion**:\n\nBased on your interest in *\"$query\"*, I highly recommend **${topMatch.title}** by ${topMatch.developer}.\n\n" +
                        "★ ${topMatch.rating} • ${topMatch.category} • ${topMatch.downloads} Downloads\n\n" +
                        "\"${topMatch.description}\"\n\n" +
                        "Why you'll love it: It offers outstanding performance, user acclaim, and top-tier features in its class."
            } else {
                val fallback = currentApps.maxByOrNull { it.rating } ?: currentApps.firstOrNull()
                "🤖 **AI Store Assistant Suggestion**:\n\nFor *\"$query\"*, check out **${fallback?.title ?: "CyberStrike 2099"}**!\n\n" +
                        "It is one of our highest-rated applications in the store with an incredible ${fallback?.rating ?: 4.9} rating and active community updates."
            }

            _aiRecommendationResult.value = resultText
            _isAiLoading.value = false
        }
    }
}
