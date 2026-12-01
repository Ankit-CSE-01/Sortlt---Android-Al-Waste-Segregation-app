# SortIt — AI Waste Segregation App (Android)

**SortIt** (`com.example.project`) is an AI-powered Android waste segregation assistant built with **Kotlin** and **Jetpack Compose**. Designed for Indian college campuses (configured for **Lovely Professional University (LPU), Phagwara**), it classifies waste items according to **India's Solid Waste Management (SWM) Rules 2016** 6-bin taxonomy, locates the nearest campus disposal bins via GPS, tracks Eco-Points and daily streaks, and supports offline on-device AI.

---

## Key Features

- **Instant AI Camera & Gallery Scan**: Capture waste items using **CameraX** with a custom animated HUD (`ScannerHudOverlay`) or pick an image from the gallery.
- **6-Bin Indian SWM 2016 Classification**:
  - **Wet / Organic Bin** (Green) — food leftovers, fruit peels, compostables
  - **Dry / Recyclable Bin** (Blue) — clean plastics, paper, cardboard, glass
  - **E-Waste Bin** (Amber) — batteries, cables, chargers, circuit boards
  - **Hazardous Waste Bin** (Red) — paints, chemicals, expired medicines, bulbs
  - **Sanitary Waste Bin** (Deep Pink) — diapers, sanitary pads, bandages, medical cotton
  - **Non-Recyclable Bin** (Charcoal/Black) — multi-layer chip packets, thermocol, soiled paper
- **Composite Waste Deconstruction**: Breaks multi-part items (e.g., coffee cup with lid & sleeve) into individual components with per-part bin instructions.
- **Plastic RIC (#1–#7) Detection**: Identifies Resin Identification Codes (`PET`, `HDPE`, `PVC`, `LDPE`, `PP`, `PS`, `OTHER`) and provides an interactive RIC reference sheet.
- **Hybrid Online + Offline AI**: Uses the **Gemini Developer API** online and **Google ML Kit Image Labeling** offline (when offline or when *Offline-Only AI* mode is enabled in Settings), with learned bin corrections stored locally.
- **GPS Campus Bin Locator**: Finds and sorts 12 LPU campus drop-off stations by real-time walking distance and time, with search, bin-type filtering, a stylized `Canvas` campus map, Google Maps directions handoff, and crowdsourced bin issue reporting.
- **Gamification & Campus Leaderboard**: Eco-Points, daily sorting streak notifications (**WorkManager**), LPU student sign-in/block selection, and block-level Eco-Challenge leaderboard synced with **Cloud Firestore**.
- **Bilingual Voice Guidance**: Spoken disposal instructions in **English** and **Hindi** via Android `TextToSpeech` (`VoiceGuidanceManager`).
- **Offline Campus Guide & Daily Eco Quiz**: Searchable offline waste guide and interactive quiz.

---

## Tech Stack & Libraries Used

| Category | Technologies & Versions (`gradle/libs.versions.toml`) |
| --- | --- |
| **Language & Build** | Kotlin `2.2.10`, Android Gradle Plugin `9.5.3`, KSP `2.3.6`, `compileSdk = 37`, `minSdk = 26`, `targetSdk = 37` |
| **UI Toolkit** | Jetpack Compose BOM `2026.02.01`, Material 3, Material Icons Extended, SplashScreen `1.0.1`, Coil `2.7.0` |
| **Navigation & DI** | Navigation Compose `2.8.8`, Hilt `2.60.1`, Hilt Navigation Compose `1.2.0` |
| **AI & Vision** | Google Generative AI SDK (`com.google.ai.client.generativeai:generativeai:0.9.0`), Google ML Kit Image Labeling `17.0.9` |
| **Camera** | CameraX `1.4.1` (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) |
| **Location & Background** | Google Play Services Location `21.3.0`, WorkManager `2.10.0`, Kotlin Coroutines `1.10.1` |
| **Local Persistence** | Room `2.8.5` (`room-runtime`, `room-ktx`, `room-compiler`), DataStore Preferences `1.1.2` |
| **Cloud & Telemetry** | Firebase BOM `33.7.0` (Firestore, Analytics, Crashlytics, App Check Play Integrity / Debug) |
| **Testing** | JUnit `4.13.2`, Coroutines Test, Mockito `5.10.0` / Mockito-Kotlin `5.2.1`, Compose UI Test (`ui-test-junit4`), Espresso `3.7.0` |

---

## APIs & Core Integrations

### 1. AI Classification APIs (`app/src/main/java/com/example/project/ai/` & `data/repository/ClassifierRepository.kt`)
- **Gemini Developer API (`GeminiWasteClassifier.kt`)**:
  - Uses `GenerativeModel` with a structured JSON response schema (`responseMimeType = "application/json"`, `temperature = 0.1f`) and a system instruction enforcing India's SWM 2016 6-bin rules, composite item `deconstructionParts`, and `ricCode` extraction.
  - Iterates through prioritized Flash model candidates (`gemini-3-flash-preview`, `gemini-3.8-flash`, `gemini-3.5-flash`, `gemini-3.1-flash-lite`, `gemini-3.5-flash-lite`) with automatic fallback on transient errors and immediate exit on `401`/`403` auth errors.
  - Reads `BuildConfig.GEMINI_API_KEY` injected at build time from `local.properties` (`gemini.api.key`) or the `GEMINI_API_KEY` environment variable.
- **On-Device ML Kit (`MlKitWasteClassifier.kt`)**:
  - Uses `ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)` and maps detected labels against `IndianWasteTaxonomy`, offline deconstruction rules, and `RicPlasticCode` inference.
  - `ClassifierRepository` routes to ML Kit automatically when offline or when `forceOfflineMode` is enabled, and applies any user-saved bin correction from `UserPreferencesRepository`.

### 2. Location Services (`location/CampusLocationProvider.kt`, `ui/BinLocatorViewModel.kt`, `data/repository/CampusBinRepository.kt`)
- **Permissions**: Requests `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` at runtime via `ActivityResultContracts.RequestMultiplePermissions` in `CampusBinLocatorScreen.kt`.
- **Fused Location Provider**: `CampusLocationProvider` wraps `LocationServices.getFusedLocationProviderClient(context)` in `suspendCancellableCoroutine`, querying `getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationToken)` with a fallback to `lastLocation`.
- **Distance & Walking Time Calculation**: Uses the Haversine formula (`calculateHaversineMeters`, Earth radius `6,371,000` m) and `estimateWalkingMinutes` (`75` m/min) inside `BinLocatorViewModel` to dynamically compute distances and sort the 12 LPU campus bin stations (`CampusBinRepository`) via reactive `StateFlow` `combine`.
- **Map Directions Handoff**: Launches external map apps with a `geo:<lat>,<lon>?q=<name>` `Intent(Intent.ACTION_VIEW, uri)`.

### 3. Firebase & Platform APIs
- **Cloud Firestore, Analytics, Crashlytics & App Check (`SortItApplication.kt`, `FirebaseTelemetryRepository.kt`)**:
  - Initializes Firebase App Check (`DebugAppCheckProviderFactory` for debuggable builds, `PlayIntegrityAppCheckProviderFactory` for release builds).
  - Syncs leaderboard increments (`lpu_leaderboard`), user feedback (`app_feedback`), bin issue reports (`bin_reports`), and AI feedback (`ai_feedback`) to Firestore, plus opt-in Analytics events and Crashlytics keys/exceptions.
- **Network Connectivity (`NetworkConnectivityReceiver.kt`)**: Combines `BroadcastReceiver` and `ConnectivityManager.NetworkCallback` to expose live `StateFlow<Boolean>` online status.
- **Notifications & Voice (`EcoStreakReminderWorker.kt`, `VoiceGuidanceManager.kt`)**: Schedules periodic daily Eco-Streak reminders via `WorkManager` (`CoroutineWorker`) and reads waste guidance aloud in English or Hindi using `TextToSpeech`.

---

## Main Jetpack Compose & Architecture Concepts

The UI is built 100% in **Jetpack Compose** following **MVVM + Repository + UseCase** (`SaveScanUseCase`) architecture with **Hilt** dependency injection:

- **`LazyVerticalGrid` (`GridCells.Fixed(2)`)**:
  - Used in `HomeScreen.kt` to render the interactive 2-column **Campus Bin Taxonomy (SWM 2016)** 6-bin explorer cards.
  - Used in `ResultScreen.kt` inside `CorrectionDialog` to display selectable bin `FilterChip` items when correcting an AI prediction.
- **`LazyColumn` & `LazyRow`**:
  - Used in `CampusBinLocatorScreen.kt` (horizontal `LazyRow` bin filter chips + vertical `LazyColumn` of `LocationCard` items), `HistoryScreen.kt`, `GuideScreen.kt`, `LeaderboardScreen.kt`, and `SettingsScreen.kt`.
- **Material 3 `Scaffold`, `NavigationBar` & `NavHost`**:
  - `MainActivity.kt` hosts a `Scaffold` with a conditional bottom `NavigationBar` (hidden on `Scan`, `Result`, `Onboarding`, and `LpuSignIn`) and `enableEdgeToEdge()`.
  - `SortItNavHost.kt` manages 11 routes defined in `Screen.kt` (`home`, `locator`, `leaderboard`, `scan`, `result`, `history`, `guide`, `quiz`, `settings`, `onboarding`, `lpu_signin`) with `hiltViewModel()`.
- **Custom `Canvas` & Infinite Animations**:
  - `ScannerHudOverlay.kt` uses `Canvas`, `rememberInfiniteTransition`, `animateFloat`, and `LocalHapticFeedback` for the targeting reticle and laser sweep.
  - `CampusBinLocatorScreen.kt` renders a stylized `Canvas` campus map pinpointing nearby bins.
  - `HomeScreen.kt` animates the streak flame icon with `rememberInfiniteTransition`.
- **Rich Material 3 & Compose Primitives**:
  - `HorizontalPager` (`OnboardingScreen.kt`) for multi-page onboarding.
  - `ModalBottomSheet` (`RicCodeComponents.kt`, `LeaderboardScreen.kt`, `SettingsScreen.kt`) for plastic RIC charts, block pickers, and app feedback.
  - `FlowRow` (`CampusBinLocatorScreen.kt`, `LpuSignInScreen.kt`, `SettingsScreen.kt`) for wrapping chip groups.
  - `AnimatedVisibility` (`ResultScreen.kt`) and `rememberLauncherForActivityResult` for camera/location permissions and gallery image selection.
  - Reactive state management with Kotlin `Flow` / `StateFlow` and `collectAsState()`.

---

## Project Structure

```text
app/src/main/java/com/example/project/
├── MainActivity.kt                  # Edge-to-edge entry, SplashScreen, Scaffold & NavigationBar
├── SortItApplication.kt             # @HiltAndroidApp, Firebase App Check, WorkManager scheduling
├── ai/                              # GeminiWasteClassifier, MlKitWasteClassifier, IndianWasteTaxonomy, RicPlasticCode
├── data/
│   ├── local/                       # Room SortItDatabase, ScanDao, ScanEntity
│   ├── model/                       # BinType, CampusBinLocation, CampusBlock, LpuStudentProfile, feedback models
│   └── repository/                  # ClassifierRepository, CampusBinRepository, CampusLeaderboardRepository, FirebaseTelemetryRepository, UserPreferencesRepository
├── di/                              # Hilt AppModule (Room DB & DAO providers)
├── domain/                          # SaveScanUseCase
├── location/                        # CampusLocationProvider (FusedLocationProviderClient + Haversine)
├── network/                         # NetworkConnectivityReceiver & NetworkStatusMonitor
├── notifications/                   # EcoStreakReminderWorker & EcoStreakNotifier
└── ui/
    ├── *ViewModel.kt                # Hilt ViewModels (Scan, Home, BinLocator, History, Leaderboard, LpuSignIn, Onboarding, Settings)
    ├── components/                  # CameraPreviewView, ScannerHudOverlay, RicCodeComponents, BinChip, EmptyState, LoadingOverlay
    ├── navigation/                  # Screen & SortItNavHost
    ├── screens/                     # Compose screens (Home, Scanner, Result, CampusBinLocator, Guide, Quiz, History, Leaderboard, LpuSignIn, Onboarding, Settings)
    ├── theme/                       # Material 3 Color, Type, Theme
    └── voice/                       # VoiceGuidanceManager (EN/HI TextToSpeech)
```

---

## Setup & Running Locally

1. **Clone and pull the repository**:
   ```bash
   git clone https://github.com/Ankit-CSE-01/Sortlt---Android-Al-Waste-Segregation-app.git
   cd Sortlt---Android-Al-Waste-Segregation-app
   git pull origin main
   ```

2. **Configure your Gemini API Key**:
   Create or edit `local.properties` in the project root (do not commit this file) and add:
   ```properties
   gemini.api.key=YOUR_GEMINI_API_KEY
   ```
   *(Alternatively, set the `GEMINI_API_KEY` environment variable. Without a key, online Gemini scans will report a missing key error, while Offline-Only AI mode via ML Kit continues to work.)*

3. **Firebase Configuration**:
   `app/google-services.json` is configured for Firebase services (`com.example.project`). If you fork for your own Firebase project, replace `app/google-services.json` with your own configuration file.

4. **Build & Run Tests**:
   ```bash
   # Build debug APK
   ./gradlew assembleDebug

   # Run unit tests
   ./gradlew testDebugUnitTest
   ```
   *(On Windows PowerShell/CMD, use `gradlew.bat` instead of `./gradlew`.)*

---

## Contributing

1. Ensure your local `main` branch is up to date:
   ```bash
   git pull origin main
   ```
2. Create a feature branch for your changes:
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. Make your changes, run unit tests (`./gradlew testDebugUnitTest`), commit, and open a Pull Request against `main`.
