# AiChatKit

![App Screenshot](IMG_1.jpg)

**AiChatKit** is a **Kotlin Multiplatform (KMP) library** for building AI chat
experiences on **Android and iOS** from one shared codebase.

It targets **Ollama** (local LLMs) out of the box and ships a ready‑made
**Compose Multiplatform** chat UI, plus reusable KMP modules you can embed in
your own app or use headless.

* 🤖 **Local LLM chat** via the [Ollama](https://ollama.com) API; optional **Cloud.ru** provider.
* ⚡ **Real‑time streaming** — character‑by‑character NDJSON/SSE streaming.
* 🧠 **Reasoning support** — separate “thinking” UI for models like DeepSeek‑R1.
* 🖼️ **Multimodal** — send images to vision models.
* 💾 **Local chat history** — Room (KMP) on‑device database.
* 🧩 **Clean Architecture** — `core:domain`, `core:network`, `core:storages`, `core:common`, UI in `shared`.
* 🎛️ **Koin DI** — library modules, easy to extend/override.
* 📦 **Publishable KMP artifacts** — Android AAR + iOS `XCFramework` (`Shared`).

---

## Modules (the library)

| Module | Artifact (`com.kmp.aichatkit`) | What it is |
| --- | --- | --- |
| `shared` | `com.kmp.aichatkit:shared` | Compose Multiplatform UI + Koin wiring; `App()`, `RootScreen`, `MainViewController`; produces iOS `Shared` framework / `Shared.xcframework`. |
| `core:domain` | `com.kmp.aichatkit:domain` | Pure Kotlin models, repository contracts, use cases. |
| `core:network` | `com.kmp.aichatkit:network` | Ktor clients (`StreamOllamaClient`, `CloudRuStreamApiClient`, …), `networkModule`. |
| `core:storages` | `com.kmp.aichatkit:storages` | Room KMP database, `storageModule`. |
| `core:common` | `com.kmp.aichatkit:common` | Shared utilities, `Logger`, `commonModule`. |

> The **apps are examples**, not the library: see `androidApp/` (Android) and
> `iosApp/` (iOS).

---

## Connecting the library

### Option A — inside this repository (composite build)

```kotlin
// androidApp/build.gradle.kts or shared consumer
dependencies {
    implementation(project(":shared"))          // full UI library
    // …or only the layers you need:
    implementation(project(":core:network"))
    implementation(project(":core:domain"))
    implementation(project(":core:storages"))
    implementation(project(":core:common"))
}
```

### Option B — published artifacts

Publish locally:

```bash
./gradlew publishToMavenLocal          # publish to ~/.m2
```

To publish to your own repository, add a
`publishing { repositories { maven { url = uri("…") } } }` block and use
`publish…ToMavenRepository`.

```kotlin
repositories { mavenLocal(); mavenCentral(); google() }

dependencies {
    implementation("com.kmp.aichatkit:shared:1.0.0")      // KMP artifact
    // implementation("com.kmp.aichatkit:network:1.0.0")  // …or individual layers
}
```

Coordinates: **group** `com.kmp.aichatkit`, **version** `1.0.0`
(see root `build.gradle.kts`).

---

## Android connection example

Full working example: **[`androidApp/`](androidApp/README.md)**.

Minimal Android wiring:

```kotlin
// build.gradle.kts (Android app)
plugins { id("com.android.application"); id("org.jetbrains.kotlin.plugin.compose") }
dependencies {
    implementation("com.kmp.aichatkit:shared:1.0.0")   // or implementation(project(":shared"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("io.insert-koin:koin-android:4.2.2")
}
```

```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.INTERNET" />  <!-- also merged from the library -->
<application android:usesCleartextTraffic="true" ...>            <!-- local Ollama over http -->
```

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        io.github.vinceglb.filekit.FileKit.init(this)   // required for image picking

        setContent {
            com.kmp.aichatkit.App()                      // library entry point; Koin is set up inside
        }
    }
}
```

> `App(appDeclaration = { /* extra Koin modules */ })` lets you add/override
> Koin definitions. `INTERNET` is merged automatically from the library.

---

## iOS connection example

Full working example: **[`iosApp/`](iosApp/README.md)**.

The `shared` module builds an `Shared` framework named **`Shared`**.

### A) Xcode build phase (used by `iosApp/`)

Xcode runs `./gradlew :shared:embedAndSignAppleFrameworkForXcode`; SwiftUI:

```swift
import SwiftUI
import Shared

struct ContentView: View {
    var body: some View {
        ComposeView().ignoresSafeArea()
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }
    func updateUIViewController(_ vc: UIViewController, context: Context) {}
}
```

### B) Standalone `XCFramework` artifact

```bash
./gradlew :shared:assembleSharedXCFramework
# → shared/build/XCFrameworks/release/Shared.xcframework  (+ debug variant)
```

Drag `Shared.xcframework` into your Xcode target (or add it via SwiftPM
`binaryTarget`), then `import Shared`.

---

## Building & verifying

```bash
./gradlew build                              # build + test everything
./gradlew build -x test -x allTests          # build everything, skip tests
./gradlew assemble                           # assemble all targets
./gradlew :shared:assembleSharedXCFramework  # iOS XCFramework
./gradlew publishToMavenLocal                # publish KMP artifacts
./gradlew compileKotlinMetadata              # quick metadata check (see .opencode/AGENTS.md)
```

**Android app:** `./gradlew :androidApp:assembleDebug`
**iOS app:** open `iosApp/iosApp.xcodeproj` in Xcode and run (macOS + Xcode required).

### Notes

* No secrets are required to build/publish. `CLOUD_RU_API_KEY` is **optional**:
  set it in `local.properties` to bake a default, or pass it at runtime via
  `CloudRuStreamApiClient(apiKey = …)`. `local.properties` is git‑ignored.
* Local Ollama over plain HTTP needs `android:usesCleartextTraffic="true"` on
  Android and an ATS exception on iOS.
* Pre-existing (also on `main`, not introduced by this transformation):
  `StreamOllamaClientTest` fails on `iosSimulatorArm64`, and
  `:shared:linkDebugTestIosSimulatorArm64` can fail to link on Kotlin/Native;
  Android targets and all common/metadata compilation are green. Use
  `-x test -x allTests` to build without running tests.

---

## Project structure

```
.
├── shared/                 # KMP Compose library (artifact: shared)
│   ├── src/commonMain/...  # App(), RootScreen, chat/home/settings, Koin
│   ├── src/androidMain/    # Android bits (+ manifest INTERNET)
│   └── src/iosMain/        # MainViewController, iOS bits
├── core/
│   ├── common/             # shared utils, Logger
│   ├── domain/             # pure Kotlin models + use cases
│   ├── network/            # Ktor clients + DTOs + networkModule
│   └── storages/           # Room KMP + storageModule
├── androidApp/             # ▶ Android connection EXAMPLE app
├── iosApp/                 # ▶ iOS connection EXAMPLE app (SwiftUI)
└── sampleApp/              # (untracked local draft Android app; not wired in)
```

Architecture rules: see [`.opencode/AGENTS.md`](.opencode/AGENTS.md).
Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html).
