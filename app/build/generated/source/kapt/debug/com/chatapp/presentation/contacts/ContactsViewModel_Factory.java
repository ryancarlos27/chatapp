package com.chatapp.presentation.contacts;

import android.content.Context;
import com.chatapp.data.repository.AuthRepository;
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
public final class ContactsViewModel_Factory implements Factory<ContactsViewModel> {
  private final Provider<UserRepository> userRepoProvider;

  private final Provider<AuthRepository> authRepoProvider;

  private final Provider<Context> contextProvider;

  public ContactsViewModel_Factory(Provider<UserRepository> userRepoProvider,
      Provider<AuthRepository> authRepoProvider, Provider<Context> contextProvider) {
    this.userRepoProvider = userRepoProvider;
    this.authRepoProvider = authRepoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public ContactsViewModel get() {
    return newInstance(userRepoProvider.get(), authRepoProvider.get(), contextProvider.get());
  }

  public static ContactsViewModel_Factory create(Provider<UserRepository> userRepoProvider,
      Provider<AuthRepository> authRepoProvider, Provider<Context> contextProvider) {
    return new ContactsViewModel_Factory(userRepoProvider, authRepoProvider, contextProvider);
  }

  public static ContactsViewModel newInstance(UserRepository userRepo, AuthRepository authRepo,
      Context context) {
    return new ContactsViewModel(userRepo, authRepo, context);
  }
}
