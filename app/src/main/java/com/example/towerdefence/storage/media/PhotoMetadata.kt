package com.example.towerdefence.storage.media

data class PhotoMetadata(
    val fileName: String,
    val path: String,
    val size: Int,
    val mimeType: String?,
    val width: Int,
    val height: Int,
    val dateTaken: String?,
    val orientation: Int?,
    val latitude: Double?,
    val longitude: Double?
)