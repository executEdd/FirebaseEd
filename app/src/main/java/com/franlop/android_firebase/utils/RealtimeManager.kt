package com.franlop.android_firebase.utils

import com.franlop.android_firebase.model.Contact
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class RealtimeManager {
    private val contactsRef = FirebaseDatabase.getInstance().reference.child("contacts")
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    fun addContact(contact: Contact) {
        val key = contactsRef.push().key ?: return
        contactsRef.child(key).setValue(contact.copy(key = null, uid = uid))
    }

    fun updateContact(contactId: String, contact: Contact) {
        contactsRef.child(contactId).setValue(contact.copy(key = null, uid = uid))
    }

    fun deleteContact(contactId: String) {
        contactsRef.child(contactId).removeValue()
    }

    /** Contactos del usuario actual, actualizados en tiempo real. */
    fun getContactsFlow(): Flow<List<Contact>> = callbackFlow {
        val query = contactsRef.orderByChild("uid").equalTo(uid)
        val listener = query.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val contacts = snapshot.children.mapNotNull { child ->
                    child.getValue(Contact::class.java)?.copy(key = child.key)
                }
                trySend(contacts)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        })
        awaitClose { query.removeEventListener(listener) }
    }
}
