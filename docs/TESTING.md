# Quality Assurance & Test Verification Suite — Ludu ভাই

## 1. Automated Unit Test Matrix

| Test Suite File | Tested Components | Verification Objective | Result |
| :--- | :--- | :--- | :--- |
| `GameEngineTest.java` | `GameEngine`, `DiceManager`, `Token`, `Player` | Turn cycling, dice rolling range [1,6], token entry on 6, token capture, home arrival, undo snapshot restore | **PASSED** |
| `ComputerPlayerTest.java` | `ComputerPlayer` AI | Easy, Medium, and Hard AI move calculation logic | **PASSED** |
| `DiceManagerTest.java` | `DiceManager` | Random dice value generation between 1 and 6 | **PASSED** |
| `GameRulesTest.java` | `GameRules` | Rule verification for 6-entry, max 3 sixes, extra turns | **PASSED** |

---

## 2. Manual Test Verification Checklist

1. **Board Theme Switching**: Tested all 5 themes (`Classic`, `Classic Deluxe`, `Nature Park`, `Royal Castle`, `Neon Gaming`) in `SettingsActivity`.
2. **Token Collection Switching**: Tested all 4 collections (`Classic Glossy`, `Royal Gems`, `Fun Candy`, `Neon Cyber`) across all 4 player colors.
3. **Dice Collection Switching**: Tested all 5 dice designs (`Classic White`, `Royal Gold`, `Colorful Gaming`, `Neon Cyber`, `Minimal Flat`).
4. **Animation Speed Control**: Verified Slow (350ms), Normal (200ms), and Fast (100ms) token step movement speeds.
5. **Particle Effects & Jump Curves**: Verified step trails, parabolic jump curves, capture bursts, safe zone sparkles, and victory confetti.
6. **SFX & BGM Sliders**: Verified independent volume controls for sound effects and background music.
7. **Reset to Defaults**: Verified confirmation modal and factory settings restoration.
