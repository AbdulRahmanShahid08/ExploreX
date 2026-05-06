package com.rafay2003.explorex.data.remote

data class UnsplashPhotoDto(
    val id: String,
    val description: String?,
    val urls: UnsplashUrlsDto,
    val user: UnsplashUserDto
)

data class UnsplashUrlsDto(
    val regular: String,
    val small: String
)

data class UnsplashUserDto(
    val name: String,
    val username: String
)