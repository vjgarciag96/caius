# Caius

A personal take on an Android browser, built on the system WebView.

## Build and run

Open the project in Android Studio and press Run, or from the command line:

```sh
./gradlew build               # the gate CI runs
./gradlew installDebug        # install on a connected device
./gradlew testDebugUnitTest   # unit tests
```

In debug builds, open `chrome://inspect` in desktop Chrome to get DevTools for pages in Caius.
