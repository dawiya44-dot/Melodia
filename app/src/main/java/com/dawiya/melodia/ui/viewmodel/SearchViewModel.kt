package com.dawiya.melodia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dawiya.melodia.data.remote.ItunesSong
import com.dawiya.melodia.data.remote.RetrofitInstance
import com.dawiya.melodia.data.repository.MusicRepository
import com.dawiya.melodia.data.repository.SearchResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

// ─── UI State ─────────────────────────────────────────────────────────────────

sealed class SearchUiState {
    /** Belum ada pencarian — tampilkan kategori */
    object Idle : SearchUiState()
    /** Sedang memuat data dari API */
    object Loading : SearchUiState()
    /** Data berhasil dimuat */
    data class Success(val songs: List<ItunesSong>) : SearchUiState()
    /** Kata kunci tidak menghasilkan data */
    data class Empty(val query: String) : SearchUiState()
    /** Terjadi error (network / server) */
    data class Error(val message: String) : SearchUiState()
}

// ─── ViewModel ────────────────────────────────────────────────────────────────

class SearchViewModel(
    private val repository: MusicRepository = MusicRepository(RetrofitInstance.api)
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
        // Reset ke Idle kalau query dikosongkan
        if (newQuery.isBlank()) {
            _uiState.value = SearchUiState.Idle
        }
    }

    /** Dipanggil saat pengguna menekan tombol Search / IME action */
    fun search() {
        val term = _query.value.trim()
        if (term.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            _uiState.value = when (val result = repository.searchSongs(term)) {
                is SearchResult.Success -> SearchUiState.Success(result.songs)
                is SearchResult.Empty   -> SearchUiState.Empty(term)
                is SearchResult.Error   -> SearchUiState.Error(result.message)
            }
        }
    }

    // ─── Factory ───────────────────────────────────────────────────────────────
    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel() as T
            }
        }
    }
}
