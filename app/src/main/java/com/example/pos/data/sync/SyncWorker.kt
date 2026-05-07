package com.example.pos.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pos.domain.repository.PosRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val posRepository: PosRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // First push unsynced local data to remote
            val syncTransactionsResult = posRepository.syncUnsyncedTransactions()
            if (syncTransactionsResult.isFailure) {
                return@withContext Result.retry()
            }

            // Then pull remote data to local
            val syncProductsResult = posRepository.syncProductsFromRemote()
            if (syncProductsResult.isFailure) {
                return@withContext Result.retry()
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
