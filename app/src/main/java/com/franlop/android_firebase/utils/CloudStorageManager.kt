package com.franlop.android_firebase.utils

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class CloudStorageManager {
    private val uid get() = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    private fun userFolder() = FirebaseStorage.getInstance().reference.child("photos").child(uid)

    suspend fun uploadFile(fileName: String, fileUri: Uri) {
        userFolder().child(fileName).putFile(fileUri).await()
    }

    /** URLs de descarga de las imágenes del usuario actual. */
    suspend fun getUserImages(): List<String> =
        userFolder().listAll().await().items.map { it.downloadUrl.await().toString() }
}
