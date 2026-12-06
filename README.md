# TECHTONICPK Net Speed

Real-time internet speed indicator for Android.

- Live download / upload speed in the notification bar (updates every second)
- Live speeds inside the app
- Today's data usage, split into Mobile and Wi-Fi (resets at midnight)
- Starts automatically after a phone restart
- No special permissions needed (uses TrafficStats)

## Build

GitHub Actions builds the debug APK on every push to `main`
(`.github/workflows/build-debug.yml`).

- Package: `pk.techtonic.netspeed`
- minSdk 24, targetSdk 34
- v1.0.0 (versionCode 1)

powered by TECHTONICPK (03200989317)
