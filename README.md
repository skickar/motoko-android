# Motoko-Android

Motoko-Android is an open-source Android network exploration app for local network inventory, service discovery, Wi-Fi foxhunting, and passive 802.11 telemetry with an external Motoko D1 Mini radio.

No accounts. No ads. No rate limits. No telemetry.

## What It Does

### Local Net

- Auto-detects the active IPv4 CIDR from Android network APIs.
- Scans local CIDR ranges up to 2,048 hosts.
- Uses concurrent reachability checks plus TCP probes.
- Runs scan profiles for common devices, web UIs, and infrastructure/security triage.
- Reads Android's ARP neighbor cache where available.
- Bundles a native Android Nmap engine from ANmap Wrapper for Android.
- Runs Nmap Quick TCP connect scans.
- Runs Nmap Deep service/version scans with default,safe NSE scripts.
- Parses Nmap results back into device inventory cards.
- Tracks device history across scans: New, Known, Changed.
- Detects IP, hostname, and open-port changes.
- Supports friendly names and notes.
- Opens HTTP/HTTPS ports in a browser.
- Launches SSH/Telnet URI handlers when available.
- Includes in-app persistent monitoring while Motoko-Android is open.

### Wi-Fi

- Scans nearby APs with Android Wi-Fi APIs.
- Ranks APs by RSSI.
- Shows SSID, BSSID, band, channel, security, and proximity hints.
- Lets you lock onto an AP and watch live RSSI while walking the space.
- Shows a rolling RSSI graph for AP foxhunting.

### Motoko Radio

The Motoko tab connects to an ESP8266 D1 Mini running `skickar/motoko` over USB serial.

- Reads Motoko SLIP frames at 1,000,000 baud.
- Shows a dark tactical RF HUD.
- Tracks frames, APs, stations, channel usage, packet mix, RSSI, beacons, probe requests, data frames, and deauth/disassoc events.
- Supports direct channel commands.
- Supports channel sets such as `1-11`, `1,6,11`, `1-3,11`.
- Supports editable channel dwell time while hopping.
- Exports captured radio frames to PCAP for Wireshark.
- Exports the bundled Motoko firmware BIN.
- Uses bundled OUI data for vendor resolution.
- Filters multicast/broadcast MACs out of station intelligence.
- Separates known stations, randomized stations, normal data links, and randomized data links.
- Highlights AP clusters: APs with multiple stations connected.
- Groups Data Links by AP, with consistent AP-group colors and group frame/link totals.
- Keeps rare roaming/multi-AP station findings separate from primary AP cluster findings.
- Attempts USB serial reconnect after stream hiccups while preserving captured session data.

## Build

Open this folder in Android Studio:

```text
motoko-android
```

Then let Gradle sync and press Run.

Command-line build:

```bash
gradle assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Hardware Notes

Motoko radio telemetry requires:

- Android phone with USB host/OTG support.
- USB OTG cable or adapter.
- ESP8266 D1 Mini flashed with the Motoko radio firmware.
- Compatible USB serial bridge such as CH340, CP210x, FTDI, CDC ACM, or Prolific.

The app can export the bundled firmware BIN. Native flashing from Android is not implemented yet.

## Android Limits

Android apps cannot perform every raw network operation that desktop tools can. ICMP, raw SYN scans, active raw ARP sweeps, neighbor table access, and Wi-Fi scan cadence vary by Android version, vendor policy, permissions, and network configuration.

Motoko-Android works around those limits with Android reachability checks, TCP connect probes, rootless Nmap TCP scans, ARP-neighbor discovery, and optional external Motoko radio telemetry.

## Safety

Use Motoko-Android only on networks and radio environments you own or are authorized to assess. The project is designed for observability, inventory, diagnostics, and exportable evidence.

## License

See `LICENSE` and `NOTICE.md`.
