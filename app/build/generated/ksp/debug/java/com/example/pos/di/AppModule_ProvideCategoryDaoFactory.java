package com.example.pos.di;

import com.example.pos.data.local.PosDatabase;
import com.example.pos.data.local.dao.CategoryDao;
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
public final class AppModule_ProvideCategoryDaoFactory implements Factory<CategoryDao> {
  private final Provider<PosDatabase> dbProvider;

  public AppModule_ProvideCategoryDaoFactory(Provider<PosDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CategoryDao get() {
    return provideCategoryDao(dbProvider.get());
  }

  public static AppModule_ProvideCategoryDaoFactory create(Provider<PosDatabase> dbProvider) {
    return new AppModule_ProvideCategoryDaoFactory(dbProvider);
  }

  public static CategoryDao provideCategoryDao(PosDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCategoryDao(db));
  }
}
