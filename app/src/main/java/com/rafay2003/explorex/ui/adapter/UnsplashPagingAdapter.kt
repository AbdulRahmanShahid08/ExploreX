package com.rafay2003.explorex.ui.adapter

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.request.CachePolicy
import com.rafay2003.explorex.data.local.UnsplashPhoto
import com.rafay2003.explorex.databinding.ItemPhotoBinding

class UnsplashPagingAdapter(
    private val onPhotoClick: (String) -> Unit
) : PagingDataAdapter<UnsplashPhoto, UnsplashPagingAdapter.PhotoViewHolder>(COMPARATOR) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemPhotoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val photo = getItem(position)
        if (photo != null) {
            holder.bind(photo, onPhotoClick)
        }
    }

    class PhotoViewHolder(private val binding: ItemPhotoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(photo: UnsplashPhoto, onPhotoClick: (String) -> Unit) {
            binding.imageView.load(photo.regularUrl) {
                crossfade(200) // Faster crossfade for snappier UI
                bitmapConfig(Bitmap.Config.RGB_565) // 🔥 CRITICAL for smooth scrolling (uses 50% less RAM)
                memoryCachePolicy(CachePolicy.ENABLED)
                diskCachePolicy(CachePolicy.ENABLED)
                networkCachePolicy(CachePolicy.ENABLED)
            }
            binding.txtAuthor.text = photo.authorName

            binding.root.setOnClickListener {
                onPhotoClick(photo.regularUrl)
            }
        }
    }

    companion object {
        private val COMPARATOR = object : DiffUtil.ItemCallback<UnsplashPhoto>() {
            override fun areItemsTheSame(oldItem: UnsplashPhoto, newItem: UnsplashPhoto) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: UnsplashPhoto, newItem: UnsplashPhoto) =
                oldItem == newItem
        }
    }
}