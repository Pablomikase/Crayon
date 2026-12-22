package com.pdaa.crayon.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import timber.log.Timber

object NotificationHelper {
    const val CHANNEL_NEW_DRAWINGS = "new_drawings"
    const val CHANNEL_ANNOUNCEMENTS = "announcements"

    // Kept for source compatibility with existing callers.
    @Deprecated(
        "Use CHANNEL_NEW_DRAWINGS",
        replaceWith = ReplaceWith("CHANNEL_NEW_DRAWINGS"),
    )
    const val CHANNEL_ID = CHANNEL_NEW_DRAWINGS

    const val NEW_DRAWINGS_TOPIC = "new_drawings"

    private const val NOTIFICATION_ID_BASE = 1001

    private const val MAIN_ACTIVITY_CLASS = "com.pdaa.crayon.MainActivity"

    fun subscribeToNewDrawingsTopic() {
        FirebaseMessaging
            .getInstance()
            .subscribeToTopic(NEW_DRAWINGS_TOPIC)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("Subscribed to FCM topic: $NEW_DRAWINGS_TOPIC")
                } else {
                    Timber.w(task.exception, "Failed to subscribe to FCM topic")
                }
            }
    }

    /**
     * Prints the current FCM registration token to Logcat. Intended only for
     * debug builds — use it to target a single device with notify_test.py
     * without spamming the production topic.
     */
    fun logCurrentFcmToken() {
        FirebaseMessaging
            .getInstance()
            .token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.d("FCM token (current): ${task.result}")
                } else {
                    Timber.w(task.exception, "Failed to fetch current FCM token")
                }
            }
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    CHANNEL_NEW_DRAWINGS,
                    context.getString(R.string.channel_new_drawings),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.channel_new_drawings_description)
                }
            context
                .getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    fun createAnnouncementsChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    CHANNEL_ANNOUNCEMENTS,
                    context.getString(R.string.channel_announcements),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.channel_announcements_description)
                }
            context
                .getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    /**
     * Shows a localized notification using either a regular [StringRes] or a
     * [PluralsRes] for the body. The title is always a regular string resource
     * (titles do not need plural variants).
     *
     * @param channelId one of [CHANNEL_NEW_DRAWINGS] / [CHANNEL_ANNOUNCEMENTS]
     * @param titleResId R.string.<...>; can take args (titleArgs)
     * @param bodyStringResId R.string.<...>; mutually exclusive with [bodyPluralsResId]
     * @param bodyPluralsResId R.plurals.<...>; mutually exclusive with [bodyStringResId]
     * @param pluralQuantity required when [bodyPluralsResId] is provided
     * @param bodyArgs ordered args for the body string/plural placeholders
     * @param titleArgs ordered args for the title string placeholders
     * @param deepLinkRoute route to attach to the content Intent's
     *   [NotificationRouter.EXTRA_ROUTE]
     * @param notificationId unique id within the channel; multiple in-flight
     *   notifications of the same type should use distinct ids to avoid replacing
     *   each other
     */
    @SuppressLint("MissingPermission")
    fun showLocalizedNotification(
        context: Context,
        channelId: String,
        @StringRes titleResId: Int,
        @StringRes bodyStringResId: Int = 0,
        @PluralsRes bodyPluralsResId: Int = 0,
        pluralQuantity: Int = 0,
        bodyArgs: List<Any> = emptyList(),
        titleArgs: List<Any> = emptyList(),
        deepLinkRoute: String? = null,
        notificationId: Int = NOTIFICATION_ID_BASE,
    ) {
        check((bodyStringResId != 0) xor (bodyPluralsResId != 0)) {
            "Provide exactly one of bodyStringResId or bodyPluralsResId"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Timber.w("POST_NOTIFICATIONS not granted, skipping notification")
            return
        }

        val title =
            if (titleArgs.isEmpty()) {
                context.getString(titleResId)
            } else {
                context.getString(titleResId, *titleArgs.toTypedArray())
            }

        val body =
            if (bodyPluralsResId != 0) {
                context.resources.getQuantityString(
                    bodyPluralsResId,
                    pluralQuantity,
                    *bodyArgs.toTypedArray(),
                )
            } else if (bodyArgs.isEmpty()) {
                context.getString(bodyStringResId)
            } else {
                context.getString(bodyStringResId, *bodyArgs.toTypedArray())
            }

        val pendingIntent = buildContentPendingIntent(context, deepLinkRoute, notificationId)

        val builder =
            NotificationCompat
                .Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(
                    if (channelId == CHANNEL_ANNOUNCEMENTS) {
                        NotificationCompat.PRIORITY_HIGH
                    } else {
                        NotificationCompat.PRIORITY_DEFAULT
                    },
                )

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        Timber.d("Notification posted: channel=$channelId, route=$deepLinkRoute, title=$title")
    }

    /**
     * Legacy entry point kept for source compatibility. New code should use
     * [showLocalizedNotification].
     */
    @Deprecated(
        "Use showLocalizedNotification with explicit @StringRes / @PluralsRes",
        replaceWith = ReplaceWith("showLocalizedNotification(...)"),
    )
    @SuppressLint("MissingPermission")
    fun showNewDrawingsNotification(context: Context, title: String?, body: String?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Timber.w("POST_NOTIFICATIONS not granted, skipping notification")
            return
        }

        val pendingIntent = buildContentPendingIntent(context, null, NOTIFICATION_ID_BASE)

        val builder =
            NotificationCompat
                .Builder(context, CHANNEL_NEW_DRAWINGS)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title ?: context.applicationInfo.loadLabel(context.packageManager))
                .setContentText(body ?: "")
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BASE, builder.build())
    }

    private fun buildContentPendingIntent(context: Context, deepLinkRoute: String?, requestCode: Int): PendingIntent {
        val intent =
            Intent().apply {
                setClassName(context.packageName, MAIN_ACTIVITY_CLASS)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                if (!deepLinkRoute.isNullOrBlank()) {
                    putExtra(NotificationRouter.EXTRA_ROUTE, deepLinkRoute)
                }
            }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
