# Feature Guide — Ludu ভাই (V2.0 Upgrade)

This document details all customization themes, animation systems, audio & haptics features, and settings introduced in **Ludu ভাই V2.0**.

---

## 🎨 1. Board Themes (7 Themes)

Users can select their preferred board rendering theme in **Settings**:

| Theme ID | Display Name | Visual Style | Unlock Type |
| :--- | :--- | :--- | :--- |
| `CLASSIC` | **Classic** | Traditional clean Ludo board with clear path gridlines | Default |
| `CLASSIC_DELUXE` | **Classic Deluxe** | Glossy home bases, 24k gold filigree borders, and royal crown center | Default |
| `WOODEN_CLASSIC` | **Wooden Board 🪵** | Warm teak/oak wood texture background with polished grain borders | Default |
| `NATURE_PARK` | **Nature Park 🌿** | Organic green park aesthetics with leaf accents and warm tones | Default |
| `ROYAL_CASTLE` | **Royal Castle 👑** | Dark navy luxury presentation with gold trim and castle emblem | Default |
| `SPACE_GALAXY` | **Space Galaxy 🌌** | Deep space cosmos background with glowing starlight grid | Default |
| `NEON_GAMING` | **Neon Gaming 🔒** | Cyberpunk dark background with glowing neon pathways | **Rewarded Ad Unlock** 🎬 |

---

## 💎 2. Token Collections (6 Collections x 4 Player Colors)

Every token collection supports all four player colors (`RED`, `GREEN`, `YELLOW`, `BLUE`):

| Collection ID | Name | Style Description | Unlock Type |
| :--- | :--- | :--- | :--- |
| `FUN_COLLECTION` | **Fun Candy 🍬** | Soft rounded candy-inspired game pieces (**Default Token Theme**) | **Default** |
| `CLASSIC_GLOSSY` | **Classic Glossy ♟️** | Traditional 2.5D pawn silhouettes with specular gloss and edge bevels | Default |
| `ROYAL_COLLECTION` | **Royal Gems 💎** | 3D multi-faceted cut gemstones (Ruby, Emerald, Topaz, Sapphire) | Default |
| `WOODEN_CARVED` | **Carved Wood 🪵** | Organic carved wooden game pieces with natural grain rings | Default |
| `MARBLE_STONE` | **Polished Marble 🔮** | Smooth polished quartz/marble stone tokens with glossy inner veins | Default |
| `NEON_COLLECTION` | **Neon Cyber 🔒** | Glowing futuristic tokens with outer radiance halos | **Rewarded Ad Unlock** 🎬 |

---

## 🎲 3. Dice Collections (5 Collections x 6 Faces)

| Collection ID | Name | Dice Body & Dot Styling |
| :--- | :--- | :--- |
| `CLASSIC_WHITE` | **Classic White** | Clean ivory rounded body with deep dark pips |
| `ROYAL_GOLD` | **Royal Gold** | Metallic 24k gold body with ruby red pips |
| `COLORFUL_GAMING` | **Colorful Gaming** | Cyber purple body with bright white pips |
| `NEON` | **Neon Cyber** | Dark neon body with glowing neon green pips |
| `MINIMAL_FLAT` | **Minimal Flat** | Modern flat design with subtle outline border |

---

## 🎬 4. Premium Theme Rewarded Ad Unlock Logic

- Selecting `NEON_GAMING` board theme or `NEON_COLLECTION` token theme in `SettingsActivity` prompts an Ad-Unlock Dialog (**"Unlock Premium Theme? 🎬"**).
- Watching a short rewarded video ad permanently unlocks the theme (`preferences.unlockTheme(themeId)`).
- If the user cancels or the ad is unavailable, selection gracefully reverts to the previous selection without error.

---

## ✨ 5. Token & Dice Animations

- **Selectable Token Pulse**: Movable tokens show a golden pulsing ring and subtle vertical bounce.
- **Parabolic Jump Curve**: Step-by-step token movement follows a smooth arc (`sin(fraction * PI)` elevation height) with a landing shadow and dust trail.
- **Capture Burst**: Particle star explosion and screen shake when an opponent token is captured.
- **Safe Zone Sparkle**: Golden aura when entering star-marked safe cells.
- **Home Entry Flare & Confetti**: Golden fanfare flare on reaching home, and multi-color victory confetti explosion.
- **3D Dice Roll**: 550ms shuffle roll with rotation, scale bounce, and golden aura celebration when rolling 6.

---

## 🔊 6. Audio, Music & Haptics

- **SFX**: SoundPool effects for button clicks, dice roll, token step hops, capture impacts, home entry, and game victory.
- **Background Music (BGM)**: Looping audio (`BgmManager.java`) with independent volume control (0-100) and toggle switch.
- **Haptic Feedback**: Tactile vibration triggers for dice roll, token landing, capture impact, and win.
