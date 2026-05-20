# Vidya-Vahini 🚌
## Android App Development using GenAI - Project 101
### MindMatrix VTU Internship Program

---

## 📋 Project Overview
Vidya-Vahini is a "Student Commute Buddy" app — a crowdsourced bus status tracker for rural college students in Karnataka. When a student sees the bus at a landmark, they "Ping" the app. All other students on that route receive an instant update with ETA.

---

## 🚀 Setup Instructions

### Step 1: Open in Android Studio
1. Open Android Studio (Hedgehog or newer)
2. File → Open → Select the `VidyaVahini` folder
3. Wait for Gradle sync to complete

### Step 2: Run the App (Simulated Mode)
- The app runs fully WITHOUT Firebase in simulation mode
- Press ▶ Run to build and launch on emulator or device
- minSdk = 24 (Android 7.0+), tested on Android 14

### Step 3: Connect Real Firebase (Optional, for full marks)
1. Go to https://console.firebase.google.com
2. Create a new project: "VidyaVahini"
3. Add an Android app with package: `com.vidyavahini.app`
4. Download `google-services.json` → paste into `app/` folder
5. In `app/build.gradle`, uncomment the Firebase dependency lines
6. In `build.gradle` (project), uncomment the google-services plugin
7. In `BusRepository.kt`, replace the StateFlow simulation with:
```kotlin
FirebaseDatabase.getInstance()
    .getReference("pings/${ping.routeId}")
    .setValue(ping)
```

---

## 📁 Project Structure
```
app/src/main/java/com/vidyavahini/app/
├── MainActivity.kt              ← App entry point
├── data/
│   ├── Models.kt                ← BusRoute, BusPing, RouteStatus data classes
│   └── BusRepository.kt        ← Firebase simulation / real Firebase layer
├── viewmodel/
│   └── VidyaVahiniViewModel.kt ← State management (MVVM)
└── ui/
    ├── VidyaVahiniApp.kt        ← All Compose screens
    └── theme/
        └── Theme.kt             ← Material 3 green theme
```

---

## 🎯 Features Implemented
| Feature | Status |
|---------|--------|
| Route Selection Screen | ✅ Complete |
| Bus Ping (one-tap) | ✅ Complete |
| ETA Calculation | ✅ Complete |
| Route Line Map (horizontal) | ✅ Complete |
| Breakdown Report | ✅ Complete |
| Safe-Reach Notification | ✅ Complete |
| Firebase-ready architecture | ✅ Ready to connect |
| Lightweight UI | ✅ Works on low-end phones |

---

## 📊 Success Criteria Check
- [x] "Ping" updates status for all users on that route instantly (simulated → Firebase ready)
- [x] App allows "Report a Breakdown" to alert others
- [x] UI is lightweight and works on low-end smartphones (minSdk 24, Compose optimized)

---

## 🛠 Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM with StateFlow
- **Backend**: Firebase Realtime Database (simulated locally, ready to connect)
- **Min SDK**: 24 (Android 7.0)

---

## 👨‍💻 Developer Notes
- The ETA algorithm assumes ~8 minutes average travel time between stops (configurable)
- In production, add Firebase Auth so pings are tied to verified student accounts
- Add push notifications using Firebase Cloud Messaging (FCM) for real-time alerts
