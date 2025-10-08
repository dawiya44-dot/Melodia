package com.dawiya.melodia.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface ItunesApiService {

    /**
     * Cari lagu via iTunes Search API.
     * @param term     Kata kunci pencarian (nama lagu, artis, atau album)
     * @param entity   Jenis konten, default "song"
     * @param limit    Jumlah maksimum hasil, default 20
     * @param country  Kode negara, default "US"
     */
    @GET("search")
    suspend fun searchSongs(
        @Query("term")    term: String,
        @Query("entity")  entity: String = "song",
        @Query("limit")   limit: Int = 20,
        @Query("country") country: String = "US"
    ): ItunesSearchResponse
}
