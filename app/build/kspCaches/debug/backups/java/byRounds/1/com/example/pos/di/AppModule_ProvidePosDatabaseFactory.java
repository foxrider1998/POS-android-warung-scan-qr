package com.example.pos.di;

import android.app.Application;
import com.example.pos.data.local.PosDatabase;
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
public final class AppModule_ProvidePosDatabaseFactory implements Factory<PosDatabase> {
  private final Provider<Application> appProvider;

  private final Provider<PosDatabase> databaseProvider;

  public AppModule_ProvidePosDatabaseFactory(Provider<Application> appProvider,
      Provider<PosDatabase> databaseProvider) {
    this.appProvider = appProvider;
    this.databaseProvider = databaseProvider;
  }

  @Override
  public PosDatabase get() {
    return providePosDatabase(appProvider.get(), databaseProvider);
  }

  public static AppModule_ProvidePosDatabaseFactory create(Provider<Application> appProvider,
      Provider<PosDatabase> databaseProvider) {
    return new AppModule_ProvidePosDatabaseFactory(appProvider, databaseProvider);
  }

  public static PosDatabase providePosDatabase(Application app,
      Provider<PosDatabase> databaseProvider) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePosDatabase(app, databaseProvider));
  }
}
