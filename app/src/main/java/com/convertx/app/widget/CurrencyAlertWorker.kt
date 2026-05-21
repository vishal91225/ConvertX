package com.convertx.app.widget

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.convertx.app.R
import com.convertx.app.data.local.dao.CurrencyRateDao
import com.convertx.app.data.remote.CurrencyApiService
import dagger.hilt.android.EntryPointAccessors
import com.convertx.app.di.CurrencyAlertEntryPoint
import java.util.concurrent.TimeUnit

class CurrencyAlertWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                CurrencyAlertEntryPoint::class.java
            )
            val dao = entryPoint.currencyRateDao()
            val api = entryPoint.currencyApiService()

            // Check significant rate changes (>2%)
            val response = api.getRates("USD")
            if (response.result == "success") {
                val significantChanges = mutableListOf<String>()

                listOf("INR", "EUR", "GBP", "JPY").forEach { code ->
                    val oldRate = dao.getRateByCode(code)?.rateToUSD ?: return@forEach
                    val newRate = response.rates[code] ?: return@forEach
                    val changePercent = ((newRate - oldRate) / oldRate * 100)

                    if (Math.abs(changePercent) >= 2.0) {
                        val direction = if (changePercent > 0) "↑" else "↓"
                        significantChanges.add(
                            "$code $direction ${"%.1f".format(Math.abs(changePercent))}%"
                        )
                    }
                }

                if (significantChanges.isNotEmpty()) {
                    showNotification(
                        context,
                        "💱 Currency Alert",
                        "Significant changes: ${significantChanges.joinToString(", ")}"
                    )
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val channelId = "currency_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Currency Rate Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts for significant currency rate changes"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(System.currentTimeMillis().toInt(), notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<CurrencyAlertWorker>(
                6, TimeUnit.HOURS
            ).setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "currency_alert",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}