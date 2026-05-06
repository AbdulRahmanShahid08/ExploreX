package com.rafay2003.explorex.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rafay2003.explorex.data.local.ExploreXDatabase
import com.rafay2003.explorex.data.local.UnsplashPhoto
import com.rafay2003.explorex.data.remote.UnsplashApiService
import com.rafay2003.explorex.data.remote.UnsplashRemoteMediator
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UnsplashRepository @Inject constructor(
    private val apiService: UnsplashApiService,
    private val database: ExploreXDatabase
) {
    @OptIn(ExperimentalPagingApi::class)
    fun getAllPhotos(): Flow<PagingData<UnsplashPhoto>> {
        val pagingSourceFactory = { database.unsplashPhotoDao().getAllPhotos() }

        return Pager(
            config = PagingConfig(
                pageSize = 20, //
                prefetchDistance = 10,
                initialLoadSize = 20,
                enablePlaceholders = false
            ),
            remoteMediator = UnsplashRemoteMediator(
                apiService = apiService,
                database = database
            ),
            pagingSourceFactory = pagingSourceFactory
        ).flow
    }
}