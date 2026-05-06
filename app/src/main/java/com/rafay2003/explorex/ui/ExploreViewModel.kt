package com.rafay2003.explorex.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rafay2003.explorex.data.UnsplashRepository
import com.rafay2003.explorex.data.local.UnsplashPhoto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    repository: UnsplashRepository
) : ViewModel() {

    // This fetches the photos and caches them in the ViewModel scope so they survive screen rotations
    val getAllPhotos: Flow<PagingData<UnsplashPhoto>> = repository.getAllPhotos().cachedIn(viewModelScope)

}