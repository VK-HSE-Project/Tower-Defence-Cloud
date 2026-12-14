package com.example.towerdefence.storage.media

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.IOException
import java.io.InputStream

class PhotoMetadataExtractor(
    private val context: Context
) {
    private fun openPhoto(uri: Uri): InputStream {
        val path = uri.path ?: throw IOException("Invalid URI")

        return if (path.startsWith("/android_asset/")) {
            context.assets.open(
                path.removePrefix("/android_asset/")
            )
        } else {
            context.contentResolver.openInputStream(uri)
                ?: throw IOException("Cannot open photo")
        }
    }

    fun extract(uri: Uri): PhotoMetadata {
        val bytes = openPhoto(uri).use {
            stream -> stream.readBytes()
        }

        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true

        BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size, options
        )

        val exif = try {
            ExifInterface(bytes.inputStream())
        } catch (e: IOException) {
            null
        }

        val coordinates = exif?.latLong

        return PhotoMetadata(
            fileName = uri.lastPathSegment ?: "Unknown",
            path = uri.toString(),
            size = bytes.size,
            mimeType = options.outMimeType,
            width = options.outWidth,
            height = options.outHeight,
            dateTaken = exif?.getAttribute(
                ExifInterface.TAG_DATETIME_ORIGINAL
            ),
            orientation = exif?.getAttribute(
                ExifInterface.TAG_ORIENTATION
            )?.toIntOrNull(),
            latitude = coordinates?.get(0),
            longitude = coordinates?.get(1)
        )
    }


    fun extractAll(photos: List<Uri>): List<PhotoMetadata> {
        return photos.map { photo -> extract(photo) }
    }

    fun extractFiltered(
        photos: List<Uri>,
        predicate: (PhotoMetadata) -> Boolean
    ): List<PhotoMetadata>
    {
        return extractAll(photos).filter(predicate)
    }


}