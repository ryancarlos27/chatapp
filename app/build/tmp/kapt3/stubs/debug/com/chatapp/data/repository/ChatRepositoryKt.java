package com.chatapp.data.repository;

import com.chatapp.data.local.LocalMessage;
import com.chatapp.data.local.MessageDao;
import com.chatapp.data.model.Conversation;
import com.chatapp.data.model.Message;
import com.chatapp.data.model.MessageStatus;
import com.chatapp.data.model.MessageType;
import com.chatapp.util.EncryptionUtil;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import kotlinx.coroutines.flow.Flow;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000\u0012\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u001a\u0014\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0004H\u0002\u00a8\u0006\u0005"}, d2 = {"toLocal", "Lcom/chatapp/data/local/LocalMessage;", "Lcom/chatapp/data/model/Message;", "convId", "", "app_debug"})
public final class ChatRepositoryKt {
    
    private static final com.chatapp.data.local.LocalMessage toLocal(com.chatapp.data.model.Message $this$toLocal, java.lang.String convId) {
        return null;
    }
}