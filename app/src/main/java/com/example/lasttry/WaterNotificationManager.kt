package com.example.lasttry

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Manages water conservation notifications for the app.
 * Sends notifications every 6 hours with water conservation tips and reminders.
 */
class WaterNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "water_conservation_channel"
        private const val CHANNEL_NAME = "Water Conservation"
        private const val CHANNEL_DESCRIPTION = "Notifications about water conservation tips and reminders"
        private const val NOTIFICATION_ID = 1
        private const val WORK_NAME = "water_notification_work"
        
        // Notification intervals in hours
        private const val NOTIFICATION_INTERVAL_HOURS = 6L
    }

    /**
     * Creates the notification channel for Android 8.0 (API level 26) and above.
     */
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val importance = NotificationManager.IMPORTANCE_DEFAULT
                val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                    description = CHANNEL_DESCRIPTION
                }
                
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            } catch (e: Exception) {
                Log.e("WaterNotificationManager", "Error creating notification channel: ${e.message}")
            }
        }
    }

    /**
     * Schedules periodic notifications every 6 hours.
     */
    fun scheduleNotifications() {
        try {
            // Cancel any existing work
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            
            // Create a periodic work request that runs every 6 hours
            val notificationWorkRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
                NOTIFICATION_INTERVAL_HOURS, TimeUnit.HOURS
            ).build()
            
            // Enqueue the work with a unique name
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.REPLACE,
                    notificationWorkRequest
                )
        } catch (e: Exception) {
            Log.e("WaterNotificationManager", "Error scheduling notifications: ${e.message}")
        }
    }

    /**
     * Cancels all scheduled notifications.
     */
    fun cancelNotifications() {
        try {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        } catch (e: Exception) {
            Log.e("WaterNotificationManager", "Error canceling notifications: ${e.message}")
        }
    }

    /**
     * Worker class that creates and shows the notification.
     */
    class NotificationWorker(
        context: Context,
        workerParams: WorkerParameters
    ) : Worker(context, workerParams) {

        override fun doWork(): Result {
            return try {
                showNotification()
                Result.success()
            } catch (e: Exception) {
                Log.e("NotificationWorker", "Error showing notification: ${e.message}")
                Result.failure()
            }
        }

        private fun showNotification() {
            try {
                val intent = Intent(applicationContext, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(
                    applicationContext,
                    0,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE
                )

                // Get a random water conservation tip
                val tip = getRandomWaterTip()
                
                val notification = NotificationCompat.Builder(applicationContext, WaterNotificationManager.CHANNEL_ID)
                    .setContentTitle("Water Conservation Reminder")
                    .setContentText(tip)
                    .setSmallIcon(android.R.drawable.ic_dialog_info)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()

                val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(NOTIFICATION_ID, notification)
            } catch (e: Exception) {
                Log.e("NotificationWorker", "Error in showNotification: ${e.message}")
                throw e
            }
        }

        private fun getRandomWaterTip(): String {
            val tips = listOf(
                "Remember to turn off the tap while brushing your teeth!",
                "Fix that dripping faucet to save up to 10 gallons of water per day.",
                "Take shorter showers to reduce water consumption.",
                "Only run the dishwasher when it's full to save water.",
                "Collect rainwater for watering your plants.",
                "Use a bucket to wash your car instead of a hose.",
                "Install low-flow fixtures to reduce water usage.",
                "Check for toilet leaks - they can waste up to 200 gallons per day.",
                "Reuse greywater from washing vegetables to water plants.",
                "Run full loads of laundry to maximize water efficiency.",
                "Consider installing a dual-flush toilet to save water.",
                "Use a broom instead of a hose to clean driveways and sidewalks.",
                "Water your lawn early in the morning to reduce evaporation.",
                "Use a pool cover to prevent water loss through evaporation.",
                "Teach children about water conservation from an early age.",
                "Use a water-efficient showerhead to save up to 2.5 gallons per minute.",
                "Don't let the water run while washing dishes by hand.",
                "Use a reusable water bottle to stay hydrated without waste.",
                "Consider xeriscaping for your garden to reduce water needs.",
                "Report water leaks in public places to your local utility."
            )
            
            return tips.random()
        }
    }
} 