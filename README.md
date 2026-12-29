# 1337 Air Mile Exemption Log

An offline-first Android logbook (Android 10+ / API 29+) for commercial drivers operating under the FMCSA 150 air-mile short-haul exemption (49 CFR § 395.1(e)(1)).

## Key Features

- Daily duty start time, release time, total hours, and shift/pay-week tracking
- Defect-driven DVIR (49 CFR § 396.11) and fuel fill logging with PDF report export
- Optional user-toggled base-of-operations geofencing monitor
- Automatic day/night theme switching via NOAA sunrise/sunset calculations
- Multi-language support (59 languages)
- Local on-device `.bak` database backup and restore

## Installation & Updates (Obtainium)

Install and keep the app updated automatically with [Obtainium](https://github.com/ImranR98/Obtainium):

- **One-tap import:** [`obtainium://add/https://github.com/jorceshaman/1337-air-mile-log`](obtainium://add/https://github.com/jorceshaman/1337-air-mile-log)
- **Manual Obtainium setup:** Open **Obtainium** → **Add App** → paste `https://github.com/jorceshaman/1337-air-mile-log` → tap **Add** and **Install** for automatic APK updates.
- **Direct APK download:** Download the latest `.apk` directly from [GitHub Releases](https://github.com/jorceshaman/1337-air-mile-log/releases).

## Privacy & Offline Architecture

All operational logs, DVIRs, fuel fill records, and Room database records are stored locally on the device. The app contains zero ads, zero analytics SDKs, and connects to no external developer servers.

Optional location and geofencing permissions are user-toggled and used locally on-device for base-of-operations monitoring and NOAA sunrise/sunset theme calculation.

## Building from Source

### Prerequisites

- JDK 17
- Android SDK (or Android Studio)

### Build Debug APK

```bash
git clone https://github.com/jorceshaman/1337-air-mile-log.git
cd 1337-air-mile-log
./gradlew assembleDebug
```

On Windows, run `.\gradlew.bat assembleDebug`. The compiled debug APK is written to `app/build/outputs/apk/debug/`.

## License

Copyright © 2026 jorceshaman. This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version. See [LICENSE](LICENSE) for details.
