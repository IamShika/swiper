package com.swiper.app.ui

import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.swiper.app.data.Photo
import com.swiper.app.util.deviceName
import com.swiper.app.util.formatBytes
import com.swiper.app.util.formatDate
import com.swiper.app.util.formatLabel
import com.swiper.app.util.formatTime
import com.swiper.app.util.rememberThumbnail
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

@Composable
fun SwipeScreen(
    albumName: String,
    photos: List<Photo>,
    trashedUris: Set<Uri>,
    loading: Boolean,
    trashCount: Int,
    trashSizeLabel: String,
    onDecision: (Photo, Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenTrash: () -> Unit,
) {
    // Whatever sits in the trash can is out of the deck, so a photo you just threw
    // away can never be shown again, not even for one frame.
    val deck = remember(photos, trashedUris) { photos.filterNot { it.uri in trashedUris } }
    var index by remember(photos) { mutableStateOf(0) }
    val position = index.coerceIn(0, maxOf(deck.lastIndex, 0))
    val photo = deck.getOrNull(position)
    val upcoming = deck.getOrNull(position + 1)

    val offset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var cardWidth by remember { mutableStateOf(0f) }
    val threshold = with(LocalDensity.current) { 110.dp.toPx() }

    /** Uri whose bitmap the card is currently showing, used to hold the deck until it is ready. */
    var readyUri by remember { mutableStateOf<Uri?>(null) }

    var showPicker by remember(photos) { mutableStateOf(false) }
    var pickerOpened by remember(photos) { mutableStateOf(false) }

    LaunchedEffect(loading, deck.size) {
        if (!loading && deck.isNotEmpty() && !pickerOpened) {
            pickerOpened = true
            showPicker = true
        }
    }

    fun startAt(target: Photo) {
        val at = deck.indexOfFirst { it.uri == target.uri }
        if (at >= 0) index = at
        showPicker = false
        scope.launch { offset.snapTo(0f) }
    }

    fun decide(trash: Boolean) {
        val current = photo ?: return
        val nextUri = deck.getOrNull(position + 1)?.uri
        val target = if (trash) -cardWidth * 1.4f else cardWidth * 1.4f
        scope.launch {
            offset.animateTo(target, tween(durationMillis = 180))
            onDecision(current, trash)
            // Throwing a photo away removes it from the deck, so the next one slides up
            // into the same slot. Keeping it only advances the cursor.
            if (!trash) index = position + 1
            // The following bitmap may still be decoding. Keep the card out of sight
            // until it can be drawn, otherwise the old photo snaps back into the middle
            // of the screen for a moment before the new one appears.
            if (nextUri != null) {
                withTimeoutOrNull(900) { snapshotFlow { readyUri }.first { it == nextUri } }
            }
            offset.snapTo(0f)
        }
    }

    Column(Modifier.fillMaxSize().background(Ink).systemBarsPadding().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "‹ Back",
                color = Lime,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.clickable { onBack() }.padding(vertical = 6.dp),
            )
            if (deck.isNotEmpty()) {
                Text(
                    text = "START FROM",
                    color = Lime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { showPicker = true }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
        }
        Text(
            text = albumName,
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Black,
            maxLines = 2,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = photo?.name ?: "",
            color = Muted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = metaText(photo),
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))

        Box(Modifier.weight(1f).fillMaxWidth()) {
            TrashCanIcon(Modifier.size(46.dp).align(Alignment.CenterStart))
            CheckIcon(Modifier.size(46.dp).align(Alignment.CenterEnd))

            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading photos…", color = Muted, fontSize = 13.sp)
                }

                photo == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "All done!\nNo more photos in this album.",
                        color = Lime,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                    )
                }

                else -> {
                    if (upcoming != null) {
                        Box(
                            Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(26.dp)).background(PanelDeep),
                        ) {
                            // Decoded at the same size the card uses, so the real card hits
                            // the bitmap cache instead of decoding again.
                            val nextThumb = rememberThumbnail(upcoming.uri, 1080)
                            if (nextThumb != null) {
                                Image(
                                    bitmap = nextThumb,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)),
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.5f,
                                )
                            }
                        }
                    }

                    Box(
                        Modifier.fillMaxSize()
                            .onSizeChanged { cardWidth = it.width.toFloat() }
                            .graphicsLayer {
                                translationX = offset.value
                                rotationZ = offset.value / 60f
                            }
                            .pointerInput(photo.uri, cardWidth) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        val dragged = offset.value
                                        if (abs(dragged) > threshold) {
                                            decide(dragged < 0f)
                                        } else {
                                            scope.launch { offset.animateTo(0f, spring()) }
                                        }
                                    },
                                ) { change, dragAmount ->
                                    change.consume()
                                    scope.launch { offset.snapTo(offset.value + dragAmount) }
                                }
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .background(PanelDeep),
                    ) {
                        val image = rememberThumbnail(photo.uri, 1080)
                        LaunchedEffect(photo.uri, image) {
                            if (image != null) readyUri = photo.uri
                        }
                        if (image != null) {
                            Image(
                                bitmap = image,
                                contentDescription = photo.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "‹ Trash",
                color = Pink,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.clickable { decide(true) }.padding(8.dp),
            )
            Text(
                text = "Keep ›",
                color = Lime,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.clickable { decide(false) }.padding(8.dp),
            )
        }

        Text(
            text = "Trashed $trashCount @ $trashSizeLabel",
            color = Lime,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clickable { onOpenTrash() }.padding(vertical = 12.dp),
        )
    }

    if (showPicker) {
        StartPickerDialog(
            photos = deck,
            onPick = { startAt(it) },
            onDismiss = { showPicker = false },
        )
    }
}

/** Lets you choose which photo of the album the deck starts from. */
@Composable
private fun StartPickerDialog(
    photos: List<Photo>,
    onPick: (Photo) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.8f)
                .clip(RoundedCornerShape(20.dp))
                .background(Panel)
                .padding(14.dp),
        ) {
            Text(
                text = "PICK WHERE TO START",
                color = Lime,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = "tap a photo and swiping begins there",
                color = Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(photos, key = { it.uri.toString() }) { photo ->
                    val thumb = rememberThumbnail(photo.uri, 300)
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(PanelDeep)
                            .clickable { onPick(photo) },
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb,
                                contentDescription = photo.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "cancel",
                    color = Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.clickable { onDismiss() }.padding(8.dp),
                )
                Text(
                    text = "start from the beginning",
                    color = Lime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.clickable { photos.firstOrNull()?.let(onPick) }.padding(8.dp),
                )
            }
        }
    }
}

private fun metaText(photo: Photo?): String {
    if (photo == null) return ""
    val builder = StringBuilder()
    builder.append("${formatBytes(photo.size)}, taken on ${formatDate(photo.dateTaken)} @ ${formatTime(photo.dateTaken)}")
    if (photo.width > 0 && photo.height > 0) builder.append(", ${photo.width}×${photo.height}")
    builder.append(", ${deviceName()}, ${formatLabel(photo.mime)}")
    return builder.toString()
}
