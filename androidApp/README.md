# androidApp — Android connection example

Minimal Android app showing how to connect the **AiChatKit** KMP library.

## What it does

* Applies `com.android.application` + Compose.
* `implementation(project(":shared"))` — connects the `shared` KMP library
  (swap for `implementation("com.kmp.aichatkit:shared:1.0.0")` when consuming a
  published artifact).
* `MainActivity` calls `io.github.vinceglb.filekit.FileKit.init(this)` and hosts
  the library entry point `com.kmp.aichatkit.App()`.
* `MainApplication` plants a Timber tree.
* Manifest declares `INTERNET` and `android:usesCleartextTraffic="true"`
  (local Ollama over `http://10.0.2.2:11434` / LAN; `INTERNET` is also merged
  from the library).

## Run

```bash
./gradlew :androidApp:assembleDebug          # build
./gradlew :androidApp:installDebug           # build + install on a connected device/emulator
```

Point the app at a running Ollama server (default `http://localhost:11434`;
on an Android emulator use `http://10.0.2.2:11434`).

## Connecting the library in your own app

```kotlin
// build.gradle.kts
dependencies {
    implementation("com.kmp.aichatkit:shared:1.0.0")   // or implementation(project(":shared"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("io.insert-koin:koin-android:4.2.2")
}
```

```kotlin
setContent { com.kmp.aichatkit.App() }
```

> Using only the non-UI layers? Depend on `com.kmp.aichatkit:network` /
> `:domain` / `:storages` / `:common` and build your own UI; Koin modules
> `networkModule`, `storageModule`, `domainModule`, `commonModule`, … are public.
