package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class AppReview(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appId: Int,
    val userName: String,
    val rating: Int,
    val comment: String,
    val date: String = "2 days ago"
)
