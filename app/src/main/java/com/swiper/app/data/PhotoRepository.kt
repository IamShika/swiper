package com.swiper.app.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.content.ContextCompat

/**
 * Reads images from the system MediaStore (all albums, or one album) and from
 * folders the user opened with the storage access framework.
 *
 * Nothing is uploaded anywhere: every query runs against the phone's own index.
 */
class PhotoRepository(private val context: Context) {

    private val resolver get() = context.contentResolver

    fun requiredPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, requiredPermission()) == PackageManager.PERMISSION_GRANTED

    private fun collection(): Uri =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

    /** Every album on the device, plus the synthetic "ALL ALBUM" entry shown first. */
    fun loadAlbums(): List<Album> {
        val photos = loadMedia(bucketId = null)

        val albums = mutableListOf<Album>()
        albums += Album(
            bucketId = null,
            name = "ALL ALBUM",
            location = "${photos.size} photos",
            count = photos.size,
            size = photos.sumOf { it.size },
            cover = photos.firstOrNull()?.uri,
            isAll = true,
        )

        val grouped = photos.filter { it.bucketId != null }.groupBy { it.bucketId!! }
        grouped.values
            .map { group ->
                val first = group.first()
                Album(
                    bucketId = first.bucketId,
                    name = (first.albumName ?: "Unknown").uppercase(),
                    location = first.location ?: "device",
                    count = group.size,
                    size = group.sumOf { it.size },
                    cover = first.uri,
                )
            }
            .sortedByDescending { it.count }
            .forEach { albums += it }

        return albums
    }

    /** Photos in one MediaStore bucket, newest first. Pass null for every photo. */
    fun loadMedia(bucketId: String?): List<Photo> {
        val columns = mutableListOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_MODIFIED,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            columns += MediaStore.Images.Media.RELATIVE_PATH
        }

        val selection = if (bucketId != null) "${MediaStore.Images.Media.BUCKET_ID} = ?" else null
        val selectionArgs = if (bucketId != null) arrayOf(bucketId) else null
        val base = collection()
        val result = mutableListOf<Photo>()

        runCatching {
            resolver.query(
                base,
                columns.toTypedArray(),
                selection,
                selectionArgs,
                "${MediaStore.Images.Media.DATE_MODIFIED} DESC",
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val takenColumn = cursor.getColumnIndex(MediaStore.Images.Media.DATE_TAKEN)
                val modifiedColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_MODIFIED)
                val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val bucketColumn = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_ID)
                val bucketNameColumn = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                val widthColumn = cursor.getColumnIndex(MediaStore.Images.Media.WIDTH)
                val heightColumn = cursor.getColumnIndex(MediaStore.Images.Media.HEIGHT)
                val pathColumn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                } else {
                    -1
                }

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val modified = cursor.getLong(modifiedColumn) * 1000L
                    val taken = if (takenColumn >= 0 && !cursor.isNull(takenColumn)) {
                        cursor.getLong(takenColumn)
                    } else {
                        modified
                    }
                    result += Photo(
                        uri = ContentUris.withAppendedId(base, id),
                        name = cursor.getString(nameColumn) ?: "image",
                        size = cursor.getLong(sizeColumn),
                        dateTaken = if (taken > 0L) taken else modified,
                        mime = cursor.getString(mimeColumn) ?: "image/*",
                        width = if (widthColumn >= 0) cursor.getInt(widthColumn) else 0,
                        height = if (heightColumn >= 0) cursor.getInt(heightColumn) else 0,
                        bucketId = if (bucketColumn >= 0) cursor.getString(bucketColumn) else null,
                        albumName = if (bucketNameColumn >= 0) cursor.getString(bucketNameColumn) else null,
                        location = if (pathColumn >= 0) cursor.getString(pathColumn)?.trimEnd('/') else null,
                        source = PhotoSource.MediaStore,
                    )
                }
            }
        }

        return result
    }

    /** Images inside a folder the user picked with ACTION_OPEN_DOCUMENT_TREE. */
    fun loadFolder(tree: Uri): List<Photo> {
        val folderName = folderName(tree) ?: "Folder"
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            tree,
            DocumentsContract.getTreeDocumentId(tree),
        )
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        val result = mutableListOf<Photo>()

        runCatching {
            resolver.query(children, projection, null, null, null)?.use { cursor ->
                val documentColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeColumn = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val modifiedColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext()) {
                    val mime = cursor.getString(mimeColumn) ?: ""
                    val documentId = cursor.getString(documentColumn)
                    if (mime.startsWith("image/") && documentId != null) {
                        result += Photo(
                            uri = DocumentsContract.buildDocumentUriUsingTree(tree, documentId),
                            name = cursor.getString(nameColumn) ?: "image",
                            size = if (sizeColumn >= 0 && !cursor.isNull(sizeColumn)) cursor.getLong(sizeColumn) else 0L,
                            dateTaken = if (modifiedColumn >= 0 && !cursor.isNull(modifiedColumn)) cursor.getLong(modifiedColumn) else 0L,
                            mime = mime,
                            width = 0,
                            height = 0,
                            albumName = folderName,
                            location = "folder",
                            source = PhotoSource.Folder,
                        )
                    }
                }
            }
        }

        return result.sortedByDescending { it.dateTaken }
    }

    fun folderName(tree: Uri): String? = runCatching {
        val documentUri = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        resolver.query(
            documentUri,
            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()
}
