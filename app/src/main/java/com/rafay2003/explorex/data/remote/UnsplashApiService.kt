package com.rafay2003.explorex.data.remote

import com.rafay2003.explorex.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface UnsplashApiService {

    @Headers("Authorization: Client-ID ${BuildConfig.UNSPLASH_ACCESS_KEY}")
    @GET("photos")
    suspend fun getEditorialPhotos(
        @Query("page") page: Int,
        @Query("per_page") perPage: Int,
        @Query("order_by") order: String = "latest"
    ): List<UnsplashPhotoDto>

    @Headers("Authorization: Client-ID ${BuildConfig.UNSPLASH_ACCESS_KEY}")
    @GET("photos/random")
    suspend fun getRandomPhotos(
        @Query("count") count: Int = 10
    ): List<UnsplashPhotoDto>

    companion object {
        const val BASE_URL = "https://api.unsplash.com/"
    }
}