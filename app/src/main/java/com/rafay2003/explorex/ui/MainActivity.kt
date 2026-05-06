package com.rafay2003.explorex.ui

import android.app.Dialog
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import coil.load
import com.google.android.material.button.MaterialButton
import com.rafay2003.explorex.R
import com.rafay2003.explorex.databinding.ActivityMainBinding
import com.rafay2003.explorex.ui.adapter.UnsplashPagingAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ExploreViewModel by viewModels()

    private val adapter = UnsplashPagingAdapter { imageUrl ->
        showPhotoPreview(imageUrl)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        binding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        binding.recyclerView.setHasFixedSize(true)
        binding.recyclerView.itemAnimator = null
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            viewModel.getAllPhotos.collectLatest { pagingData ->
                adapter.submitData(pagingData)
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            adapter.refresh()
        }

        lifecycleScope.launch {
            adapter.loadStateFlow.collect { loadState ->
                binding.swipeRefresh.isRefreshing = loadState.refresh is LoadState.Loading
            }
        }
    }

    private fun showPhotoPreview(imageUrl: String) {
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.setContentView(R.layout.dialog_photo_preview)

        val previewImageView = dialog.findViewById<ImageView>(R.id.previewImageView)
        val btnSave = dialog.findViewById<MaterialButton>(R.id.btnSave)

        // Load the image smoothly with Coil
        previewImageView.load(imageUrl) {
            crossfade(true)
            crossfade(300)
            allowHardware(false) // 🔥 Fixed: Prevents the hardware bitmap crash when saving
        }

        // 🔥 Save Button Click Listener
        btnSave.setOnClickListener {
            val drawable = previewImageView.drawable
            if (drawable != null) {
                // Convert the currently displayed image into a Bitmap
                val bitmap = drawable.toBitmap()
                saveImageToGallery(bitmap)
                dialog.dismiss() // Close preview after saving
            } else {
                Toast.makeText(this, "Please wait for the image to load", Toast.LENGTH_SHORT).show()
            }
        }

        // Close the dialog if the user clicks the image background
        previewImageView.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveImageToGallery(bitmap: Bitmap) {
        val filename = "ExploreX_${System.currentTimeMillis()}.jpg"
        var fos: OutputStream? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For Android 10 and above (No permissions needed)
                contentResolver?.also { resolver ->
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ExploreX")
                    }
                    val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    fos = imageUri?.let { resolver.openOutputStream(it) }
                }
            } else {
                // For older Android versions
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val appDir = File(imagesDir, "ExploreX")
                if (!appDir.exists()) appDir.mkdir()
                val imageFile = File(appDir, filename)
                fos = FileOutputStream(imageFile)
            }

            fos?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
                Toast.makeText(this, "Saved to Gallery! \uD83D\uDCF8", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show()
        }
    }
}