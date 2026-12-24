# Car Reminder App: Agent Guide

`CLAUDE.md` is a symlink to this file. Edit `AGENTS.md` only.

## 1. What we are building

A **local-only** app for car owners in Türkiye, built for **Android and iOS from one Compose Multiplatform codebase** with shared UI and logic.

- **Spec (source of truth for behaviour):** [`.claude/notion-file/car-reminder-app-spec.pdf`](.claude/notion-file/car-reminder-app-spec.pdf). Read the relevant section before building any feature.
- Any number of cars. Each car has five tracked items, all equally important:
  - **insurance**
  - **kasko** (optional, only when an end date is set)
  - **vehicle inspection** (1- or 2-year interval)
  - **oil change**: due at the km limit or the optional time limit, whichever comes first. The km estimate uses the average km/day from entries in the last 60 days.
  - **MTV**: two halves, 31 January and 31 July, each marked paid on its own. Can be switched off.
- Every item has a due date, a status (OK > 14 days, Due soon ≤ 14 days, Overdue) and a **Mark done** action. Mark done saves a history record and rolls the due date forward.
- Reminders are local notifications at 14, 7 and 3 days before the due date, at 10:00 local time. There is also an oil reminder at 90% of the km interval and a "What's your km now?" prompt every 14 days. Reminders are rescheduled whenever a car, a km entry or a mark-done changes.
- Per-car history: newest first, filterable by type, records editable and deletable.
- Languages: **English and Turkish**, following the device language (fallback English). Dates and numbers are formatted per language.
- **Not in scope:** accounts, cloud sync or backup, e-Devlet or any external data source, cost tracking.
- Screens: Car list, Car detail, Add/Edit car, History, Km update sheet, Settings.
- Phases, each working on both platforms before the next starts: (1) cars CRUD + persistence, (2) due-date calculations, (3) mark done, (4) history view, (5) km updates + oil estimate, (6) reminders, (7) polish & publish.
- Naming: always write **"vehicle inspection"**, never "muayene". "MTV" and "kasko" stay as they are. Code and docs are in English; Turkish appears only in TR string resources.
- Items marked *Proposal* in the spec and its **Open questions** are **not decided**. Ask before building on them.

## 2. Designs are the single source of truth for UI

All UI comes from the local design system in [`design/system/`](design/system/). Open the files in a browser (`open design/system/index.html`).

| File | Contains |
|---|---|
| [`design/system/index.html`](design/system/index.html) | Tokens (typography, color, status rules, spacing, shape, elevation, icons, date/number formats) and every component: buttons, chips, fields, status chip, plate tag, car card, item rows, oil/km cards, history item, sheets, dialogs, app bars, banners, snackbar, notifications |
| [`design/system/tokens.css`](design/system/tokens.css), [`components.css`](design/system/components.css) | The exact values behind the tokens and components |
| [`design/system/screens.html`](design/system/screens.html) | Every screen in every state (gallery defined in `screens.js`) |
| [`design/system/screen.html`](design/system/screen.html) + `prototype.js` | Interactive prototype for flows and behaviour |
| `design/explorations/directions-v1.html` | History only. Direction **A "Calm Utility"** was chosen. Do not build from B or C |

Rules:
- **Never make up UI.** Colours, typography, spacing, shapes, icons, copy, states and layouts all come from the designs.
- Feature code **never** uses raw Material 3 or Foundation components directly. It uses only `:core:designsystem` components, and each of those reproduces an entry in `design/system/index.html`.
- Material 3 is used only as the implementation base *inside* a designsystem component (see `kmp-compose-components`), styled to match the design tokens.
- **If something is missing or ambiguous** in the designs (a screen, state, component, icon, string or interaction): **stop, flag it, and ask us how to proceed.** Don't fill the gap with a guess or an M3 default.

## 3. Where things live

Target layout (from `kmp-module-structure`). Android + iOS only, **no desktop target**:

```
:androidApp                      thin Android shell (Activity, manifest)
iosApp/                          Xcode project, iOS entry point
:composeApp                      KMP library: App(), nav graph, Koin wiring (wires everything)
:build-logic                     Gradle convention plugins (kmp.library, cmp.library, cmp.feature, room, …)
:core:domain                     shared models, repository interfaces, Result/DataError
:core:data                       shared data utilities, DataStore
:core:database                   Room DB used by several features (entities, DAOs, migrations)
:core:presentation               UiText, ObserveAsEvents, shared UI logic
:core:designsystem               theme, tokens, AppIcons, all reusable components
:feature:<name>:domain           feature models, repo interfaces, pure rules
:feature:<name>:data             repo implementations, mappers
:feature:<name>:presentation     ViewModel, State/Action/Event, Root/Screen composables
```

Features (one per screen): `carlist`, `cardetail` (includes the mark-done sheet), `caredit`, `history`, `kmupdate`, `settings`.

- Dependencies: `presentation → domain ← data`. `domain` depends only on `core:domain`. Features **never** depend on each other. Code moves to `core` only when 2+ features need it.
- Where to put things:
  - Due-date, status and oil-estimate rules are pure functions of car data plus today's date, in `domain`.
  - The `ReminderScheduler` interface goes in domain. Its Android and iOS implementations go in `androidMain`/`iosMain`.
  - Strings live in `composeResources/values` and `values-tr`. Icons go in the `AppIcons` object in `:core:designsystem`.
  - Tests go in `commonTest` of the module under test.
- All versions are in `gradle/libs.versions.toml`. Never hardcode a version in a build file.
- Packages follow the module path: `:feature:carlist:presentation` → `com.hasancbngl.carreminderapp.feature.carlist.presentation`. Each module's `Res` class is `<module package>.generated.resources`.
- Apply a convention plugin per module and never configure KMP/Android by hand:

  | Module | Plugins |
  |---|---|
  | `core:domain`, `core:data`, feature `domain` and `data` | `convention.kmp.library` |
  | `core:database` | `convention.kmp.library` + `convention.room` |
  | `core:presentation`, `core:designsystem` | `convention.cmp.library` |
  | feature `presentation` | `convention.cmp.feature` |
  | `:composeApp` | `convention.cmp.application` |
  | `:androidApp` | `convention.android.application.compose` |
- Project-wide utilities already exist. Reuse them, don't redefine them:
  - `core.domain.util`: `Result`, `EmptyResult`, `map`/`onSuccess`/`onFailure`/`asEmptyResult`, `Error`, `DataError.Local`
  - `core.presentation.util`: `UiText`, `ObserveAsEvents`, `DataError.toUiText()`
- Wiring: register every new Koin module in `composeApp/…/app/di/InitKoin.kt`. Add nav graphs in `composeApp/…/app/navigation/AppNavHost.kt`, which currently has a blank placeholder start route.

## 4. Skill map

Project skills live in [`.claude/skills/`](.claude/skills/). They hold our conventions and best practices. **Invoke the matching skill before writing the code**, and combine skills when a task touches several areas.

| When you… | Invoke |
|---|---|
| add or change a module, Gradle config, convention plugin, version catalog, or ask "where does X go" | `kmp-module-structure` |
| create a screen: ViewModel, State/Action/Event, Root/Screen split, UiText, SavedStateHandle | `kmp-presentation-mvi` |
| structure a screen: state ownership, recomposition, side effects, lazy lists, TextField state | `kmp-compose-architecture` |
| write any non-screen composable or a `:core:designsystem` component, preview, icon or string | `kmp-compose-components` |
| write a repository, data source, Room entity/DAO/migration, mapper or DataStore | `kmp-data-layer` |
| define Result/DataError, typed or validation errors, or map errors | `kmp-error-handling` |
| add Koin modules, inject dependencies, start Koin on Android/iOS | `kmp-di-koin` |
| add routes, nav graphs or cross-feature navigation | `kmp-navigation` |
| write or review tests for any logic or ViewModel | `kmp-unit-testing` |

A typical new screen uses `kmp-presentation-mvi` + `kmp-compose-architecture` + `kmp-compose-components` + `kmp-navigation` + `kmp-di-koin` + `kmp-unit-testing`.
The skills sometimes mention other skills that are **not** in this repo: `kmp-integration-testing`, `kmp-ui-testing`, `kmp-kover-setup`, `android-background`, `figma-to-android-vector`, `kotlin-mutation-testing`. Don't guess what those contain. Ask.

## 5. Tech stack

| Concern | Choice |
|---|---|
| Language / platform | Kotlin Multiplatform; targets Android + iOS (`iosArm64`, `iosSimulatorArm64`; no `iosX64`, Compose Multiplatform 1.13 no longer publishes it) |
| UI | Compose Multiplatform, Material 3 as the base of designsystem components |
| Build | Gradle 9, `com.android.kotlin.multiplatform.library`, convention plugins in `:build-logic`, version catalog, Android core library desugaring |
| Presentation | MVI; JetBrains `lifecycle-viewmodel`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-savedstate`, `savedstate` (never the Android-only `androidx.lifecycle:*-compose` in `commonMain`) |
| Navigation | `org.jetbrains.androidx.navigation:navigation-compose`, type-safe `@Serializable` routes |
| DI | Koin: `koin-bom`, `koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-android` |
| Database | Room KMP + `sqlite-bundled` + KSP (DAOs are `suspend` or return `Flow`) |
| Settings | DataStore Preferences (`datastore-preferences-core`), e.g. language override and notification time |
| Dates / time | `kotlinx-datetime`; inject `kotlin.time.Clock`, never read the real clock in logic |
| Async | `kotlinx-coroutines` + Flow, injected dispatchers |
| Serialization | `kotlinx-serialization-json` |
| Strings | Compose Multiplatform resources, English + Turkish |
| Logging | Kermit |
| Notifications & permission | **Platform APIs only**, behind a shared `ReminderScheduler` + permission expect/actual. Android: AlarmManager exact alarms, reschedule after reboot, `POST_NOTIFICATIONS` (13+). iOS: `UNUserNotificationCenter`, rebuilt on every data change, max 64 pending so the nearest are scheduled first |
| Testing | `kotlin.test`, AssertK, Turbine, `kotlinx-coroutines-test` (`UnconfinedTestDispatcher`), fakes instead of mocks, all in `commonTest` |

**Not used. Ask before adding:** Ktor, Coil, BuildKonfig, Moko Permissions, WorkManager, Firebase/Google Services, any notification library, the desktop target, and **any library not in the table above**.

## 6. Definition of done

A unit of work is done only when **all** of these pass, shown by an actual run (not assumed):

1. **Android builds clean:** `./gradlew :androidApp:assembleDebug`
2. **iOS builds clean:** `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -destination 'generic/platform=iOS Simulator' build`
3. **Local unit tests pass on both platforms:** `./gradlew allTests` (Android host + iOS simulator)

New logic comes with unit tests written per `kmp-unit-testing`. The due-date and estimate rules must be fully covered.

## 7. Working rules

- **Commit automatically.** As soon as a unit of work meets the definition of done, commit it without asking. Keep each commit small and focused on one unit, with a short imperative message (e.g. `Add due-date rules for vehicle inspection`). Never commit failing builds or tests, never push, and never rewrite history unless asked.
- **Never assume what we are building.** If product behaviour, UI, scope, data or a library choice isn't settled by the spec, the designs or this file, ask first.
- **Report every assumption.** If you had to make one (even a small technical default), say so. End your response with a separate section:

  ```
  ## Assumptions
  - <what I assumed> — <why> — <what changes if you disagree>
  ```

  This gives us the chance to challenge it or step in. Don't hide assumptions in the middle of other text.
- **Flag gaps.** Missing designs, contradictions between the spec, designs and skills, or a missing skill: name the gap and ask how to proceed.
