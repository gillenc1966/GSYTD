package com.gillcosystems.mediadownloader.data

import retrofit2.http.Body
import retrofit2.http.POST

data class UrlRequest(val url: String)

data class MediaResponse(
    val type: String,
    val title: String,
    val tracks: List<TrackResponse>
)

data class TrackResponse(
    val id: String,
    val title: String,
    val url: String
)

interface ApiService {
    @POST("extract")
    suspend fun extractMedia(@Body request: UrlRequest): MediaResponse
}
