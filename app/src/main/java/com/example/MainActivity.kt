package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppMarketTab
import com.example.ui.AppMarketViewModel
import com.example.ui.components.AiRecommendationDialog
import com.example.ui.components.AppDetailQuickOverlay
import com.example.ui.components.SubmitAppDialog
import com.example.ui.screens.AppDetailScreen
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.AppMarketTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppMarketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppMarketTheme {
                AppMarketMainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMarketMainApp(viewModel: AppMarketViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedAppId by viewModel.selectedAppId.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
    val selectedAppReviews by viewModel.selectedAppReviews.collectAsStateWithLifecycle()

    val previewAppId by viewModel.previewAppId.collectAsStateWithLifecycle()
    val previewApp by viewModel.previewApp.collectAsStateWithLifecycle()

    val editorChoices by viewModel.editorChoiceApps.collectAsStateWithLifecycle()
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val filteredGames by viewModel.filteredGames.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val pendingUpdates by viewModel.pendingUpdates.collectAsStateWithLifecycle()
    val wishlistApps by viewModel.wishlistApps.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()

    val showSubmitAppDialog by viewModel.showSubmitAppDialog.collectAsStateWithLifecycle()
    val showAiDialog by viewModel.showAiDialog.collectAsStateWithLifecycle()
    val aiQuery by viewModel.aiQuery.collectAsStateWithLifecycle()
    val aiResult by viewModel.aiRecommendationResult.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()

    if (selectedApp != null && selectedAppId != null) {
        // Fullscreen App Detail View
        AppDetailScreen(
            app = selectedApp!!,
            reviews = selectedAppReviews,
            onBackClick = { viewModel.selectApp(null) },
            onDownloadClick = { viewModel.downloadAndInstall(selectedApp!!.id) },
            onWishlistToggle = { viewModel.toggleWishlist(selectedApp!!.id, !selectedApp!!.isWishlisted) },
            onSubmitReview = { name, rating, comment ->
                viewModel.submitReview(selectedApp!!.id, name, rating, comment)
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isSearchActive) "Search Store" else "App Market",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    actions = {
                        if (!isSearchActive) {
                            IconButton(
                                onClick = { viewModel.setSearchActive(true) },
                                modifier = Modifier.testTag("top_search_button")
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(
                                onClick = { viewModel.setAiDialogVisible(true) },
                                modifier = Modifier.testTag("top_ai_button")
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = "AI Assistant",
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setSubmitAppDialogVisible(true) },
                                modifier = Modifier.testTag("top_sandbox_button")
                            ) {
                                Icon(Icons.Default.AddBox, contentDescription = "Developer Sandbox")
                            }
                        } else {
                            IconButton(onClick = {
                                viewModel.setSearchActive(false)
                                viewModel.setSearchQuery("")
                            }) {
                                Text("Cancel", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!isSearchActive) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppMarketTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val iconVector = when (tab) {
                                AppMarketTab.DISCOVER -> Icons.Default.Explore
                                AppMarketTab.GAMES -> Icons.Default.SportsEsports
                                AppMarketTab.APPS -> Icons.Default.GridView
                                AppMarketTab.MY_APPS -> Icons.Default.SystemUpdate
                                AppMarketTab.WISHLIST -> Icons.Default.Bookmark
                            }

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(tab) },
                                label = { Text(tab.title, fontSize = 11.sp) },
                                icon = {
                                    if (tab == AppMarketTab.MY_APPS && pendingUpdates.isNotEmpty()) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("${pendingUpdates.size}") }
                                            }
                                        ) {
                                            Icon(iconVector, contentDescription = tab.title)
                                        }
                                    } else {
                                        Icon(iconVector, contentDescription = tab.title)
                                    }
                                },
                                modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isSearchActive) {
                    SearchScreen(
                        searchQuery = searchQuery,
                        searchResults = searchResults,
                        searchHistory = searchHistory,
                        onQueryChange = { viewModel.setSearchQuery(it) },
                        onClearQuery = { viewModel.setSearchQuery("") },
                        onClearHistory = { viewModel.clearSearchHistory() },
                        onAppSelect = { viewModel.previewApp(it) },
                        onDownloadClick = { viewModel.downloadAndInstall(it) },
                        onWishlistToggle = { id, state -> viewModel.toggleWishlist(id, state) }
                    )
                } else {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "TabContent"
                    ) { tab ->
                        when (tab) {
                            AppMarketTab.DISCOVER -> DiscoverScreen(
                                editorChoices = editorChoices,
                                allApps = allApps,
                                onAppSelect = { viewModel.previewApp(it) },
                                onDownloadClick = { viewModel.downloadAndInstall(it) },
                                onWishlistToggle = { id, state -> viewModel.toggleWishlist(id, state) },
                                onOpenAiDialog = { viewModel.setAiDialogVisible(true) }
                            )

                            AppMarketTab.GAMES -> GamesScreen(
                                games = filteredGames,
                                selectedCategory = selectedCategory,
                                onCategorySelected = { viewModel.selectCategory(it) },
                                onAppSelect = { viewModel.previewApp(it) },
                                onDownloadClick = { viewModel.downloadAndInstall(it) },
                                onWishlistToggle = { id, state -> viewModel.toggleWishlist(id, state) }
                            )

                            AppMarketTab.APPS -> AppsScreen(
                                apps = filteredApps,
                                selectedCategory = selectedCategory,
                                onCategorySelected = { viewModel.selectCategory(it) },
                                onAppSelect = { viewModel.previewApp(it) },
                                onDownloadClick = { viewModel.downloadAndInstall(it) },
                                onWishlistToggle = { id, state -> viewModel.toggleWishlist(id, state) }
                            )

                            AppMarketTab.MY_APPS -> UpdatesScreen(
                                pendingUpdates = pendingUpdates,
                                installedApps = installedApps,
                                onUpdateAllClick = { viewModel.updateAllPendingApps() },
                                onUpdateAppClick = { viewModel.downloadAndInstall(it) },
                                onUninstallClick = { viewModel.uninstallApp(it) },
                                onAppSelect = { viewModel.previewApp(it) }
                            )

                            AppMarketTab.WISHLIST -> WishlistScreen(
                                wishlistApps = wishlistApps,
                                onAppSelect = { viewModel.previewApp(it) },
                                onDownloadClick = { viewModel.downloadAndInstall(it) },
                                onWishlistToggle = { id, state -> viewModel.toggleWishlist(id, state) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Popup Overlay Sheet for Quick App Info & Install
    if (previewApp != null) {
        AppDetailQuickOverlay(
            app = previewApp!!,
            onDismiss = { viewModel.previewApp(null) },
            onDownloadClick = { viewModel.downloadAndInstall(previewApp!!.id) },
            onWishlistToggle = { viewModel.toggleWishlist(previewApp!!.id, !previewApp!!.isWishlisted) },
            onNavigateToFullDetail = { viewModel.navigateFromPreviewToFullDetail(previewApp!!.id) }
        )
    }

    // Dialogs
    if (showSubmitAppDialog) {
        SubmitAppDialog(
            onDismiss = { viewModel.setSubmitAppDialogVisible(false) },
            onSubmit = { title, dev, cat, type, desc, size ->
                viewModel.submitNewApp(title, dev, cat, type, desc, size)
            }
        )
    }

    if (showAiDialog) {
        AiRecommendationDialog(
            aiQuery = aiQuery,
            aiResult = aiResult,
            isLoading = isAiLoading,
            onQueryChange = { viewModel.setAiQuery(it) },
            onGenerate = { viewModel.generateAiRecommendation() },
            onDismiss = { viewModel.setAiDialogVisible(false) }
        )
    }
}
