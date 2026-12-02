# Developer Guide — Ludu ভাই

## 1. Development Environment & Specifications

- **IDE**: Android Studio (Jellyfish / Koala or newer recommended).
- **JDK**: Java 17 (compile & target compatibility set to 17).
- **Gradle**: 8.7 with AGP 8.4.0.
- **Android SDK**: Min SDK 24, Compile SDK 36, Target SDK 36.

---

## 2. Release Keystore & Code Signing

The production release signing configuration is stored in `keystore/` (see [`keystore/KEYSTORE_INSTRUCTIONS.md`](file:///C:/Users/parvej/StudioProjects/ludu--/keystore/KEYSTORE_INSTRUCTIONS.md)):

| Property | Value |
| :--- | :--- |
| **Keystore File** | `keystore/ludubhai_release.jks` |
| **Keystore Configuration** | `keystore/keystore.properties` |
| **Key Alias** | `ludubhai_key` |
| **Store Password** | `ludubhaipassword` |
| **Key Password** | `ludubhaipassword` |

---

## 3. How to Build & Package

### Assemble Debug APK
```bash
./gradlew.bat assembleDebug
```

### Build Signed Release AAB & APK for Play Store
```bash
./gradlew.bat bundleRelease assembleRelease
```

### Run Unit Test Suite
```bash
./gradlew.bat test
```

---

## 4. Key Architecture Patterns

- **Language Constraint**: **Strictly Java ONLY** with native Android XML layouts.
- **AdManager (`com.ludubhai.game.ads.AdManager`)**: Centralized manager for Banner, Interstitial, and Rewarded ads.
- **GameBoardView**: Custom Canvas View rendering 15x15 Ludo board, 3D gem tokens, and crown watermark.
- **DiceView**: Custom View rendering vector 3D dot pips, breathing idle pulse, and roll animation.
- **GameEngine**: Turn state machine, rule evaluation, 2-player diagonal corner placement (লাল মিয়া vs নয়া মিয়া), and undo snapshot stack.
