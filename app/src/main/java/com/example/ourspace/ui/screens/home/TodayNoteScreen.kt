package com.example.ourspace.ui.screens.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.data.model.UserRole
import com.example.ourspace.ui.components.StarfieldBackground
import com.example.ourspace.ui.components.botanicalStationeryBackground
import com.example.ourspace.ui.theme.BlancoHumo
import com.example.ourspace.ui.theme.BordeAmatista
import com.example.ourspace.ui.theme.DoradoChampan
import com.example.ourspace.ui.theme.DoradoChampanOscuro
import com.example.ourspace.ui.theme.EditorialSerif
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
import java.time.Instant
import java.time.ZoneId

@Composable
fun TodayNoteScreen(
    role: UserRole,
    todayNote: DailyNote?,
    onMarkAsRead: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroObsidiana)
    ) {
        StarfieldBackground(glowCenterYRatio = 0.15f)

        if (todayNote == null) {
            EmptyTodayNoteState(role = role)
        } else {
            var isEnvelopeOpened by remember(todayNote.id) {
                mutableStateOf(role == UserRole.DAVID || todayNote.read)
            }

            AnimatedContent(
                targetState = isEnvelopeOpened,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(420)) + scaleIn(initialScale = 0.96f, animationSpec = tween(420)))
                        .togetherWith(fadeOut(animationSpec = tween(260)))
                },
                label = "envelopeOpenTransition"
            ) { opened ->
                if (!opened) {
                    SealedEnvelopeView(
                        note = todayNote,
                        onOpenLetter = {
                            isEnvelopeOpened = true
                            onMarkAsRead()
                        }
                    )
                } else {
                    TodayNoteContent(
                        role = role,
                        note = todayNote
                    )
                }
            }
        }
    }
}

@Composable
private fun SealedEnvelopeView(
    note: DailyNote,
    onOpenLetter: () -> Unit
) {
    val formattedDate = remember(note.dateKey) { formatSpanishDate(note.dateKey) }
    val formattedTime = remember(note.createdAt) { formatNoteTime(note.createdAt) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .clickable(onClick = onOpenLetter),
            shape = RoundedCornerShape(26.dp),
            color = PurpuraCarbon,
            tonalElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                DoradoChampan.copy(alpha = 0.55f),
                                MoradoAmatista.copy(alpha = 0.5f),
                                BordeAmatista
                            )
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
            ) {
                // Líneas geométricas de solapa de sobre en el fondo de la tarjeta
                Canvas(modifier = Modifier.matchParentSize()) {
                    val flapPath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width / 2f, size.height * 0.34f)
                        lineTo(size.width, 0f)
                    }
                    drawPath(
                        path = flapPath,
                        color = BordeAmatista.copy(alpha = 0.65f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "TIENES UNA CARTA NUEVA",
                        style = MaterialTheme.typography.labelSmall,
                        color = DoradoChampan,
                        letterSpacing = 1.6.sp
                    )

                    Text(
                        text = if (formattedTime.isNotBlank()) "$formattedDate • $formattedTime" else formattedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrisLavanda
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OrbitalSealBadge(modifier = Modifier.size(96.dp))

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = note.title.ifBlank { "Para ti, hoy" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = BlancoHumo,
                        textAlign = TextAlign.Center
                    )

                    if (note.tracks.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PurpuraCarbonElevado
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = DoradoChampan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Incluye ${note.tracks.size} ${if (note.tracks.size == 1) "canción" else "canciones"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LavandaPastel
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = onOpenLetter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoradoAmatista,
                            contentColor = BlancoHumo
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Drafts,
                            contentDescription = null,
                            tint = DoradoChampan,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Abrir carta de hoy",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrbitalSealBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = size.minDimension / 2f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoradoAmatista.copy(alpha = 0.30f),
                        PurpuraCarbonElevado,
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                color = DoradoChampan.copy(alpha = 0.72f),
                radius = radius * 0.76f,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            rotate(degrees = -24f, pivot = center) {
                drawOval(
                    color = LavandaPastel.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.06f, h * 0.33f),
                    size = Size(w * 0.88f, h * 0.34f),
                    style = Stroke(width = 1.1.dp.toPx())
                )
                drawCircle(
                    color = DoradoChampan,
                    radius = 3.dp.toPx(),
                    center = Offset(w * 0.06f, h * 0.50f)
                )
                drawCircle(
                    color = LavandaPastel,
                    radius = 2.6.dp.toPx(),
                    center = Offset(w * 0.94f, h * 0.50f)
                )
            }
        }

        Text(
            text = "D & S",
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
            color = DoradoChampan
        )
    }
}

@Composable
private fun TodayNoteContent(
    role: UserRole,
    note: DailyNote
) {
    val context = LocalContext.current
    val formattedDate = remember(note.dateKey) { formatSpanishDate(note.dateKey) }
    val formattedTime = remember(note.createdAt) { formatNoteTime(note.createdAt) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "NOTA DE HOY",
                        style = MaterialTheme.typography.labelSmall,
                        color = DoradoChampan,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = if (formattedTime.isNotBlank()) "$formattedDate • $formattedTime" else formattedDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrisLavanda
                    )
                }

                if (role == UserRole.DAVID) {
                    ReadStatusBadge(isRead = note.read)
                } else {
                    OrbitalSealBadge(modifier = Modifier.size(44.dp))
                }
            }
        }

        // Tarjeta editorial principal con papelería de lilis y gerberas
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = PurpuraCarbon,
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .botanicalStationeryBackground(showRuledLines = true)
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    DoradoChampan.copy(alpha = 0.35f),
                                    BordeAmatista
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        text = note.title.ifBlank { "Para ti, hoy" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlancoHumo
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = BordeAmatista,
                            thickness = 1.dp
                        )
                        Text(
                            text = "✦",
                            color = DoradoChampan,
                            fontSize = 12.sp
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = BordeAmatista,
                            thickness = 1.dp
                        )
                    }

                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = BlancoHumo
                    )

                    if (note.signature.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = note.signature,
                            style = SignatureTextStyle,
                            color = LavandaPastel,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Canciones adjuntas del día
        if (note.tracks.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = PurpuraCarbon
                ) {
                    Column(
                        modifier = Modifier
                            .border(1.dp, BordeAmatista, RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = DoradoChampan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Soundtrack de esta carta",
                                style = MaterialTheme.typography.titleSmall,
                                color = LavandaPastel
                            )
                        }

                        note.tracks.forEach { track ->
                            CompactNoteTrackItem(
                                track = track,
                                onClick = { SpotifyLauncher.openTrack(context, track) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ReadStatusBadge(isRead: Boolean) {
    val containerColor = if (isRead) DoradoChampanOscuro else PurpuraCarbonElevado
    val contentColor = if (isRead) DoradoChampan else GrisLavanda
    val borderColor = if (isRead) DoradoChampan.copy(alpha = 0.45f) else BordeAmatista

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isRead) Icons.Rounded.DoneAll else Icons.Rounded.Schedule,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isRead) "Leída por Saho" else "Aún sin leer",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Composable
private fun CompactNoteTrackItem(
    track: SpotifyTrack,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = PurpuraCarbonElevado
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = track.albumCoverUrl,
                contentDescription = track.albumName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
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

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MoradoAmatista.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Escuchar en Spotify",
                    tint = DoradoChampan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyTodayNoteState(role: UserRole) {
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
                        imageVector = Icons.Rounded.MailOutline,
                        contentDescription = null,
                        tint = DoradoChampan,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = if (role == UserRole.SAHO) {
                        "Hoy el buzón está en calma"
                    } else {
                        "Aún no has enviado la nota de hoy"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = BlancoHumo,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (role == UserRole.SAHO) {
                        "David todavía no deja la carta de hoy. Vuelve más tarde o revisa sus notas anteriores en el Historial."
                    } else {
                        "Entra a la pestaña Enviar para escribirle unas palabras y elegir las 3 canciones que acompañarán su día."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisLavanda,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun formatSpanishDate(dateKey: String): String {
    return runCatching {
        val date = LocalDate.parse(dateKey)
        val formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("es", "MX"))
        date.format(formatter).replaceFirstChar { it.titlecase(Locale("es", "MX")) }
    }.getOrDefault(dateKey)
}

fun formatNoteTime(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return ""
    return runCatching {
        val instant = Instant.ofEpochMilli(timestampMillis)
        val formatter = DateTimeFormatter.ofPattern("h:mm a", Locale("es", "MX"))
            .withZone(ZoneId.systemDefault())
        formatter.format(instant)
    }.getOrDefault("")
}