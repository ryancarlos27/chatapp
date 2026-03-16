package com.chatapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class LocalMessage(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val content: String,           // still encrypted
    val type: String,
    val timestamp: Long,
    val status: String,
    val mediaUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isPinned: Boolean = false
)
