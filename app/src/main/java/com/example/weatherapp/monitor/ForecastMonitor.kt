package com.example.weatherapp.monitor

import android.app.NotificationManager
import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.weatherapp.model.City // Supondo que City está em com.example.weatherapp.model
import java.util.concurrent.TimeUnit

class ForecastMonitor(context: Context) {

    private val wm = WorkManager.getInstance(context.applicationContext) // Use applicationContext
    private val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun updateCity(city: City) {
        // Primeiro, sempre cancela qualquer trabalho existente para esta cidade
        // e sua notificação, caso exista.
        cancelCity(city)

        // Se a cidade não estiver marcada para monitoramento, não faz mais nada.
        if (!city.isMonitored) {
            return
        }

        // Prepara os dados de entrada para o Worker
        val inputData = Data.Builder()
            .putString(ForecastWorker.KEY_CITY_NAME, city.name) // Usar a constante de ForecastWorker
            .build()

        // Cria a requisição de trabalho periódico
        // O intervalo mínimo para PeriodicWorkRequest é de 15 minutos.
        val request = PeriodicWorkRequestBuilder<ForecastWorker>(
            repeatInterval = 15, // Intervalo de repetição
            repeatIntervalTimeUnit = TimeUnit.MINUTES // Unidade do intervalo
        )
            // Define um atraso inicial opcional (ex: para não executar imediatamente após o app iniciar)
            // .setInitialDelay(duration = 10, timeUnit = TimeUnit.SECONDS) // Exemplo de atraso inicial
            .setInputData(inputData)
            // Adicionar constraints pode ser útil, ex: executar apenas com rede
            // .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()

        // Enfileira o trabalho periódico único.
        // Se já existir um trabalho com o mesmo nome único (city.name),
        // CANCEL_AND_REENQUEUE cancelará o antigo e enfileirará o novo.
        // Outras opções são REPLACE (substitui mantendo o estado) ou KEEP (mantém o antigo).
        wm.enqueueUniquePeriodicWork(
            city.name, // Nome único para este trabalho, baseado no nome da cidade
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, // Política para conflitos
            request
        )
    }

    fun cancelCity(city: City) {
        // Cancela o trabalho periódico único associado ao nome da cidade
        wm.cancelUniqueWork(city.name)
        // Cancela qualquer notificação existente para esta cidade
        // (usa o mesmo ID que foi usado para notificar)
        nm.cancel(city.name.hashCode())
    }

    fun cancelAll() {
        // Cancela todos os trabalhos enfileirados pelo WorkManager para este app
        wm.cancelAllWork()
        // Cancela todas as notificações mostradas por este app
        nm.cancelAll()
    }
}
