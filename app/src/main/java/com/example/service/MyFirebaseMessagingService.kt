package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "From: ${remoteMessage.from}")

        // Check if message contains a notification payload.
        remoteMessage.notification?.let {
            showNotification(it.title ?: "إشعار جديد", it.body ?: "")
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        // Send token to your server if needed
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val settings = com.example.data.SettingsDataStore(this).loadSettings()
        val channelId = PrayerNotificationHelper.getOrCreateCustomSoundChannel(
            context = this,
            baseChannelId = "fcm_default_channel",
            channelName = "إشعارات مؤذن عمر",
            channelDescription = "إشعارات عامة وتحديثات لتطبيق مؤذن عمر",
            soundType = settings.generalNotificationSound,
            enableVibration = true,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("EXTRA_OPEN_DHIKR_DIALOG", true)
            putExtra("EXTRA_DHIKR_TITLE", title)
            putExtra("EXTRA_DHIKR_TEXT", message)
            putExtra("EXTRA_DHIKR_SOURCE", "مؤذن عمر للمواقيت والقرآن الكريم 🕌")
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(0xFF0E2945.toInt())
            .setContentTitle(title)
            .setContentText(message)
            .setSubText("تطبيق مواقيت الصلاة والقرآن 🕌")
            .setStyle(NotificationCompat.BigTextStyle().bigText(message).setBigContentTitle(title))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSilent(PrayerNotificationHelper.isMainActivityVisible)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
        PrayerNotificationHelper.playCustomNotificationOrDeferToChannel(
            context = this,
            soundType = settings.generalNotificationSound,
            volume = settings.notificationVolume,
            playSound = settings.generalNotificationSound != com.example.model.SoundType.MUTE
        )
    }

    companion object {
        private const val TAG = "MyFirebaseMsgService"
    }
}
