package com.chatapp.presentation.groups;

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
public final class GroupViewModel_Factory implements Factory<GroupViewModel> {
  private final Provider<ChatRepository> chatRepoProvider;

  private final Provider<UserRepository> userRepoProvider;

  private final Provider<AuthRepository> authRepoProvider;

  public GroupViewModel_Factory(Provider<ChatRepository> chatRepoProvider,
      Provider<UserRepository> userRepoProvider, Provider<AuthRepository> authRepoProvider) {
    this.chatRepoProvider = chatRepoProvider;
    this.userRepoProvider = userRepoProvider;
    this.authRepoProvider = authRepoProvider;
  }

  @Override
  public GroupViewModel get() {
    return newInstance(chatRepoProvider.get(), userRepoProvider.get(), authRepoProvider.get());
  }

  public static GroupViewModel_Factory create(Provider<ChatRepository> chatRepoProvider,
      Provider<UserRepository> userRepoProvider, Provider<AuthRepository> authRepoProvider) {
    return new GroupViewModel_Factory(chatRepoProvider, userRepoProvider, authRepoProvider);
  }

  public static GroupViewModel newInstance(ChatRepository chatRepo, UserRepository userRepo,
      AuthRepository authRepo) {
    return new GroupViewModel(chatRepo, userRepo, authRepo);
  }
}
