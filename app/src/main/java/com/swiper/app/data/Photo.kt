package com.swiper.app.data

import android.net.Uri

/** Where a photo lives: the system MediaStore, or a folder the user opened through SAF. */
enum class PhotoSource { MediaStore, Folder }

data class Photo(
    val uri: Uri,
    val name: String,
    val size: Long,
    val dateTaken: Long,
    val mime: String,
    val width: Int,
    val height: Int,
    val bucketId: String? = null,
    val albumName: String? = null,
    val location: String? = null,
    val source: PhotoSource = PhotoSource.MediaStore,
)

data class Album(
    val bucketId: String?,
    val name: String,
    val location: String,
    val count: Int,
    val size: Long,
    val cover: Uri?,
    val isAll: Boolean = false,
)
