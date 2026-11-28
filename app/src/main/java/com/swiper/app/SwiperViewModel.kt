package com.swiper.app

import android.app.Application
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.swiper.app.data.Album
import com.swiper.app.data.Photo
import com.swiper.app.data.PhotoRepository
import com.swiper.app.data.PhotoSource
import com.swiper.app.data.TrashStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SwiperViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = PhotoRepository(app)
    private val store = TrashStore(app)

    var albums by mutableStateOf<List<Album>>(emptyList())
        private set

    var photos by mutableStateOf<List<Photo>>(emptyList())
        private set

    var currentAlbumName by mutableStateOf("")
        private set

    var loadingPhotos by mutableStateOf(false)
        private set

    var permissionDenied by mutableStateOf(false)
        private set

    var trash by mutableStateOf(store.load())
        private set

    var savedBytes by mutableStateOf(0L)
        private set

    fun requiredPermission(): String = repository.requiredPermission()

    fun hasPermission(): Boolean = repository.hasPermission()

    fun markPermissionDenied() {
        permissionDenied = true
    }

    fun loadAlbums() {
        permissionDenied = false
        viewModelScope.launch {
            albums = withContext(Dispatchers.IO) { repository.loadAlbums() }
        }
    }

    fun openAlbum(album: Album) {
        currentAlbumName = album.name
        loadingPhotos = true
        photos = emptyList()
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repository.loadMedia(album.bucketId) }
            photos = loaded
            loadingPhotos = false
        }
    }

    fun openFolder(tree: Uri) {
        currentAlbumName = "FOLDER"
        loadingPhotos = true
        photos = emptyList()
        savedBytes = 0L
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { repository.loadFolder(tree) }
            val name = withContext(Dispatchers.IO) { repository.folderName(tree) }
            currentAlbumName = (name ?: "FOLDER").uppercase()
            photos = loaded
            loadingPhotos = false
        }
    }

    fun trashPhoto(photo: Photo) {
        if (trash.none { it.uri == photo.uri }) {
            trash = trash + photo
            store.save(trash)
            savedBytes = 0L
        }
    }

    fun restorePhoto(photo: Photo) {
        trash = trash.filterNot { it.uri == photo.uri }
        store.save(trash)
    }

    /** Android 11+ needs one confirmation dialog before MediaStore files can be deleted. */
    fun needsSystemPrompt(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && mediaUrisToDelete().isNotEmpty()

    fun mediaUrisToDelete(): List<Uri> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            trash.filter { it.source == PhotoSource.MediaStore }.map { it.uri }
        } else {
            emptyList()
        }

    /**
     * Deletes everything in the trash can. [mediaApproved] is true when the user just
     * confirmed the system delete dialog, which means the MediaStore files are already gone.
     */
    fun clearAll(mediaApproved: Boolean) {
        val resolver = getApplication<Application>().contentResolver
        val pending = trash
        var freed = 0L
        val leftovers = mutableListOf<Photo>()

        pending.forEach { photo ->
            val deleted = when {
                photo.source == PhotoSource.Folder ->
                    runCatching { DocumentsContract.deleteDocument(resolver, photo.uri) }.getOrDefault(false)
                mediaApproved -> true
                Build.VERSION.SDK_INT < Build.VERSION_CODES.R ->
                    runCatching { resolver.delete(photo.uri, null, null) > 0 }.getOrDefault(false)
                else -> false
            }
            if (deleted) freed += photo.size else leftovers += photo
        }

        trash = leftovers
        store.save(leftovers)
        savedBytes = freed
    }

    fun dismissSavedMessage() {
        savedBytes = 0L
    }
}
