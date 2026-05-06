package com.rafay2003.explorex.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UnsplashPhoto::class, UnsplashRemoteKeys::class],
    version = 1,
    exportSchema = false
)
abstract class ExploreXDatabase : RoomDatabase() {
    abstract fun unsplashPhotoDao(): UnsplashPhotoDao
    abstract fun unsplashRemoteKeysDao(): UnsplashRemoteKeysDao
}