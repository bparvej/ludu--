# Settings & User Preferences Specification — Ludu ভাই

This document details all user preference settings, default values, persistence mechanisms, and reset functionality in **Ludu ভাই**.

---

## 📋 Settings Inventory

| Preference Key | Type | Default Value | Description |
| :--- | :--- | :--- | :--- |
| `board_theme` | String | `"CLASSIC"` | Active board theme (`CLASSIC`, `CLASSIC_DELUXE`, `NATURE_PARK`, `ROYAL_CASTLE`, `NEON_GAMING`) |
| `token_theme` | String | `"CLASSIC_GLOSSY"` | Active token style (`CLASSIC_GLOSSY`, `ROYAL_COLLECTION`, `FUN_COLLECTION`, `NEON_COLLECTION`) |
| `dice_theme` | String | `"CLASSIC_WHITE"` | Active dice design (`CLASSIC_WHITE`, `ROYAL_GOLD`, `COLORFUL_GAMING`, `NEON`, `MINIMAL_FLAT`) |
| `animations_enabled` | Boolean | `true` | Enable/disable step movement animations |
| `movement_speed` | String | `"NORMAL"` | Token movement speed (`SLOW`: 350ms, `NORMAL`: 200ms, `FAST`: 100ms per cell) |
| `dice_animation_enabled` | Boolean | `true` | Enable 3D dice roll animation |
| `particle_effects_enabled` | Boolean | `true` | Enable step trails, capture bursts, safe sparkles, victory confetti |
| `victory_animation_enabled` | Boolean | `true` | Enable confetti fireworks on player win |
| `sound_enabled` | Boolean | `true` | Enable SoundPool SFX |
| `sfx_volume` | Integer | `100` | Sound effects volume (0 - 100) |
| `bgm_enabled` | Boolean | `true` | Enable background music |
| `bgm_volume` | Integer | `70` | Background music volume (0 - 100) |
| `vibration_enabled` | Boolean | `true` | Enable haptic vibration feedback |
| `rule_entry_six` | Boolean | `true` | Require rolling a 6 to enter token from base |
| `rule_max_sixes` | Boolean | `true` | Max 3 consecutive 6s rule (skips turn) |
| `rule_extra_turn_capture` | Boolean | `true` | Award extra turn on capturing opponent token |
| `rule_extra_turn_home` | Boolean | `true` | Award extra turn when token reaches final home |

---

## 🔄 Reset to Defaults

Tapping **"Reset to Defaults"** (`btn_reset_defaults`) in `SettingsActivity` prompts an `AlertDialog` confirmation. On confirmation, `preferences.resetToDefaults()` restores all preference keys to factory defaults.
