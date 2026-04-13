package com.pdaa.crayon.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import timber.log.Timber

class CrayonMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Timber.d("FCM token refreshed: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Timber.d("FCM message received: ${message.messageId}")

        val notification = message.notification
        if (notification == null) {
            Timber.w("FCM message has no notification payload, data only: ${message.data}")
            return
        }

        Timber.d("FCM notification: title=${notification.title}, body=${notification.body}")
        NotificationHelper.showNewDrawingsNotification(
            context = this,
            title = notification.title,
            body = notification.body
        )
    }
}
