package com.example.ajudacidado.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object AgendamentoLimpezaDemandas {

    private const val NOME_TAREFA = "limpeza_demandas_expiradas"

    fun agendar(context: Context) {
        val requisicao = PeriodicWorkRequestBuilder<ExcluirDemandasExpiradasWorker>(
            24,
            TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            NOME_TAREFA,
            ExistingPeriodicWorkPolicy.KEEP,
            requisicao
        )
    }
}