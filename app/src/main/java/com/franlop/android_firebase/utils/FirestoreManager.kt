package com.franlop.android_firebase.utils

import com.franlop.android_firebase.model.Note
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreManager {
    private val notes = FirebaseFirestore.getInstance().collection("notes")
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    suspend fun addNote(note: Note) {
        notes.add(note.copy(userId = uid)).await()
    }

    suspend fun updateNote(note: Note) {
        val id = note.id ?: return
        notes.document(id).set(note.copy(userId = uid)).await()
    }

    suspend fun deleteNote(noteId: String) {
        notes.document(noteId).delete().await()
    }

    /** Notas del usuario actual ordenadas por título (se ordena en cliente para no requerir índice compuesto). */
    fun getNotesFlow(): Flow<List<Note>> = callbackFlow {
        val registration = notes.whereEqualTo("userId", uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                doc.toObject(Note::class.java)?.copy(id = doc.id)
            }
            trySend(list.sortedBy { it.title.lowercase() })
        }
        awaitClose { registration.remove() }
    }
}
