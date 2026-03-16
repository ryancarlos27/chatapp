package com.chatapp.data.repository;

import com.chatapp.data.local.MessageDao;
import com.google.firebase.firestore.FirebaseFirestore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ChatRepository_Factory implements Factory<ChatRepository> {
  private final Provider<FirebaseFirestore> firestoreProvider;

  private final Provider<MessageDao> messageDaoProvider;

  public ChatRepository_Factory(Provider<FirebaseFirestore> firestoreProvider,
      Provider<MessageDao> messageDaoProvider) {
    this.firestoreProvider = firestoreProvider;
    this.messageDaoProvider = messageDaoProvider;
  }

  @Override
  public ChatRepository get() {
    return newInstance(firestoreProvider.get(), messageDaoProvider.get());
  }

  public static ChatRepository_Factory create(Provider<FirebaseFirestore> firestoreProvider,
      Provider<MessageDao> messageDaoProvider) {
    return new ChatRepository_Factory(firestoreProvider, messageDaoProvider);
  }

  public static ChatRepository newInstance(FirebaseFirestore firestore, MessageDao messageDao) {
    return new ChatRepository(firestore, messageDao);
  }
}
