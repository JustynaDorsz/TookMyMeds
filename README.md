# TookMyMeds

A home-screen circle for Android. It is red until you tap it, then green with a tick. Every night at 4:00 it turns red again.

Tapping the widget does not open the app. The app itself shows the same circle larger, with Undo for a tap made by mistake. Nothing is sent anywhere; the only thing stored is the time of the last tap, on the phone.

## Install

https://github.com/JustynaDorsz/TookMyMeds/releases/latest/download/TookMyMeds.apk

Open the link on the phone, install the APK, then add the widget: long-press the home screen, choose Widgets, pick TookMyMeds.

To get later versions automatically, open the app and tap the line at the bottom to allow it to install updates.

## Build

GitHub builds the APK on every change (Actions tab, workflow "Android APK") and publishes it as a release. The build needs the repository secret `ANDROID_KEYSTORE_PASSWORD`, the password of the encrypted signing key `app/release.jks`.

The reset hour is `RESET_HOUR` in `app/src/main/java/com/tookmymeds/app/Config.kt`.
