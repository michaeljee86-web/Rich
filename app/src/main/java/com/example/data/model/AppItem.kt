package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apps")
data class AppItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val developer: String,
    val category: String, // e.g. "Action", "RPG", "Productivity", "Photography", "Tools", "Social"
    val type: String,     // "Game" or "App"
    val iconDrawable: String,
    val bannerDrawable: String = "",
    val rating: Float = 4.5f,
    val reviewCount: Int = 1200,
    val size: String = "45 MB",
    val downloads: String = "1M+",
    val description: String = "",
    val whatsNew: String = "Bug fixes and stability improvements.",
    val isInstalled: Boolean = false,
    val installedVersion: String = "1.0.0",
    val latestVersion: String = "1.0.0",
    val isUpdateAvailable: Boolean = false,
    val isWishlisted: Boolean = false,
    val isEditorChoice: Boolean = false,
    val downloadProgress: Int = 0,
    val isDownloading: Boolean = false
)
