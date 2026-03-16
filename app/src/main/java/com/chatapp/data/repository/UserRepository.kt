package com.chatapp.data.repository

import com.chatapp.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val users = firestore.collection("users")

    /** Real-time stream of the authenticated user's profile. */
    fun getUserFlow(uid: String): Flow<User> = callbackFlow {
        val listener = users.document(uid).addSnapshotListener { snap, _ ->
            snap?.toObject(User::class.java)?.let { trySend(it) }
        }
        awaitClose { listener.remove() }
    }

    suspend fun getUser(uid: String): User? =
        users.document(uid).get().await().toObject(User::class.java)

    suspend fun updateProfile(uid: String, name: String, photoUrl: String, status: String) {
        users.document(uid).update(
            mapOf(
                "name"     to name,
                "photoUrl" to photoUrl,
                "status"   to status
            )
        ).await()
    }

    suspend fun setOnline(uid: String, online: Boolean) {
        users.document(uid).update(
            "status",   if (online) "online" else "offline",
            "lastSeen", System.currentTimeMillis()
        ).await()
    }

    /** Search users by name prefix (case-sensitive Firestore query). */
    suspend fun searchUsers(query: String): List<User> {
        if (query.isBlank()) return emptyList()
        return users
            .whereGreaterThanOrEqualTo("name", query)
            .whereLessThanOrEqualTo("name", query + "\uf8ff")
            .get()
            .await()
            .toObjects(User::class.java)
    }

    /** Get multiple users by UID list. */
    suspend fun getUsers(uids: List<String>): List<User> {
        if (uids.isEmpty()) return emptyList()
        return uids.chunked(10).flatMap { chunk ->
            users.whereIn("uid", chunk).get().await().toObjects(User::class.java)
        }
    }
}
