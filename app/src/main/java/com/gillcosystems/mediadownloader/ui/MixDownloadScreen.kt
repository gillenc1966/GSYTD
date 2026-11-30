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

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(32.dp)
        ) {
            Text("Gillco Systems Downloader", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(bottom = 16.dp))

            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("Paste Media URL here") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.fetchMedia(urlInput) },
                enabled = urlInput.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Fetch Media Info")
                }
            }

            if (errorMessage != null) {
                Text(errorMessage!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            if (tracks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                        Checkbox(checked = isAllSelected, onCheckedChange = { viewModel.toggleMasterSelection(it) })
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Select Whole Mix", style = MaterialTheme.typography.titleMedium)
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 400.dp), 
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(tracks) { track ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                                Checkbox(checked = track.isSelected, onCheckedChange = { viewModel.toggleTrackSelection(track.id) })
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(track.title, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                Button(
                    onClick = { 
                        val selected = viewModel.getSelectedUrls()
                        println("Ready to download ${selected.size} items")
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp).padding(top = 24.dp)
                ) {
                    Text("Download Selected (${tracks.count { it.isSelected }})", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
