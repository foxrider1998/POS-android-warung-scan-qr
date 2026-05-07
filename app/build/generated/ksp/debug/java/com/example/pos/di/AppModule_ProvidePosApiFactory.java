package com.example.pos.di;

import com.example.pos.data.remote.PosApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class AppModule_ProvidePosApiFactory implements Factory<PosApi> {
  @Override
  public PosApi get() {
    return providePosApi();
  }

  public static AppModule_ProvidePosApiFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static PosApi providePosApi() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePosApi());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvidePosApiFactory INSTANCE = new AppModule_ProvidePosApiFactory();
  }
}
