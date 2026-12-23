# GPS Location Lab

Display a position only after the user grants location access. Allow a map app to open the coordinates.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/gps-location-lab-android-app/releases/tag/lab-1) &middot; [Build instructions](#build-and-install) &middot; [End-to-end verification](#end-to-end-verification)

## End-to-End Architecture

A last known location is a cached observation. Its timestamp and provider matter when interpreting the result.

```mermaid
flowchart TD
    A["Location controls"] -->|User Input / Trigger| B["Runtime permission check"]
    B -->|Validation & Processing| C["LocationManager and last known fixes"]
    C -->|Persistence / System Output| D["Coordinates and map intent"]
    classDef input fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef core fill:#f1f5f9,stroke:#475569,color:#0f172a
    classDef result fill:#ccfbf1,stroke:#0f766e,color:#134e4a
    class A input
    class B,C core
    class D result
```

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


## Build and install

Use JDK 21, Android Studio and an Android SDK. Install the SDK platform listed below, accept its licenses and set ANDROID_HOME. Gradle downloads dependencies on the first build. No API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| app | `com.lab.gpslocation` | 24 | 36.1 | [Java](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/gps-location-lab-android-app.git
cd gps-location-lab-android-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows use `gradlew.bat` instead of `./gradlew`. Connect one test device or boot an emulator before running adb. Locally generated debug keys can differ from the release key. Uninstalling a mismatched build removes its local data.

## End-to-End Verification

Grant precise access, send a simulated location and refresh. Compare displayed coordinates with the simulation. Repeat with permission denied. A cached fix can be stale.

### Verification Checklist

Record the Android API level, granted permissions, test inputs, expected result, and observed result. Repeat after restarting the activity to confirm state persistence. Distinguish a denied permission or unavailable sensor from a logic error. Gradle reports `NO-SOURCE` when a module has no unit tests.

### Source Provenance

Reconstructed from the standalone Android APK using its Java bytecode and layout resources, with build files and manifest recreated cleanly.

Debug builds are provided for local testing and verification.
