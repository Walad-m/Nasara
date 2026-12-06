# Nasara

**Nasara** (*"Victory"* in Hausa) is an everyday climate sanctuary built with **Kotlin Multiplatform (KMP)** and **Compose Multiplatform** for **Desktop (JVM)** and **Android**.

Instead of burying everyday people in intimidating carbon-accounting spreadsheets, Nasara turns daily low-carbon habits into a calm, joyful, Kente-inspired game: log a walk, clean-cooked meal, refillable bottle, or photo proof in one tap → glowing **Green Energy bubbles** float above your **living African acacia tree** → tap bubbles to grow your tree through 5 botanical stages → graduate each `5.0 kg CO₂e` tree into a **sealed Tree Certificate** while automatically pooling your community's savings toward **1,000 kg (1.000 tCO₂e) Programme of Activities milestones**.

---

## Visual Preview

| Sanctuary — Living Tree & 1-Tap Habits (Desktop) | Royal Canopy Stage 4 Showcase |
| :---: | :---: |
| ![Nasara Sanctuary Desktop](docs/screenshots/sanctuary_desktop.png) | ![Nasara Royal Canopy](docs/screenshots/sanctuary_royal_canopy.png) |

| Community Forest, Quests & Weekly League | Certificates Vault & Optional Live APIs | Android Mobile Portrait |
| :---: | :---: | :---: |
| ![Nasara Community Forest](docs/screenshots/forest_desktop.png) | ![Nasara Vault](docs/screenshots/vault_desktop.png) | ![Nasara Mobile](docs/screenshots/sanctuary_mobile.png) |

---

## Key Features

- **Zero-Friction Gamified Climate Action:** Tap floating Green Energy bubbles over an animated, gently swaying 5-stage botanical tree rendered procedurally on Compose `Canvas`.
- **Minimalist Kente Editorial Craft:** Warm alabaster (`#FAF9F5`) Apple-grade light surfaces paired with restrained Akan Kente color symbolism (*Fitaa*, *Tuntum*, *Ahaban*, *Sika Futuro*, *Kokoo*), procedural strip-loom dividers (`KenteWeaveRibbon`), interlocking handloom progress bars (`KenteLoomProgressBar`), and custom thin-stroke geometric vector icons.
- **Works 100% Out of the Box (Offline-Ready + Optional Live APIs):**
  - **Built-In Scientific Engine:** Embedded peer-reviewed UK DEFRA 2025, IPCC AR6, IEA grid intensity, and Gold Standard TPDDTEC emission factors — plus estimated personal money saved on fuel, utilities, and single-use plastics.
  - **Real Local Persistence:** Atomically saves your tree growth, floating bubbles, streaks, quests, badges, and certificates across restarts (`~/.nasara/nasara_profile_v1.json` on Desktop, `filesDir` on Android).
  - **Zero-Key Ambient Context:** Optionally refreshes gentle daylight weather (Open-Meteo) and global reforestation milestones (Ecologi public API) with a strict 2.5s timeout and seamless offline fallback.
  - **Drop-In Live REST APIs (`Ktor` in `commonMain`):** Paste optional free-tier keys inside *Vault → Verification Proof & Optional Live APIs* to activate live **Climatiq API** emission factors, **Tree-Nation API** real tree planting fulfillment, and **Gemini 2.5 Flash Vision** automatic eco-photo recognition.
- **Silent Backend Integrity:** Daily realism pacing guards and a pure-Kotlin FIPS 180-4 **SHA-256 hash chain** quietly seal every action and certificate under the hood without cluttering the consumer UI. Export verifiable impact receipts anytime.
- **Responsive & Scrollable Everywhere:** Adaptive split-screen on desktop (`>= 780 dp`) and single-column floating pill navigation on mobile, with native `VerticalScrollbar` support on Desktop and scrollable dialogs at every window height.

---

## Kotlin Multiplatform Architecture

Over **95%** of Nasara's codebase lives in `:shared/src/commonMain`:

```text
Nasara/
├── shared/
│   ├── src/commonMain/kotlin/com/nasara/app/
│   │   ├── domain/
│   │   │   ├── NasaraModels.kt           # Serializable gamification, tree, quest & receipt models
│   │   │   ├── ScientificCarbonEngine.kt # DEFRA 2025 / IPCC AR6 / IEA math, pacing & chain verify
│   │   │   ├── Sha256Engine.kt           # Pure-Kotlin FIPS 180-4 SHA-256 hasher
│   │   │   ├── TreeSpeciesCatalog.kt     # African reforestation corridor species catalog
│   │   │   └── PhotoProofAnalyzer.kt     # Magic-header image inspection & SHA-256 fingerprinting
│   │   ├── data/
│   │   │   ├── NasaraApiClients.kt       # Ktor clients: Open-Meteo, Ecologi, Climatiq, Tree-Nation, Gemini
│   │   │   └── NasaraEngine.kt           # Reactive StateFlow unidirectional engine
│   │   ├── platform/
│   │   │   └── NasaraPlatform.kt         # expect/actual bridge (HTTP, storage, photo picker, scrollbars)
│   │   └── ui/
│   │       ├── NasaraTheme.kt            # Kente Editorial × Apple Porcelain palette & typography
│   │       ├── KentePrimitives.kt        # Procedural Kente ribbon, handloom bar, custom Canvas icons
│   │       ├── LivingTreeSanctuary.kt    # 5-stage animated botanical tree & tappable energy bubbles
│   │       ├── NasaraScreens.kt          # Sanctuary, Forest & Vault responsive screens
│   │       └── NasaraApp.kt              # Root navigation, banners & scrollable modals
│   ├── src/desktopMain/                  # JVM window entry, CIO Ktor, FileDialog picker, VerticalScrollbar
│   ├── src/androidMain/                  # OkHttp Ktor, filesDir storage, FileProvider share sheet
│   ├── src/commonTest/                   # Unit tests for SHA-256, carbon engine, photo proof & game loop
│   └── src/desktopTest/                  # Offscreen Skia visual snapshot verification tests
└── androidApp/                           # Thin Android Activity host & system photo picker wiring
```

---

## Build, Run & Test

### Prerequisites
- **JDK 17**
- **Android SDK** (only required for building the Android APK; Desktop runs with JDK 17 alone)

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

### Run Automated Tests & Visual Snapshot Verification
```bash
./gradlew :shared:desktopTest
```

---

## License

Licensed under the [MIT License](LICENSE).
