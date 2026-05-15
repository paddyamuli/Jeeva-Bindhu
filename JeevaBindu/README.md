# Jeeva-Bindu

Jeeva-Bindu is a Kotlin, Jetpack Compose, MVVM Android app for rapid blood donor discovery at rural and taluka-level hospitals.

## Project Structure

- `app/src/main/java/com/pradeep/jeevabindu/model`: Firestore and Realtime Database models.
- `firebase`: Firebase service wrapper and FCM service.
- `repository`: Repository layer for Auth, Firestore, Realtime Database, notifications, and donors.
- `viewmodel`: StateFlow-backed ViewModels for each screen.
- `navigation`: Navigation Compose graph and routes.
- `screens`: Compose screens.
- `components`: Reusable healthcare dashboard UI components.
- `utils`: validation, topic formatting, and 90-day eligibility logic.

## Firebase Setup

1. Open this folder in Android Studio.
2. Keep the package name as `com.pradeep.jeevabindu`.
3. `app/google-services.json` has been copied from the provided Firebase config.
4. In Firebase Console enable:
   - Authentication
     - Open `Authentication > Sign-in method`.
     - Enable `Anonymous` provider. The demo uses the mobile number as the app account ID and Anonymous auth only as a Firebase backend session.
   - Firestore Database
   - Realtime Database
   - Cloud Messaging
   - Storage
5. Deploy rules:
   - Firestore: `firestore.rules`
   - Realtime Database: `database.rules.json`

## Login Without OTP

The app does not use SMS OTP, so billing is not required.

- Register with a 10 digit mobile number.
- The user is stored in Firestore under `users/{mobileNumber}`.
- Login uses that registered mobile number directly.
- Admins can send emergency alerts; matching donors see them in the dashboard and can tap `I'm Coming`.

## Notification Flow

The Android app subscribes donors to blood group and location topics, for example:

- `O_negative`
- `O_negative_Angondhalli`
- `B_positive_Kolar`

When an admin posts an emergency, the app stores an `emergency_alerts` document, creates a notification record, and updates Realtime Database live status. Actual topic push sending should be performed by a trusted Firebase Cloud Function or backend using the Firebase Admin SDK, because client apps must not hold server keys.

## Build

Use Android Studio or run:

```powershell
$env:GRADLE_USER_HOME='.gradle'
.\gradlew.bat assembleDebug
```

If a Gradle wrapper is not present on your machine, Android Studio can import the project and create/use the wrapper automatically.

## Final Testing Steps

1. Register one Donor and one Admin/Hospital account.
2. Confirm login persists after app restart.
3. From Admin, create an `O+` emergency for a town.
4. Confirm matching donor sees the alert.
5. Open the alert and tap `I'm Coming`.
6. Confirm the response count updates in real time and the button disables for that donor.
7. Check Donation Tracker: donors are eligible after 90 days from last donation.
8. Turn donor availability off and confirm admin filtering excludes unavailable donors.
