package com.swiper.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HowToUseDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        titleContentColor = Lime,
        textContentColor = Color.White,
        title = { Text("How to use", fontWeight = FontWeight.Black, fontSize = 20.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Step("1", "Pick an album, or hit OPEN FOLDER to swipe through any folder on your phone.")
                Step("2", "Swipe left — or tap ‹ Trash — to put a photo in the trash can. Swipe right to keep it.")
                Step("3", "Open the trash can, check your picks, then tap clear all! to really delete them. Android asks once to confirm.")
                Step("4", "Tap a thumbnail in the trash can to change your mind and keep that photo.")
                Text(
                    text = "No account, no upload, no subscription. Everything stays on your phone.",
                    color = Lime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = Lime, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun Step(number: String, text: String) {
    Row {
        Text(number, color = Pink, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.width(20.dp))
        Text(text, color = Color.White, fontSize = 13.sp)
    }
}
