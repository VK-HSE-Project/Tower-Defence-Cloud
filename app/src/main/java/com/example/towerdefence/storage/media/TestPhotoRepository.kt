package com.example.towerdefence.storage.media

import android.content.Context
import android.net.Uri

class TestPhotoRepository(
    private val context: Context
) : PhotoRepository {

    override  fun getPhotos(): List<Uri> {
        val files = context.assets.list("test_photos") ?: return emptyList()

        return files.map {
            fileName ->
            Uri.parse("file:///android_asset/test_photos/${Uri.encode(fileName)}")
        }
    }
}