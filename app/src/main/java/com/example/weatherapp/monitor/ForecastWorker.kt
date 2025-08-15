package com.example.weatherapp.monitor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.weatherapp.MainActivity // Supondo que MainActivity está em com.example.weatherapp
import com.example.weatherapp.R // Supondo que R está em com.example.weatherapp

class ForecastWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    companion object {
        private const val CHANNEL_ID: String = "WEATHER_APP"
        // Chave para passar o nome da cidade para o worker
        const val KEY_CITY_NAME = "city"
    }

    override fun doWork(): Result {
        // Obter o nome da cidade dos dados de entrada
        val cityName = inputData.getString(KEY_CITY_NAME) ?: return Result.failure()

        // Aqui você idealmente buscaria a previsão do tempo atualizada para cityName
        // e então mostraria a notificação.
        // Por enquanto, apenas mostra a notificação como no seu código.
        showNotification(cityName)

        return Result.success()
    }

    private fun showNotification(cityName: String) {
        val newIntent = Intent(this.applicationContext, MainActivity::class.java)
        newIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        // Passar o nome da cidade para a MainActivity para que ela possa exibir os detalhes corretos
        newIntent.putExtra(KEY_CITY_NAME, cityName)

        val pendingIntent = PendingIntent.getActivity(
            this.applicationContext,
            cityName.hashCode(), // requestCode único por cidade
            newIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        createNotificationChannel()

        val builder = NotificationCompat
            .Builder(this.applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Certifique-se que este drawable existe
            .setContentTitle("Previsão Atualizada: $cityName") // Título mais informativo
            .setContentText("Clique para ver a previsão do tempo mais recente.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Remove a notificação quando clicada

        val notificationManager: NotificationManager =
            this.applicationContext
                .getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        // Usar cityName.hashCode() como ID da notificação permite
        // atualizar ou cancelar a notificação para uma cidade específica.
        notificationManager.notify(cityName.hashCode(), builder.build())
    }

    private fun createNotificationChannel() {
        // Cria o NotificationChannel, mas somente em API 26+ porque
        // NotificationChannel é nova e não é necessária em versões anteriores.
        // A verificação de Build.VERSION.SDK_INT não é estritamente necessária aqui
        // pois createNotificationChannel não faz nada em APIs < 26, mas é uma boa prática.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val name = "WeatherApp Previsões" // Nome do canal visível ao usuário
            val descriptionText = "Notificações sobre atualizações da previsão do tempo."
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                // Você pode configurar outras propriedades do canal aqui, como vibração, som, etc.
                // Ex: enableLights(true)
                // Ex: lightColor = Color.RED
                // Ex: setSound(soundUri, audioAttributes)
            }
            // Registra o canal com o sistema; você não pode mudar a importância
            // ou outros comportamentos de notificação após isso. Apenas nome e descrição.
            val notificationManager: NotificationManager =
                this.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
