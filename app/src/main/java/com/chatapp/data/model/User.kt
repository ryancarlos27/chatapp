package com.chatapp.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val status: String = "offline",   // "online" | "offline" | "busy"
    val lastSeen: Long = 0L,
    val fcmToken: String = ""
) {
    /** Firestore requires a no-arg constructor via reflection */
    constructor() : this("", "", "", "", "", "offline", 0L, "")
}
