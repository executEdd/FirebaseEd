package com.franlop.android_firebase.utils

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.ClearCredentialStateRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

sealed class AuthRes<out T> {
    data class Success<T>(val data: T) : AuthRes<T>()
    data class Error(val errorMessage: String) : AuthRes<Nothing>()
}

class AuthManager(private val context: Context) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)

    suspend fun signInAnonymously(): AuthRes<FirebaseUser> = try {
        val result = auth.signInAnonymously().await()
        AuthRes.Success(result.user ?: throw Exception("Error al iniciar sesión"))
    } catch (e: Exception) {
        AuthRes.Error(e.message ?: "Error al iniciar sesión")
    }

    suspend fun createUserWithEmailAndPassword(email: String, password: String): AuthRes<FirebaseUser?> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        AuthRes.Success(result.user)
    } catch (e: Exception) {
        AuthRes.Error(e.message ?: "Error al crear la cuenta")
    }

    suspend fun signInWithEmailAndPassword(email: String, password: String): AuthRes<FirebaseUser?> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        AuthRes.Success(result.user)
    } catch (e: Exception) {
        AuthRes.Error(e.message ?: "Error al iniciar sesión")
    }

    suspend fun resetPassword(email: String): AuthRes<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        AuthRes.Success(Unit)
    } catch (e: Exception) {
        AuthRes.Error(e.message ?: "Error al enviar el correo")
    }

    /** Requiere el SHA-1 registrado en Firebase y el google-services.json actualizado. */
    suspend fun signInWithGoogle(activityContext: Context): AuthRes<FirebaseUser?> = try {
        // Se busca en tiempo de ejecución para que compile aunque el google-services.json
        // todavía no tenga el client ID de Google.
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) throw Exception("Falta el client ID de Google: agrega el SHA-1 en Firebase y vuelve a descargar google-services.json")
        val googleOption = GetSignInWithGoogleOption
            .Builder(context.getString(resId))
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val credential = credentialManager.getCredential(activityContext, request).credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(firebaseCredential).await()
            AuthRes.Success(result.user)
        } else {
            AuthRes.Error("Tipo de credencial no soportado")
        }
    } catch (e: Exception) {
        AuthRes.Error(e.message ?: "Error al iniciar sesión con Google")
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    suspend fun signOut() {
        auth.signOut()
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: Exception) { }
    }
}
