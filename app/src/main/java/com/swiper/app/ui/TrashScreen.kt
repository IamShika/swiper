package com.swiper.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiper.app.data.Photo
import com.swiper.app.util.formatBytes
import com.swiper.app.util.rememberThumbnail

@Composable
fun TrashScreen(
    items: List<Photo>,
    trashSizeLabel: String,
    savedBytes: Long,
    onClearAll: () -> Unit,
    onRestore: (Photo) -> Unit,
    onBack: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(Ink).systemBarsPadding()) {
        Column(Modifier.padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "‹ Back",
                color = Lime,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.clickable { onBack() }.padding(vertical = 6.dp),
            )
            Text(
                text = "TRASH CAN",
                color = Pink,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
            )
            Text(
                text = "Trashed ${items.size} @ $trashSizeLabel",
                color = Pink,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
            )
        }
        Spacer(Modifier.height(10.dp))

        Box(
            Modifier.fillMaxSize()
                .padding(start = 14.dp, end = 14.dp, bottom = 18.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PanelDeep),
        ) {
            when {
                savedBytes > 0L -> SavedPanel(savedBytes = savedBytes, onDismiss = onDismissMessage)
                items.isEmpty() -> EmptyPanel()
                else -> {
                    PhotoGrid(photos = items, onRestore = onRestore)
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(12.dp)
                            .clip(RoundedCornerShape(3.dp)).background(Lime)
                            .clickable { onClearAll() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("clear all!", color = Pink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoGrid(photos: List<Photo>, onRestore: (Photo) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 58.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(photos) { photo ->
            val thumb = rememberThumbnail(photo.uri, 300)
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(6.dp))
                    .background(Panel).clickable { onRestore(photo) },
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = photo.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
                Text(
                    text = "tap to keep",
                    color = Color.White,
                    fontSize = 7.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f)).padding(2.dp),
                )
            }
        }
    }
}

@Composable
private fun SavedPanel(savedBytes: Long, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CheckIcon(Modifier.size(96.dp))
        Spacer(Modifier.height(28.dp))
        Text("WHOA!", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Text("YOU SAVED", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text("${formatBytes(savedBytes)}!", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text("AMAZING!", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(28.dp))
        Text(
            text = "tap to continue",
            color = Lime,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onDismiss() }.padding(10.dp),
        )
    }
}

@Composable
private fun EmptyPanel() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Canvas(Modifier.fillMaxWidth(0.7f).height(120.dp)) {
            val squiggle = Path().apply {
                moveTo(size.width * 0.02f, size.height * 0.72f)
                cubicTo(
                    size.width * 0.22f, size.height * 0.02f,
                    size.width * 0.42f, size.height * 0.98f,
                    size.width * 0.6f, size.height * 0.48f,
                )
                cubicTo(
                    size.width * 0.72f, size.height * 0.16f,
                    size.width * 0.86f, size.height * 0.3f,
                    size.width * 0.98f, size.height * 0.58f,
                )
            }
            drawPath(squiggle, Color(0xFF55555F), style = Stroke(width = 5f, cap = StrokeCap.Round))
        }
        Spacer(Modifier.height(20.dp))
        Text("images trashed", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Text("will show here", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "swipe left on a photo to fill this up",
            color = Muted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
        )
    }
}
