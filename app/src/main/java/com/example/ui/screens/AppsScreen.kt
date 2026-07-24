package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppItem
import com.example.ui.components.AppRowItem
import com.example.ui.components.CategoryChips
import com.example.ui.components.HeroBanner

@Composable
fun AppsScreen(
    apps: List<AppItem>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onAppSelect: (Int) -> Unit,
    onDownloadClick: (Int) -> Unit,
    onWishlistToggle: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val appCategories = listOf("All", "Productivity", "Photography", "Tools", "Health", "Social", "Entertainment")
    val featuredApp = apps.firstOrNull { it.bannerDrawable.isNotEmpty() } ?: apps.firstOrNull()

    Column(modifier = modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Chips
        CategoryChips(
            categories = appCategories,
            selectedCategory = selectedCategory,
            onCategorySelected = onCategorySelected,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (selectedCategory == "All" && featuredApp != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = "SPOTLIGHT APP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        HeroBanner(
                            app = featuredApp,
                            onClick = { onAppSelect(featuredApp.id) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            item {
                Text(
                    text = if (selectedCategory == "All") "Popular Applications" else "$selectedCategory Apps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (apps.isEmpty()) {
                item {
                    Text(
                        text = "No applications found in this category.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(apps) { app ->
                    AppRowItem(
                        app = app,
                        onClick = { onAppSelect(app.id) },
                        onDownloadClick = { onDownloadClick(app.id) },
                        onWishlistToggle = { onWishlistToggle(app.id, !app.isWishlisted) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}
