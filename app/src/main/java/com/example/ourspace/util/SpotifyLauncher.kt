package com.example.ourspace.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.ourspace.data.model.SpotifyTrack

object SpotifyLauncher {

    fun openTrack(context: Context, track: SpotifyTrack) {
        val deepLinkUri = Uri.parse("spotify:track:${track.id}")
        val spotifyAppIntent = Intent(Intent.ACTION_VIEW, deepLinkUri).apply {
            setPackage("com.spotify.music")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        try {
            context.startActivity(spotifyAppIntent)
        } catch (_: ActivityNotFoundException) {
            val fallbackUrl = track.spotifyUrl.ifBlank {
                "https://open.spotify.com/track/${track.id}"
            }
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(webIntent)
        }
    }
}