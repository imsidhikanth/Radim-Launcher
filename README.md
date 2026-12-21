# RadimOS

RadimOS is an Android home-screen app built with Kotlin and Jetpack Compose.

## Build

With Android SDK platform 35, build tools 35.0.0, and Gradle 8.9 installed:

```sh
gradle --no-daemon :app:assembleDebug
```

The GitHub Actions **Build APK** workflow builds the installable APK and publishes
the workflow artifact as `RadimOS-2.2.0`, containing `RadimOS-2.2.0.apk`.

Install the APK, then choose **RadimOS** as the device's default Home app. The
optional double-tap screen-lock gesture requires enabling the Radim screen-lock
service under Android Accessibility settings. Swipe to the App Library for
searchable, category-grouped apps. Tap the Weather or Music tile to choose an
installed app widget; its live content is then shown on the home screen.
