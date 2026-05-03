# Feature: Notifications

Firebase Cloud Messaging service and the runtime permission flow for
`POST_NOTIFICATIONS` (Android 13+).

## Purpose

- Receive FCM push messages and surface them as system notifications
- Create the `new_drawings` notification channel
- Subscribe the device to the `new_drawings` FCM topic
- Decide **when** to ask the child's device for notification permission
  (first launch and recurring save-reminder), persisting state in the
  user-preferences DB

## Key Files

| File | Purpose |
|------|---------|
| `CrayonMessagingService.kt` | `FirebaseMessagingService`; logs FCM token and posts notifications for `notification` payloads |
| `NotificationHelper.kt` | Channel creation, FCM topic subscription, notification builder (respects `POST_NOTIFICATIONS` on Android 13+) |
| `NotificationPermissionManager.kt` | Decides whether to show the permission dialog, backed by `UserPreferencesDataSource` |
| `NotificationPermissionRequest.kt` | Compose-based rationale dialog (legacy SharedPreferences flow used for save-reminder UI) |

## Permission Strategy

`NotificationPermissionManager` exposes three checks:

- `hasNotificationPermission()` — true on Android 12 and below, otherwise
  delegates to `ContextCompat.checkSelfPermission`.
- `shouldShowFirstLaunchDialog()` — true the first time the app opens on
  Android 13+ when permission isn't granted yet.
- `shouldShowSaveReminderDialog()` — true once the user has saved
  `SAVE_REMINDER_THRESHOLD = 10` paintings since the last prompt.

Both prompts persist their state via `UserPreferencesDataSource`
(`firstLaunchCompleted`, `lastNotificationPromptSaveCount`), so we never
nag the user from `SharedPreferences` again.

## App Wiring

In `CrayonApp.onCreate`:

```kotlin
NotificationHelper.createNotificationChannel(this)
NotificationHelper.subscribeToNewDrawingsTopic()
single { NotificationPermissionManager(androidContext(), get()) }
```

`MainActivity` consumes the manager to drive the first-launch native
permission dialog and emits an `AnalyticsManager.logNotificationPermissionShown`
event with the `trigger` and `saveCount`.

`EditorViewModel` is the second caller — it requests the manager after a
successful save to know whether to surface the save-reminder dialog.

## Manifest

The module's manifest registers the FCM service:

```xml
<service
    android:name=".CrayonMessagingService"
    android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## Dependencies

- `:domain:painting` — `UserPreferencesDataSource`
- Firebase BOM + `firebase-messaging`
- Activity Compose (permission launcher)
- Timber

## Audience Note

UI strings are emoji-only (`🎨🌟🖍️🦁🐱🌈`, etc.) so a non-reader child can
still understand the dialog. Keep this convention when adding new copy.

## See Also

- [/docs/DEVELOPMENT_GUIDE.md](../../docs/DEVELOPMENT_GUIDE.md) — analytics events
- [/domain/painting/README.md](../../domain/painting/README.md) — `UserPreferencesDataSource`
- [/app/README.md](../../app/README.md) — startup wiring
