# BWP Saaf Shehar — Flutter Edition

**Tagline:** *Your City. Your Voice. Your Safety.*  
**City:** Bahawalpur, Punjab, Pakistan

## How to Open & Run in Android Studio

1. Download the project ZIP from AI Studio (`Settings -> Export as ZIP`) and extract it.
2. Open a terminal inside the extracted `flutter_bwp_saaf_shehar/` folder and ensure Android/iOS platform runner files exist for your local Flutter SDK:
   ```bash
   flutter create . --platforms=android
   flutter pub get
   ```
   *(Running `flutter create . --platforms=android` only generates any missing Gradle wrapper files while preserving `lib/`, `pubspec.yaml`, and `android/app/src/main/AndroidManifest.xml`.)*
3. In **Android Studio**, choose **File -> Open** and select the `flutter_bwp_saaf_shehar` folder.
4. Select an Android Emulator or physical device and click **Run** (`flutter run`).

## Key Implemented Systems

- **Demo Authentication & 7 Roles**: Citizen, Municipal Administrator, Department Officer, Field Supervisor, Police Administrator, Police Officer, Super Administrator, plus Quick Role Switcher & Citizen Registration with simulated OTP (`4829`).
- **Civic Services & Complaints**: All 14 municipal categories, `image_picker` photo upload, `geolocator` GPS, interactive Bahawalpur `flutter_map` pin picker, and 9-stage accountability timeline with before/after photos.
- **Public Safety & Stolen Property Reporting**: Borrowed-device victim binding, category-specific fields (Mobile IMEI 1/2 & serial; Vehicle registration, chassis & engine numbers), nearby safety alerts, and **"Report a Possible Sighting"** routed to police.
- **Online Police Station Auto-Selection**: Whenever a theft location is pinned on the map (or area/GPS selected), queries OpenStreetMap **Overpass API** (`amenity=police`) + **Nominatim** reverse geocoding, matches against Bahawalpur Thanas (Civil Lines, Kotwali, Baghdad-ul-Jadeed, Satellite Town, Cantt, Saddar) with Haversine distance, station phone numbers, and IGP `1787` / Police `15` escalation notice.
- **Live Bahawalpur AQI**: Fetches Open-Meteo Air Quality & Weather API with automatic, clearly badged offline sample fallback.
- **Local SQLite (`sqflite`) Persistence**: Pre-populated with 16 civic complaints, 11 theft reports, 6 sightings, notifications, and audit logs.
