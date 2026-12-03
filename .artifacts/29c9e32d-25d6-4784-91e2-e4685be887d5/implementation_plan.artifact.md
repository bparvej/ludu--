# Implementation Plan — Ludu ভাই Premium Gaming Experience Upgrade (V2.0)

Upgrade the existing native Android **Ludu ভাই** Java application with multi-theme customization (5 board themes, 4 token collections, 5 dice collections), animated token movements with jump curves and particle effects, enhanced dice rolling animations, audio/BGM/haptic controls, comprehensive customization settings with live preview, and complete documentation.

---

## User Review Required

> [!NOTE]
> All upgrades maintain 100% compatibility with existing Java native architecture, AGP 8.4.0, compileSdk 36, minSdk 24, targetSdk 36, AdMob integrations, and Ludo game rules.

> [!IMPORTANT]
> The theme system is driven dynamically in Canvas/Views and persistent SharedPreferences (`GamePreferences.java`) without breaking existing 15x15 board grid coordinates, token movement paths, safe stars, or 2-player diagonal corner pairing (**লাল মিয়া** vs **নয়া মিয়া**).

---

## Proposed Changes

### Core Theme & Asset Architecture (`com.ludubhai.game.theme` & `util`)

#### [NEW] `BoardTheme.java`
- Enum defining `CLASSIC`, `CLASSIC_DELUXE`, `NATURE_PARK`, `ROYAL_CASTLE`, `NEON_GAMING`.
- Provides color palettes (board background, cell background, borders, player quadrant home bases, path cells, star accents, center crown design).

#### [NEW] `TokenTheme.java`
- Enum defining `CLASSIC_GLOSSY`, `ROYAL_COLLECTION`, `FUN_COLLECTION`, `NEON_COLLECTION`.
- Provides 2.5D rendering styles, gradient specs, highlight gloss, metallic bezel colors, and edge shadows for all 4 player colors (`RED`, `GREEN`, `YELLOW`, `BLUE`).

#### [NEW] `DiceTheme.java`
- Enum defining `CLASSIC_WHITE`, `ROYAL_GOLD`, `COLORFUL_GAMING`, `NEON`, `MINIMAL_FLAT`.
- Defines body background gradients, border stroke, dot pip color, and roll glow highlights.

#### [NEW] `ParticleEffect.java` & `GameEffectsManager.java`
- Lightweight particle physics engine handling token selection pulse rings, step movement trails, capture star bursts, safe-zone sparkles, six-roll celebrations, home entry flares, and victory confetti.

#### [MODIFY] [GamePreferences.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/util/GamePreferences.java)
- Add preference keys & methods for:
  - Board Theme (`CLASSIC`, `CLASSIC_DELUXE`, `NATURE_PARK`, `ROYAL_CASTLE`, `NEON_GAMING`)
  - Token Collection (`CLASSIC_GLOSSY`, `ROYAL_COLLECTION`, `FUN_COLLECTION`, `NEON_COLLECTION`)
  - Dice Collection (`CLASSIC_WHITE`, `ROYAL_GOLD`, `COLORFUL_GAMING`, `NEON`, `MINIMAL_FLAT`)
  - Animation Controls: Animations Enabled (boolean), Movement Speed (`SLOW` 350ms, `NORMAL` 200ms, `FAST` 100ms per cell step), Dice Animation (boolean), Particle Effects (boolean), Victory Animation (boolean)
  - Audio Controls: SFX Enabled & Volume (0-100), Background Music (BGM) Enabled & Volume (0-100)
  - Haptic Feedback Enabled (boolean)
  - `resetToDefaults()` method with default values.

#### [MODIFY] [SoundManager.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/util/SoundManager.java)
- Add SoundPool effects for dice roll, dice landing, token step hop, token capture impact, safe zone chime, home enter, and victory fanfare.
- Add background music (`MediaPlayer` BGM loop) with independent volume control and Mute/Unmute state.

#### [MODIFY] [VibrationManager.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/util/VibrationManager.java)
- Add haptic feedback methods for dice roll, token landing, capture impact, and victory. Guarded by `preferences.isHapticEnabled()`.

---

### View & UI Enhancements

#### [MODIFY] [GameBoardView.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/ui/view/GameBoardView.java)
- Render active `BoardTheme` palette (Classic, Classic Deluxe, Nature Park, Royal Castle, Neon Gaming).
- Render active `TokenTheme` (Classic Glossy 2.5D pawns, Royal Gold/Gems, Fun Candy shapes, Neon Glowing edge pieces).
- Animate token movement with parabolic jump curve (vertical arc displacement `sin(fraction * PI)`), landing shadow, step particles, capture impact burst, safe zone sparkle, and home entry flare.
- Render selection glow rings and pulsing bounce on active movable tokens.
- Integrate movement speed setting (`SLOW`, `NORMAL`, `FAST`).

#### [MODIFY] [DiceView.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/ui/view/DiceView.java)
- Render active `DiceTheme` style (Classic White, Royal Gold, Colorful Gaming, Neon, Minimal Flat).
- Enhanced 3D shuffle roll animation with rotation, scale bounce, dice shaking, landing snap, and 6-roll golden aura celebration.

#### [MODIFY] [SettingsActivity.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/ui/SettingsActivity.java) & `activity_settings.xml`
- Redesign Settings screen into organized sections:
  1. **Appearance**: Board Theme Spinner/Chips, Token Collection Spinner/Chips, Dice Collection Spinner/Chips, and Live Theme Preview Card.
  2. **Animation**: Enable Animations Switch, Movement Speed Selector (Slow, Normal, Fast), Particle Effects Switch.
  3. **Audio**: SFX Toggle & Volume Slider, Background Music Toggle & Volume Slider.
  4. **Feedback**: Haptic Feedback Toggle.
  5. **Gameplay Rules**: Entry 6, Max 3 Sixes, Extra Turn Capture, Extra Turn Home switches.
  6. **Reset**: Reset to Defaults button with confirmation dialog.

#### [MODIFY] [GameActivity.java](file:///C:/Users/parvej/StudioProjects/ludu--/app/src/main/java/com/ludubhai/game/ui/GameActivity.java)
- Apply theme managers, audio/BGM lifecycle, haptic triggers, and real-time settings update on activity resume.

---

### Documentation Suite

#### [NEW/UPDATE] Complete Documentation Files
- `README.md`
- `docs/FEATURES.md`
- `docs/ASSET_GUIDE.md`
- `docs/ARCHITECTURE.md`
- `docs/SETTINGS.md`
- `docs/TESTING.md`
- `CHANGELOG.md`
- `DEVELOPMENT.md`

---

## Verification Plan

### Automated Tests
- Run unit test suite `./gradlew.bat test` verifying `GameEngineTest`, `DiceManagerTest`, `ComputerPlayerTest`, and `GameRulesTest`.

### Manual & UI Verification
- Build and run signed release and debug builds on the emulator.
- Test board themes: Classic, Classic Deluxe, Nature Park, Royal Castle, Neon Gaming.
- Test token collections: Classic Glossy, Royal Collection, Fun Collection, Neon Collection across all 4 player colors.
- Test dice collections: Classic White, Royal Gold, Colorful Gaming, Neon, Minimal Flat.
- Test token jump curves, capture particle bursts, six-celebrations, BGM/SFX audio sliders, and Reset to Defaults in Settings.
