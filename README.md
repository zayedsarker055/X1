# X1

X1 is a native Java Android assistant foundation. The initial app targets Android 12
(API 31) and later and keeps local device commands usable without a cloud connection.

## Milestone 1

The main screen provides an in-memory conversation, a local/offline status, and a
clear control. Local commands currently report device model and Android version,
battery, RAM, app storage, and validated network connectivity. English and common
Bangla command terms are recognized. Values that Android does not expose are shown
as unavailable rather than guessed.

This milestone does not include cloud AI, voice input, persistent chat history,
memory, app launching, alarms, or other device-control actions. Unrecognized
messages are not transmitted; the app explains that cloud AI is not configured.
Voice input is visibly unavailable rather than presented as working.

## Build

Open the project in Android Studio and sync Gradle, or build with an Android SDK
that includes API 35:

```sh
./gradlew assembleDebug
```

The generated debug APK is `app/build/outputs/apk/debug/app-debug.apk`.
