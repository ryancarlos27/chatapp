package com.chatapp.presentation.profile;

import com.chatapp.data.repository.AuthRepository;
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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<AuthRepository> authRepoProvider;

  private final Provider<UserRepository> userRepoProvider;

  public ProfileViewModel_Factory(Provider<AuthRepository> authRepoProvider,
      Provider<UserRepository> userRepoProvider) {
    this.authRepoProvider = authRepoProvider;
    this.userRepoProvider = userRepoProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(authRepoProvider.get(), userRepoProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<AuthRepository> authRepoProvider,
      Provider<UserRepository> userRepoProvider) {
    return new ProfileViewModel_Factory(authRepoProvider, userRepoProvider);
  }

  public static ProfileViewModel newInstance(AuthRepository authRepo, UserRepository userRepo) {
    return new ProfileViewModel(authRepo, userRepo);
  }
}
