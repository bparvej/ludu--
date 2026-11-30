# Developer Guide — Ludu ভাই

## 1. Development Environment

- **IDE**: Android Studio (Jellyfish / Koala or newer recommended).
- **JDK**: Java 17 (compile & target compatibility set to 17).
- **Gradle**: 8.7 with AGP 8.4.0.
- **Android SDK**: Min SDK 21, Target SDK 34.

---

## 2. Codebase Structure & Conventions

- **Language Constraint**: **Strictly Java ONLY**. No Kotlin, No Flutter, No React Native, No WebViews.
- **Package Name**: `com.ludubhai.game`
- **Naming Conventions**:
  - Class Names: PascalCase (e.g. `GameBoardView`, `GameEngine`).
  - Variables/Methods: camelCase (e.g. `rollDice()`, `currentPlayerIndex`).
  - Constants: UPPER_SNAKE_CASE (e.g. `MAX_PLAYERS`, `STATE_DICE_ROLL_WAIT`).
  - Layout XML: snake_case prefixed by screen (e.g. `activity_game.xml`, `dialog_game_result.xml`).

---

## 3. How to Build & Run

### Command Line
```bash
# Clean build
./gradlew clean

# Assemble Debug APK
./gradlew assembleDebug

# Run Unit Tests
./gradlew test
```

---

## 4. How to Add New Game Features

### Adding a New Rule
1. Open `com.ludubhai.game.engine.GameRules.java`.
2. Add a new configuration property (e.g., `boolean allowOneToOpen`).
3. Update `com.ludubhai.game.util.GamePreferences.java` to persist rule state.
4. Bind preference to UI switch in `com.ludubhai.game.ui.SettingsActivity.java`.

### Adding a New Sound
1. Place raw sound file (.wav/.ogg) into `app/src/main/res/raw/`.
2. Update `com.ludubhai.game.util.SoundManager.java` sound ID constants and `loadSounds()`.

### Adding a New Language
1. Create `app/src/main/res/values-<lang>/strings.xml`.
2. Add translated strings corresponding to keys in `values/strings.xml`.
