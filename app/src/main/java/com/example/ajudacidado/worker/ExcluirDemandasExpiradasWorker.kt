package com.example.ajudacidado.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ajudacidado.data.local.DatabaseProvider

class ExcluirDemandasExpiradasWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TEMPO_EXPIRACAO = 24 * 60 * 60 * 1000L
    }

    override suspend fun doWork(): Result {
        return try {
            val dao = DatabaseProvider.getDatabase(applicationContext)
                .demandaDao()

            val limite = System.currentTimeMillis() - TEMPO_EXPIRACAO

            dao.excluirDemandasExpiradas(limite)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}