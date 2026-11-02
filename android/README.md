# Android local backend

The Android app reads events from the Spring backend at `/api/events` and stores the latest successful response in Room. The app does not start the backend, its database, or event ingestion; a running app by itself cannot provide live events. Start the backend and its PostgreSQL dependency, then verify that `GET /api/events?hours=168` returns HTTP 200 with a JSON array. An empty array is a successful response and means the backend currently has no matching events; a connection failure means the app cannot reach the backend.

Configure the backend root URL with the `PULSE_API_BASE_URL` Gradle property or environment variable. The default is `http://10.0.2.2:8080/`, which reaches the development computer from the standard Android emulator only. For example, build for that emulator with `.\gradlew :app:assembleDebug -PPULSE_API_BASE_URL=http://10.0.2.2:8080/`.

On a physical device, `10.0.2.2` does not refer to the development computer. Connect both devices to the same Wi-Fi, find the computer's Wi-Fi IPv4 address with `ipconfig`, and install a build configured with that address, for example:

```powershell
.\gradlew.bat :app:installDebug -PPULSE_API_BASE_URL=http://192.168.1.20:8080/
```

Replace `192.168.1.20` with the computer's current Wi-Fi IPv4 address. If Windows Firewall blocks the backend, add an inbound TCP 8080 rule restricted to the local subnet (run PowerShell as Administrator):

```powershell
New-NetFirewallRule -DisplayName "Pulse backend TCP 8080" -Direction Inbound -Action Allow -Protocol TCP -LocalPort 8080 -RemoteAddress LocalSubnet -Profile Public
```

An HTTPS URL can be supplied for deployed environments. Do not put credentials in this URL or check local secrets into the repository.

The app uses the backend Java 21 API contract independently from Android's Gradle JDK selection. Changing the backend runtime or Android Gradle JDK is not required to configure this endpoint.

The map provides independently enabled event layers for hazards, conflicts, humanitarian events, and other event types. Layer selection affects map markers only; timeline data and the shared category filters are unchanged.

Tap an individual map marker or timeline card to open event details.

Event notifications are generated after a successful refresh when newly received events meet the selected severity. Android notification permission and the in-app setting are both required. This is refresh-based local alerting, not remote push delivery while the app is inactive.

## ORBIT map imagery

The ORBIT globe uses bundled textures and Three.js assets rather than downloading map tiles. Its visual interface works offline; refreshing the event feed still requires access to the configured Pulse backend, while the app can display events already saved in Room.

## ORBIT WebView

The ORBIT page and its Three.js modules and textures are bundled under `app/src/main/assets/orbit/`; the page loads through AndroidX `WebViewAssetLoader` and does not require a CDN. The WebView receives the filtered event snapshot from the app's Room/API-backed feed through a narrow JavaScript bridge. It does not fetch events itself. Selecting “Подробнее” opens the existing native event-details sheet. The interface and globe render offline; event freshness depends on the latest data available to the app.
