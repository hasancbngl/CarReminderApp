This is a Kotlin Multiplatform project targeting Android, iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/composeApp](./composeApp/src) is the shared Compose app (UI root, navigation, Koin wiring) used by both platforms.
* [/core](./core) and [/feature](./feature) hold the shared modules, and [/build-logic](./build-logic) holds the Gradle convention plugins.
  See [AGENTS.md](./AGENTS.md) for the module layout and rules.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- All unit tests, Android host + iOS simulator: `./gradlew allTests`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
