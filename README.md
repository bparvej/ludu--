# Ludu ভাই (Ludu Bhai) — Premium Gaming Edition (V2.0)

> **"লুডু খেলি, খুশি থাকি"**  
> *Play Ludo, Stay Happy!*

A premium, production-quality native Android Ludo game built exclusively in **Java** with native Android XML layouts and custom **Android Canvas** graphics rendering. Specially designed for players in Bangladesh and India, featuring extensive board customization, animated token movements, particle effects, background music, and smart AI.

---

## 🌟 Key Features

- **7 Board Themes**: Classic, Classic Deluxe, Wooden Board, Nature Park, Royal Castle, Space Galaxy, and Neon Gaming (Ad-unlock).
- **6 Token Collections**: **Fun Candy 🍬 (Default)**, Classic Glossy Pawns, Royal Gems (Ruby, Emerald, Topaz, Sapphire), Carved Wood, Polished Marble, and Neon Cyber (Ad-unlock).
- **5 Dice Collections**: Classic White, Royal Gold, Colorful Gaming, Neon Cyber, and Minimal Flat.
- **Premium Theme Rewarded Ad Unlocking**: Watch a short video ad in Settings to permanently unlock `Neon Gaming` board and `Neon Cyber` token theme!
- **Token Jump Animations**: Smooth step-by-step token hopping with parabolic vertical arc elevation, landing shadows, and dust trails.
- **Particle & Celebration Effects Engine**: Token selection glow rings, capture star explosions, safe-zone sparkles, home-entry flares, and victory confetti.
- **2-Player Diagonal Corner Match**: Default 2-player mode pairs **লাল মিয়া (Red 0)** and **নয়া মিয়া (Yellow 2)** across opposite diagonal corners.
- **Default Player Names**:
  - Red: **লাল মিয়া**
  - Green: **সবুজ মেথলী**
  - Yellow: **নয়া মিয়া**
  - Blue: **চান মিয়া**
- **Symmetrical Quadrant Controls**: Player dice, roll button, and undo button positioned directly adjacent to each court corner.
- **Audio, BGM & Haptic Controls**: Independent SoundPool SFX volume, looping background music (`BgmManager.java`), and vibration feedback toggles.
- **Redesigned Settings Screen**: Categorized Settings with appearance selectors, movement speed (`Slow`, `Normal`, `Fast`), animation toggles, volume seekbars, rules toggles, and Reset to Defaults modal.
- **Bilingual Localization**: Full native support for **Bengali (বাংলা)** as primary default and **English** with seamless in-app runtime language switching.
- **Play Store Release Ready**: Signed Release APK and Android App Bundle (AAB) generated with version code 5 and target SDK 36.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 17) |
| **UI Framework** | Android XML Layouts, `ConstraintLayout`, `MaterialComponents` |
| **Game Rendering** | Native Android `Canvas`, custom `GameBoardView` |
| **Theme Engine** | `GameThemeManager`, `BoardTheme`, `TokenTheme`, `DiceTheme` |
| **Effects Engine** | Canvas Particle Engine (`GameEffectsManager.java`) |
| **Dice View** | Vector 3D `DiceView` with custom dice themes & roll animations |
| **Audio & Music** | `SoundPool` SFX, `MediaPlayer` BGM, `Vibrator` Haptics |
| **Storage** | `SharedPreferences` (`GamePreferences.java`) |
| **Monetization & Ads** | Google Mobile Ads SDK (`AdManager.java` - Banner, Interstitial & Rewarded) |

---

## 📂 Documentation

- [Feature Guide](docs/FEATURES.md)
- [Asset Management Guide](docs/ASSET_GUIDE.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [Settings & Preferences](docs/SETTINGS.md)
- [Testing & QA Matrix](docs/TESTING.md)
- [Play Store Release Guide](PLAY_STORE_RELEASE_GUIDE.md)
- [Changelog](CHANGELOG.md)
- [Developer Guide](DEVELOPMENT.md)

---

## 📜 Motto & Credits
**"লুডু খেলি, খুশি থাকি"**  
Developed by: **bparvej** ([https://bparvej.ami.bd/](https://bparvej.ami.bd/))  
© 2026 Ludu ভাই Team. All Rights Reserved.
