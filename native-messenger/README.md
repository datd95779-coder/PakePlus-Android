# Messenger Desktop Native (Android)

Separate native Kotlin/Android Studio implementation for the Lenovo Xiaoxin Pad Pro 12.7.

## Prototype included
- Native Android shell with desktop-user-agent WebView loading https://www.facebook.com/messages/.
- Android notification channel and NotificationListenerService.
- Listener mirrors only visible Chrome notifications whose text contains Facebook/Messenger.
- No dependency on Messenger app, no Facebook password/cookie upload, and no unofficial private Messenger API.

## Critical notification limitation
This prototype does NOT independently subscribe to personal Facebook messages. It can relay a message notification only when Chrome itself receives a Facebook/Messenger website push and Android exposes that notification to the listener. Facebook may not send such pushes for every personal conversation; website push availability varies by account, browser, and session.

WorkManager is not an instant message source. Periodic WorkManager jobs have a minimum 15-minute interval and can be deferred. FCM is a delivery channel, not a source of Facebook messages. Meta Messenger Platform webhooks are for supported Page integrations, not unrestricted personal inbox access.

## Open in Android Studio
Open this native-messenger directory as a project. Use JDK 17 and Android Gradle Plugin 8.3.2 with Gradle 8.4.

## Enable Chrome notification relay
1. Install and open the app.
2. Sign in to Facebook in Chrome.
3. If Facebook offers website notification permission, allow it.
4. In Messenger Desktop tap Thông báo and enable notification access.
5. Also allow Messenger Desktop to post notifications in Android settings.

Grant notification access only if you trust this app: Android exposes notification content to the listener.

## Not implemented yet
- Supported independent event source for personal Facebook inbox messages.
- Reliable conversation-specific deep links from Chrome notifications.
- WorkManager synchronization (no supported personal-inbox API is available here).
- FCM server and device-token registration.
- Runtime test on the target tablet.

This is a first native foundation, not a claim of guaranteed instant notifications.
