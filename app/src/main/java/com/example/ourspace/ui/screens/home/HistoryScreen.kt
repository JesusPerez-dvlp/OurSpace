package com.example.ourspace.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.data.model.UserRole
import com.example.ourspace.ui.theme.BlancoHumo
import com.example.ourspace.ui.theme.BordeAmatista
import com.example.ourspace.ui.theme.DoradoChampan
import com.example.ourspace.ui.theme.DoradoChampanOscuro
import com.example.ourspace.ui.theme.GrisLavanda
import com.example.ourspace.ui.theme.LavandaPastel
import com.example.ourspace.ui.theme.MoradoAmatista
import com.example.ourspace.ui.theme.NegroObsidiana
import com.example.ourspace.ui.theme.PurpuraCarbon
import com.example.ourspace.ui.theme.PurpuraCarbonElevado
import com.example.ourspace.ui.theme.SignatureTextStyle
import com.example.ourspace.util.SpotifyLauncher
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.ourspace.ui.components.StarfieldBackground
import com.example.ourspace.ui.components.botanicalStationeryBackground

@Composable
fun HistoryScreen(
    role: UserRole,
    notes: List<DailyNote>
) {
    val context = LocalContext.current
    var expandedIds by remember { mutableStateOf(setOf<String>()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroObsidiana)
    ) {
        // Resplandor ambiental sutil
        StarfieldBackground(glowCenterYRatio = 0.12f)

        if (notes.isEmpty()) {
            EmptyHistoryState(role = role)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Encabezado del archivo
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ARCHIVO DE CARTAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = DoradoChampan,
                                letterSpacing = 1.4.sp
                            )

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DoradoChampanOscuro
                            ) {
                                Text(
                                    text = "${notes.size} ${if (notes.size == 1) "nota" else "notas"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DoradoChampan,
                                    modifier = Modifier
                                        .border(
                                            width = 1.dp,
                                            color = DoradoChampan.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "Historial",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BlancoHumo
                        )

                        Text(
                            text = "Toca cualquier tarjeta para desplegar la carta completa y su música.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrisLavanda
                        )
                    }
                }

                // Lista de tarjetas desplegables
                items(
                    items = notes,
                    key = { note -> note.id.ifBlank { note.dateKey } }
                ) { note ->
                    val noteKey = note.id.ifBlank { note.dateKey }
                    val isExpanded = noteKey in expandedIds

                    ExpandableHistoryCard(
                        note = note,
                        role = role,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedIds = if (isExpanded) {
                                expandedIds - noteKey
                            } else {
                                expandedIds + noteKey
                            }
                        },
                        onOpenTrack = { track ->
                            SpotifyLauncher.openTrack(context, track)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ExpandableHistoryCard(
    note: DailyNote,
    role: UserRole,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenTrack: (SpotifyTrack) -> Unit
) {
    val formattedDate = remember(note.dateKey) { formatHistoryDate(note.dateKey) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "chevronRotation"
    )

    val borderBrush = if (isExpanded) {
        Brush.verticalGradient(
            colors = listOf(
                DoradoChampan.copy(alpha = 0.45f),
                MoradoAmatista.copy(alpha = 0.65f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(BordeAmatista, BordeAmatista)
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(20.dp),
        color = PurpuraCarbon,
        tonalElevation = if (isExpanded) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .then(if (isExpanded) Modifier.botanicalStationeryBackground(showRuledLines = true) else Modifier)
                .border(1.dp, borderBrush, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Fila superior: Fecha + Badges (Canciones / Estado de lectura) + Flecha desplegable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isExpanded) DoradoChampan else LavandaPastel,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Indicador compacto si la nota incluye canciones
                    if (note.tracks.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PurpuraCarbonElevado
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = DoradoChampan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = note.tracks.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BlancoHumo
                                )
                            }
                        }
                    }

                    // Indicador de lectura visible para David
                    if (role == UserRole.DAVID) {
                        Icon(
                            imageVector = if (note.read) Icons.Rounded.DoneAll else Icons.Rounded.Schedule,
                            contentDescription = if (note.read) "Leída" else "Sin leer",
                            tint = if (note.read) DoradoChampan else GrisLavanda,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PurpuraCarbonElevado),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "Contraer carta" else "Desplegar carta",
                            tint = LavandaPastel,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(chevronRotation)
                        )
                    }
                }
            }

            // Título de la carta
            Text(
                text = note.title.ifBlank { "Carta del día" },
                style = MaterialTheme.typography.titleLarge,
                color = BlancoHumo,
                maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )

            // Extracto breve visible únicamente cuando la tarjeta está cerrada
            AnimatedVisibility(
                visible = !isExpanded,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisLavanda,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Contenido completo visible al desplegar la tarjeta
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    // Divisor ornamental
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = BordeAmatista,
                            thickness = 1.dp
                        )
                        Text(
                            text = "✦",
                            color = DoradoChampan,
                            fontSize = 11.sp
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = BordeAmatista,
                            thickness = 1.dp
                        )
                    }

                    // Cuerpo completo de la carta
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BlancoHumo
                    )

                    // Firma
                    if (note.signature.isNotBlank()) {
                        Text(
                            text = note.signature,
                            style = SignatureTextStyle,
                            color = LavandaPastel,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Canciones adjuntas de ese día
                    if (note.tracks.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NegroObsidiana.copy(alpha = 0.5f))
                                .border(
                                    width = 1.dp,
                                    color = BordeAmatista.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = DoradoChampan,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Canciones de ese día",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LavandaPastel
                                )
                            }

                            note.tracks.forEach { track ->
                                HistoryTrackRow(
                                    track = track,
                                    onClick = { onOpenTrack(track) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryTrackRow(
    track: SpotifyTrack,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = PurpuraCarbonElevado
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AsyncImage(
                model = track.albumCoverUrl,
                contentDescription = track.albumName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NegroObsidiana)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = BlancoHumo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisLavanda,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Escuchar en Spotify",
                tint = DoradoChampan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun EmptyHistoryState(role: UserRole) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = PurpuraCarbon
        ) {
            Column(
                modifier = Modifier
                    .border(1.dp, BordeAmatista, RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PurpuraCarbonElevado)
                        .border(1.dp, DoradoChampan.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = DoradoChampan,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = "El historial aún está vacío",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BlancoHumo,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (role == UserRole.SAHO) {
                        "Este sera el registro diario de tus cartitas"
                    } else {
                        "Esto nunca estara vacio"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisLavanda,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun formatHistoryDate(dateKey: String): String {
    return runCatching {
        val date = LocalDate.parse(dateKey)
        val formatter = DateTimeFormatter.ofPattern("d 'de' MMMM, yyyy", Locale("es", "MX"))
        date.format(formatter)
    }.getOrDefault(dateKey)
}