package com.example.ourspace.data.repository

import com.example.ourspace.data.model.DailyNote
import com.example.ourspace.data.model.SpotifyTrack
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

class NotesRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val notesCollection = firestore.collection("daily_notes")

    fun getTodayDateKey(): String = LocalDate.now().toString()

    fun observeTodayNote(): Flow<DailyNote?> = callbackFlow {
        val todayKey = getTodayDateKey()
        val registration = notesCollection.document(todayKey)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val note = snapshot?.toObject(DailyNote::class.java)
                trySend(note)
            }
        awaitClose { registration.remove() }
    }

    fun observeAllNotes(): Flow<List<DailyNote>> = callbackFlow {
        val registration = notesCollection
            .orderBy("dateKey", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val notes = snapshot?.documents
                    ?.mapNotNull { it.toObject(DailyNote::class.java) }
                    .orEmpty()
                trySend(notes)
            }
        awaitClose { registration.remove() }
    }

    suspend fun sendDailyNote(
        title: String,
        content: String,
        signature: String,
        tracks: List<SpotifyTrack>
    ): Result<Unit> = runCatching {
        val todayKey = getTodayDateKey()
        val note = DailyNote(
            id = todayKey,
            dateKey = todayKey,
            title = title.trim(),
            content = content.trim(),
            signature = signature.trim(),
            tracks = tracks.take(3),
            read = false,
            createdAt = System.currentTimeMillis()
        )
        notesCollection.document(todayKey)
            .set(note, SetOptions.merge())
            .await()
    }

    suspend fun markTodayNoteAsRead(): Result<Unit> = runCatching {
        val todayKey = getTodayDateKey()
        notesCollection.document(todayKey)
            .update("read", true)
            .await()
    }
}