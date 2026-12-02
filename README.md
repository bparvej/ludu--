# Ludu ভাই (Ludu Bhai) — Bangladesh & India Edition

> **"লুডু খেলি, খুশি থাকি"**  
> *Play Ludo, Stay Happy!*

A premium, production-quality native Android Ludo game built exclusively in **Java** with native Android XML layouts and custom **Android Canvas** graphics rendering. Specially designed for players in Bangladesh and India, optimized for low-to-mid-range Android devices as well as modern smartphones.

---

## 🌟 Key Features

- **Traditional Default Player Pairing**: Default 2-player mode pairs **লাল মিয়া (Red, Player 1)** at Top-Left and **নয়া মিয়া (Yellow, Player 2)** at Bottom-Right for authentic diagonal opposite corner gameplay.
- **Default Player Names**:
  - Red: **লাল মিয়া**
  - Green: **সবুজ মেথলী**
  - Yellow: **নয়া মিয়া**
  - Blue: **চান মিয়া**
- **Traditional 4-Color Board with Golden Crown Watermark**: Classic Ludo board (Red, Green, Yellow, Blue) with dynamic 1:1 aspect ratio scaling, gold-trimmed quadrants, and a central royal crown watermark.
- **Sparkling 3D Gem / Diamond Tokens**: Multi-faceted ruby, emerald, topaz, and sapphire gem tokens with metallic gold borders and glossy highlight reflections.
- **Game Modes**:
  - **Local Pass & Play**: Play offline with 2, 3, or 4 human players on a single device.
  - **Play Against Computer AI**: Challenge intelligent AI bots across **Easy**, **Medium**, and **Hard** difficulty levels with smooth animated moves.
- **Quadrant-Adjacent Player Controls**: Each player's 3D vector dice, roll button, and undo button are placed directly adjacent to their own court for ergonomic local play.
- **Gaming-Styled Rewarded Undo Dialog**: Custom dark-themed gaming modal prompting users to watch a video ad before executing an undo move.
- **Interstitial Ads on Match Exit**: Serves an interstitial ad upon quitting a game or returning to the main menu after game over.
- **Automated Gameplay Helpers**:
  - **Auto-Move**: Automatically moves a token when only 1 valid move option is available after rolling.
  - **Auto-Shift Turn**: Automatically shifts turn to the next player when no valid moves exist.
- **Audio & Haptic Effects**: Realistic multi-impact dice cup roll sound, token movement step pops, capture sweeps, home entry chimes, and victory fanfare with vibration feedback.
- **Bilingual Localization**: Full native support for **Bengali (বাংলা)** as primary default and **English** with seamless in-app runtime language switching.
- **Play Store Release Ready**: Signed Release APK and Android App Bundle (AAB) generated and signed with a secure 2048-bit RSA release keystore.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 17) |
| **UI Framework** | Android XML Layouts, `ConstraintLayout`, `MaterialComponents` |
| **Game Rendering** | Native Android `Canvas`, custom `GameBoardView` |
| **Dice View** | Vector-based 3D dot/pip `DiceView` with idle/roll animations |
| **Audio & Haptics** | Android `SoundPool` & `Vibrator` API |
| **Storage** | `SharedPreferences` & JSON state serialization |
| **Monetization & Ads** | Google Mobile Ads SDK (`AdManager.java` - Banner, Interstitial & Rewarded) |

---

## 🚀 Build & Release Artifacts

### Build Debug APK
```bash
./gradlew.bat assembleDebug
```

### Build Signed Play Store Release APK & AAB
```bash
./gradlew.bat bundleRelease assembleRelease
```

Output artifacts:
- **Signed Release AAB**: `app/build/outputs/bundle/release/app-release.aab`
- **Signed Release APK**: `app/build/outputs/apk/release/app-release.apk`
- **Keystore**: `keystore/ludubhai_release.jks`
- **Keystore Credentials**: `keystore/keystore.properties`

---

## 📂 Project Structure

```
ludu--/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ludubhai/game/
│   │   │   │   ├── ads/          # Centralized AdManager (Banner, Interstitial, Rewarded)
│   │   │   │   ├── engine/       # Game Engine, Rules, Dice, AI, GameStateManager
│   │   │   │   ├── model/        # Player, Token, BoardPosition, GameMode
│   │   │   │   ├── ui/           # Activities, Views (GameBoardView, DiceView), Dialogs (UndoAdDialog, PauseDialog)
│   │   │   │   └── util/         # SoundManager, VibrationManager, GamePreferences, LanguageHelper, NetworkUtils
│   │   │   ├── res/              # Layouts, Drawables, Values (en, bn), Audio, Vector Icons
│   │   │   └── AndroidManifest.xml
│   │   └── test/                 # Unit Tests for Game Logic & AI
├── keystore/                     # Release Keystore & Credentials
├── screenshots/                  # High-Res Screenshots & Preview Sheets
├── README.md
├── TECHNICAL.md
├── DEVELOPER.md
├── CHANGELOG.md
├── TESTING.md
└── DESIGN_SYSTEM.md
```

---

## 📜 Motto & Philosophy
**"লুডু খেলি, খুশি থাকি"**  
Bringing traditional South Asian gaming joy to every smartphone in Bangladesh & India.
