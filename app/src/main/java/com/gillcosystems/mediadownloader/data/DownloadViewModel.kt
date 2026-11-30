package com.gillcosystems.mediadownloader.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrackItem(val id: String, val title: String, val url: String, val isSelected: Boolean = false)

class DownloadViewModel : ViewModel() {
    private val _tracks = MutableStateFlow<List<TrackItem>>(emptyList())
    val tracks: StateFlow<List<TrackItem>> = _tracks.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    val isAllSelected: StateFlow<Boolean> = MutableStateFlow(false).apply {
        _tracks.update { list -> value = list.isNotEmpty() && list.all { it.isSelected }; list }
    }

    fun fetchMedia(url: String) {
        viewModelScope.launch {
            _isLoading.value = true; _errorMessage.value = null
            try {
                val response = RetrofitClient.apiService.extractMedia(UrlRequest(url))
                _tracks.value = response.tracks.map { TrackItem(it.id, it.title, it.url, true) }
            } catch (e: Exception) {
                _errorMessage.value = "Server unreachable. Is Termux python running? (${e.message})"
            } finally { _isLoading.value = false }
        }
    }
    fun toggleMasterSelection(selectAll: Boolean) { _tracks.update { it.map { t -> t.copy(isSelected = selectAll) } } }
    fun toggleTrackSelection(trackId: String) { _tracks.update { it.map { if (it.id == trackId) it.copy(isSelected = !it.isSelected) else it } } }
    fun getSelectedUrls(): List<String> = _tracks.value.filter { it.isSelected }.map { it.url }
}
