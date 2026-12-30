# PaisaTrack Android Companion

Native Android prototype for best-effort detection of eligible payment notifications from PhonePe, Google Pay and Paytm.

## Requirements
- Current stable Android Studio
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or newer

## Open and run
1. Open the android-companion folder in Android Studio.
2. Let Gradle sync and install the app on your Android phone.
3. Open PaisaTrack Companion and tap Enable notification access.
4. In Android Settings, enable notification access for PaisaTrack Companion.
5. Ensure PhonePe, Google Pay and Paytm notifications are enabled.
6. Complete a test payment and inspect the recent transactions list.

## Features
- Filters notifications from the three supported app package IDs.
- Attempts to parse rupee amount and clear incoming/outgoing payment wording.
- Stores app, amount, direction and timestamp locally.
- Filters likely duplicates and supports CSV sharing.
- Does not upload data or store raw notification text.

## Limitations and privacy
- Notification formats, languages and package IDs can change; detection is not guaranteed.
- Disabled, hidden, grouped, delayed or unclear notifications may not be captured.
- This is not a bank feed or complete statement.
- Android data is currently separate from website browser storage; sync is not implemented.
- Notification access is powerful. Never enter a UPI PIN, OTP, bank password or card credentials into this app.
