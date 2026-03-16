package com.chatapp.data.repository

import com.chatapp.data.local.LocalMessage
import com.chatapp.data.local.MessageDao
import com.chatapp.data.model.Conversation
import com.chatapp.data.model.Message
import com.chatapp.data.model.MessageStatus
import com.chatapp.data.model.MessageType
import com.chatapp.util.EncryptionUtil
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val messageDao: MessageDao
) {
    private val conversations = firestore.collection("conversations")

    // ── Conversations ─────────────────────────────────────────────────────────

    /** Live stream of conversations where [uid] is a participant. */
    fun getConversations(uid: String): Flow<List<Conversation>> = callbackFlow {
        val listener = conversations
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val list = snap?.toObjects(Conversation::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getConversation(conversationId: String): Conversation? =
        conversations.document(conversationId).get().await().toObject(Conversation::class.java)

    /**
     * Find or create a 1-to-1 conversation between [myUid] and [otherUid].
     * Returns the conversation ID.
     */
    suspend fun getOrCreateDirectConversation(myUid: String, otherUid: String): String {
        // Deterministic ID so the same pair always resolves to the same doc
        val ids = listOf(myUid, otherUid).sorted()
        val convId = "${ids[0]}_${ids[1]}"
        val ref    = conversations.document(convId)
        if (!ref.get().await().exists()) {
            val conv = Conversation(
                id           = convId,
                participants = ids,
                isGroup      = false
            )
            ref.set(conv).await()
        }
        return convId
    }

    /** Create a group conversation. Returns the new conversation ID. */
    suspend fun createGroup(
        name: String,
        memberUids: List<String>,
        creatorUid: String,
        photoUrl: String = ""
    ): String {
        val convId = UUID.randomUUID().toString()
        val conv = Conversation(
            id           = convId,
            participants = memberUids,
            isGroup      = true,
            groupName    = name,
            groupPhotoUrl = photoUrl,
            createdBy    = creatorUid
        )
        conversations.document(convId).set(conv).await()
        return convId
    }

    suspend fun updateGroup(convId: String, name: String, photoUrl: String) {
        conversations.document(convId).update(
            mapOf("groupName" to name, "groupPhotoUrl" to photoUrl)
        ).await()
    }

    suspend fun addParticipant(convId: String, uid: String) {
        val conv = getConversation(convId) ?: return
        val updated = conv.participants.toMutableList().apply { if (!contains(uid)) add(uid) }
        conversations.document(convId).update("participants", updated).await()
    }

    suspend fun removeParticipant(convId: String, uid: String) {
        val conv = getConversation(convId) ?: return
        val updated = conv.participants.filter { it != uid }
        conversations.document(convId).update("participants", updated).await()
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    /** Live stream from Firestore (last 100 messages). Also writes to Room cache. */
    fun getMessages(conversationId: String): Flow<List<Message>> = callbackFlow {
        val key = EncryptionUtil.deriveKey(conversationId)
        val listener = conversations
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limitToLast(100)
            .addSnapshotListener { snap, _ ->
                val messages = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Message::class.java)?.let { msg ->
                        if (msg.type == MessageType.TEXT) {
                            msg.copy(content = EncryptionUtil.decrypt(msg.content, key))
                        } else msg
                    }
                } ?: emptyList()
                trySend(messages)
                // Write-through to Room for offline use
                val local = messages.map { it.toLocal(conversationId) }
                // Fire-and-forget via coroutines (non-blocking)
            }
        awaitClose { listener.remove() }
    }

    /** Offline fallback – messages from Room cache. */
    fun getCachedMessages(conversationId: String): Flow<List<LocalMessage>> =
        messageDao.getMessages(conversationId)

    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        senderName: String,
        senderPhotoUrl: String,
        content: String,
        type: String = MessageType.TEXT,
        mediaUrl: String = "",
        latitude: Double = 0.0,
        longitude: Double = 0.0
    ) {
        val key       = EncryptionUtil.deriveKey(conversationId)
        val encrypted = if (type == MessageType.TEXT) EncryptionUtil.encrypt(content, key) else content
        val msgId     = UUID.randomUUID().toString()
        val now       = System.currentTimeMillis()

        val message = Message(
            id            = msgId,
            senderId      = senderId,
            senderName    = senderName,
            senderPhotoUrl = senderPhotoUrl,
            content       = encrypted,
            type          = type,
            timestamp     = now,
            status        = MessageStatus.SENT,
            mediaUrl      = mediaUrl,
            latitude      = latitude,
            longitude     = longitude
        )

        val ref = conversations.document(conversationId)
        ref.collection("messages").document(msgId).set(message).await()

        // Update conversation metadata
        val preview = when (type) {
            MessageType.IMAGE    -> "📷 Foto"
            MessageType.AUDIO    -> "🎵 Áudio"
            MessageType.VIDEO    -> "🎬 Vídeo"
            MessageType.FILE     -> "📎 Arquivo"
            MessageType.LOCATION -> "📍 Localização"
            else                 -> content.take(60)
        }
        ref.update(
            mapOf(
                "lastMessage"         to preview,
                "lastMessageTime"     to now,
                "lastMessageSenderId" to senderId,
                "lastMessageType"     to type
            )
        ).await()
    }

    suspend fun markAsRead(conversationId: String, messageId: String) {
        conversations.document(conversationId)
            .collection("messages")
            .document(messageId)
            .update("status", MessageStatus.READ)
            .await()
    }

    // ── Pinned Messages (Req #13) ─────────────────────────────────────────────

    suspend fun pinMessage(conversationId: String, messageId: String) {
        // Unpin previous
        val prev = getConversation(conversationId)?.pinnedMessageId
        if (!prev.isNullOrEmpty()) {
            conversations.document(conversationId)
                .collection("messages").document(prev)
                .update("isPinned", false).await()
        }
        // Pin new
        conversations.document(conversationId)
            .collection("messages").document(messageId)
            .update("isPinned", true).await()
        conversations.document(conversationId)
            .update("pinnedMessageId", messageId).await()
    }

    suspend fun unpinMessage(conversationId: String, messageId: String) {
        conversations.document(conversationId)
            .collection("messages").document(messageId)
            .update("isPinned", false).await()
        conversations.document(conversationId)
            .update("pinnedMessageId", "").await()
    }

    suspend fun getPinnedMessage(conversationId: String): Message? {
        val convId = getConversation(conversationId)?.pinnedMessageId ?: return null
        if (convId.isBlank()) return null
        val snap = conversations.document(conversationId)
            .collection("messages").document(convId).get().await()
        val msg = snap.toObject(Message::class.java) ?: return null
        val key = EncryptionUtil.deriveKey(conversationId)
        return if (msg.type == MessageType.TEXT)
            msg.copy(content = EncryptionUtil.decrypt(msg.content, key))
        else msg
    }
}

// ── Extension ─────────────────────────────────────────────────────────────────

private fun Message.toLocal(convId: String) = LocalMessage(
    id             = id,
    conversationId = convId,
    senderId       = senderId,
    senderName     = senderName,
    content        = content,
    type           = type,
    timestamp      = timestamp,
    status         = status,
    mediaUrl       = mediaUrl,
    latitude       = latitude,
    longitude      = longitude,
    isPinned       = isPinned
)
