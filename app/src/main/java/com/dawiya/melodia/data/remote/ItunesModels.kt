package com.dawiya.melodia.data.remote

import com.google.gson.annotations.SerializedName

/**
 * Root response dari iTunes Search API.
 * Contoh endpoint: https://itunes.apple.com/search?term=taylor+swift&entity=song&limit=20
 */
data class ItunesSearchResponse(
    @SerializedName("resultCount") val resultCount: Int,
    @SerializedName("results") val results: List<ItunesSong>
)

data class ItunesSong(
    @SerializedName("trackId")        val trackId: Long,
    @SerializedName("trackName")      val trackName: String?,
    @SerializedName("artistName")     val artistName: String?,
    @SerializedName("collectionName") val collectionName: String?,
    @SerializedName("artworkUrl100")  val artworkUrl100: String?,
    @SerializedName("previewUrl")     val previewUrl: String?,
    @SerializedName("trackTimeMillis")val trackTimeMillis: Long?,
    @SerializedName("primaryGenreName") val primaryGenreName: String?,
    @SerializedName("releaseDate")    val releaseDate: String?
)
