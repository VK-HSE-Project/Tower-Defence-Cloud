package com.example.towerdefence.storage.media

import android.net.Uri

interface PhotoRepository {
    fun getPhotos(): List<Uri>
}