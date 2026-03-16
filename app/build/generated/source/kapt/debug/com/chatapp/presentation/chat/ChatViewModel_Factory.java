package com.chatapp.presentation.chat;

import android.content.Context;
import com.chatapp.data.repository.AuthRepository;
import com.chatapp.data.repository.ChatRepository;
import com.chatapp.data.repository.UserRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class ChatViewModel_Factory implements Factory<ChatViewModel> {
  private final Provider<ChatRepository> chatRepoProvider;

  private final Provider<UserRepository> userRepoProvider;

  private final Provider<AuthRepository> authRepoProvider;

  private final Provider<Context> contextProvider;

  public ChatViewModel_Factory(Provider<ChatRepository> chatRepoProvider,
      Provider<UserRepository> userRepoProvider, Provider<AuthRepository> authRepoProvider,
      Provider<Context> contextProvider) {
    this.chatRepoProvider = chatRepoProvider;
    this.userRepoProvider = userRepoProvider;
    this.authRepoProvider = authRepoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public ChatViewModel get() {
    return newInstance(chatRepoProvider.get(), userRepoProvider.get(), authRepoProvider.get(), contextProvider.get());
  }

  public static ChatViewModel_Factory create(Provider<ChatRepository> chatRepoProvider,
      Provider<UserRepository> userRepoProvider, Provider<AuthRepository> authRepoProvider,
      Provider<Context> contextProvider) {
    return new ChatViewModel_Factory(chatRepoProvider, userRepoProvider, authRepoProvider, contextProvider);
  }

  public static ChatViewModel newInstance(ChatRepository chatRepo, UserRepository userRepo,
      AuthRepository authRepo, Context context) {
    return new ChatViewModel(chatRepo, userRepo, authRepo, context);
  }
}
