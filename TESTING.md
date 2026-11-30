# Testing & Quality Assurance Document — Ludu ভাই

## 1. Test Matrix Overview

This document details the test scenarios, target devices, and automated test suite for **Ludu ভাই**.

---

## 2. Unit & Logic Tests (`app/src/test/java/com/ludubhai/game/`)

| Test Case ID | Feature / Module | Verification Description | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-ENG-01** | Dice Generator | Verify dice roll returns integer strictly between 1 and 6 | Value in range [1,6] | PASSED |
| **TC-ENG-02** | Token Entry Rule | Token in base requires rolling 6 (or 1 if rule enabled) to move to start | Token moves to start on 6, stays on <6 | PASSED |
| **TC-ENG-03** | Path Advancement | Token advances exact steps based on dice result | Coordinate updates accurately | PASSED |
| **TC-ENG-04** | Token Capture | Landing on single opponent on non-safe cell captures opponent | Opponent token returned to home base | PASSED |
| **TC-ENG-05** | Safe Zone Protection | Landing on opponent on star/start cell does not capture | Both tokens coexist on safe cell | PASSED |
| **TC-ENG-06** | Bonus Turn - Six | Rolling 6 grants extra turn; 3rd consecutive 6 is penalized | Extra turn granted; 3rd 6 lost | PASSED |
| **TC-ENG-07** | Win Condition | All 4 tokens reaching central home wins game | Player marked finished, rank assigned | PASSED |
| **TC-AI-01** | AI Selection | Computer AI selects valid token and handles turns automatically | Valid move chosen without crash | PASSED |

---

## 3. UI & Responsive Device Testing

| Device Form Factor | Screen Size | Aspect Ratio | Resolution | Board Scaling Result | UI Overlay Result |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Small Phone** | 4.0 inch | 16:9 | 480x800 (hdpi) | Fits 1:1, no scroll | Controls accessible |
| **Compact Phone** | 4.5 inch | 16:9 | 540x960 (qhd) | Fits 1:1, no scroll | Controls accessible |
| **Standard Phone** | 5.0 inch | 16:9 | 720x1280 (xhdpi)| Fits 1:1, no scroll | Controls accessible |
| **Large Smartphone**| 6.0-6.7" | 19.5:9 | 1080x2400(xxhdpi)| Fits 1:1, top/bottom padded | Clean UI alignment |

---

## 4. Local Persistence & Audio Tests

- **Sound Toggle**: Toggling Sound OFF in settings silences `SoundPool`. Toggling ON restores sounds.
- **Vibration Toggle**: Toggling Vibration OFF disables `Vibrator` triggers.
- **Language Switch**: Changing language between Bengali and English updates all string resources instantly across Activities.
