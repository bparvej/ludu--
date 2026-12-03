# Developer Guide — Ludu ভাই

## 1. Development Environment & Specifications

- **IDE**: Android Studio (Jellyfish / Koala or newer recommended).
- **JDK**: Java 17 (compile & target compatibility set to 17).
- **Gradle**: 8.7 with AGP 8.4.0.
- **Android SDK**: Min SDK 24, Compile SDK 36, Target SDK 36.

---

## 2. Project Architecture

- **Language Constraint**: **Strictly Java ONLY** with native Android XML layouts.
- **Theme Manager (`com.ludubhai.game.theme.GameThemeManager`)**: Centralized manager for Board, Token, and Dice themes.
- **Effects Engine (`com.ludubhai.game.theme.GameEffectsManager`)**: Canvas particle physics engine for jump trails, bursts, sparkles, confetti.
- **GameBoardView**: Custom Canvas View rendering 15x15 Ludo board, active board theme, active token collection, and parabolic jump step animations.
- **DiceView**: Custom View rendering 3D dot pips, active dice theme, idle pulse, and 3D shuffle roll animation.
- **GameEngine**: Turn state machine, rule evaluation, 2-player diagonal corner placement (লাল মিয়া vs নয়া মিয়া), and undo snapshot stack.

---

## 3. How to Build & Run

### Assemble Debug APK
```bash
./gradlew.bat assembleDebug
```

### Build Signed Release AAB & APK
```bash
./gradlew.bat bundleRelease assembleRelease
```

### Run Unit Tests
```bash
./gradlew.bat test
```
