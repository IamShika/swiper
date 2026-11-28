package com.swiper.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF1B1B26)
val Panel = Color(0xFF23232F)
val PanelDeep = Color(0xFF181820)
val Lime = Color(0xFFC7F03A)
val Pink = Color(0xFFFF2A6D)
val Muted = Color(0xFF9A9AA8)

@Composable
fun SwiperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            onPrimary = Ink,
            secondary = Pink,
            onSecondary = Ink,
            background = Ink,
            onBackground = Color.White,
            surface = Panel,
            onSurface = Color.White,
        ),
        content = content,
    )
}
