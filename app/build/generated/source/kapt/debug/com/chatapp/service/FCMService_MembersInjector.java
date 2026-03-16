package com.chatapp.service;

import com.chatapp.data.repository.AuthRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class FCMService_MembersInjector implements MembersInjector<FCMService> {
  private final Provider<AuthRepository> authRepositoryProvider;

  public FCMService_MembersInjector(Provider<AuthRepository> authRepositoryProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
  }

  public static MembersInjector<FCMService> create(
      Provider<AuthRepository> authRepositoryProvider) {
    return new FCMService_MembersInjector(authRepositoryProvider);
  }

  @Override
  public void injectMembers(FCMService instance) {
    injectAuthRepository(instance, authRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.chatapp.service.FCMService.authRepository")
  public static void injectAuthRepository(FCMService instance, AuthRepository authRepository) {
    instance.authRepository = authRepository;
  }
}
