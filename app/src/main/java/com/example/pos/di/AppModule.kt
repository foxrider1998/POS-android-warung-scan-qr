package com.example.pos.di

import android.app.Application
import androidx.room.Room
import com.example.pos.data.local.PosDatabase
import com.example.pos.data.local.dao.CategoryDao
import com.example.pos.data.local.dao.ProductDao
import com.example.pos.data.local.dao.SupplierDao
import com.example.pos.data.local.dao.TransactionDao
import com.example.pos.data.remote.PosApi
import com.example.pos.data.repository.PosRepositoryImpl
import com.example.pos.domain.repository.PosRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePosDatabase(
        app: Application,
        databaseProvider: Provider<PosDatabase>
    ): PosDatabase {
        return Room.databaseBuilder(
            app,
            PosDatabase::class.java,
            "pos_db"
        ).fallbackToDestructiveMigration()
            .addCallback(PosDatabase.callback(databaseProvider))
            .build()
    }

    @Provides
    @Singleton
    fun provideProductDao(db: PosDatabase): ProductDao = db.productDao

    @Provides
    @Singleton
    fun provideCategoryDao(db: PosDatabase): CategoryDao = db.categoryDao

    @Provides
    @Singleton
    fun provideSupplierDao(db: PosDatabase): SupplierDao = db.supplierDao

    @Provides
    @Singleton
    fun provideTransactionDao(db: PosDatabase): TransactionDao = db.transactionDao

    @Provides
    @Singleton
    fun providePosApi(): PosApi {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://mock-api.pos.example.com/") // Mock Base URL
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PosApi::class.java)
    }

    @Provides
    @Singleton
    fun providePosRepository(
        productDao: ProductDao,
        categoryDao: CategoryDao,
        supplierDao: SupplierDao,
        transactionDao: TransactionDao,
        posApi: PosApi
    ): PosRepository {
        return PosRepositoryImpl(
            productDao, categoryDao, supplierDao, transactionDao, posApi
        )
    }
}
