# Nasara

**Nasara** (*"Victory"* in Hausa) is an end-to-end everyday climate activity tracker and rewards application built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform** for **Desktop (JVM)** and **Android**.

Designed with **minimalist Kente editorial craft** on a calm porcelain-white canvas, Nasara follows a clear four-step consumer flow where every screen has one focused job:

1. **Home** — See your available **Nasara Points**, daily steps, CO₂ saved, and living tree growth at a glance.
2. **Track** — Record real activities through dedicated, uncluttered flows: **Walk / Bike live timer & step counter** (with Android hardware `TYPE_STEP_DETECTOR` sensor integration), **Public Transit distance recorder**, **Home & Recycling stepper**, and **Photo Proof (+25% bonus)**.
3. **Rewards** — Spend earned points end-to-end on **Planted Tree Certificates**, **10 kg Verified Carbon Retirements**, **Transit Ride Vouchers**, **Mobile Airtime Vouchers**, and **Community Solar Shares**, each issued with a serialized claim code and SHA-256 verification seal.
4. **Profile** — Inspect your complete activity history, Community 1-Tonne Carbon Pool progress, weekly community ranking, and quiet optional API settings.

---

## Visual Preview

| Home — Score, Steps & Living Tree | Track — Live Walk & Step Recorder |
| :---: | :---: |
| ![Nasara Home](docs/screenshots/home_desktop.png) | ![Nasara Track](docs/screenshots/track_desktop.png) |

| Rewards — Spend Points & Claim Vouchers | Profile — History, Pool & Ranking | Android Mobile |
| :---: | :---: | :---: |
| ![Nasara Rewards](docs/screenshots/rewards_desktop.png) | ![Nasara Profile](docs/screenshots/profile_desktop.png) | ![Nasara Mobile](docs/screenshots/home_mobile.png) |

---

## Key Features

- **Focused End-to-End Flow (`Home` → `Track` → `Rewards` → `Profile`):** Zero dashboard clutter — each screen owns a single clear action.
- **Live Activity Tracking:** Real-time walking/cycling session timer with Android hardware step detection (`Sensor.TYPE_STEP_DETECTOR`) and manual step pacing on Desktop, plus distance sliders for transit and steppers for household actions.
- **Real End-to-End Redemption Loop:** Earn points calculated from peer-reviewed emission factors, then immediately redeem them for Tree Certificates and eco-vouchers with serial codes and verifiable receipts.
- **Works 100% Out of the Box (Offline-Ready + Optional Live APIs):**
  - Embedded **UK DEFRA 2025**, **IPCC AR6**, **IEA Grid**, and **Gold Standard TPDDTEC** factors with atomic JSON persistence across restarts (`~/.nasara/nasara_profile_v2.json` on Desktop, `filesDir` on Android).
  - Silent pure-Kotlin FIPS 180-4 **SHA-256** hash chain verifying every recorded activity and redeemed receipt under the hood.
  - Optional drop-in Ktor REST clients in `commonMain` for **Climatiq API**, **Tree-Nation API**, and **Gemini 2.5 Flash Vision** (configured quietly under *Profile → Engine Settings & Optional Live APIs*).
- **Minimalist Kente Editorial Design:** Warm alabaster porcelain (`#FAF9F5`) paired with authentic Akan Kente color symbolism (*Fitaa*, *Tuntum*, *Ahaban*, *Sika Futuro*, *Kokoo*), procedural Kente strip-loom accents, handloom progress bars, and custom thin-stroke geometric Canvas icons.

---

## Kotlin Multiplatform Architecture

Over **95%** of Nasara's codebase is shared in `:shared/src/commonMain`:

```text
Nasara/
├── shared/
│   ├── src/commonMain/kotlin/com/nasara/app/
│   │   ├── domain/
│   │   │   ├── NasaraModels.kt           # Activity, live walk session, reward catalog & profile models
│   │   │   ├── ScientificCarbonEngine.kt # DEFRA 2025 / IPCC AR6 / IEA math, scoring & SHA-256 verifier
│   │   │   ├── Sha256Engine.kt           # Pure-Kotlin FIPS 180-4 SHA-256 implementation
│   │   │   ├── TreeSpeciesCatalog.kt     # African reforestation corridor species catalog
│   │   │   └── PhotoProofAnalyzer.kt     # Magic-header image inspection & SHA-256 fingerprinting
│   │   ├── data/
│   │   │   ├── NasaraApiClients.kt       # Ktor clients: Open-Meteo, Ecologi, Climatiq, Tree-Nation, Gemini
│   │   │   └── NasaraEngine.kt           # Reactive StateFlow Record -> Score -> Redeem engine
│   │   ├── platform/
│   │   │   └── NasaraPlatform.kt         # expect/actual bridge (HTTP, storage, step sensor, photo picker, scrollbars)
│   │   └── ui/
│   │       ├── NasaraTheme.kt            # Kente Editorial x Apple Porcelain design tokens
│   │       ├── KentePrimitives.kt        # Procedural Kente ribbon, handloom bar, custom Canvas icons
│   │       ├── LivingTreeSanctuary.kt    # Calm 5-stage living botanical tree artwork
│   │       ├── NasaraScreens.kt          # Focused Home, Track, Rewards & Profile screens
│   │       └── NasaraApp.kt              # Root navigation shell, celebration toast & voucher modal
│   ├── src/desktopMain/                  # JVM window entry, CIO Ktor, FileDialog picker, VerticalScrollbar
│   ├── src/androidMain/                  # OkHttp Ktor, TYPE_STEP_DETECTOR sensor, filesDir, FileProvider
│   ├── src/commonTest/                   # Unit tests covering SHA-256, scoring, recording & redemption
│   └── src/desktopTest/                  # Offscreen Skia visual snapshot verification tests
└── androidApp/                           # Thin Android Activity host & system photo picker
```

---

## Build, Run & Test

### Prerequisites
- **JDK 17**
- **Android SDK** (only required for the Android APK; Desktop builds with JDK 17 alone)

### Run on Desktop (Windows / macOS / Linux)
```bash
./gradlew :shared:run
```

### Build a Standalone Runnable Desktop Uber-JAR
```bash
./gradlew :shared:packageUberJarForCurrentOS
java -jar shared/build/compose/jars/Nasara-*.jar
```

### Build Android Debug APK
```bash
./gradlew :androidApp:assembleDebug
# Output: androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

### Run Unit Tests & Visual Snapshot Verification
```bash
./gradlew :shared:desktopTest
```

---

## License

Licensed under the [MIT License](LICENSE).
