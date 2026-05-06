package com.rafay2003.explorex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unsplash_photos")
data class UnsplashPhoto(
    @PrimaryKey val id: String,
    val description: String?,
    val regularUrl: String,
    val authorName: String,
    val authorUsername: String,
    val page: Int
)