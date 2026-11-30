# Ludu ভাই (Ludu Bhai) — Bangladesh & India Edition

> **"লুডু খেলি, খুশি থাকি"**  
> *Play Ludo, Stay Happy!*

A premium, production-quality native Android Ludo game built exclusively in **Java** with native Android XML layouts and custom **Android Canvas** graphics rendering. Specially designed for users in Bangladesh and India, optimized for low-to-mid-range Android devices as well as modern smartphones.

---

## 🌟 Key Features

- **Classic Board & Visuals**: Traditional 4-color Ludo board (Red, Green, Yellow, Blue) rendered dynamically with smooth animations and safe zone star markers.
- **Game Modes**:
  - **Local Pass & Play**: Play offline with 2, 3, or 4 human players on a single device.
  - **Play Against Computer AI**: Challenge intelligent AI bots across **Easy**, **Medium**, and **Hard** difficulty levels.
- **Configurable Rules Engine**: Customizable game rules (roll 6 to open token, max consecutive 6s rule, extra turn on capture, extra turn on home entry).
- **Responsive Layout Engine**: Dynamic pixel-perfect scaling supporting screen sizes from 4-inch, 4.5-inch, 5-inch to 6+ inch devices without clipping or proportion distortion.
- **Rich Audio & Haptics**: Realistic SoundPool sound effects for dice rolls, token movement, captures, home entries, and game victories with vibration feedback.
- **Bilingual Localization**: Full native support for **Bengali (বাংলা)** and **English** with seamless in-app runtime language switching.
- **Offline First**: 100% playable offline with zero mandatory internet requirements.
- **Monetization Ready**: Integrated AdMob SDK configuration and UI placeholders for future Banner and Interstitial ad placement without disrupting gameplay.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 17) |
| **UI Framework** | Android XML Layouts, `ConstraintLayout`, `CardView` |
| **Game Rendering** | Native Android `Canvas`, custom `GameBoardView` |
| **Audio** | Android `SoundPool` & `Vibrator` API |
| **Storage** | `SharedPreferences` & JSON state serialization |
| **Monetization Scope** | Google Mobile Ads SDK (AdMob integration ready) |

---

## 🚀 Getting Started & Build Instructions

### Prerequisites
- **Android Studio**: Jellyfish / Koala or newer
- **JDK**: Version 17 or higher
- **Android SDK**: API 21 (Android 5.0) minimum, API 34 target

### Build Project
```bash
./gradlew assembleDebug
```
The output APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

### Run on Emulator / Physical Device
```bash
./gradlew installDebug
```

---

## 📂 Project Structure

```
ludu--/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ludubhai/game/
│   │   │   │   ├── engine/       # Game Engine, Rules, Dice, AI, GameStateManager
│   │   │   │   ├── model/        # Player, Token, BoardPosition, GameMode
│   │   │   │   ├── ui/           # Activities, Views, Dialogs
│   │   │   │   └── util/         # SoundManager, VibrationManager, GamePreferences, LanguageHelper, AdManager
│   │   │   ├── res/              # Layouts, Drawables, Values (en, bn), Audio, Color schemes
│   │   │   └── AndroidManifest.xml
│   │   └── test/                 # Unit Tests for Game Logic & AI
├── README.md
├── TECHNICAL.md
├── DEVELOPER.md
├── CHANGELOG.md
└── TESTING.md
```

---

## 📜 Motto & Philosophy
**"লুডু খেলি, খুশি থাকি"**  
Bringing traditional South Asian gaming joy to every smartphone in Bangladesh & India.
