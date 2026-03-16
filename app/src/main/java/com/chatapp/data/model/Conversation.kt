package com.chatapp.data.model

data class Conversation(
    val id: String = "",
    val participants: List<String> = emptyList(),
    val isGroup: Boolean = false,
    val groupName: String = "",
    val groupPhotoUrl: String = "",
    val createdBy: String = "",
    /** Last message content (decrypted, truncated) for preview */
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val lastMessageSenderId: String = "",
    val lastMessageType: String = MessageType.TEXT,
    /** ID of the currently pinned message (empty = no pin) */
    val pinnedMessageId: String = "",
    // ── Not stored in Firestore – populated at runtime ────────────────────────
    val otherUser: User? = null,
    val unreadCount: Int = 0
) {
    constructor() : this("", emptyList(), false, "", "", "", "", 0L, "", MessageType.TEXT, "")
}
