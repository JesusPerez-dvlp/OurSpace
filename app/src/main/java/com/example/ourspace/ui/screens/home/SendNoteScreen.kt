package com.example.ourspace.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.ui.components.StarfieldBackground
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

@Composable
fun SendNoteScreen(
    existingTodayNote: DailyNote?,
    onNoteSent: () -> Unit,
    viewModel: SendNoteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(existingTodayNote?.id) {
        viewModel.prefillIfNeeded(existingTodayNote)
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroObsidiana)
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Encabezado
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.isEditingExisting) "Editar nota de hoy" else "Escribir nota de hoy",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BlancoHumo
                    )

                    if (uiState.isEditingExisting) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DoradoChampanOscuro
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = DoradoChampan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Enviada hoy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DoradoChampan
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Redacta su carta del día y elige hasta 3 canciones de Spotify para acompañarla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisLavanda
                )
            }
        }

        // Tarjeta 1: Editor de carta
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Tu carta",
                        style = MaterialTheme.typography.titleMedium,
                        color = LavandaPastel
                    )

                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = viewModel::onTitleChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Título o encabezado") },
                        placeholder = { Text("Ej. Para empezar bonito tu día...") },
                        singleLine = true,
                        enabled = !uiState.isSending,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        colors = editorTextFieldColors()
                    )

                    OutlinedTextField(
                        value = uiState.content,
                        onValueChange = viewModel::onContentChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        label = { Text("Mensaje para Saho") },
                        placeholder = { Text("Escribe aquí lo que quieras decirle hoy...") },
                        enabled = !uiState.isSending,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences
                        ),
                        colors = editorTextFieldColors()
                    )

                    OutlinedTextField(
                        value = uiState.signature,
                        onValueChange = viewModel::onSignatureChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Firma o posdata") },
                        singleLine = true,
                        enabled = !uiState.isSending,
                        textStyle = SignatureTextStyle,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        colors = editorTextFieldColors()
                    )
                }
            }
        }

        // Tarjeta 2: Canciones del día (Spotify)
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = DoradoChampan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Las canciones del día",
                                style = MaterialTheme.typography.titleMedium,
                                color = LavandaPastel
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (uiState.selectedTracks.size == 3) {
                                DoradoChampanOscuro
                            } else {
                                PurpuraCarbonElevado
                            }
                        ) {
                            Text(
                                text = "${uiState.selectedTracks.size} / 3",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (uiState.selectedTracks.size == 3) DoradoChampan else LavandaPastel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Lista de canciones ya seleccionadas
                    if (uiState.selectedTracks.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.selectedTracks.forEachIndexed { index, track ->
                                SelectedTrackRow(
                                    index = index + 1,
                                    track = track,
                                    onRemove = { viewModel.removeTrack(track.id) }
                                )
                            }
                        }
                    }

                    // Buscador de Spotify (visible mientras haya menos de 3 canciones)
                    if (uiState.selectedTracks.size < 3) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Buscar canción o pegar enlace de Spotify") },
                            placeholder = { Text("Ej. Zoé - Labios Rotos") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = LavandaPastel
                                )
                            },
                            trailingIcon = {
                                if (uiState.isSearchingTracks) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = DoradoChampan,
                                        strokeWidth = 2.dp
                                    )
                                } else if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Limpiar búsqueda",
                                            tint = GrisLavanda
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    viewModel.searchNow()
                                }
                            ),
                            colors = editorTextFieldColors()
                        )
                    }

                    // Error de búsqueda de Spotify
                    AnimatedVisibility(visible = uiState.searchError != null) {
                        uiState.searchError?.let { error ->
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    // Resultados de búsqueda de Spotify
                    AnimatedVisibility(visible = uiState.searchResults.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(NegroObsidiana.copy(alpha = 0.65f))
                                .border(1.dp, BordeAmatista.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.searchResults.take(5).forEachIndexed { idx, track ->
                                val alreadyAdded = uiState.selectedTracks.any { it.id == track.id }
                                SearchResultTrackRow(
                                    track = track,
                                    isAlreadyAdded = alreadyAdded,
                                    onSelect = {
                                        focusManager.clearFocus()
                                        viewModel.addTrack(track)
                                    }
                                )
                                if (idx < uiState.searchResults.take(5).lastIndex) {
                                    HorizontalDivider(
                                        color = BordeAmatista.copy(alpha = 0.35f),
                                        thickness = 0.5.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Error general de envío
        item {
            AnimatedVisibility(visible = uiState.sendError != null) {
                uiState.sendError?.let { message ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Botón principal de envío
        item {
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.sendNote(onSuccess = onNoteSent)
                },
                enabled = !uiState.isSending,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoradoAmatista,
                    contentColor = BlancoHumo
                )
            ) {
                if (uiState.isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = DoradoChampan,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isEditingExisting) {
                            "Actualizar nota para Saho"
                        } else {
                            "Enviar nota a Saho"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SelectedTrackRow(
    index: Int,
    track: SpotifyTrack,
    onRemove: () -> Unit
) {
    Surface(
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
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(DoradoChampanOscuro),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = DoradoChampan
                )
            }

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

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Quitar canción",
                    tint = GrisLavanda,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchResultTrackRow(
    track: SpotifyTrack,
    isAlreadyAdded: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isAlreadyAdded, onClick = onSelect)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = track.albumCoverUrl,
            contentDescription = track.albumName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PurpuraCarbon)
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
            imageVector = if (isAlreadyAdded) Icons.Rounded.Check else Icons.Rounded.Add,
            contentDescription = if (isAlreadyAdded) "Agregada" else "Agregar canción",
            tint = if (isAlreadyAdded) DoradoChampan else LavandaPastel,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun editorTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = BlancoHumo,
    unfocusedTextColor = BlancoHumo,
    disabledTextColor = GrisLavanda,
    focusedContainerColor = PurpuraCarbonElevado.copy(alpha = 0.55f),
    unfocusedContainerColor = NegroObsidiana.copy(alpha = 0.45f),
    focusedBorderColor = MoradoAmatista,
    unfocusedBorderColor = BordeAmatista,
    focusedLabelColor = LavandaPastel,
    unfocusedLabelColor = GrisLavanda,
    focusedPlaceholderColor = GrisLavanda.copy(alpha = 0.6f),
    unfocusedPlaceholderColor = GrisLavanda.copy(alpha = 0.6f),
    cursorColor = DoradoChampan
)