# GPS Location Lab

Display a position only after the user grants location access. Allow a map app to open the coordinates.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/android-gps-telemetry-app/releases/tag/lab-1) &middot; [Architecture](#end-to-end-architecture) &middot; [Tech stack](#tech-stack) &middot; [Build and install](#build-and-install)

## End-to-End Architecture

A last known location is a cached observation. Its timestamp and provider matter when interpreting the result.

```mermaid
flowchart LR
    subgraph UI["Presentation Layer"]
        C["Location Controls"]
        T["Telemetry Card"]
    end
    subgraph Core["Permission & Location Layer"]
        P["ActivityCompat Permission Check"]
        L["LocationManager (GPS / Network)"]
        G["geo: URI Intent Builder"]
    end
    subgraph Sys["Android System"]
        S["Location Services / Settings"]
        Map["External Maps App"]
    end
    C --> P -->|Granted| L --> T
    P -->|Disabled| S
    T --> G --> Map
```

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 |
| **UI Framework** | XML + Material Components |
| **Core APIs & Libraries** | LocationManager (GPS/Network), ActivityCompat Runtime Permissions, geo: URI |
| **Build System** | Gradle Kotlin DSL + JDK 21 |

## Annotated UI Walkthrough

Each numbered red circle highlights the interactive component and its role in the end-to-end flow.
| Annotated Screen | Result State |
|---|---|
| ![GPSLocation annotated](docs/GPSLocation-annotated.png) | ![GPSLocation result](docs/GPSLocation-result.png) |

| Step | Component | Behavior |
|---|---|---|
| **1** | GPS Telemetry Card | Displays live latitude, longitude, accuracy, altitude, provider, and timestamp. |
| **2** | Acquire GPS Fix | Checks fine/coarse location permissions and requests a fresh location fix. |
| **3** | Refresh Cached Fix | Polls LocationManager for the latest cached observation. |
| **4** | Open in Maps | Launches an external map application via a geo: URI implicit Intent. |


## Build and Install

Use **JDK 21**, Android Studio, and an Android SDK with the target platform installed. Gradle downloads dependencies automatically on the first build, and no API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| `app` | `com.lab.gpslocation` | 24 | 36.1 | [Java](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/android-gps-telemetry-app.git
cd android-gps-telemetry-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Connect a physical device or boot an emulator before running `adb`.

## End-to-End Verification

Grant precise access, send a simulated location and refresh. Compare displayed coordinates with the simulation. Repeat with permission denied. A cached fix can be stale.

### Verification Checklist

- Record the Android API level, granted runtime permissions, test inputs, expected outcome, and observed behavior.
- Restart the activity or process to confirm state persistence where applicable.
- Distinguish denied permissions or unavailable emulator sensors from application logic errors.

### Source Provenance

Reconstructed from the standalone Android APK using its bytecode and layout resources, with Gradle build files and manifests recreated cleanly.

Debug builds are provided for local testing and verification.

---

If you find this project useful, please consider giving it a ⭐ star!
