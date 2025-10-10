package com.dawiya.melodia.data.repository

import com.dawiya.melodia.data.remote.ItunesApiService
import com.dawiya.melodia.data.remote.ItunesSong

sealed class SearchResult {
    data class Success(val songs: List<ItunesSong>) : SearchResult()
    data class Error(val message: String) : SearchResult()
    object Empty : SearchResult()
}

class MusicRepository(private val api: ItunesApiService) {

    /**
     * Cari lagu dari iTunes API.
     * Mengembalikan [SearchResult] yang bisa berupa Success, Error, atau Empty.
     */
    suspend fun searchSongs(query: String, limit: Int = 20): SearchResult {
        return try {
            val response = api.searchSongs(term = query, limit = limit)
            when {
                response.results.isEmpty() -> SearchResult.Empty
                else -> SearchResult.Success(response.results)
            }
        } catch (e: retrofit2.HttpException) {
            SearchResult.Error("Server error: ${e.code()} ${e.message()}")
        } catch (e: java.net.UnknownHostException) {
            SearchResult.Error("Tidak ada koneksi internet. Periksa jaringan Anda.")
        } catch (e: java.net.SocketTimeoutException) {
            SearchResult.Error("Koneksi timeout. Coba lagi.")
        } catch (e: Exception) {
            SearchResult.Error("Terjadi kesalahan: ${e.localizedMessage}")
        }
    }
}
