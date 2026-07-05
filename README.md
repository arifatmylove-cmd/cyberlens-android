# CyberLens

CyberLens is a legal, defensive cybersecurity intelligence toolkit for Android. It is built for cybersecurity learning, system administration, basic digital forensics, and OSINT research using only public sources.

It does **not** contain hacking, exploitation, intrusion, brute-force, or login-bypass functionality of any kind.

## Modules

- **IP Intelligence** — geolocation, ISP, ASN, org, timezone, and a heuristic/VirusTotal-backed risk badge
- **Domain & Website Analysis** — RDAP/WHOIS-style data, DNS (A/MX/NS) via Google DNS-over-HTTPS, HTTPS/security header checks, TLS certificate info, security score
- **Username OSINT** — checks public profile URLs across common platforms (no login bypass, no brute force)
- **Reverse Image Search** — Google Cloud Vision Web Detection (requires an API key; runs in clearly labeled demo mode without one)
- **Website Security Scanner** — HTTPS, CSP/HSTS/X-Frame-Options headers, TLS validity, 0-100 score with recommendations
- **Threat Intelligence** — VirusTotal reputation/blacklist lookups (requires an API key; demo mode without one)
- **Scan History** — all scans are saved locally in a Room database, searchable and deletable

Every scan screen requires an explicit "I confirm I am authorized to research this target" checkbox before it will run.

## Tech stack

- Kotlin, MVVM, Jetpack Compose, Material 3
- Retrofit + OkHttp for networking, Coroutines/Flow for async
- Hilt for dependency injection
- Room for local scan history
- Coil for image loading

## Optional API keys

The app works out of the box using free, keyless data sources (ip-api.com, Google DNS-over-HTTPS, RDAP). Two modules can be upgraded from demo mode to live data by supplying API keys as GitHub Actions secrets (`VIRUSTOTAL_API_KEY`, `VISION_API_KEY`) before building:

- `VIRUSTOTAL_API_KEY` — enables live threat intelligence and enriches IP risk scoring
- `VISION_API_KEY` — a Google Cloud Vision API key, enables live reverse image search

Without these keys, the corresponding screens clearly indicate demo mode and explain what's needed.

## Building the APK

This repo builds automatically via GitHub Actions on every push to `main` (see `.github/workflows/android-build.yml`). The debug APK is uploaded as a workflow artifact — download it from the Actions run summary page.

To build locally with Android Studio: open the project, let Gradle sync, then Build > Build APK(s).

## Legal & ethical use

This app is intended strictly for authorized, ethical cybersecurity research and education. Users must confirm authorization before scanning any target. Do not use this app to scan systems or accounts you do not own or have explicit permission to assess.
