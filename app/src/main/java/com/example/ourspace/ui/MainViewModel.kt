package com.example.ourspace.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ourspace.data.model.AppVersionInfo
import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.UserRole
import com.example.ourspace.data.model.UserSession
import com.example.ourspace.data.repository.AuthRepository
import com.example.ourspace.data.repository.NotesRepository
import com.example.ourspace.data.repository.UpdateRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isCheckingSession: Boolean = true,
    val session: UserSession? = null,
    val todayNote: DailyNote? = null,
    val allNotes: List<DailyNote> = emptyList(),
    val availableUpdate: AppVersionInfo? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val notesRepository: NotesRepository = NotesRepository(),
    private val updateRepository: UpdateRepository = UpdateRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppVersionInfo?>(null)
    private var hasCheckedUpdateInSession = false

    init {
        observeSessionAndData()
    }

    private fun observeSessionAndData() {
        viewModelScope.launch {
            authRepository.observeAuthState()
                .flatMapLatest { session ->
                    val isAuthorized = session != null && session.role != UserRole.UNAUTHORIZED
                    if (!isAuthorized) {
                        hasCheckedUpdateInSession = false
                        _availableUpdate.value = null
                        flowOf(
                            MainUiState(
                                isCheckingSession = false,
                                session = null,
                                todayNote = null,
                                allNotes = emptyList(),
                                availableUpdate = null
                            )
                        )
                    } else {
                        if (!hasCheckedUpdateInSession) {
                            hasCheckedUpdateInSession = true
                            checkForAppUpdate()
                        }
                        combine(
                            notesRepository.observeTodayNote(),
                            notesRepository.observeAllNotes(),
                            _availableUpdate
                        ) { todayNote, allNotes, updateInfo ->
                            MainUiState(
                                isCheckingSession = false,
                                session = session,
                                todayNote = todayNote,
                                allNotes = allNotes,
                                availableUpdate = updateInfo
                            )
                        }
                    }
                }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isCheckingSession = false,
                            errorMessage = throwable.localizedMessage ?: "Error al sincronizar datos."
                        )
                    }
                }
                .collect { newState ->
                    _uiState.value = newState
                }
        }
    }

    private fun checkForAppUpdate() {
        viewModelScope.launch {
            updateRepository.checkForUpdate()
                .onSuccess { remoteInfo ->
                    _availableUpdate.value = remoteInfo
                }
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    fun markTodayNoteAsRead() {
        val currentNote = _uiState.value.todayNote ?: return
        if (currentNote.read) return

        viewModelScope.launch {
            notesRepository.markTodayNoteAsRead()
        }
    }

    fun signOut() {
        authRepository.signOut()
    }
}