package com.swiper.app.data

import android.content.Context
import android.net.Uri

/**
 * Remembers which photos were swiped into the trash can, so the list survives an
 * app restart. Small enough for SharedPreferences: one line per photo.
 */
class TrashStore(context: Context) {

    private val prefs = context.getSharedPreferences("swiper", Context.MODE_PRIVATE)

    fun load(): List<Photo> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return raw.split('\n').mapNotNull { decode(it) }
    }

    fun save(items: List<Photo>) {
        prefs.edit().putString(KEY, items.joinToString("\n") { encode(it) }).apply()
    }

    private fun encode(photo: Photo): String = listOf(
        photo.uri.toString(),
        photo.name,
        photo.size.toString(),
        photo.dateTaken.toString(),
        photo.mime,
        photo.width.toString(),
        photo.height.toString(),
        photo.source.name,
        photo.albumName ?: "",
        photo.bucketId ?: "",
        photo.location ?: "",
    ).joinToString(SEPARATOR)

    private fun decode(line: String): Photo? {
        val parts = line.split(SEPARATOR)
        if (parts.size < 11) return null
        return runCatching {
            Photo(
                uri = Uri.parse(parts[0]),
                name = parts[1],
                size = parts[2].toLong(),
                dateTaken = parts[3].toLong(),
                mime = parts[4],
                width = parts[5].toInt(),
                height = parts[6].toInt(),
                source = PhotoSource.valueOf(parts[7]),
                albumName = parts[8].ifBlank { null },
                bucketId = parts[9].ifBlank { null },
                location = parts[10].ifBlank { null },
            )
        }.getOrNull()
    }

    private companion object {
        const val KEY = "trash_v1"
        const val SEPARATOR = "\u001f"
    }
}
