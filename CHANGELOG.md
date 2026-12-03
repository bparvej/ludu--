# Changelog — Ludu ভাই

All notable changes to **Ludu ভাই** will be documented in this file.

## [2.0.0] - Premium Gaming Experience Upgrade

### Added
- **Default Token Theme**: Set **Fun Candy 🍬** (`FUN_COLLECTION`) as default token collection.
- **New Board Themes**:
  - `Wooden Board 🪵` (Warm teak/oak wood texture background with polished grain borders)
  - `Space Galaxy 🌌` (Deep space cosmos background with glowing starlight grid)
- **New Token Collections**:
  - `Carved Wood 🪵` (Organic carved wooden game pieces with natural grain rings)
  - `Polished Marble 🔮` (Smooth polished marble stone tokens with glossy inner veins)
- **Premium Rewarded Ad Theme Unlocking**:
  - `Neon Gaming 🔒` board theme and `Neon Cyber 🔒` token theme require watching a short video ad to unlock permanently.
- **5 Selectable Board Themes**: `Classic`, `Classic Deluxe`, `Wooden Board`, `Nature Park`, `Royal Castle`, `Space Galaxy`, `Neon Gaming 🔒`.
- **6 Selectable Token Collections**: `Fun Candy 🍬 (Default)`, `Classic Glossy`, `Royal Gems`, `Carved Wood`, `Polished Marble`, `Neon Cyber 🔒`.
- **5 Selectable Dice Collections**: `Classic White`, `Royal Gold`, `Colorful Gaming`, `Neon Cyber`, `Minimal Flat`.
- **Token Movement Animations & Parabolic Jump Curves**: Smooth step-by-step movement with arc elevation (`sin(fraction * PI)`), soft landing shadow, and step dust trail.
- **Particle Effects Engine (`GameEffectsManager.java`)**: Selection pulse rings, capture star bursts, safe-zone sparkles, home entry flares, and victory confetti.
- **Audio & BGM Controls (`BgmManager.java`)**: Background music player with independent volume slider and mute toggle.
- **Redesigned Settings Screen (`SettingsActivity.java`)**: Categorized settings (Appearance, Animations & Speed, Audio & SFX/BGM Sliders, Haptics, Gameplay Rules, and Reset to Defaults with confirmation modal).

### Improved
- **Symmetrical Quadrant Controls**: Board and player court controls positioned symmetrically adjacent to all 4 courts (Red, Green, Yellow, Blue).
- **Target SDK**: Updated to Target SDK 36 and Minimum SDK 24.
