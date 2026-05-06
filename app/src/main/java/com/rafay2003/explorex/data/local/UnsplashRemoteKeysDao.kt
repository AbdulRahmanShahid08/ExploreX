package com.rafay2003.explorex.data.local

import androidx.room.*

@Dao
interface UnsplashRemoteKeysDao {

    @Query("SELECT * FROM unsplash_remote_keys WHERE id = :id")
    suspend fun getRemoteKeys(id: String): UnsplashRemoteKeys?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKey: List<UnsplashRemoteKeys>)

    @Query("DELETE FROM unsplash_remote_keys")
    suspend fun clearRemoteKeys()
}