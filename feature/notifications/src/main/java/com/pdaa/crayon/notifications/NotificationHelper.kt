package com.pdaa.crayon.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import timber.log.Timber

object NotificationHelper {

    const val CHANNEL_ID = "new_drawings"
    const val NEW_DRAWINGS_TOPIC = "new_drawings"
    private const val NOTIFICATION_ID = 1001

    fun subscribeToNewDrawingsTopic() {
        FirebaseMessaging.getInstance()
            .subscribeToTopic(NEW_DRAWINGS_TOPIC)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("Subscribed to FCM topic: $NEW_DRAWINGS_TOPIC")
                } else {
                    Timber.w(task.exception, "Failed to subscribe to FCM topic")
                }
            }
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_new_drawings),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.channel_new_drawings_description)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    fun showNewDrawingsNotification(
        context: Context,
        title: String?,
        body: String?
    ) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title ?: "\uD83C\uDFA8\u2728")
            .setContentText(body ?: "")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Timber.w("POST_NOTIFICATIONS permission not granted, skipping notification")
            return
        }

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        Timber.d("Notification posted: title=$title, body=$body")
    }
}
