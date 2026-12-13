package com.example.ourspace.ui.screens.home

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.ui.components.StarfieldBackground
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

@Composable
fun DailySongsScreen(
    tracks: List<SpotifyTrack>
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroObsidiana)
    ) {
        StarfieldBackground(glowCenterYRatio = 0.14f)

        if (tracks.isEmpty()) {
            EmptyDailySongsState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SOUNDTRACK DE HOY",
                                style = MaterialTheme.typography.labelSmall,
                                color = DoradoChampan,
                                letterSpacing = 1.4.sp
                            )

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DoradoChampanOscuro
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier
                                        .border(
                                            width = 1.dp,
                                            color = DoradoChampan.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = DoradoChampan,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${tracks.size} ${if (tracks.size == 1) "canción" else "canciones"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DoradoChampan
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Las canciones del día",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BlancoHumo
                        )

                        Text(
                            text = "Toca cualquiera de las portadas para abrirla directamente en tu Spotify.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GrisLavanda
                        )
                    }
                }

                itemsIndexed(
                    items = tracks,
                    key = { index, track -> "${track.id}_$index" }
                ) { index, track ->
                    FeaturedSongCard(
                        trackNumber = index + 1,
                        track = track,
                        onOpenTrack = { SpotifyLauncher.openTrack(context, track) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✦",
                            color = DoradoChampan,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Elegidas para ti por David",
                            style = SignatureTextStyle,
                            color = GrisLavanda
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✦",
                            color = DoradoChampan,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun FeaturedSongCard(
    trackNumber: Int,
    track: SpotifyTrack,
    onOpenTrack: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenTrack),
        shape = RoundedCornerShape(22.dp),
        color = PurpuraCarbon,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            DoradoChampan.copy(alpha = 0.30f),
                            BordeAmatista
                        )
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DoradoChampanOscuro
                ) {
                    Text(
                        text = "PISTA 0$trackNumber",
                        style = MaterialTheme.typography.labelSmall,
                        color = DoradoChampan,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (track.albumName.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(start = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = null,
                            tint = GrisLavanda,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = track.albumName,
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisLavanda,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Portada cuadrada con disco de vinilo asomando a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                VinylAlbumArtwork(
                    coverUrl = track.albumCoverUrl,
                    albumName = track.albumName
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = track.title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 19.sp,
                        lineHeight = 25.sp,
                        color = BlancoHumo,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.titleSmall,
                        color = LavandaPastel,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                color = BordeAmatista.copy(alpha = 0.55f),
                thickness = 1.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Abrir en Spotify",
                    style = MaterialTheme.typography.labelLarge,
                    color = BlancoHumo
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MoradoAmatista),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Escuchar ${track.title} en Spotify",
                        tint = BlancoHumo,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VinylAlbumArtwork(
    coverUrl: String,
    albumName: String
) {
    Box(
        modifier = Modifier
            .width(134.dp)
            .height(98.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        // Disco de vinilo asomando a la derecha
        Canvas(
            modifier = Modifier
                .size(92.dp)
                .offset(x = 40.dp)
        ) {
            val radius = size.minDimension / 2f
            val center = Offset(radius, radius)

            // Cuerpo del vinilo en Negro Obsidiana
            drawCircle(
                color = NegroObsidiana,
                radius = radius,
                center = center
            )

            // Borde exterior en Borde Amatista
            drawCircle(
                color = BordeAmatista,
                radius = radius - 0.8.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // Surcos concéntricos sutiles
            drawCircle(
                color = MoradoAmatista.copy(alpha = 0.28f),
                radius = radius * 0.78f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
            drawCircle(
                color = LavandaPastel.copy(alpha = 0.20f),
                radius = radius * 0.58f,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Etiqueta central del disco en Dorado Champán
            drawCircle(
                color = DoradoChampan,
                radius = radius * 0.30f,
                center = center
            )

            // Eje central oscuro
            drawCircle(
                color = NegroObsidiana,
                radius = radius * 0.08f,
                center = center
            )
        }

        // Portada del álbum en primer plano
        Box(
            modifier = Modifier
                .size(98.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(14.dp),
                    ambientColor = MoradoAmatista,
                    spotColor = NegroObsidiana
                )
        ) {
            AsyncImage(
                model = coverUrl,
                contentDescription = "Portada de $albumName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PurpuraCarbonElevado)
                    .border(
                        width = 1.dp,
                        color = BordeAmatista,
                        shape = RoundedCornerShape(14.dp)
                    )
            )
        }
    }
}

@Composable
private fun EmptyDailySongsState() {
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
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = DoradoChampan,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Text(
                    text = "Aún no hay canciones hoy",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BlancoHumo,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Cuando David envíe la nota de hoy con su selección musical, aquí aparecerán las 3 portadas listas para escuchar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisLavanda,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}