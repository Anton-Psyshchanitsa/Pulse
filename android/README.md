# Android local backend

The Android app reads events from the Spring backend at `/api/events` and stores the latest successful response in Room. The app does not start the backend, its database, or event ingestion; a running app by itself cannot provide live events. Start the backend and its PostgreSQL dependency, then verify that `GET /api/events?hours=168` returns HTTP 200 with a JSON array. An empty array is a successful response and means the backend currently has no matching events; a connection failure means the app cannot reach the backend.

Configure the backend root URL with the `PULSE_API_BASE_URL` Gradle property or environment variable. The default is `http://10.0.2.2:8080/`, which reaches the development computer from the standard Android emulator only. For example, build for that emulator with `.\gradlew :app:assembleDebug -PPULSE_API_BASE_URL=http://10.0.2.2:8080/`.

On a physical device, `10.0.2.2` does not refer to the development computer. Set `PULSE_API_BASE_URL` to the computer's LAN address (for example, `http://192.168.1.20:8080/`), and ensure the device and computer can communicate over the network and the firewall allows the backend port. An HTTPS URL can be supplied for deployed environments. Do not put credentials in this URL or check local secrets into the repository.

The app uses the backend Java 21 API contract independently from Android's Gradle JDK selection. Changing the backend runtime or Android Gradle JDK is not required to configure this endpoint.
