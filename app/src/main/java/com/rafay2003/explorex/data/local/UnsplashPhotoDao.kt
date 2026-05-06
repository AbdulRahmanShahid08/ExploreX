package com.rafay2003.explorex.data.local

import androidx.paging.PagingSource
import androidx.room.*

@Dao
interface UnsplashPhotoDao {
    @Query("SELECT * FROM unsplash_photos ORDER BY page ASC")
    fun getAllPhotos(): PagingSource<Int, UnsplashPhoto>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(photos: List<UnsplashPhoto>)

    @Query("DELETE FROM unsplash_photos")
    suspend fun clearAll()
}