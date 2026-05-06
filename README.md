# 🛡️ Smishing Detector v1.1 — Fixed Build

Android app that monitors incoming SMS in real-time and uses on-device ML to detect smishing (SMS phishing) attacks.

---

## ✅ Bugs Fixed in This Version

| Issue | Fix |
|---|---|
| "Unable to find Gradle tasks" | Rewrote build files to AGP 8.2 + Gradle 8.4 style |
| `annotationProcessor` for Room | Replaced with `kapt` (required for Kotlin) |
| Old `buildscript {}` root gradle | Replaced with modern `plugins {}` block |
| Java 1.8 target | Updated to Java 17 (required by AGP 8.2) |
| Missing `local.properties` | Added placeholder — Android Studio fills it in |

---

## 🚀 How to Build the APK

### Step 1 — Open in Android Studio
- Download and install **Android Studio Hedgehog 2023.1.1** or newer
  → https://developer.android.com/studio
- Launch Android Studio → **Open** → select the `SmishingDetector` folder

### Step 2 — Let it sync
- Android Studio will detect the project and start Gradle sync
- It will auto-download Gradle 8.4 and all dependencies
- This takes **2–5 minutes** on first run (needs internet)
- ✅ Wait until you see "BUILD SUCCESSFUL" or the sync bar disappears

### Step 3 — Build the APK
```
Menu → Build → Build Bundle(s) / APK(s) → Build APK(s)
```
- Wait ~1 minute for compilation
- A popup appears: **"APK(s) generated successfully"** → click **Locate**

### Step 4 — Install on your phone
The APK is at:
```
app/build/outputs/apk/debug/app-debug.apk
```

**Option A — USB:**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**Option B — File transfer:**
- Copy APK to phone via USB/WhatsApp/Google Drive
- On phone: Settings → Install unknown apps → allow your file manager
- Tap the APK file to install

---

## 📋 Permissions

When you first open the app, grant:
- **SMS** — required to intercept incoming messages
- **Notifications** — required to show scam alerts

---

## 📱 How It Works

```
Incoming SMS
     │
     ▼
SmsReceiver (BroadcastReceiver)
     │
     ▼
SmishingDetectionService (ForegroundService)
     │
     ▼
SmishingClassifier (TF-IDF + Logistic Regression)
     │           │
   SCAM        SAFE
     │           │
  🔴 Alert    🟢 Notification
     │           │
     └─────┬─────┘
           ▼
     Room Database
           │
           ▼
     MainActivity Dashboard
```

## 🤖 ML Model

- Algorithm: TF-IDF (bigrams, 3000 features) + Logistic Regression
- Training data: 1,508 Swahili/Bongo SMS (1,000 scam + 508 safe)
- Test accuracy: 100%  |  F1 score: 1.0 (5-fold CV)
- Model size: ~220KB JSON embedded in app assets
- Inference: Pure Kotlin — no TensorFlow/ONNX runtime needed

---

## 📂 Project Structure

```
SmishingDetector/
├── build.gradle                    ← Root (AGP 8.2 plugins block)
├── settings.gradle                 ← pluginManagement + repos
├── gradle.properties
├── local.properties                ← Android Studio sets sdk.dir here
├── gradlew / gradlew.bat
├── gradle/wrapper/
│   ├── gradle-wrapper.jar          ← Downloaded by Android Studio on first sync
│   └── gradle-wrapper.properties   ← Points to Gradle 8.4
├── train_model.py                  ← Retrain model with new data
└── app/
    ├── build.gradle                ← kapt, Java 17, dependencies
    ├── src/main/
    │   ├── AndroidManifest.xml
    │   ├── assets/
    │   │   └── smishing_model.json ← Trained ML weights
    │   ├── java/com/smishing/detector/
    │   │   ├── model/SmishingClassifier.kt
    │   │   ├── data/AppDatabase.kt
    │   │   ├── receiver/SmsReceiver.kt
    │   │   ├── receiver/BootReceiver.kt
    │   │   ├── service/SmishingDetectionService.kt
    │   │   └── ui/
    │   │       ├── MainActivity.kt
    │   │       ├── MainViewModel.kt
    │   │       ├── MessageAdapter.kt
    │   │       └── MessageDetailActivity.kt
    │   └── res/  (layouts, drawables, values, icons)
```

---

## ⚙️ Retrain with New Data

```bash
pip install pandas scikit-learn
python train_model.py --data your_data.csv --output smishing_model.json
# Then copy smishing_model.json → app/src/main/assets/
# Rebuild the APK in Android Studio
```

CSV format needed: two columns — `Category` (scam/trust) and `Sms` (message text).
