# RateRadar KZ

RateRadar compares the real buy and sell rates of exchange offices in Kazakhstan.
Pick a city and a currency, and the app shows which office pays the most for your currency,
which one sells it for the least, or which one is the nearest. Save offices to favorites and
add a personal note to each of them.

Final project for **Android Development (KBTU, Fall 2026)** by Alisher Mutaliyev.

**APK:** [GitHub Release v2.0](https://github.com/xlmtvv/rateradar-kz/releases/tag/v2.0) ·
**Demo video:** [2-minute demo](https://github.com/xlmtvv/rateradar-kz/releases/download/v2.0/rateradar-demo.mp4)

| Offices | Details | Favorites | Profile (dark) |
|---|---|---|---|
| <img src="screenshots/offices.png" width="200"> | <img src="screenshots/details.png" width="200"> | <img src="screenshots/favorites.png" width="200"> | <img src="screenshots/profile_dark.png" width="200"> |

| Sign in | Offices, Nearest (dark) | Calculator |
|---|---|---|
| <img src="screenshots/auth.png" width="200"> | <img src="screenshots/offices_dark.png" width="200"> | <img src="screenshots/calculator.png" width="200"> |

## Features

- **Real rates** of more than 200 exchange offices in Almaty, Astana, Shymkent and Pavlodar for USD, EUR, RUB, CNY, GBP and KGS.
- **Sorting** by the best buy rate, the best sell rate, or by distance (**Nearest** uses the location permission).
- **Search** by office name or address, a city menu and currency chips.
- **Offline mode:** offices are cached in Room. Without internet the app shows the saved rates and offers Retry.
- **Favorites with notes** in Cloud Firestore: add, read, edit the note, delete with Undo.
- **Office details:** working hours, all rates in one table, Call and Open in Maps buttons.
- **Calculator** on the details screen: type an amount and see what buying or selling it costs at this office.
- **Account:** sign up, sign in and sign out with Firebase Authentication. The session survives a restart.
- **Settings** saved with DataStore: city, currency, sort order and theme (System / Light / Dark).
- **Push notifications** through Firebase Cloud Messaging: a message sent from the Firebase console (Messaging → New campaign → Topic `rates`) reaches every installed app.
- English, Russian and Kazakh interface, light and dark theme, portrait and landscape.

## How the data gets into the app

```mermaid
flowchart LR
    K[kurs.kz] -->|every 10 minutes| B[Backend<br/>backend/server.py]
    B -->|HTTPS, Retrofit + Gson| R[(Room cache)]
    R -->|Flow| U[Offices screen]
    U -->|favorites| F[(Cloud Firestore<br/>users/uid/favorites)]
```

The app does not read kurs.kz itself. Our backend downloads the rates from kurs.kz every 10 minutes
and gives them to the app as one JSON answer. The app reads it with Retrofit, saves it in Room and always
shows the data from Room (offline-first, with Room as the single source of truth).
Pull to refresh or the refresh button asks the backend again.

## Backend

A small Python service in [`backend/`](backend/). It uses only the standard library.

- [`update_offices.py`](backend/update_offices.py) downloads the exchange offices of four cities from kurs.kz
  and keeps the six currencies the app needs.
- [`server.py`](backend/server.py) repeats this every 10 minutes and keeps the last good result in memory and in a cache file.
  If kurs.kz is down, it keeps serving the previous rates. After a restart it serves the cached rates at once.

| Request | Answer |
|---|---|
| `GET /api/v1/offices` | all offices with their buy and sell rates |
| `GET /health` | `{"status": "ok", "generated_at": "...", "offices": 251}` |

It runs on a Linux server as the systemd service `rateradar`, behind nginx with a Let's Encrypt certificate:
<https://rateradar-213-155-21-106.sslip.io/api/v1/offices> ([health](https://rateradar-213-155-21-106.sslip.io/health)).
[sslip.io](https://sslip.io) turns the server's IP address into a domain name, so HTTPS works without buying a domain.
Android blocks plain HTTP by default, so HTTPS is required.

- **Run on your computer:** `python3 backend/server.py` (Python 3.10 or newer), then open <http://127.0.0.1:4200/api/v1/offices>.
- **Deploy a change:** `sh backend/deploy/deploy.sh`. It copies `backend/` to the server and restarts the service.
- **One-time server setup:** [`rateradar.service`](backend/deploy/rateradar.service) (systemd) and
  [`nginx-rateradar.conf`](backend/deploy/nginx-rateradar.conf) (nginx). The certificate comes from
  `certbot certonly --webroot -w /var/www/html -d rateradar-213-155-21-106.sslip.io`, and certbot renews it.

## Architecture

The app uses Clean Architecture with MVVM and unidirectional data flow. Dependencies point inwards:
`presentation → domain ← data`. The `domain` package is pure Kotlin: it has no Android, Room, Retrofit or Firebase imports.

```mermaid
flowchart TB
    subgraph presentation
        S[Screen composables] -->|events| VM[ViewModels]
        VM -->|StateFlow&lt;UiState&gt;| S
    end
    subgraph domain
        UC[Use cases]
        RI[Repository interfaces]
        M[Models]
    end
    subgraph data
        IMPL[Repository implementations]
        API[Retrofit API + DTOs]
        DB[Room: entity, DAO, database]
        DS[DataStore]
        FB[Firebase Auth / Firestore]
        LOC[Fused location]
    end
    VM --> UC
    VM --> RI
    UC --> RI
    IMPL -.implements.-> RI
    IMPL --> API & DB & DS & FB & LOC
    DI[di: Koin modules] -.creates.-> VM & UC & IMPL
```

```text
app/src/main/java/kz/edu/kbtu/rateradar/
├── MainActivity.kt              single Activity: setContent { RateRadarRoot() }
├── RateRadarApplication.kt      starts Koin, creates the notification channel
├── di/                          DataModule, DomainModule, PresentationModule (Koin)
├── domain/                      pure Kotlin
│   ├── model/                   Office, CurrencyRate, Favorite, OfficeFilter, AppSettings, AuthResult, ...
│   ├── repository/              OfficeRepository, FavoriteRepository, AuthRepository,
│   │                            SettingsRepository, LocationRepository (interfaces)
│   └── usecase/                 GetOfficesUseCase, ToggleFavoriteUseCase, UpdateFavoriteNoteUseCase
├── data/
│   ├── remote/                  RateRadarApi (Retrofit), OfficesResponseDto
│   ├── local/                   OfficeEntity, OfficeDao, RateRadarDatabase, RatesConverter, SettingsDataStore
│   ├── mapper/                  OfficeMapper (DTO → entity → domain), FavoriteMapper (Firestore ↔ domain)
│   └── repository/              *RepositoryImpl for all five interfaces
└── presentation/
    ├── RateRadarRoot.kt, MainViewModel.kt, MainUiState.kt
    ├── navigation/              Routes, TopLevelDestination, AppNavHost
    ├── auth/  offices/  details/  favorites/  profile/
    │                            each: <Name>Route (gets the ViewModel), <Name>Screen (stateless UI),
    │                            <Name>ViewModel, <Name>UiState
    ├── components/              OfficeCard, RatesTable, NoteDialog, StateViews, ...
    ├── notifications/           PushService (FirebaseMessagingService), Notifications
    ├── common/                  ScreenStatus, formatters, labels, preview data
    └── theme/                   Color, Type, Dimens (spacing scale), Theme
```

## Setup

1. Open the project in Android Studio and let Gradle sync. Gradle needs JDK 17 or 21 (the JDK bundled with Android Studio works).
2. **Firebase.** The course project's `app/google-services.json` is included, so the app works as is.
   To use your own Firebase project instead:
   1. Create a project in the [Firebase console](https://console.firebase.google.com) and add an Android app
      with the package `kz.edu.kbtu.rateradar`.
   2. Download `google-services.json` into `app/`.
   3. Authentication → Sign-in method → enable **Email/Password**.
   4. Create a **Cloud Firestore** database and publish the rules from [`firestore.rules`](firestore.rules).
      With these rules each user can read and write only `users/{their uid}/…`.
3. **API key:** not needed, because the offices API is public.
4. Run the `app` configuration on an emulator or a phone with Android 8.0 or newer.
   For **Nearest** on the emulator, set a location in Almaty under *Extended controls → Location*.
5. The backend already runs on the server. To run or deploy it yourself, see [Backend](#backend).

```bash
./gradlew assembleDebug          # APK in app/build/outputs/apk/debug/
./gradlew testDebugUnitTest      # unit tests
./gradlew lintDebug              # Android Lint
```

## Libraries

| Purpose | Library |
|---|---|
| UI | Jetpack Compose (BOM 2025.06.01), Material 3, Material Icons Extended |
| Navigation | Navigation Compose 2.9.0 |
| State | Lifecycle ViewModel / runtime-compose 2.9.1, Kotlin Coroutines + Flow 1.10.2 |
| Dependency injection | Koin 4.0.4 (`koin-android`, `koin-androidx-compose`) |
| Network | Retrofit 2.11.0 with the Gson converter |
| Local data | Room 2.7.2 (KSP), DataStore Preferences 1.1.7 |
| Firebase (BoM 34.3.0) | Authentication, Cloud Firestore, Cloud Messaging |
| Location | Google Play services Location 21.3.0 (FusedLocationProviderClient) |
| Tests | JUnit 4, kotlinx-coroutines-test |

## Requirements → where they are implemented

Paths are relative to `app/src/main/java/kz/edu/kbtu/rateradar/`.

| ID | Requirement | Where |
|---|---|---|
| AR-1 | `presentation/`, `domain/`, `data/`, `di/` packages | see the package tree above |
| AR-2 | `domain/` has no Android, Room, Retrofit or Firebase imports | `domain/**` |
| AR-3 | Repository interfaces in domain, implementations in data | `domain/repository/OfficeRepository.kt` ↔ `data/repository/OfficeRepositoryImpl.kt` |
| AR-5 | One ViewModel per screen, one read-only `StateFlow<UiState>` | `presentation/offices/OfficesViewModel.kt` (`val uiState`) and the other `*ViewModel.kt` files |
| AR-6 | UDF: screens get state and send events up | `presentation/offices/OfficesRoute.kt` → `OfficesScreen.kt`; same Route/Screen split in every feature |
| AR-7 | Everything comes from Koin | `di/DataModule.kt`, `di/DomainModule.kt`, `di/PresentationModule.kt`, `RateRadarApplication.kt` |
| AR-9 | Single Activity that hosts only the NavHost | `MainActivity.kt`, `presentation/RateRadarRoot.kt` |
| FN-1 | Main flow works from a fresh install | [Release APK](https://github.com/xlmtvv/rateradar-kz/releases/tag/v2.0) |
| FN-2 | Full CRUD on favorites (create, read, update the note, delete) | `data/repository/FavoriteRepositoryImpl.kt`, `presentation/favorites/FavoritesViewModel.kt` |
| FN-3 | 5 screens with Navigation Compose, details route takes `officeId` | `presentation/navigation/AppNavHost.kt`, `Routes.kt` |
| FN-4 | Retrofit + Gson | `data/remote/RateRadarApi.kt`, `data/remote/OfficesResponseDto.kt` |
| FN-5 | Loading, Empty, Error + Retry on every data screen | `presentation/components/StateViews.kt`, `common/ScreenStatus.kt` |
| FN-6 | Room entity, DAO with `Flow`, database | `data/local/OfficeEntity.kt`, `OfficeDao.kt`, `RateRadarDatabase.kt` |
| FN-7 | DataStore saves city, currency, sort order, theme | `data/repository/SettingsRepositoryImpl.kt` |
| FN-9 | State survives rotation | ViewModels; `rememberSaveable` in `offices/OfficesRoute.kt`, `favorites/FavoritesScreen.kt`, `auth/AuthScreen.kt`, `details/ExchangeCalculator.kt` |
| FN-10 | `viewModelScope`, `Dispatchers.IO` for I/O, no `GlobalScope`/`runBlocking` | `presentation/*/*ViewModel.kt`, `data/repository/OfficeRepositoryImpl.kt` |
| FN-11 | `stateIn` + `catch` | `presentation/offices/OfficesViewModel.kt`, `favorites/FavoritesViewModel.kt` |
| FN-12 | Location permission: Deny shows an explanation, Allow sorts by distance | `presentation/offices/OfficesRoute.kt`, `components/LocationRationaleCard.kt`, `data/repository/LocationRepositoryImpl.kt` |
| FN-13 | Firebase Auth sign up / in / out, session kept after restart | `data/repository/AuthRepositoryImpl.kt`, `presentation/auth/AuthViewModel.kt`, `presentation/MainViewModel.kt` |
| FN-14 | Firestore at `users/{uid}/favorites`, owner-only rules | `data/repository/FavoriteRepositoryImpl.kt`, [`firestore.rules`](firestore.rules) |
| UI-1 | Compose only | `presentation/**` |
| UI-2 | `LazyColumn`/`LazyRow` with stable keys, `Scaffold` + `TopAppBar` | `presentation/offices/OfficesScreen.kt`, `offices/OfficesFilters.kt`, `favorites/FavoritesScreen.kt` |
| UI-3 | Own Material 3 color scheme, `MaterialTheme.typography` | `presentation/theme/Color.kt`, `Theme.kt`, `Type.kt` |
| UI-10 | State hoisting: stateless screens, local UI state only in `remember` | every `*Screen.kt`; for example `components/NoteDialog.kt` |
| CQ-1 | Data classes, sealed UI state and results, `val` | `presentation/details/OfficeDetailsUiState.kt`, `domain/model/AuthResult.kt` |
| CQ-2 | No `!!` | whole project |
| DD-1…7 | Commits, README, diagram, screenshots, video, APK, this table | this repository |

Should and Nice items:

- AR-4 use cases: `domain/usecase/`.
- AR-8 mappers: `data/mapper/`.
- AR-10 Service: `PushService` in `AndroidManifest.xml`.
- FN-8 Room cache shown offline: `OfficeRepositoryImpl.refreshOffices`.
- UI-4 spacing scale and shared components: `theme/Dimens.kt`, `components/`.
- UI-5 dark theme and UI-6 landscape: checked on the emulator.
- UI-7 `contentDescription` on action icons, 48 dp targets.
- UI-8 validation under the fields, Snackbars with Undo.
- UI-9 `AnimatedVisibility`, `Crossfade`, `animateItem`.
- CQ-4: `lintDebug` reports 0 errors.

Edge cases checked on the emulator:

- Rotation on every screen, also with the note dialog open.
- Android closes the app in the background: the search text comes back and the list is filtered again (`OfficesRoute.kt`).
- A quick double tap on Back or on an office opens or closes only one screen (`navigation/AppNavHost.kt`).
- Landscape with the keyboard open: `adjustResize` in `AndroidManifest.xml`, `imePadding` on the details screen.
- System font size 200%: rates in the table stay on one line (`components/RatesTable.kt`).
- No internet and location permission denied. If the location is turned off on the phone, Allow opens the location settings, and after coming back the list is sorted by distance (`OfficesRoute.kt`).
- Notification permission denied: the button changes to Open settings, and the row is checked again after coming back (`profile/ProfileRoute.kt`).
- A broken JSON answer from the server shows the error state instead of crashing (`OfficeRepositoryImpl.refreshOffices`).

Unit tests (27) live in `app/src/test/`. They cover the use cases (`GetOfficesUseCaseTest`, `FavoriteUseCasesTest`), the calculator math (`CurrencyRateTest`) and three ViewModels with fake repositories.

## Trace one tap through all layers

What happens when you tap the heart on an office card in the Offices list:

1. **UI.** `components/OfficeCard.kt` calls `onFavoriteClick()`. `OfficesScreen` passes the office up, and `OfficesRoute` forwards it to `viewModel::onFavoriteClick`. The composable does not touch any data source.
2. **ViewModel.** `OfficesViewModel.onFavoriteClick(office)` checks `office.id in uiState.value.favoriteIds` and, in `viewModelScope.launch`, calls `ToggleFavoriteUseCase`.
3. **Domain.** `ToggleFavoriteUseCase` decides between `removeFavorite(id)` and `addFavorite(Favorite(...))` on the `FavoriteRepository` interface.
4. **Data.** `FavoriteRepositoryImpl` writes the document `users/{uid}/favorites/{officeId}` to Firestore (`FavoriteMapper.toDocument()`). Errors become `Result.failure`, and the ViewModel shows a Snackbar for them.
5. **Back up.** Firestore's `snapshots()` Flow in `observeFavorites()` emits the new list. `OfficesViewModel` combines it with the offices into a new `OfficesUiState`. `stateIn` publishes the state, `collectAsStateWithLifecycle` recomposes the card, and the heart becomes filled.

AI assistance is described in [AI_USAGE.md](AI_USAGE.md). Earlier coursework: [SIS1 description](docs/SIS1_Project_Description.md),
[SIS2 Kotlin tasks](sis2/README.md), [SIS3 sketches](design/README.md).
