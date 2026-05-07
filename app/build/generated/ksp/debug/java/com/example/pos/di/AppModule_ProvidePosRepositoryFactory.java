package com.example.pos.di;

import com.example.pos.data.local.dao.CategoryDao;
import com.example.pos.data.local.dao.ProductDao;
import com.example.pos.data.local.dao.SupplierDao;
import com.example.pos.data.local.dao.TransactionDao;
import com.example.pos.data.remote.PosApi;
import com.example.pos.domain.repository.PosRepository;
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
public final class AppModule_ProvidePosRepositoryFactory implements Factory<PosRepository> {
  private final Provider<ProductDao> productDaoProvider;

  private final Provider<CategoryDao> categoryDaoProvider;

  private final Provider<SupplierDao> supplierDaoProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<PosApi> posApiProvider;

  public AppModule_ProvidePosRepositoryFactory(Provider<ProductDao> productDaoProvider,
      Provider<CategoryDao> categoryDaoProvider, Provider<SupplierDao> supplierDaoProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<PosApi> posApiProvider) {
    this.productDaoProvider = productDaoProvider;
    this.categoryDaoProvider = categoryDaoProvider;
    this.supplierDaoProvider = supplierDaoProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.posApiProvider = posApiProvider;
  }

  @Override
  public PosRepository get() {
    return providePosRepository(productDaoProvider.get(), categoryDaoProvider.get(), supplierDaoProvider.get(), transactionDaoProvider.get(), posApiProvider.get());
  }

  public static AppModule_ProvidePosRepositoryFactory create(
      Provider<ProductDao> productDaoProvider, Provider<CategoryDao> categoryDaoProvider,
      Provider<SupplierDao> supplierDaoProvider, Provider<TransactionDao> transactionDaoProvider,
      Provider<PosApi> posApiProvider) {
    return new AppModule_ProvidePosRepositoryFactory(productDaoProvider, categoryDaoProvider, supplierDaoProvider, transactionDaoProvider, posApiProvider);
  }

  public static PosRepository providePosRepository(ProductDao productDao, CategoryDao categoryDao,
      SupplierDao supplierDao, TransactionDao transactionDao, PosApi posApi) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.providePosRepository(productDao, categoryDao, supplierDao, transactionDao, posApi));
  }
}
