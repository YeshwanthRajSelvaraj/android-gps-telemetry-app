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

