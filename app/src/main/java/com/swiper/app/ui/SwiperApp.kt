package com.swiper.app.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.swiper.app.SwiperViewModel
import com.swiper.app.util.formatBytes

private enum class Route { Albums, Swipe, Trash }

@Composable
fun SwiperApp(viewModel: SwiperViewModel) {
    var route by remember { mutableStateOf(Route.Albums) }
    var expanded by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    val context = LocalContext.current

    BackHandler(enabled = route != Route.Albums) { route = Route.Albums }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) viewModel.loadAlbums() else viewModel.markPermissionDenied()
    }

    LaunchedEffect(Unit) {
        if (viewModel.hasPermission()) {
            viewModel.loadAlbums()
        } else {
            permissionLauncher.launch(viewModel.requiredPermission())
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    tree,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            viewModel.openFolder(tree)
            route = Route.Swipe
        }
    }

    val deleteRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.clearAll(mediaApproved = true)
        }
    }

    fun clearTrash() {
        val mediaUris = viewModel.mediaUrisToDelete()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && mediaUris.isNotEmpty()) {
            val request = MediaStore.createDeleteRequest(context.contentResolver, mediaUris)
            deleteRequest.launch(IntentSenderRequest.Builder(request.intentSender).build())
        } else {
            viewModel.clearAll(mediaApproved = false)
        }
    }

    when (route) {
        Route.Albums -> AlbumPickerScreen(
            albums = viewModel.albums,
            expanded = expanded,
            permissionDenied = viewModel.permissionDenied,
            onAlbumClick = { album ->
                viewModel.openAlbum(album)
                route = Route.Swipe
            },
            onSeeMore = { expanded = true },
            onOpenFolder = { folderPicker.launch(null) },
            onTrashClick = { route = Route.Trash },
            onHelpClick = { showHelp = true },
            onGrantAccess = { permissionLauncher.launch(viewModel.requiredPermission()) },
        )

        Route.Swipe -> SwipeScreen(
            albumName = viewModel.currentAlbumName,
            photos = viewModel.photos,
            trashedUris = viewModel.trash.map { it.uri }.toSet(),
            loading = viewModel.loadingPhotos,
            trashCount = viewModel.trash.size,
            trashSizeLabel = formatBytes(viewModel.trash.sumOf { it.size }),
            onDecision = { photo, trash -> if (trash) viewModel.trashPhoto(photo) },
            onBack = { route = Route.Albums },
            onOpenTrash = { route = Route.Trash },
        )

        Route.Trash -> TrashScreen(
            items = viewModel.trash,
            trashSizeLabel = formatBytes(viewModel.trash.sumOf { it.size }),
            savedBytes = viewModel.savedBytes,
            onClearAll = { clearTrash() },
            onRestore = { photo -> viewModel.restorePhoto(photo) },
            onBack = { route = Route.Albums },
            onDismissMessage = {
                viewModel.dismissSavedMessage()
                route = Route.Albums
            },
        )
    }

    if (showHelp) {
        HowToUseDialog(onDismiss = { showHelp = false })
    }
}
