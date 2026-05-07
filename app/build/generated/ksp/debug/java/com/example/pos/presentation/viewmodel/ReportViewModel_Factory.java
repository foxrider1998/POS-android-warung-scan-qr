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
public final class ReportViewModel_Factory implements Factory<ReportViewModel> {
  private final Provider<PosRepository> repositoryProvider;

  public ReportViewModel_Factory(Provider<PosRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ReportViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ReportViewModel_Factory create(Provider<PosRepository> repositoryProvider) {
    return new ReportViewModel_Factory(repositoryProvider);
  }

  public static ReportViewModel newInstance(PosRepository repository) {
    return new ReportViewModel(repository);
  }
}
