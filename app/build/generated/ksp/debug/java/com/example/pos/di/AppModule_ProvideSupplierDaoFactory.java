package com.example.pos.di;

import com.example.pos.data.local.PosDatabase;
import com.example.pos.data.local.dao.SupplierDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideSupplierDaoFactory implements Factory<SupplierDao> {
  private final Provider<PosDatabase> dbProvider;

  public AppModule_ProvideSupplierDaoFactory(Provider<PosDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public SupplierDao get() {
    return provideSupplierDao(dbProvider.get());
  }

  public static AppModule_ProvideSupplierDaoFactory create(Provider<PosDatabase> dbProvider) {
    return new AppModule_ProvideSupplierDaoFactory(dbProvider);
  }

  public static SupplierDao provideSupplierDao(PosDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSupplierDao(db));
  }
}
