# RateRadar KZ

An Android app for browsing demo exchange offices in Kazakhstan. SIS4 refactored the three screens to MVVM with StateFlow. Practice 8 connects Office Details to the Frankfurter REST API for a real USD/KZT reference rate. The office catalog contains demo buy/sell prices. SIS7 saves each user’s favorite offices in Cloud Firestore.

## SIS7 · Firebase

Sign in with email and password or create an account. A saved session opens the office list directly. Sign out from Profile.

Tap a heart to save an office. Open Favorites to pin or remove it. Each document at `users/{uid}/favorites/{officeId}` belongs to one signed-in user. Firestore sends live updates to all open lists. The deployed access rule is in [firestore.rules](firestore.rules).

Koin supplies Firebase to the repositories. `LoginViewModel` manages the session and `FavoritesViewModel` manages the live list. The FCM service uses the existing rate reminder channel. The device token is saved at `users/{uid}.fcmToken`. Analytics records `favorite_added` with the office city, `favorite_pinned` with the new flag and screen views.

## Screens

- **Exchange Offices:** twelve offices, search by name/city/address, city chips and favorite hearts.
- **Office Details:** image, address, working hours and a real USD/KZT reference rate with its date and source, with an add/remove favorite button.
- **Favorites:** saved offices, pinned offices first, or an empty message. Search and city selection on the main screen do not hide favorites here.

All three screens support loading, content, empty and error states. Every screen has four state previews, plus a dark content preview. The existing light/dark theme, spacing and reusable cards are kept.

## Languages

The interface supports English, Russian and Kazakh using standard Android string resources:

- `res/values/strings.xml`: English and the fallback for other languages.
- `res/values-ru/strings.xml`: Russian.
- `res/values-kk/strings.xml`: Kazakh (`kk` is the language code).

The keys are the same in all three files. Existing `stringResource(R.string...)` calls select the matching translation automatically. App branding, office names, cities, addresses and API values stay in their original form; the All filter label is translated separately from its internal value.

Error state stores a string resource ID and, for HTTP errors, the status code. `LoadErrorState` resolves and formats the message with `stringResource`, so changing the language also translates an existing error.

The app follows the device language. On Android 13 and newer, its language can also be selected in Settings → Apps → RateRadar KZ → Language. `res/xml/locales_config.xml` lists the supported languages, and `AndroidManifest.xml` references this file.

Verified on the Android 16 emulator: the system language picker lists all three languages; List, Details and Favorites display their translations in each language; an offline error also updates when the app language changes. Ten ViewModel tests, the debug build/install and Android Lint passed. All translation keys and format arguments match the English resources. The original emulator language and network settings were restored.

## Rate reminder

Open any office and tap **Remind me in 10 seconds** below the USD/KZT reference rate. On Android 13 and newer, Android asks for permission if needed. If you decline, the screen shows a message about notification settings. Tap again and choose **Allow** to start the timer.

While the timer runs, the start button is disabled and a separate **Cancel reminder** button is shown. A coroutine in the shared ViewModel waits with `delay(10_000)`, then requests the latest reference rate. You can press Home while waiting. If the request succeeds, the app displays the rate in one local notification. Tap it to return to the app. If the request fails, the details screen shows an error and **Retry**. Retry requests the rate immediately.

To check the assignment, start with a fresh install on an emulator running API 33 or newer. Deny permission, then tap again and allow it. Rotate the screen while the timer runs. For the double-tap check, wait until the start button is available again and tap it twice quickly. For the failure check, start the timer with an office already open, enable airplane mode and turn off Wi-Fi. Wait for the error, restore the connection, and tap **Retry**.

The timer survives screen rotation because it belongs to the shared ViewModel. Closing the app completely, or Android ending its process, clears the timer.

## Practice 8 - REST API

The endpoint was opened in a browser before implementation:

https://api.frankfurter.dev/v2/rates?base=USD&quotes=KZT

It returns a JSON list with `date`, `base`, `quote` and `rate`. `ExchangeRateDto` matches these JSON fields. `ExchangeRateRepositoryImpl` calls `ApiService.getRates()` and copies the fields into the app's `ExchangeRate` model. The Koin network module configures Retrofit with `https://api.frankfurter.dev/` and `GsonConverterFactory`. The endpoint is public.

`RateRadarViewModel.onRetry()` calls the rate repository inside `viewModelScope.launch` and puts the result in `uiState.exchangeRates`. Office Details reads the market reference rate from that state and displays it.

While loading, the existing loading indicator is shown. `IOException` produces a connection message; `HttpException` produces a different message with the HTTP status code. The existing Retry button makes another request.

To demonstrate the practice:

1. Run the normal debug build, open an office and show the reference rate and date.
2. On the emulator, enable airplane mode and make sure Wi-Fi is off too.
3. Force-stop and reopen the app. It should show the connection error instead of crashing.
4. Disable airplane mode, reconnect and tap Retry. Open an office to see the rate again.

Verified on the Android 16 / API 36 emulator: the real API rate appeared on Details, a fresh launch in airplane mode with Wi-Fi off showed the connection error without a crash, and Retry succeeded after restoring connectivity. The emulator's original network settings were restored.

Screenshots: [real API rate](screenshots/practice8/details_api.png), [airplane-mode error](screenshots/practice8/airplane_error.png).

## SIS5 Part 1 - app skeleton

- `data/remote`: the existing `ApiService` and `RetrofitClient`, plus `ExchangeRateDto` for the API response.
- `data/repository`: the existing local `ExchangeOfficeRepository` from SIS4.
- `domain/model`: the existing `ExchangeRate` and `ExchangeOffice` models, without Android or Retrofit dependencies.
- `domain/repository`: the new `ExchangeRateRepository` interface declares `suspend fun getItems(): List<ExchangeRate>`.
- `presentation`: ViewModel, screen state, screens, navigation, components, previews and theme. The new sealed `UiState` declares `Loading`, `Success(items)` and `Error(message)`.

This part asks for declarations only. `ExchangeRateRepository` has no implementation yet, and the new sealed `UiState` is a skeleton for the next part. The working SIS4/Practice 8 screens continue to use `RateRadarUiState` and the existing loading code. Only a simple DTO-to-model copy was added there to keep the API result separate from the domain model. No new libraries or screens were added.

After the moves, all ten ViewModel tests and the debug build passed. An Android 16 emulator launch also completed API loading and displayed the office list.

## Architecture - SIS4

![MVVM architecture](design/04_mvvm_architecture.png)

The [plan](design/SIS4_Architecture.md) was committed before the refactor. It lists the UiState fields, events and responsibilities.

- `ExchangeOfficeRepositoryImpl` owns the records and cities. `loadOffices()` uses `delay(1000)` and can simulate one failed request.
- `RateRadarViewModel` owns the search, city, favorite IDs, selected office and loading/error status. Practice 8 also loads the reference rate here. It filters and finds records and updates the private `MutableStateFlow` with `copy()`. Screens get a public read-only `StateFlow`.
- `koinViewModel()` retrieves the ViewModel above `NavHost`, so its owner is the Activity and all three destinations share it.
- `ExchangeOfficeListRoute`, `OfficeDetailsRoute` and `FavoritesRoute` collect state with `collectAsStateWithLifecycle()` and connect event callbacks.
- Screen functions take `RateRadarUiState` and lambdas. They do not receive a ViewModel, load records or filter the source list.

The handled events are `onSearchChange`, `onCitySelected`, `onFavoriteClick`, `onOfficeSelected` and `onRetry`. Important state stays in the ViewModel; `rememberScrollState` in Details only controls scrolling.

### Trace one click

A heart in `OfficeCard` calls `onFavoriteClick(office.id)`. The callback in `ExchangeOfficeListRoute` calls `RateRadarViewModel.onFavoriteClick`. The ViewModel toggles the ID and calls `updatedState`, which computes the favorite records and updates `RateRadarUiState` with `copy()`. The Route receives the new StateFlow value, and the list heart, details button and Favorites screen display the same selection.

Tapping a card also calls `onOfficeSelected(id)`, then `RateRadarNavGraph` navigates to `details/id`. `OfficeDetailsRoute` forwards the navigation argument to the ViewModel; the screen receives the resolved record. Back uses `popBackStack()`.

### Rotation proof

The following is actual Logcat output from the emulator, after entering `Baiterek`, choosing `Astana`, marking the office as a favorite and rotating to landscape:

```text
--------- beginning of main
D/RateRadarActivity( 7481): onCreate instance=140053151
D/RateRadarActivity( 7481): onStart instance=140053151
D/RateRadarActivity( 7481): onResume instance=140053151
D/RateRadarViewModel( 7481): init instance=96018520
D/RateRadarActivity( 7481): onPause instance=140053151
D/RateRadarActivity( 7481): onStop instance=140053151
D/RateRadarActivity( 7481): onDestroy instance=140053151
D/RateRadarActivity( 7481): onCreate instance=229300425
D/RateRadarActivity( 7481): onStart instance=229300425
D/RateRadarActivity( 7481): onResume instance=229300425
```

Android created a new Activity for the changed configuration, which is visible in the different instance numbers. The ViewModel was created once and was retained by the Activity's ViewModelStore during this change. The new screen collected its existing state, so the search text, selected city and favorite heart stayed the same. A fresh app process creates a new ViewModel; this refactor does not add permanent storage.

The details destination was rotated separately and kept the same office and favorite status. `MainActivity` logs all six lifecycle callbacks; `RateRadarViewModel` logs `init` and `onCleared`.

### State screenshots

| Main screen state | Screenshot |
|---|---|
| Loading | <img src="screenshots/sis4/loading.png" width="220"> |
| Content | <img src="screenshots/sis4/list_content.png" width="220"> |
| Empty | <img src="screenshots/sis4/list_empty.png" width="220"> |
| Error | <img src="screenshots/sis4/error.png" width="220"> |

| Other checks | Screenshot |
|---|---|
| Rotation keeps search, city and favorite | <img src="screenshots/sis4/rotated_list.png" width="440"> |
| Details | <img src="screenshots/sis4/details_content.png" width="220"> |
| Favorites | <img src="screenshots/sis4/favorites_content.png" width="220"> |
| List, dark | <img src="screenshots/sis4/list_content_dark.png" width="220"> |
| Details, dark | <img src="screenshots/sis4/details_dark.png" width="220"> |
| Favorites, dark | <img src="screenshots/sis4/favorites_dark.png" width="220"> |

## Build and run

Open this folder in Android Studio, let Gradle sync, select an emulator and run `app`.

The project compiles with Android SDK 36, targets API 36 and supports API 24+. Use the Android Studio bundled JDK or another compatible JDK; project bytecode targets Java 17.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

### SIS4: demonstrate the simulated repository error

Build and install a version with a simulated initial failure:

```bash
./gradlew installDebug -PsimulateLoadError=true
```

Open the app in a fresh process. The repository waits, then shows an error with a Retry button. The flag causes one failure per repository instance, so Retry waits again and succeeds. Query and city changes made before Retry are retained.

For the normal version:

```bash
./gradlew installDebug
```

The flag defaults to false. To repeat the failure demonstration, force-stop and reopen the error-enabled build. The flag is a build setting, not a new user-facing feature.

## Checks

Coroutine tests cover the delayed repository, content after loading, combined search/city filtering, empty results, shared favorites and details, invalid IDs, error recovery and preserving state across reloads. Practice 8 adds checks for rates returned by the API, connection failure with Retry, and a separate HTTP error message. Unit tests use a fake ApiService so they do not depend on the internet. The existing arithmetic test is also kept. SIS4 emulator checks are documented above.

## Project structure

```text
app/src/main/java/kz/edu/kbtu/rateradar/
├── MainActivity.kt
├── RateRadarApplication.kt
├── data/
│   ├── remote/
│   │   ├── ApiService.kt
│   │   └── ExchangeRateDto.kt
│   └── repository/
│       ├── ExchangeOfficeRepositoryImpl.kt
│       └── ExchangeRateRepositoryImpl.kt
├── di/
│   ├── AppModule.kt
│   └── NetworkModule.kt
├── domain/
│   ├── model/
│   │   ├── ExchangeOffice.kt
│   │   └── ExchangeRate.kt
│   └── repository/
│       ├── ExchangeOfficeRepository.kt
│       └── ExchangeRateRepository.kt
└── presentation/
    ├── UiState.kt
    ├── RateRadarUiState.kt
    ├── RateRadarViewModel.kt
    ├── navigation/
    ├── screens/
    ├── components/
    ├── preview/
    └── theme/
```

`design/` contains the SIS3 screen sketches and SIS4 architecture plan. `screenshots/` contains emulator captures. SIS1 idea and planned functionality are in [docs/SIS1_Project_Description.md](docs/SIS1_Project_Description.md); SIS2 Kotlin tasks are in [sis2/](sis2/README.md).

## Sketch to app

The original screen sketches remain in [design/](design/README.md). SIS3 changed the sketch's star into a heart, added an empty Karaganda filter and used an outlined remove-favorite button on Details. SIS4 adds a search field and loading/error content inside the same screen scaffolds. Favorites uses `EmptyState` with a centered Column rather than the Box shown in its original sketch.

AI assistance is documented in [AI_USAGE.md](AI_USAGE.md).
