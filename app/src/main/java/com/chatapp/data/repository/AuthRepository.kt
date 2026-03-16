package com.chatapp.data.repository

import com.chatapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean       get() = auth.currentUser != null

    // ── Email / Password ──────────────────────────────────────────────────────

    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await().user!!
    }

    suspend fun registerWithEmail(
        email: String,
        password: String,
        name: String
    ): Result<FirebaseUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user   = result.user!!
        user.updateProfile(userProfileChangeRequest { displayName = name }).await()
        saveUserIfNew(user, name)
        user
    }

    // ── Google Sign-In ────────────────────────────────────────────────────────

    suspend fun loginWithGoogle(idToken: String): Result<FirebaseUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result     = auth.signInWithCredential(credential).await()
        val user       = result.user!!
        saveUserIfNew(user, user.displayName ?: "")
        user
    }

    // ── Password Reset ────────────────────────────────────────────────────────

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    // ── Session ───────────────────────────────────────────────────────────────

    fun logout() {
        auth.signOut()
    }

    // ── FCM Token ─────────────────────────────────────────────────────────────

    suspend fun updateFcmToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .update("fcmToken", token)
            .await()
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private suspend fun saveUserIfNew(user: FirebaseUser, name: String) {
        val ref      = firestore.collection("users").document(user.uid)
        val snapshot = ref.get().await()
        if (!snapshot.exists()) {
            val data = User(
                uid      = user.uid,
                name     = name.ifBlank { user.displayName ?: "Usuário" },
                email    = user.email ?: "",
                photoUrl = user.photoUrl?.toString() ?: "",
                status   = "online"
            )
            ref.set(data).await()
        } else {
            ref.update("status", "online").await()
        }
    }
}
