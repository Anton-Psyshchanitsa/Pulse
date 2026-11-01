# Android local backend

The Android app reads events from the Spring backend at `/api/events` and stores the latest successful response in Room. The app does not start the backend, its database, or event ingestion; a running app by itself cannot provide live events. Start the backend and its PostgreSQL dependency, then verify that `GET /api/events?hours=168` returns HTTP 200 with a JSON array. An empty array is a successful response and means the backend currently has no matching events; a connection failure means the app cannot reach the backend.

Configure the backend root URL with the `PULSE_API_BASE_URL` Gradle property or environment variable. The default is `http://10.0.2.2:8080/`, which reaches the development computer from the standard Android emulator only. For example, build for that emulator with `.\gradlew :app:assembleDebug -PPULSE_API_BASE_URL=http://10.0.2.2:8080/`.

On a physical device, `10.0.2.2` does not refer to the development computer. Set `PULSE_API_BASE_URL` to the computer's LAN address (for example, `http://192.168.1.20:8080/`), and ensure the device and computer can communicate over the network and the firewall allows the backend port. An HTTPS URL can be supplied for deployed environments. Do not put credentials in this URL or check local secrets into the repository.

The app uses the backend Java 21 API contract independently from Android's Gradle JDK selection. Changing the backend runtime or Android Gradle JDK is not required to configure this endpoint.

The map provides independently enabled event layers for hazards, conflicts, humanitarian events, and other event types. Layer selection affects map markers only; timeline data and the shared category filters are unchanged.

Tap an individual map marker or timeline card to open event details.

Event notifications are generated after a successful refresh when newly received events meet the selected severity. Android notification permission and the in-app setting are both required. This is refresh-based local alerting, not remote push delivery while the app is inactive.

The map home screen uses the first native ORBIT-style layout: live counts and the compact event feed are derived only from the current Pulse event list, and selecting a feed item opens its event details. The map is still the existing MapLibre map; the interactive 3D globe is a later implementation stage.

## Map tiles

The current online map uses raster tiles from the OpenStreetMap Foundation tile service. The map displays OpenStreetMap attribution and links to its copyright and licence information. Pulse sends a stable application User-Agent and uses HTTP response caching; it does not prefetch tiles or provide offline-region downloads.

OpenStreetMap data is open, but `tile.openstreetmap.org` is a community-funded, best-effort service without an SLA. Its usage policy permits normal interactive viewing subject to the policy, but access may be blocked if usage harms the service. This is suitable for development and low-volume evaluation, not a guaranteed production tile service. Review https://operations.osmfoundation.org/policies/tiles/ and https://www.openstreetmap.org/copyright before distribution. Plan to move to a provider with an explicit application plan if production traffic requires guaranteed availability or predictable capacity.
