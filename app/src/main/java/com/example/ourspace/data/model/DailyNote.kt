package com.example.ourspace.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class DailyNote(
    val id: String = "",
    val dateKey: String = "",
    val title: String = "",
    val content: String = "",
    val signature: String = "",
    val read: Boolean = false,
    val tracks: List<SpotifyTrack> = emptyList(),
    val createdAt: Long = 0L
)