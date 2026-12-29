# Caius

A personal Android browser built on the system WebView, made to customize everything and to learn how browsers work.

## Stack

- Kotlin + Jetpack Compose
- Android System WebView, with `androidx.webkit` for newer features
- minSdk 26, targetSdk 36

## Build and run

Open the project in Android Studio and press Run, or from the command line:

```sh
./gradlew installDebug        # install on a connected device
./gradlew testDebugUnitTest   # unit tests
```

In debug builds, open `chrome://inspect` in desktop Chrome to get DevTools for pages in Caius.

## Roadmap

1. **Minimal shell** ✅: address bar, back/forward, reload/stop, progress, URL vs search
2. **Tabs**: several WebViews, tab switcher, saving and restoring state
3. **History, bookmarks and settings**: Room, DataStore
4. **Browser plumbing**: downloads, file uploads, permissions, fullscreen video, popups, `intent://` links, default browser
5. **Customization**: per-site JS/CSS injection, user agent, dark mode, gestures, themes
6. **Internals and privacy**: cookies, clearing data, request interception, renderer crash handling
