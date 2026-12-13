package com.example.ourspace.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.example.ourspace.data.repository.NotesRepository
import com.example.ourspace.data.repository.SpotifyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SendNoteUiState(
    val title: String = "",
    val content: String = "",
    val signature: String = "Con todo mi cariño, David",
    val selectedTracks: List<SpotifyTrack> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<SpotifyTrack> = emptyList(),
    val isSearchingTracks: Boolean = false,
    val searchError: String? = null,
    val isSending: Boolean = false,
    val sendError: String? = null,
    val isEditingExisting: Boolean = false
)

class SendNoteViewModel(
    private val notesRepository: NotesRepository = NotesRepository(),
    private val spotifyRepository: SpotifyRepository = SpotifyRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SendNoteUiState())
    val uiState: StateFlow<SendNoteUiState> = _uiState.asStateFlow()

    private var hasInitializedFromExisting = false
    private var searchJob: Job? = null

    fun prefillIfNeeded(existingNote: DailyNote?) {
        if (existingNote == null || hasInitializedFromExisting) return
        hasInitializedFromExisting = true
        _uiState.update {
            it.copy(
                title = existingNote.title,
                content = existingNote.content,
                signature = existingNote.signature.ifBlank { "Con todo mi cariño, David" },
                selectedTracks = existingNote.tracks,
                isEditingExisting = true
            )
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, sendError = null) }
    }

    fun onContentChange(newContent: String) {
        _uiState.update { it.copy(content = newContent, sendError = null) }
    }

    fun onSignatureChange(newSignature: String) {
        _uiState.update { it.copy(signature = newSignature, sendError = null) }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery, searchError = null) }
        searchJob?.cancel()

        if (newQuery.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearchingTracks = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(450L)
            executeSpotifySearch(newQuery)
        }
    }

    fun searchNow() {
        val query = _uiState.value.searchQuery
        if (query.isBlank()) return
        searchJob?.cancel()
        viewModelScope.launch {
            executeSpotifySearch(query)
        }
    }

    private suspend fun executeSpotifySearch(query: String) {
        _uiState.update { it.copy(isSearchingTracks = true, searchError = null) }
        val result = spotifyRepository.searchTracks(query)

        result.fold(
            onSuccess = { tracks ->
                _uiState.update {
                    it.copy(
                        isSearchingTracks = false,
                        searchResults = tracks,
                        searchError = if (tracks.isEmpty()) "No se encontraron canciones con esa búsqueda." else null
                    )
                }
            },
            onFailure = { throwable ->
                _uiState.update {
                    it.copy(
                        isSearchingTracks = false,
                        searchResults = emptyList(),
                        searchError = "Error al conectar con Spotify: ${throwable.localizedMessage ?: "revisa tus credenciales"}"
                    )
                }
            }
        )
    }

    fun addTrack(track: SpotifyTrack) {
        _uiState.update { current ->
            if (current.selectedTracks.size >= 3) return@update current
            if (current.selectedTracks.any { it.id == track.id }) return@update current

            current.copy(
                selectedTracks = current.selectedTracks + track,
                searchQuery = "",
                searchResults = emptyList(),
                searchError = null
            )
        }
    }

    fun removeTrack(trackId: String) {
        _uiState.update { current ->
            current.copy(
                selectedTracks = current.selectedTracks.filterNot { it.id == trackId }
            )
        }
    }

    fun sendNote(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.content.isBlank()) {
            _uiState.update { it.copy(sendError = "Escribe el mensaje de la nota antes de enviarla.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, sendError = null) }
            val result = notesRepository.sendDailyNote(
                title = current.title.ifBlank { "Nota del día" },
                content = current.content,
                signature = current.signature,
                tracks = current.selectedTracks
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSending = false, isEditingExisting = true) }
                    onSuccess()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            sendError = "No se pudo guardar la nota: ${throwable.localizedMessage ?: "intenta de nuevo"}"
                        )
                    }
                }
            )
        }
    }
}