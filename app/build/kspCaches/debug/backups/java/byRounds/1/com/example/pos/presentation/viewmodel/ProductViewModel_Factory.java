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
public final class ProductViewModel_Factory implements Factory<ProductViewModel> {
  private final Provider<PosRepository> repositoryProvider;

  public ProductViewModel_Factory(Provider<PosRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ProductViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ProductViewModel_Factory create(Provider<PosRepository> repositoryProvider) {
    return new ProductViewModel_Factory(repositoryProvider);
  }

  public static ProductViewModel newInstance(PosRepository repository) {
    return new ProductViewModel(repository);
  }
}
