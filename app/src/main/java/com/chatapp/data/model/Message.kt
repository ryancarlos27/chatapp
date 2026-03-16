package com.chatapp.data.model

data class Message(
    val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoUrl: String = "",
    /** AES-256-GCM encrypted text; for media messages contains the download URL */
    val content: String = "",
    val type: String = MessageType.TEXT,
    val timestamp: Long = 0L,
    val status: String = MessageStatus.SENT,
    /** Firebase Storage download URL for image/audio/video/file messages */
    val mediaUrl: String = "",
    /** Latitude – used for LOCATION type messages */
    val latitude: Double = 0.0,
    /** Longitude – used for LOCATION type messages */
    val longitude: Double = 0.0,
    val isPinned: Boolean = false
) {
    constructor() : this("", "", "", "", "", MessageType.TEXT, 0L, MessageStatus.SENT, "", 0.0, 0.0, false)
}

object MessageType {
    const val TEXT     = "TEXT"
    const val IMAGE    = "IMAGE"
    const val AUDIO    = "AUDIO"
    const val VIDEO    = "VIDEO"
    const val FILE     = "FILE"
    const val LOCATION = "LOCATION"
}

object MessageStatus {
    const val SENT      = "SENT"
    const val DELIVERED = "DELIVERED"
    const val READ      = "READ"
}
