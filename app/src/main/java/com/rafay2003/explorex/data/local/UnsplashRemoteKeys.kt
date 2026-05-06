package com.rafay2003.explorex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unsplash_remote_keys")
data class UnsplashRemoteKeys(
    @PrimaryKey val id: String,
    val prevPage: Int?,
    val nextPage: Int?
)