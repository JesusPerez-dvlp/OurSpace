package com.example.ourspace.data.remote

import com.google.gson.annotations.SerializedName

data class SpotifyTokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("expires_in") val expiresIn: Int
)

data class SpotifySearchResponse(
    @SerializedName("tracks") val tracks: TracksPagingDto
)

data class TracksPagingDto(
    @SerializedName("items") val items: List<TrackDto>
)

data class TrackDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("artists") val artists: List<ArtistDto>,
    @SerializedName("album") val album: AlbumDto,
    @SerializedName("external_urls") val externalUrls: ExternalUrlsDto
)

data class ArtistDto(
    @SerializedName("name") val name: String
)

data class AlbumDto(
    @SerializedName("name") val name: String,
    @SerializedName("images") val images: List<ImageDto>
)

data class ImageDto(
    @SerializedName("url") val url: String,
    @SerializedName("height") val height: Int?,
    @SerializedName("width") val width: Int?
)

data class ExternalUrlsDto(
    @SerializedName("spotify") val spotify: String
)