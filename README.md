# TECHTONICPK Net Speed

Real-time internet speed indicator for Android, in the style of the
NetSpeed Indicator app — professional settings, no special permissions
beyond the notification.

## What it shows

- **Dashboard (main screen):** live download/upload speeds with units and
  the same red/amber/green colours, today's Mobile, Wi-Fi and total usage,
  and a "Reset daily usage" button (asks first, then zeroes today's
  counters; midnight auto-reset still applies). Settings stays one tap
  away on the bottom bar.
- **Status bar indicator:** the live speed as text in the status bar
  (drawn into the notification icon, updated every second), in TWO
  rows — the number big on top, its unit ("K/s", "B/s", "M/s") smaller
  below it. One row ("80K/s") is so wide that Android shrinks the whole
  icon to fit its slot, which is why the text stayed tiny; two short rows
  keep the icon near-square so the number stays big. Settings has an
  "Indicator size" option (Small / Medium / Large, default Large) — it
  applies within a second, no restart needed. The text is white,
  the same as every status-bar icon — Android strips colour from
  status-bar icons, so the colours live in the notification below.
- **Notification:** down/up speeds and today's usage. Style Compact
  (one line) or Full (expanded lines); Full is the default.
- **Speed colours (notification, both styles):** the down and up
  speeds are each coloured by their own live speed — under 20 KB/s
  RED (weak), 20 to 500 KB/s AMBER (medium — a deep amber, so it
  reads on light and dark screens alike; pale yellow vanished on a
  light background), over 500 KB/s GREEN (strong). The colours show
  in the notification title and in the expanded lines.
- **Today's data usage,** split into Mobile and Wi-Fi (resets at
  midnight). Speed units: bytes per second or bits per second —
  speed is never shown in bytes, the smallest unit is K/s
  (below 1 KB/s it shows as a decimal, e.g. 0.5 K/s); data in
  MiB (1024) or MB (1000).
- **Hide when disconnected (Experimental):** when no network is
  connected the indicator goes blank. The service keeps running
  and the indicator returns the moment the network is back.
- **Start on boot** and a **Disable battery optimisations** shortcut
  (opens the system dialog) so Vivo does not kill the indicator.
- **Settings button:** an optional button in the notification that
  opens these settings.

## Settings (in the app)

Notification Settings: Enable indicator, Speed to show in indicator
icon, Notification settings, Notification settings - disconnected,
Hide when disconnected (Experimental), Speed units, Data usage units.
Notification Layout: Notification Style, Daily data usage, Daily WiFi
usage, Download/Upload speed, Settings button. General Options: Start
on boot, Disable battery optimisations.

## Build

GitHub Actions builds the debug APK on every push to `main`
(`.github/workflows/build-debug.yml`).

- Package: `pk.techtonic.netspeed`
- minSdk 24, targetSdk 34
- v1.1.0 (versionCode 2)
- v1.1.5 (versionCode 7): Dashboard screen + manual daily reset.
- v1.1.6 (versionCode 8): no B/s anywhere — smallest speed unit is
  K/s; indicator text made bigger (all three sizes).

powered by TECHTONICPK (03200989317)
