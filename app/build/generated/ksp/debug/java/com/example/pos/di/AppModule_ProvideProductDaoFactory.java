package com.example.pos.di;

import com.example.pos.data.local.PosDatabase;
import com.example.pos.data.local.dao.ProductDao;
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
public final class AppModule_ProvideProductDaoFactory implements Factory<ProductDao> {
  private final Provider<PosDatabase> dbProvider;

  public AppModule_ProvideProductDaoFactory(Provider<PosDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public ProductDao get() {
    return provideProductDao(dbProvider.get());
  }

  public static AppModule_ProvideProductDaoFactory create(Provider<PosDatabase> dbProvider) {
    return new AppModule_ProvideProductDaoFactory(dbProvider);
  }

  public static ProductDao provideProductDao(PosDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideProductDao(db));
  }
}
