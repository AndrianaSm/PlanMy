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

Open [`iosApp/iosApp.xcodeproj`](./iosApp) in Xcode, pick a simulator or your iPhone as the run destination and press Run.

On a **real iPhone**:

1. In *Signing & Capabilities*, select your Apple ID as the team (a free account works; the app then expires after 7 days, press Run again to reinstall).
2. Turn on *Settings → Privacy & Security → Developer Mode* on the phone, and trust the developer under *Settings → General → VPN & Device Management*.
3. Keep the iPhone and the Mac on the same Wi-Fi, and allow PlanMy to access the local network when asked.

### Backend URL

The base URL is `apiBaseUrl` in each platform's `PlatformConfig`:

| Platform | URL | Why |
| --- | --- | --- |
| Android (`PlatformConfig.android.kt`) | `http://127.0.0.1:3333` | forwarded to the Mac by `adb reverse`; without it use `http://10.0.2.2:3333` |
| iOS (`PlatformConfig.ios.kt`) | `http://<Mac's Wi-Fi IP>:3333` | a real iPhone can't reach `127.0.0.1` on the Mac; the simulator works with this address too |

The Mac's IP changes with the network; check it with `ipconfig getifaddr en0` and replace `YOUR_MAC_IP` in `PlatformConfig.ios.kt` (locally only, don't commit your IP). The backend must listen on all interfaces (`HOST=0.0.0.0` in its `.env`). Plain `http` to the local network is allowed by `NSAllowsLocalNetworking` in `iosApp/iosApp/Info.plist`.

## Tests

```bash
./gradlew :shared:testAndroidHostTest      # Android host (JVM)
./gradlew :shared:iosSimulatorArm64Test    # iOS simulator
```

The tests cover the API contract (DTO decoding against responses copied from the backend), the API client, the domain use cases (including booking prices), the booking view model, provider photos, the local chat and loading states.

## MVP scope

The app only includes what the backend supports today:

- Sign up, log in, log out, profile
- Create, edit and delete events
- Browse and filter providers, view provider details
- Book a provider for an event (with a confirmation step; no payments). Per-guest prices are multiplied by the event's guest count.
- View conversations

Two parts are **placeholders** until the backend supports them:

- **Provider photos**: the backend has no real images yet, so `ProviderImages` shows a free Unsplash photo per category (a different one per provider).
- **Chat**: the backend has no message routes, so `LocalMessageRepository` keeps messages in memory on the phone and answers with an automatic reply. Replace it with a backend repository once the routes exist; nothing else has to change.

## Debugging

In debug builds, every API call is logged under the tag `PlanMyApi`. Passwords and tokens are redacted from these logs.
