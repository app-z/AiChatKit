# iosApp — iOS connection example

Minimal SwiftUI app showing how to connect the **AiChatKit** KMP library on iOS.

## What it does

* SwiftUI `@main iOSApp` + `ContentView`.
* `ComposeView: UIViewControllerRepresentable` wraps the library entry point
  `MainViewControllerKt.MainViewController()`.
* `import Shared` — the `shared` KMP module builds an `Shared` framework.
* Xcode build phase **“Compile Kotlin Framework”** runs
  `./gradlew :shared:embedAndSignAppleFrameworkForXcode`.

## Run

Requires macOS + Xcode. Open `iosApp.xcodeproj`, pick a simulator, run.
Kotlin framework is compiled by Gradle automatically.

Point the app at a running Ollama server reachable from the device/simulator.

## Connecting the library in your own iOS app

### A) Gradle-embedded framework (like this example)

Add the same “Compile Kotlin Framework” build phase calling
`./gradlew :shared:embedAndSignAppleFrameworkForXcode`, then `import Shared`.

### B) Standalone XCFramework

```bash
./gradlew :shared:assembleSharedXCFramework
# → shared/build/XCFrameworks/release/Shared.xcframework (+ debug variant)
```

Add `Shared.xcframework` to your Xcode target (Embed & Sign) or via SwiftPM
`binaryTarget`, then:

```swift
import Shared

struct ContentView: View {
    var body: some View {
        ComposeView().ignoresSafeArea()
    }
}
```

> Local Ollama over plain HTTP needs an **App Transport Security** exception in
> `Info.plist` (`NSAppTransportSecurity` → `NSAllowsArbitraryLoads`, or
> `NSExceptionDomains` for `localhost`).
