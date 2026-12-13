package com.example.ourspace.data.repository

import android.util.Base64
import com.example.ourspace.BuildConfig
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.data.remote.SpotifyRetrofitClient
import com.example.ourspace.data.remote.TrackDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SpotifyRepository {

    private val authApi = SpotifyRetrofitClient.authApi
    private val webApi = SpotifyRetrofitClient.webApi

    private var cachedToken: String? = null
    private var tokenExpirationTimeMs: Long = 0L

    private suspend fun getValidBearerToken(): String {
        val now = System.currentTimeMillis()
        val existingToken = cachedToken
        if (existingToken != null && now < tokenExpirationTimeMs) {
            return "Bearer $existingToken"
        }

        val credentials = "${BuildConfig.SPOTIFY_CLIENT_ID}:${BuildConfig.SPOTIFY_CLIENT_SECRET}"
        val encodedCredentials = Base64.encodeToString(
            credentials.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val response = authApi.getAccessToken(basicAuth = "Basic $encodedCredentials")
        cachedToken = response.accessToken
        // Restamos 60 segundos de margen antes de la expiración real
        tokenExpirationTimeMs = now + ((response.expiresIn - 60) * 1000L)

        return "Bearer ${response.accessToken}"
    }

    suspend fun searchTracks(input: String): Result<List<SpotifyTrack>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanInput = input.trim()
            if (cleanInput.isEmpty()) return@runCatching emptyList()

            val bearerToken = getValidBearerToken()
            val extractedTrackId = extractTrackIdFromUrl(cleanInput)

            if (extractedTrackId != null) {
                val track = webApi.getTrackById(bearerToken, extractedTrackId)
                listOf(track.toDomainModel())
            } else {
                val response = webApi.searchTracks(bearerToken = bearerToken, query = cleanInput)
                response.tracks.items.map { it.toDomainModel() }
            }
        }
    }

    private fun extractTrackIdFromUrl(input: String): String? {
        // Soporta enlaces como https://open.spotify.com/track/5FVd6KXrgO9B3JPmC8OPst?si=...
        // y URIs como spotify:track:5FVd6KXrgO9B3JPmC8OPst
        val urlRegex = Regex("""open\.spotify\.com/(?:intl-[a-z]{2}/)?track/([a-zA-Z0-9]+)""")
        val uriRegex = Regex("""spotify:track:([a-zA-Z0-9]+)""")
        return urlRegex.find(input)?.groupValues?.getOrNull(1)
            ?: uriRegex.find(input)?.groupValues?.getOrNull(1)
    }

    private fun TrackDto.toDomainModel(): SpotifyTrack {
        return SpotifyTrack(
            id = id,
            title = name,
            artist = artists.joinToString(", ") { it.name },
            albumName = album.name,
            albumCoverUrl = album.images.firstOrNull()?.url.orEmpty(),
            spotifyUrl = externalUrls.spotify
        )
    }
}