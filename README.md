# 心潮 · Xinchao (Android)

An Android build of the **心潮** self-reflection narrative prototype — write down a
few fleeting thoughts, confirm a theme, move through a short story of choices and
responses, take one small action, and optionally leave a "回响" (echo) for your
future self.

The app is a thin, native **WebView wrapper** around the original
HTML/CSS/JS prototype. All logic and data stay on the device — saved echoes live
in the WebView's `localStorage`; nothing is sent to a server.

## Project layout

```
.
├── app/
│   ├── src/main/
│   │   ├── assets/                 # the web app (served to the WebView)
│   │   │   ├── index.html
│   │   │   ├── app.js
│   │   │   └── styles.css
│   │   ├── java/com/xinchao/app/
│   │   │   └── MainActivity.kt     # WebView host + back-button routing
│   │   ├── res/                    # icon, theme, colors, strings
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle                    # root
├── settings.gradle
└── gradlew / gradlew.bat           # Gradle wrapper (8.7)
```

## How it works

- `MainActivity` hosts a single full-screen `WebView` and serves the bundled
  assets through `WebViewAssetLoader` from a virtual origin
  (`https://appassets.androidplatform.net/assets/index.html`). A stable, secure
  origin gives the web app a persistent home for its `localStorage`, so saved
  echoes survive app restarts.
- The hardware **back button** is routed through the web app's own navigation:
  it closes the safety sheet, steps back through the flow, or returns to *Today*
  before finally exiting.
- `JavaScript` and DOM storage are enabled; zoom is disabled so the layout stays
  phone-sized (the CSS already renders full-screen below its `760px` breakpoint).
- `INTERNET` permission is declared only so the bundled Google Fonts can load
  when a connection is available. Offline, the design falls back to system serif
  fonts and everything else works unchanged.

## Building

You need the **Android SDK** (API 34) and JDK 17.

### Android Studio (recommended)
1. Open the project root in Android Studio (Giraffe or newer).
2. Let it sync Gradle and install any missing SDK components.
3. Press **Run** to deploy to an emulator or a connected device.

### Command line
```bash
# point Gradle at your SDK (or set the ANDROID_HOME env var instead)
echo "sdk.dir=/path/to/Android/sdk" > local.properties

./gradlew assembleDebug        # build a debug APK
# output: app/build/outputs/apk/debug/app-debug.apk

./gradlew installDebug         # build + install on a connected device
```

## Configuration reference

| Setting        | Value                |
|----------------|----------------------|
| Application id | `com.xinchao.app`    |
| min SDK        | 26 (Android 8.0)     |
| target SDK     | 34 (Android 14)      |
| Gradle         | 8.7                  |
| Android Gradle Plugin | 8.5.2         |
| Kotlin         | 1.9.24               |

## Updating the app content

The screens, copy, and behavior all live in `app/src/main/assets/`. Editing
`index.html`, `app.js`, or `styles.css` and rebuilding is all that's needed —
no Kotlin changes required.
