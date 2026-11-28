package com.swiper.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiper.app.data.Album
import com.swiper.app.util.rememberThumbnail

@Composable
fun AlbumPickerScreen(
    albums: List<Album>,
    expanded: Boolean,
    permissionDenied: Boolean,
    onAlbumClick: (Album) -> Unit,
    onSeeMore: () -> Unit,
    onOpenFolder: () -> Unit,
    onTrashClick: () -> Unit,
    onHelpClick: () -> Unit,
    onGrantAccess: () -> Unit,
) {
    val visible = if (expanded) albums else albums.take(10)

    Column(Modifier.fillMaxSize().background(Ink).systemBarsPadding()) {
        Header(onHelpClick)

        Box(Modifier.weight(1f).fillMaxWidth().background(Panel)) {
            when {
                permissionDenied -> PermissionPanel(onGrantAccess)
                albums.isEmpty() -> Text(
                    text = "No photos found on this device yet.",
                    color = Muted,
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(visible) { album ->
                        AlbumTile(album = album, onClick = { onAlbumClick(album) })
                    }
                    if (!expanded && albums.size > visible.size) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = "See More ›",
                                color = Lime,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSeeMore() }
                                    .padding(end = 4.dp, top = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        Footer(onOpenFolder = onOpenFolder, onTrashClick = onTrashClick)
    }
}

@Composable
private fun Header(onHelpClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "SWIPER",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.width(4.dp))
            TrashCanIcon(Modifier.size(26.dp))
            Spacer(Modifier.weight(1f))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onHelpClick() }.padding(6.dp),
            ) {
                Text("?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("How to use", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(
            text = "Choose your album and get swiping",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun AlbumTile(album: Album, onClick: () -> Unit) {
    Column(Modifier.clickable { onClick() }) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(Lime),
            contentAlignment = Alignment.Center,
        ) {
            if (album.isAll) {
                Text(
                    text = "ALL\nALBUM",
                    color = Pink,
                    fontSize = 24.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Left,
                )
            } else {
                val cover = rememberThumbnail(album.cover, 360)
                if (cover != null) {
                    Image(
                        bitmap = cover,
                        contentDescription = album.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = album.name,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "(${album.location})",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PermissionPanel(onGrantAccess: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Swiper needs to see your photos",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Nothing is uploaded. Swiper only reads the album list on this device so you can swipe through it.",
            color = Muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.clip(RoundedCornerShape(4.dp)).background(Lime).clickable { onGrantAccess() }
                .padding(horizontal = 22.dp, vertical = 12.dp),
        ) {
            Text("GRANT ACCESS", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun Footer(onOpenFolder: () -> Unit, onTrashClick: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)) {
            Text("Your album is not here?", color = Lime, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(PanelDeep)
                    .clickable { onOpenFolder() }.padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "OPEN FOLDER",
                    color = Lime,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().background(PanelDeep).clickable { onTrashClick() }
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TrashCanIcon(Modifier.size(30.dp))
            Text("TRASH CAN", color = Pink, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }
    }
}
