# JeevaBindu — Emergency Blood Donation App

JeevaBindu is a fully functional Android app that connects blood donors with emergency requests in rural healthcare settings. Built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Hilt**, **Firebase**, **Room**, and **Google Maps**.

## Tech Stack

| Layer | Technology |
|--------|------------|
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Repository pattern, Hilt DI |
| Auth | Firebase Phone OTP |
| Backend | Cloud Firestore, FCM |
| Local | Room (offline cache) |
| Maps | Google Maps Compose |
| i18n | English, Kannada, Hindi (`values`, `values-kn`, `values-hi`) |

## Project Structure

```
app/src/main/java/com/jeevabindu/app/
├── di/                 # Hilt modules
├── data/
│   ├── local/          # Room entities & DAOs
│   ├── remote/         # FCM service
│   └── repository/     # Auth, Firestore, Emergency, Offline
├── model/
├── ui/
│   ├── theme/
│   ├── components/
│   ├── screens/
│   └── viewmodel/
├── navigation/
├── chatbot/            # Rule-based AI + JSON knowledge base
├── localization/
└── utils/
```

## Features

- **Phone OTP login** with country code, resend, timeout handling, Firestore user registration
- **Dashboard** with emergency cards, SOS, search, hospitals, awareness, bottom nav, FAB
- **Donor search** with blood group filter, Haversine distance, call & I'M COMING
- **Health eligibility** (9 checks) with local history in Room
- **AI assistant** (rule-based, multilingual JSON, voice input, Firestore chat history)
- **FCM** emergency & announcement notifications
- **Settings**: dark mode, large font, village UI, accessibility, QR donor card, compatibility checker, admin panel
- **Offline mode** via Room cache when network is unavailable

## Firebase Setup

1. Create a project at [Firebase Console](https://console.firebase.google.com/).
2. Add Android app: package `com.jeevabindu.app`.
3. Download `google-services.json` → place in `app/`.
4. Enable **Authentication → Phone**, **Firestore**, **Cloud Messaging**.
5. Deploy rules: `firebase deploy --only firestore:rules` (use `firestore.rules` in project root).

### Firestore Collections

- `users/` — registered profiles
- `donors/` — searchable donor index
- `emergency_requests/` — active SOS & requests
- `notifications/` — FCM trigger payloads
- `chatbot_history/` — AI chat logs
- `blood_camps/` — optional camp listings

## SHA-1 Fingerprint (Phone Auth)

```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

Add SHA-1 and SHA-256 in Firebase Console → Project Settings → Your Android app.

For release builds, repeat with your release keystore.

## Google Maps API Key

1. Enable **Maps SDK for Android** in [Google Cloud Console](https://console.cloud.google.com/).
2. Create an API key restricted to your package + SHA-1.
3. Set in `gradle.properties`:

```properties
MAPS_API_KEY=your_key_here
```

## Build & Run

1. Open project in **Android Studio Hedgehog+**.
2. Sync Gradle (Android Studio will restore `gradlew` if missing).
3. Run on device/emulator (minSdk 24).

### Demo OTP (testing without SMS)

Use phone ending in `1234567890` with OTP `123456` when Firebase test numbers are configured, or add test numbers in Firebase Console → Authentication → Phone → Test numbers.

## Sample Test Data (Firestore)

| Role | Phone | Blood | Location |
|------|-------|-------|----------|
| Donor | 9876543210 | O+ | Rampura |
| Hospital | 9998887776 | — | Taluka Hospital |
| Admin | 8887776665 | AB- | District HQ |

## Security

- Input validation on login/register
- Firestore rules require authenticated users (see `firestore.rules`)
- App Check debug provider enabled for development

## License

Educational / internship project — JeevaBindu.
