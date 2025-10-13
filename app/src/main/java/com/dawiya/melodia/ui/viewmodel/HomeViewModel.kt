package com.dawiya.melodia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.data.remote.RetrofitInstance
import com.dawiya.melodia.data.repository.MusicRepository
import com.dawiya.melodia.data.repository.SearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk HomeScreen.
 * Otomatis fetch lagu populer dari iTunes ketika pertama dibuka.
 * Hanya lagu yang memiliki previewUrl yang dipakai untuk rekomendasi.
 */
class HomeViewModel(
    private val repository: MusicRepository = MusicRepository(RetrofitInstance.api)
) : ViewModel() {

    // Lagu untuk bagian "Rekomendasi Untukmu" — dari iTunes, punya previewUrl
    private val _recommendedSongs = MutableStateFlow<List<ItunesSong>>(emptyList())
    val recommendedSongs: StateFlow<List<ItunesSong>> = _recommendedSongs.asStateFlow()

    // Lagu untuk bagian "Semua Lagu" — daftar lebih panjang dari iTunes
    private val _allSongs = MutableStateFlow<List<ItunesSong>>(emptyList())
    val allSongs: StateFlow<List<ItunesSong>> = _allSongs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Query yang digunakan untuk tiap bagian home
    private val recommendedQuery = "top hits 2024"
    private val allSongsQuery = "pop hits"

    init {
        loadHomeSongs()
    }

    fun loadHomeSongs() {
        viewModelScope.launch {
            _isLoading.value = true
            // Fetch recommended songs: top hits dengan previewUrl
            val recResult = repository.searchSongs(recommendedQuery, limit = 20)
            if (recResult is SearchResult.Success) {
                // Hanya ambil yang punya previewUrl
                _recommendedSongs.value = recResult.songs
                    .filter { !it.previewUrl.isNullOrBlank() }
                    .take(8)
            }

            // Fetch all songs dari genre pop
            val allResult = repository.searchSongs(allSongsQuery, limit = 20)
            if (allResult is SearchResult.Success) {
                _allSongs.value = allResult.songs
                    .filter { !it.previewUrl.isNullOrBlank() }
                    .take(15)
            }

            _isLoading.value = false
        }
    }
}
