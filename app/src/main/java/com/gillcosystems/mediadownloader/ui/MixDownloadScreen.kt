package com.gillcosystems.mediadownloader.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gillcosystems.mediadownloader.data.DownloadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixDownloadScreen(viewModel: DownloadViewModel) {
    val tracks by viewModel.tracks.collectAsState()
    val isAllSelected by viewModel.isAllSelected.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var urlInput by remember { mutableStateOf("") }

    Scaffold { p ->
        Column(Modifier.fillMaxSize().padding(p).padding(32.dp)) {
            Text("Gillco Systems Downloader", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(bottom = 16.dp))
            OutlinedTextField(urlInput, { urlInput = it }, label = { Text("Paste Media URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(16.dp))
            Button({ viewModel.fetchMedia(urlInput) }, enabled = urlInput.isNotBlank() && !isLoading, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                if (isLoading) CircularProgressIndicator(Modifier.size(24.dp)) else Text("Fetch Media Info")
            }
            if (errorMessage != null) Text(errorMessage!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            if (tracks.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Card(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Row(VerticalAlignment.CenterVertically, Modifier.padding(16.dp)) {
                        Checkbox(isAllSelected, { viewModel.toggleMasterSelection(it) })
                        Spacer(Modifier.width(16.dp)); Text("Select Whole Mix", style = MaterialTheme.typography.titleMedium)
                    }
                }
                LazyVerticalGrid(GridCells.Adaptive(minSize = 400.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.weight(1f)) {
                    items(tracks) { track ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(VerticalAlignment.CenterVertically, Modifier.padding(16.dp)) {
                                Checkbox(track.isSelected, { viewModel.toggleTrackSelection(track.id) })
                                Spacer(Modifier.width(16.dp)); Text(track.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
                Button({ println("Ready: ${viewModel.getSelectedUrls().size}") }, Modifier.fillMaxWidth().height(64.dp).padding(top = 24.dp)) {
                    Text("Download Selected (${tracks.count { it.isSelected }})", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
