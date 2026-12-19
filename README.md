# Radim Launcher

Radim Launcher is an Android home-screen app built with Kotlin and Jetpack Compose.

## Build

With Android SDK platform 35, build tools 35.0.0, and Gradle 8.9 installed:

```sh
gradle --no-daemon :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The
GitHub Actions **Build APK** workflow also builds this APK and publishes it as
the `radim-launcher-debug-apk` workflow artifact.

Install the APK, then choose **Radim Launcher** as the device's default Home
app. The optional double-tap screen-lock gesture requires enabling the Radim
screen-lock service under Android Accessibility settings.
