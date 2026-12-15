<div align="center">

<img src="docs/assets/fx991es-hero.svg" alt="fx991es App: Private Offline Casio fx-991ES PLUS 2nd Edition 3D Scientific Calculator for Android" width="100%"/>

**Every equation solved. Every key private. Zero bytes leave your device.**

![Platform](https://img.shields.io/badge/Android-API%2024%E2%80%9336-3ddc84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff?logo=kotlin&logoColor=white)
![Storage](https://img.shields.io/badge/Storage-Room%20SQLite%20(Local)-0d9488)
![Network](https://img.shields.io/badge/Network-Zero%20Internet%20Access-16a34a)
![Audio](https://img.shields.io/badge/Feedback-Haptic%20%2B%20PCM%20Click-38bdf8)
![Security](https://img.shields.io/badge/Privacy-allowBackup%3Dfalse-f59e0b)

<br/>

[![Download Android APK](https://img.shields.io/badge/%E2%AC%87%EF%B8%8F%20Download%20APK-fx991es--app.apk%20%28Android%207.0%2B%29-16a34a?style=for-the-badge&logo=android&logoColor=white)](releases/fx991es-app.apk?raw=1)
[![Try Live in Studio](https://img.shields.io/badge/%F0%9F%9A%80%20Live%20App%20Preview-Open%20in%20Browser-0284c7?style=for-the-badge&logo=android&logoColor=white)](https://ais-pre-hh2wuy6ww5subqnudfvkms-571614854155.asia-southeast1.run.app)

[📲 **Download & Install Android APK**](releases/fx991es-app.apk?raw=1) · [🚀 **Open Live Studio App**](https://ais-pre-hh2wuy6ww5subqnudfvkms-571614854155.asia-southeast1.run.app) · [⚡ Try in 2 Minutes](#-try-it-in-two-minutes) · [🎯 Use Cases](#-use-cases) · [🔄 User Flows](#-user-flows) · [🏗️ Architecture](#%EF%B8%8F-architecture-at-a-glance) · [🔒 Privacy & Security](#-privacy--security-posture) · [🚀 Quick Start](#-quick-start)

</div>

---

## 📲 Install & Try App

> **Direct Android Download & Live Studio App**
>
> - **📲 Download for Android Phone:** **[⬇️ Download `fx991es-app.apk` (Signed Android APK · 17 MB)](releases/fx991es-app.apk?raw=1)** — exact same build running in Studio, ready to install offline on Android.
> - **🚀 Try the Live Running App:** **[Open `fx991es App` Live Preview](https://ais-pre-hh2wuy6ww5subqnudfvkms-571614854155.asia-southeast1.run.app)** — interact with the exact app running in Studio directly in your browser.
> - **📦 GitHub Releases (CI/CD):** Tagged releases (`v*`) also attach a signed `fx991es-app.apk` automatically in the repository **Releases** tab via [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml).

### How to install on Android (3 steps)
1. Tap **[Download `fx991es-app.apk`](releases/fx991es-app.apk?raw=1)** on your Android phone (or download `fx991es-app.apk` from the latest GitHub Release).
2. Open the downloaded `.apk` file from your Downloads notification or file manager.
3. If prompted, allow **Install unknown apps** for your browser/files app, then tap **Install**.

*Optional USB / ADB install from computer:*
```bash
adb install -r releases/fx991es-app.apk
```

| Requirement | Details |
| --- | --- |
| **Android Version** | Android 7.0 Nougat (`API 24`) through Android 16 (`API 36`) |
| **Permissions Requested** | `android.permission.VIBRATE` only (install-time tactile feedback; **zero** internet, storage, camera, or location permissions) |
| **Offline Guarantee** | 100% functional in Airplane Mode with zero network calls or external APIs |

---

## ⚡ Try it in two minutes

| Action | What you will see |
| --- | --- |
| **Calculate Immediately** | Launches powered **ON** with a backlit Natural-V.P.A.M. LCD, blinking cursor, and `D` (DEG) status indicator ready for input. |
| **Exact Surds & `S⇔D`** | Enter `√(2) ÷ 2 + √(2) ÷ 3 =` to see the stacked exact radical **`5√2 / 6`**, then tap **`S⇔D`** to toggle to `1.178511302`. |
| **3D Touch Orbit** | Drag anywhere on the dark studio backdrop to rotate the 3D sculpted calculator in space with real-time dynamic specular lighting; **double-tap** the backdrop to spring smoothly back to Front view. |
| **Angle & Mode Setup** | Tap **`MODE`** to open `1:COMP  2:STAT  3:EQN / 4:DEG  5:RAD  6:GRAD` directly on the LCD and switch between Degrees, Radians, and Gradians. |
| **Private History & Memory** | Press **`▲` / `▼`** on the metallic `REPLAY` pad to recall previous equations saved in the local Room database, or use **`SHIFT` + `RCL` (`STO`)**, **`RCL`**, **`M+`**, and **`M−`**. |

---

## 🔭 Overview

**fx991es App** is a native Kotlin & Jetpack Compose scientific calculator inspired by the **Casio fx-991ES PLUS (2nd Edition)**. Instead of wrapping a WebView or requesting internet access, every subsystem—from the 3D sculpted hardware chassis and Natural Textbook Canvas LCD to the recursive-descent math engine, synthesized PCM click audio, and Room SQLite history store—runs privately inside the Android app process.

| Engineering Need | How fx991es App Solves It |
| --- | --- |
| **Natural textbook readability** | Custom high-DPI `Canvas` LCD renderer draws stacked fractions, radical hooks (`√`), superscripts, and omits redundant `/1` denominators. |
| **Real hardware ergonomics** | Clean full-screen 3D chassis with tactile depression animations, `AudioTrack` triangle-wave clicks, and `VibrationEffect` haptics. |
| **Complex scientific math** | Recursive-descent tokenizer & parser with implicit multiplication (`2sin(30)`, `2π`), right-associative powers, unary precedence (`-5^2 = -25`), `nPr`/`nCr`, `Pol`/`Rec`, and hyperbolic trig. |
| **Strict data privacy** | No `INTERNET` permission, no WebView, `android:allowBackup="false"`, `internal` class visibility, and `SecureRandom` for `Ran#`. |

<div align="center">
<img src="docs/assets/product-flow.svg" alt="fx991es App on-device private calculation and persistence flow" width="100%"/>
</div>

---

## 🧩 Core Modules

| Module | What it does |
| --- | --- |
| **3D Sculpted Chassis** | Interactive `graphicsLayer` 3D rig (`rotationX`, `rotationY`, `rotationZ`, `cameraDistance = 18f`) with dynamic specular sheen, Two-Way solar cell aesthetic, metallic `REPLAY` pad, and 47 physical-style keycaps. |
| **Natural-V.P.A.M. LCD** | Custom Compose `Canvas` display supporting unpowered olive-grey OFF state, backlit olive-green ON state, top indicator boxes (`S`, `A`, `M`, `D/R/G`, `Math ▲`), blinking cursor, overflow indicator (`◄`), and exact fraction/surd rendering. |
| **Math Expression Engine** | Pure-Kotlin tokenizer and recursive-descent parser evaluating arithmetic, trig/inverse/hyperbolic trig (`DEG`/`RAD`/`GRAD`), logarithms (`log`, `ln`, `logBase`), roots (`sqrt`, `cbrt`, `nthroot`), factorials (`0!–170!`), combinatorics (`nPr`, `nCr`), and polar/rectangular transforms (`Pol`, `Rec`). |
| **Tactile Audio & Haptics** | Pre-synthesizes short 28 ms PCM triangle-wave clicks in memory (`AudioTrack.MODE_STATIC`) paired with `VibrationEffect` haptics—zero external audio files or storage access. |
| **Private Room Vault** | On-device SQLite persistence (`scicalc_private_vault.db`) storing calculation history, `Ans`, memory variables (`A–F`, `X`, `Y`, `M`), and angle preferences. |

---

## 🎯 Use Cases

| Persona | Use Case | Key Features Used |
| --- | --- | --- |
| **STEM & Engineering Students** | Solve trigonometry, logarithms, roots, and exact surd algebra without distracting popups or network ads. | `√■`, `x^■`, `log■`, `S⇔D`, `DEG`/`RAD`/`GRAD`, `REPLAY` cursor editing |
| **Offline & Exam-Safe Prep** | Practice complex calculations completely offline with guaranteed zero background telemetry or cloud leaks. | Zero `INTERNET` permission, offline Room history, `SHIFT` + `AC` power-off |
| **Coordinate & Combinatorics Work** | Convert between Cartesian and polar coordinates or compute permutations/combinations quickly. | `Pol(x, y)` / `Rec(r, θ)` auto-updating `X` and `Y`, `nPr`, `nCr`, `x!` |
| **Multi-Step Formula Chaining** | Store intermediate constants into variables and chain results across calculations. | `Ans`, `STO` (`SHIFT` + `RCL`), `RCL`, `M+`, `M−` (`SHIFT` + `M+`), `A–F, X, Y, M` |

---

## 🔄 User Flows

### 1. Expression Entry & Symbolic Evaluation Flow
1. User taps scientific or numeric keycaps on the 6×4 or 5×4 matrix (or uses `SHIFT` / `ALPHA` / `hyp` modifiers).
2. `CalculatorViewModel` triggers `TactileAudioEngine` (synchronized haptic click + synthesized PCM tone) and inserts the token at `cursorIndex`.
3. Pressing `=` invokes `MathExpressionEngine.evaluate(...)`, checking syntax, parentheses, and domain bounds (e.g., division by zero, `tan(90°)`, `asin(2)`).
4. On success, `NaturalLcdDisplay` renders the exact reduced fraction or radical (`5√2 / 6`), updates `Ans` (and `X`/`Y` for `Pol`/`Rec`), and persists the record to the local Room vault.
5. Pressing `S⇔D` toggles instantly between exact symbolic representation and clean decimal output.

### 2. Cursor Editing & History Recall Flow
1. Tap `◀` / `▶` on the circular metallic `REPLAY` pad to move the blinking cursor inside the current expression and use `DEL` to remove whole function tokens (`sin(`, `sqrt(`, `nthroot(`) cleanly.
2. Tap `▲` / `▼` to step backward and forward through saved Room calculation history.

### 3. Mode, Angle & Power Lifecycle Flow
1. Tap `MODE` to open the LCD setup screen (`1:COMP  2:STAT  3:EQN / 4:DEG  5:RAD  6:GRAD`) and press `4`, `5`, or `6` to persist the active angle unit.
2. Press `SHIFT` + `AC` (`OFF`) to power down the LCD to its blank olive-grey substrate; press `ON` anytime to wake and reset the input line.

### 4. Interactive 3D Inspection Flow
1. Drag horizontally or vertically anywhere on the studio backdrop to tilt the 3D calculator chassis (`±32°` X / `±36°` Y) with real-time dynamic lighting sheen.
2. Double-tap the studio backdrop to spring smoothly back to the straight-on Front view.

---

## 🏗️ Architecture at a Glance

```mermaid
flowchart LR
  A[MainActivity<br/>Edge-to-Edge] --> B[CalculatorStudioScreen<br/>3D Drag Stage]
  B --> C[CalculatorChassis3D<br/>47 Keys + NaturalLcdDisplay]
  C -->|KeyCode & Drag Events| D[CalculatorViewModel<br/>StateFlow]
  D -->|Evaluate| E[MathExpressionEngine<br/>Tokenizer & Parser]
  D -->|Feedback| F[TactileAudioEngine<br/>PCM AudioTrack + Vibrator]
  D -->|Persist| G[CalculatorRepository<br/>internal]
  G <--> H[(Room SQLite Vault<br/>scicalc_private_vault.db)]
```

- **Unidirectional State Flow**: `CalculatorViewModel` exposes a single immutable `StateFlow<CalculatorUiState>` observed via `collectAsStateWithLifecycle()`.
- **Pure Kotlin Math Core**: `MathExpressionEngine` has zero Android UI dependencies, allowing deterministic JVM unit testing of precedence, exact surds, and error boundaries.
- **Strict Module Encapsulation**: Engine, audio, repository, DAO, and entity classes are declared `internal` so internal calculation state and keys are never exposed outside the application module.

---

## 🔒 Privacy & Security Posture

| Control | Implementation |
| --- | --- |
| **Zero Network Surface** | `INTERNET` and `ACCESS_NETWORK_STATE` permissions are omitted from `AndroidManifest.xml`; Firebase, Retrofit, OkHttp, and Moshi dependencies are disabled. |
| **Backup & Transport Hardening** | `android:allowBackup="false"` prevents local history and memory variables from being extracted via cloud/ADB backups; `android:usesCleartextTraffic="false"` is explicitly set. |
| **No WebView / Dynamic Code** | 100% native Jetpack Compose UI and Kotlin math evaluation—zero WebViews, zero JavaScript bridges, zero dynamic code loading. |
| **Cryptographic RNG** | `Ran#` uses `java.security.SecureRandom` rather than predictable PRNG seeding. |
| **Strict Input & Domain Validation** | Parser validates token structure, factorial limits (`0..170`), domain bounds (`asin`, `acos`, `log`, `ln`, division by zero), surfacing deterministic `Syntax ERROR` or `Math ERROR` states with zero sensitive logging. |

---

## 🛠️ Tech Stack

| Category | Choice |
| --- | --- |
| **Language & UI** | Kotlin, Jetpack Compose, Material 3 (`SciCalcTheme`), Custom `Canvas` LCD |
| **Typography** | Bundled local Google Fonts (`Space Grotesk` & `JetBrains Mono` in `res/font/`) |
| **State & Concurrency** | AndroidX `ViewModel`, `StateFlow`, Kotlin Coroutines & `Flow` |
| **Local Persistence** | Room (`androidx.room`) with KSP code generation |
| **Audio & Haptics** | Android `AudioTrack` (`MODE_STATIC` PCM synthesis) & `Vibrator` / `VibrationEffect` |
| **Testing** | JUnit 4, Robolectric, Compose UI Test |

---

## 📁 Project Structure

```text
.
├── README.md
├── index.html                          # Static 3D Web interface for Vercel preview
├── vercel.json                         # Zero-build static output & APK route config
├── releases/
│   └── fx991es-app.apk                 # Ready-to-install signed Android APK
├── docs/
│   └── assets/
│       ├── fx991es-hero.svg            # Animated 3D calculator studio banner
│       └── product-flow.svg            # Animated on-device calculation pipeline
└── app/
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml     # VIBRATE only, allowBackup=false, zero network
        │   ├── res/
        │   │   ├── font/               # Space Grotesk & JetBrains Mono (.ttf)
        │   │   ├── drawable/           # Custom adaptive launcher icon layers
        │   │   └── mipmap-*/           # Custom density-specific launcher icons
        │   └── java/com/example/
        │       ├── MainActivity.kt
        │       ├── audio/              # TactileAudioEngine.kt (PCM + haptics)
        │       ├── data/               # Room entities, DAO, database, repository
        │       ├── engine/             # CalculatorModels.kt, MathExpressionEngine.kt
        │       └── ui/                 # CalculatorViewModel, StudioScreen, Chassis3D, LCD
        └── test/java/com/example/
            └── MathExpressionEngineTest.kt
```

---

## 🚀 Quick Start

Requires **Android Studio / JDK 11+** (or Gradle CLI with Android SDK configured).

```bash
# 1. Build debug APK
./gradlew assembleDebug

# 2. Install directly on a connected Android device or emulator
./gradlew installDebug

# 3. Run math engine unit tests
./gradlew :app:testDebugUnitTest --tests "com.example.MathExpressionEngineTest"
```

| Command | Description |
| --- | --- |
| `./gradlew assembleDebug` | Builds the debug APK into `app/build/outputs/apk/debug/` |
| `./gradlew assembleRelease` | Builds the release APK into `app/build/outputs/apk/release/` |
| `./gradlew installDebug` | Installs the app directly onto an active Android device |
| `./gradlew :app:testDebugUnitTest --tests "com.example.MathExpressionEngineTest"` | Runs parser, exact surd, trig, combinatorics, and error-handling unit tests |

<div align="center">

Built natively with Kotlin & Jetpack Compose • 100% Offline & Private

</div>
