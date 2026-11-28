package com.swiper.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swiper.app.ui.SwiperApp
import com.swiper.app.ui.SwiperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SwiperTheme {
                val viewModel: SwiperViewModel = viewModel()
                SwiperApp(viewModel)
            }
        }
    }
}
