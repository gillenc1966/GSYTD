package com.gillcosystems.mediadownloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import com.gillcosystems.mediadownloader.data.DownloadViewModel
import com.gillcosystems.mediadownloader.ui.MixDownloadScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val viewModel = remember { DownloadViewModel() }
                MixDownloadScreen(viewModel)
            }
        }
    }
}
