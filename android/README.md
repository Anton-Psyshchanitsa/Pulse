# Android local backend

The Android app reads events from the Spring backend at `/api/events` and stores the latest successful response in Room. The app requests up to 62 days so its default two-calendar-month timeline filter has enough data. The app does not start the backend, its database, or event ingestion; a running app by itself cannot provide live events. Start the backend and its PostgreSQL dependency, then verify that `GET /api/events?hours=1488` returns HTTP 200 with a JSON array. An empty array is a successful response and means the backend currently has no matching events; a connection failure means the app cannot reach the backend.

Configure the backend root URL with the `PULSE_API_BASE_URL` Gradle property or environment variable. The debug default is `http://127.0.0.1:8080/`, intended for a physical device connected with ADB reverse. In PowerShell, run `adb reverse tcp:8080 tcp:8080` after connecting the device, then build/install with `.\gradlew.bat :app:installDebug`. Repeat the reverse command after reconnecting ADB or the device.

For the standard Android emulator, override the default because `127.0.0.1` refers to the emulator itself:

```powershell
.\gradlew.bat :app:installDebug -PPULSE_API_BASE_URL=http://10.0.2.2:8080/
```

An HTTPS URL can be supplied for deployed environments. Do not put credentials in this URL or check local secrets into the repository.

The app uses the backend Java 21 API contract independently from Android's Gradle JDK selection. Changing the backend runtime or Android Gradle JDK is not required to configure this endpoint.

The map provides independently enabled event layers for hazards, conflicts, humanitarian events, and other event types. Layer selection affects map markers only; timeline data and the shared category filters are unchanged.

Tap a globe event or timeline card to open a separate MapLibre event-detail
screen centered on that event and marked with its location. On the detail map,
tap a nearby-event marker to smoothly recenter the map and transition to its
event details.

Event notifications are generated after a successful refresh when newly received events meet the selected severity. Android notification permission and the in-app setting are both required. This is refresh-based local alerting, not remote push delivery while the app is inactive.

## ORBIT map imagery

The ORBIT globe uses bundled textures and Three.js assets rather than downloading map tiles. It also bundles simplified Natural Earth 1:50m country boundaries and major populated places; data provenance and limitations are documented in `app/src/main/assets/orbit/data/DATA_SOURCES.md`. Its visual interface works offline; refreshing the event feed still requires access to the configured Pulse backend, while the app can display events already saved in Room.

The event-detail map uses MapLibre Android SDK `11.8.0` with the OpenFreeMap Liberty style and displays attribution for OpenStreetMap and OpenMapTiles. OpenFreeMap's current terms permit limited offline regions (up to 3,000 tiles or 50 MB per download, with no more than four concurrent requests); the app does not yet request or validate offline regions. Its existing 50 MB HTTP cache is not an offline-region manager, and offline behavior has not been verified.

## ORBIT WebView

The ORBIT page, its Three.js modules and textures, and Natural Earth geography assets are bundled under `app/src/main/assets/orbit/`; the page loads through AndroidX `WebViewAssetLoader` and does not require a CDN. The WebView receives the filtered event snapshot from the app's Room/API-backed feed through a narrow JavaScript bridge. It does not fetch events itself. Selecting an event opens the native MapLibre event-detail screen. The globe render offline; event freshness depends on the latest data available to the app.
