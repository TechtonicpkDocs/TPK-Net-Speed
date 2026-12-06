# TECHTONICPK Net Speed

Real-time internet speed indicator for Android, in the style of the
NetSpeed Indicator app — professional settings, no special permissions
beyond the notification.

## What it shows

- **Status bar indicator:** the live speed as text in the status bar
  (drawn into the notification icon, updated every second). Choose
  Total, Download or Upload speed in Settings. The text is white,
  the same as every status-bar icon.
- **Notification:** down/up speeds and today's usage. Style Compact
  (one line) or Full (expanded lines).
- **Speed colours (expanded notification, Full style):** down arrow
  on the first line, up arrow on the second, each coloured by its
  own live speed — under 20 KB/s RED (weak), 20 to 1000 KB/s YELLOW
  (medium), over 1000 KB/s (1 MB/s) GREEN (strong). The collapsed
  notification title stays plain text; colours show when you pull
  the notification shade down.
- **Today's data usage,** split into Mobile and Wi-Fi (resets at
  midnight). Units: Bytes per second or Bits per second; data in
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

powered by TECHTONICPK (03200989317)
