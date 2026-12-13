package com.example.ourspace.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.data.model.UserRole
import com.example.ourspace.ui.theme.BlancoHumo

@Composable
fun TodayNoteScreen(
    role: UserRole,
    todayNote: DailyNote?,
    onMarkAsRead: () -> Unit
) {
    LaunchedEffect(role, todayNote?.id) {
        if (role == UserRole.SAHO && todayNote != null && !todayNote.read) {
            onMarkAsRead()
        }
    }
    PlaceholderBox(
        title = if (role == UserRole.SAHO) "Nota de hoy (Vista Saho)" else "Nota de hoy (Vista David)"
    )
}

@Composable
fun HistoryScreen(
    role: UserRole,
    notes: List<DailyNote>
) {
    PlaceholderBox(title = "Historial (${notes.size} notas)")
}

@Composable
fun DailySongsScreen(
    tracks: List<SpotifyTrack>
) {
    PlaceholderBox(title = "Las canciones del día (${tracks.size}/3)")
}

@Composable
fun SendNoteScreen(
    existingTodayNote: DailyNote?,
    onNoteSent: () -> Unit
) {
    PlaceholderBox(title = "Enviar nota y canciones del día")
}

@Composable
private fun PlaceholderBox(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = BlancoHumo
        )
    }
}