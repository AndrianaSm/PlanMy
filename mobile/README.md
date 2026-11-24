# PlanMy — Mobile

PlanMy is an event-planning app. Users create events (date, location, guests, budget), browse service providers, book them for an event and keep track of bookings and conversations.

The app is a **Kotlin Multiplatform** project with a shared **Compose Multiplatform** UI for Android and iOS. It talks to the AdonisJS backend in [`../backend/adonis/planmy-api`](../backend/adonis/planmy-api).

## Tech stack

| Area | Library |
| --- | --- |
| UI | Compose Multiplatform, Material 3 |
| Networking | Ktor client + kotlinx.serialization |
| Dependency injection | Koin |
| Images | Coil 3 |
| Dates | kotlinx-datetime |
| Tests | kotlin.test, ktor-client-mock, kotlinx-coroutines-test |

## Project structure

```
mobile/
├── androidApp/          Android entry point (MainActivity, launcher icon, theme)
├── iosApp/              iOS entry point (Xcode project, app icon)
└── shared/
    └── src/
        ├── commonMain/  Shared code and resources (almost everything lives here)
        ├── androidMain/ Android-specific actuals (HTTP engine, token storage, base URL)
        ├── iosMain/     iOS-specific actuals
        └── commonTest/  Shared tests
```

### Architecture

The shared code follows **Clean Architecture** with **MVI** in the presentation layer:

```
com.example.planmy/
├── core/mvi/       Small MVI helpers (setState, setEffect)
├── data/           Implementation details
│   ├── network/    PlanMyApi (Ktor), DTOs, mappers, error parsing, redacted logging
│   ├── local/      Token storage / session
│   └── repository/ Repository implementations (single source of truth, exposed as StateFlows)
├── domain/         Pure Kotlin, no framework code
│   ├── model/      Domain models and business rules
│   ├── repository/ Repository interfaces
│   ├── session/    PlanningSession (the event currently being planned)
│   └── usecase/    One use case per action
├── presentation/   One folder per feature
│   ├── common/     Theme, shared composables, formatting, UiText
│   ├── app/        Root navigation, splash screen
│   ├── auth/  plan/  explore/  provider/  events/  messages/  profile/
└── di/AppModule.kt Koin modules wiring all layers together
```

Dependencies point inwards: `presentation → domain ← data`. The presentation layer never imports `data`; only `di/AppModule.kt` knows about every layer.

Each feature folder contains:

- `XContract.kt` — `XState`, `XEvent` (user actions) and `XEffect` (one-off actions like navigation or messages)
- `XViewModel.kt` — exposes `state: StateFlow<XState>`, handles `onEvent(XEvent)` and emits effects
- `XScreen.kt` — the screen composable with a preview
- `composables/` — the screen's smaller composables, each with a `@Preview`

All user-facing text lives in `shared/src/commonMain/composeResources/values/strings.xml`.

## Getting started

### Requirements

- Android Studio (with the Kotlin Multiplatform plugin) and an Android emulator
- Xcode, for the iOS app (macOS only)
- Node.js, to run the backend

### 1. Start the backend

```bash
cd ../backend/adonis/planmy-api
npm install      # first time only
npm run dev
```

Wait for `Server address: http://localhost:3333`. The backend needs its own `.env` file; ask the backend team for the values and never commit it.

### 2. Run the Android app

Start the emulator first, then forward the backend port to it:

```bash
adb reverse tcp:3333 tcp:3333
```

You need to run this again every time the emulator restarts. Then run the `androidApp` configuration from Android Studio, or:

```bash
./gradlew :androidApp:installDebug
```

### 3. Run the iOS app

Open [`iosApp`](./iosApp) in Xcode and run it on a simulator. The simulator shares the Mac's network, so no port forwarding is needed.

### Backend URL

Both platforms use `http://127.0.0.1:3333`, set in `apiBaseUrl` (`shared/src/androidMain/.../PlatformConfig.android.kt` and `shared/src/iosMain/.../PlatformConfig.ios.kt`). On the Android emulator without `adb reverse`, use `http://10.0.2.2:3333` instead.

## Tests

```bash
./gradlew :shared:testAndroidHostTest      # Android host (JVM)
./gradlew :shared:iosSimulatorArm64Test    # iOS simulator
```

The tests cover the API contract (DTO decoding against real backend responses), the API client, the domain use cases and the booking view model.

## MVP scope

The app only includes what the backend supports today:

- Sign up, log in, log out, profile
- Create, edit and delete events
- Browse and filter providers, view provider details
- Book a provider for an event (with a confirmation step; no payments)
- View conversations

## Debugging

In debug builds, every API call is logged under the tag `PlanMyApi`. Passwords and tokens are redacted from these logs.
