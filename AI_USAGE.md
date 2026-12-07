# AI usage - SIS3 to SIS7 and the final project

## Tools and tasks

- **Claude Code:** assistance with the Kotlin/Compose implementation, including code drafts, sample data, reusable components, navigation, theme setup, and the preparation and labeling of design sketches.
- **ChatGPT / Codex:** checking the assignment requirements, reviewing the project, and explaining Kotlin syntax, Compose state, navigation, and Android lifecycle concepts during preparation for the defense.

## Three useful prompts

The following are verbatim excerpts from my actual follow-up requests for review and explanation. They are not reconstructed Claude Code prompts.

1. > Помоги мне с моим проектом по андроиду, не делай за меня, будь моим преподавателем

2. > мне нужно прям полное понимание чтоб я все абсолютно мог понять как что работает

3. > давай лучше реверс инженернем все или как сказать, ну то есть как будто правильнее будет если я щас с тобой попробую воссоздать такой же проект с нуля да ты мне объяснишь простыми словами какие команды вводить там что еще делать и т д какие файлы папки создавать какой код туда вписывать и я буду вписывать и как раз будем идти и по пути все разбирать пояснять типо вот это то се, как будто такой подход намного разумнее

## An issue found and corrected

During AI-assisted review, the accessibility description of the details image was found to be inaccurate: it said "Photo", but `exchange_placeholder.xml` is a vector illustration. The description in `strings.xml` was changed to "Illustration of the %1$s exchange office" so that it matches the resource actually displayed. This correction was made with AI assistance.

## My contribution

- I supplied the RateRadar KZ app idea from SIS1 and requested a simple implementation within the assignment scope.
- I used follow-up questions and a separate practice project to study the implementation, and requested explanations of the data flow and UI behavior.
- AI-assisted coding and review were part of the workflow. The SIS3 version used local demo data and Compose state without a database, a live currency API or a ViewModel.

## SIS4: MVVM refactor

Codex assisted with the architecture plan, Kotlin refactoring, coroutine tests and emulator checks. The refactor kept the existing three screens and theme, added Repository loading/error simulation, and moved important state to a shared ViewModel. The architecture plan and diagram were committed before the implementation.

A request for this work was:

> строго по заданию прям строго что просят то сделай ничего лишнего

### Logic in the wrong layer

The AI-assisted SIS3 version filtered offices in `ExchangeOfficeListScreen`, filtered favorites in `FavoritesScreen`, and looked up a details record in `OfficeDetailsScreen`. For MVVM, these data operations belonged outside the composables. They were moved to `RateRadarViewModel.updatedState`, which prepares `offices`, `favoriteOffices` and `selectedOffice`. Screens now receive a `RateRadarUiState` and event callbacks; Routes collect the StateFlow and forward actions.

The review also checked that the ViewModel was created above the NavHost, so all destinations use the same Activity-scoped instance. Rotation logs and emulator checks are recorded in the README. Code, tests and these documentation updates received AI assistance.

## Practice 8: REST API

Codex assisted with connecting the existing Office Details screen to Frankfurter using Retrofit, Gson and coroutines. The endpoint was checked in a browser first. A real USD/KZT reference rate replaces the hardcoded Buy/Sell blocks on Details; other office demo data remains unchanged. The work includes separate connection and HTTP error handling, unit tests, and an explanation of the changes for study.

Verification included ten ViewModel unit tests, a debug build/install, Android Lint, and an emulator check of real data, a fresh launch in airplane mode, and Retry after reconnecting. The emulator network settings were restored after the check.

## SIS5 Part 1: app skeleton

Codex helped move the existing files into `data/remote`, `data/repository`, `domain/model` and `presentation`, and added the `domain/repository/ExchangeRateRepository` interface, `ExchangeRateDto` and a sealed `UiState` with Loading, Success and Error. The new repository has no implementation, as requested by the assignment. Existing Practice 8 loading is retained with a simple copy from DTO fields to the domain model. Imports, existing tests and the README structure were updated after the moves.

Verification after the moves: ten ViewModel tests, debug assembly, and a successful emulator launch with API loading.

## Localization: English, Russian and Kazakh

Codex assisted with adding `values-ru` and `values-kk` string resources, a supported-languages XML file and the manifest reference. Network and HTTP errors now store a string resource ID instead of a hardcoded English message; the UI resolves it in the current language. The All filter and component previews use string resources too. Existing tests and the README were updated. Office data and the API request were not translated.

Verification covered matching resource keys and format arguments, ten ViewModel tests, debug build/install, Android Lint, all three screens in each language, and offline errors while switching languages. The emulator's original language and network settings were restored after testing.

## Rate reminder practice

Codex assisted with the 10-second rate reminder on Office Details, including permissions, cancellation, translations, and the notification. After reviewing the defense checklist, the start and cancel buttons were separated and a rate request with loading, error, and Retry was connected to the timer. The tests cover repeated starts, cancellation, and recovery after a failed request.

## Final project

Claude Code assisted with the final version:

- reading the final requirements and planning which file covers each requirement;
- the backend script that turns the kurs.kz page into one JSON file, based on the scraper from my earlier iOS project Tiynex;
- the new layers: Room cache, DataStore settings, use cases, one ViewModel per screen, Koin modules, location and Firestore favorites with notes;
- a design specification (colors, type, components) checked against the official Material 3 documentation, and the Compose screens built from it;
- unit tests, the README and checks on a separate emulator;
- an edge-case pass on the emulator (rotation, the app closed in the background, double taps, landscape keyboard,
  large font), which found and fixed a crash in the note dialog after rotation and an empty screen after a double tap on Back;
- the amount calculator on the details screen, an idea taken from the converter in Tiynex.
- a final audit by ten independent AI reviewers (architecture, data, UI, Firebase, backend, docs and others).
  It found five real bugs, which were fixed and checked on the emulator: the Undo Snackbar never hid,
  broken JSON could crash the app, the sort order could switch back to Nearest, the notification button
  did nothing after a refusal, and the calculator accepted "1.2.3".

Firestore security rules were checked with the Firebase Local Emulator Suite: a user can read and write only `users/{own uid}/…`, other paths are denied.
The README section "Trace one tap through all layers" is a study guide for the defense.

