package com.example.pos.presentation.viewmodel;

import com.example.pos.domain.repository.PosRepository;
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
public final class SupplierViewModel_Factory implements Factory<SupplierViewModel> {
  private final Provider<PosRepository> repositoryProvider;

  public SupplierViewModel_Factory(Provider<PosRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SupplierViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static SupplierViewModel_Factory create(Provider<PosRepository> repositoryProvider) {
    return new SupplierViewModel_Factory(repositoryProvider);
  }

  public static SupplierViewModel newInstance(PosRepository repository) {
    return new SupplierViewModel(repository);
  }
}
