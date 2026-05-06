package com.rafay2003.explorex.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.rafay2003.explorex.data.local.ExploreXDatabase
import com.rafay2003.explorex.data.local.UnsplashPhoto
import com.rafay2003.explorex.data.local.UnsplashRemoteKeys
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class UnsplashRemoteMediator(
    private val apiService: UnsplashApiService,
    private val database: ExploreXDatabase
) : RemoteMediator<Int, UnsplashPhoto>() {

    private val photoDao = database.unsplashPhotoDao()
    private val remoteKeysDao = database.unsplashRemoteKeysDao()

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, UnsplashPhoto>
    ): MediatorResult {
        return try {

            val currentPage = when (loadType) {
                LoadType.REFRESH -> 1   // ✅ Always reset on refresh

                LoadType.PREPEND -> {
                    val remoteKeys = getRemoteKeyForFirstItem(state)
                    val prevPage = remoteKeys?.prevPage
                        ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                    prevPage
                }

                LoadType.APPEND -> {
                    val remoteKeys = getRemoteKeyForLastItem(state)
                    val nextPage = remoteKeys?.nextPage
                        ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                    nextPage
                }
            }

            // 🔥 Fetch logic
            val response = if (loadType == LoadType.REFRESH) {
                apiService.getRandomPhotos(10)   // ✅ random on swipe
            } else {
                apiService.getEditorialPhotos(page = currentPage, perPage = 10)
            }

            val endOfPaginationReached = response.isEmpty()

            database.withTransaction {

                if (loadType == LoadType.REFRESH) {
                    remoteKeysDao.clearRemoteKeys()
                    photoDao.clearAll()
                }

                val prevPage = if (currentPage == 1) null else currentPage - 1
                val nextPage = if (endOfPaginationReached) null else currentPage + 1

                val keys = response.map {
                    UnsplashRemoteKeys(
                        id = it.id,
                        prevPage = prevPage,
                        nextPage = nextPage
                    )
                }

                val photos = response.map {
                    UnsplashPhoto(
                        id = it.id,
                        description = it.description,
                        regularUrl = it.urls.regular,
                        authorName = it.user.name,
                        authorUsername = it.user.username,
                        page = currentPage // 🔥 Saves the exact page order to prevent jumping
                    )
                }

                remoteKeysDao.insertAll(keys)
                photoDao.insertAll(photos)
            }

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)

        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, UnsplashPhoto>): UnsplashRemoteKeys? {
        return state.pages.firstOrNull { it.data.isNotEmpty() }
            ?.data?.firstOrNull()
            ?.let { photo -> remoteKeysDao.getRemoteKeys(photo.id) }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, UnsplashPhoto>): UnsplashRemoteKeys? {
        return state.pages.lastOrNull { it.data.isNotEmpty() }
            ?.data?.lastOrNull()
            ?.let { photo -> remoteKeysDao.getRemoteKeys(photo.id) }
    }
}