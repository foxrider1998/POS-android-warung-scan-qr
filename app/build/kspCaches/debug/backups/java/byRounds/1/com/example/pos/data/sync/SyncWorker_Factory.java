package com.example.pos.data.sync;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.example.pos.domain.repository.PosRepository;
import dagger.internal.DaggerGenerated;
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
public final class SyncWorker_Factory {
  private final Provider<PosRepository> posRepositoryProvider;

  public SyncWorker_Factory(Provider<PosRepository> posRepositoryProvider) {
    this.posRepositoryProvider = posRepositoryProvider;
  }

  public SyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, posRepositoryProvider.get());
  }

  public static SyncWorker_Factory create(Provider<PosRepository> posRepositoryProvider) {
    return new SyncWorker_Factory(posRepositoryProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters params,
      PosRepository posRepository) {
    return new SyncWorker(context, params, posRepository);
  }
}
