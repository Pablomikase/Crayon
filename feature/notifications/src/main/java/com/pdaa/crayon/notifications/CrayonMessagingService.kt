package com.pdaa.crayon.notifications

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import timber.log.Timber

/**
 * Receives FCM messages and renders them locally.
 *
 * The backend sends data-only pushes (no `notification` block), so FCM never
 * auto-displays — this service always runs in foreground, background, and
 * killed states. That matters because:
 *   - category ids ("food") must be resolved to the device-locale display
 *     name ("Comida" / "Food"), which only the device can do.
 *   - title/body placeholders are formatted from typed [bodyArgs]/[titleArgs]
 *     here; relying on FCM's `title_loc_args`/`body_loc_args` had two ways to
 *     fail silently (forgotten title args rendered `%1$s` literally; raw
 *     category ids leaked English into a Spanish UI).
 *
 * The trade-off is that data-only pushes need `priority="high"` from the
 * backend and may still be delayed by aggressive OEM battery savers; if the
 * app is force-stopped, the message is dropped until the user reopens it.
 *
 * Data payload contract (set by scripts/notify_drawings_changes.py):
 *   - `type`: notification type id (see scripts/notification_catalog.py)
 *   - `route`: deep link route consumed by [NotificationRouter]
 *   - optional: `drawing_id`, `category_id`, `count`, `hours`
 */
class CrayonMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Timber.d("FCM token refreshed: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        Timber.d("FCM message received: id=${message.messageId} data=${message.data}")

        val type = message.data["type"]
        if (type == null) {
            // Fallback: legacy payload or hand-sent test. Show with the title/body
            // exactly as received.
            val notif = message.notification
            if (notif != null) {
                @Suppress("DEPRECATION")
                NotificationHelper.showNewDrawingsNotification(
                    context = this,
                    title = notif.title,
                    body = notif.body,
                )
            } else {
                Timber.w("FCM message has no type and no notification payload, ignoring")
            }
            return
        }

        val route = message.data["route"]
        val drawingId = message.data["drawing_id"]
        val categoryId = message.data["category_id"]
        val count = message.data["count"]?.toIntOrNull() ?: 0
        val hours = message.data["hours"]?.toIntOrNull() ?: 0

        when (type) {
            "new_drawing_single" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_new_drawing_single_title,
                    bodyStringResId = R.string.notif_new_drawing_single_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, drawingId),
                )

            "new_drawings_multiple" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_new_drawings_multiple_title,
                    bodyPluralsResId = R.plurals.notif_new_drawings_multiple_body,
                    pluralQuantity = count,
                    bodyArgs = listOf(count),
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, count.toString()),
                )

            "new_drawings_in_category" -> {
                val localizedCategory =
                    categoryId?.let {
                        NotificationRouter.localizedCategoryName(this, it)
                    } ?: ""
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_new_drawings_in_category_title,
                    titleArgs = listOf(localizedCategory),
                    bodyPluralsResId = R.plurals.notif_new_drawings_in_category_body,
                    pluralQuantity = count,
                    bodyArgs = listOf(count, localizedCategory),
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, categoryId),
                )
            }

            "new_premium_drawing" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_new_premium_drawing_title,
                    bodyStringResId = R.string.notif_new_premium_drawing_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, drawingId),
                )

            "new_category" -> {
                val localizedCategory =
                    categoryId?.let {
                        NotificationRouter.localizedCategoryName(this, it)
                    } ?: ""
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_new_category_title,
                    titleArgs = listOf(localizedCategory),
                    bodyStringResId = R.string.notif_new_category_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, categoryId),
                )
            }

            "drawing_updated" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_drawing_updated_title,
                    bodyStringResId = R.string.notif_drawing_updated_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, drawingId),
                )

            "featured_drawing" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_NEW_DRAWINGS,
                    titleResId = R.string.notif_featured_drawing_title,
                    bodyStringResId = R.string.notif_featured_drawing_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, drawingId),
                )

            "maintenance_window" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    titleResId = R.string.notif_maintenance_title,
                    bodyPluralsResId = R.plurals.notif_maintenance_body,
                    pluralQuantity = hours,
                    bodyArgs = listOf(hours),
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, hours.toString()),
                )

            "app_update_available" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    titleResId = R.string.notif_app_update_title,
                    bodyStringResId = R.string.notif_app_update_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, null),
                )

            "announcement_welcome_back" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    titleResId = R.string.notif_announcement_welcome_back_title,
                    bodyStringResId = R.string.notif_announcement_welcome_back_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, null),
                )

            "announcement_thanks" ->
                NotificationHelper.showLocalizedNotification(
                    context = this,
                    channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    titleResId = R.string.notif_announcement_thanks_title,
                    bodyStringResId = R.string.notif_announcement_thanks_body,
                    deepLinkRoute = route,
                    notificationId = notificationIdFor(type, null),
                )

            else -> Timber.w("Unknown FCM type='$type', ignoring (data=${message.data})")
        }
    }

    private fun notificationIdFor(type: String, discriminator: String?): Int {
        val base = (type.hashCode() and 0x7fffffff) % 100_000
        if (discriminator == null) return BASE_NOTIFICATION_ID + base
        return BASE_NOTIFICATION_ID + base + (discriminator.hashCode() and 0xffff)
    }

    private companion object {
        const val BASE_NOTIFICATION_ID = 1001
    }
}
