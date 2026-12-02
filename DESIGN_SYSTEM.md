# Design Language & System Guide — Ludu ভাই

> **Tagline**: "লুডু খেলি, খুশি থাকি" (Play Ludo, Stay Happy!)

This document defines the visual, structural, and component design language for **Ludu ভাই**.

---

## 1. Visual Identity & Design Principles

1. **South Asian Tabletop Tradition**: Rich gaming colors, golden crown watermark, and sparkling gem tokens.
2. **Ergonomic Quadrant Controls**: Player controls placed at court corners for comfortable local play.
3. **Gaming-Styled Dialog Modals**: Custom dark cards (`#252136`) with gold borders and rounded action CTAs.
4. **Automated Delight**: Auto-move for single choices and auto-shift when no moves remain.

---

## 2. Color Palette & Gem Tokens

- **Background Main (`#1E1B2E`)**: Rich deep indigo-navy gaming canvas.
- **Dialog Background (`#252136`)**: Soft dark gaming container.
- **Accent Gold (`#FFD700`)**: Crown watermark, borders, and victory banners.
- **Ruby Red Gem**: `#FF5252` -> `#D32F2F` -> `#8D0000`
- **Emerald Green Gem**: `#69F0AE` -> `#388E3C` -> `#1B5E20`
- **Topaz Yellow Gem**: `#FFF176` -> `#FBC02D` -> `#E65100`
- **Sapphire Blue Gem**: `#448AFF` -> `#1976D2` -> `#0D47A1`

---

## 3. Release Artifacts

- **Signed Release AAB**: `app/build/outputs/bundle/release/app-release.aab`
- **Signed Release APK**: `app/build/outputs/apk/release/app-release.apk`
- **Keystore**: `keystore/ludubhai_release.jks`
- **Keystore Credentials**: `keystore/keystore.properties`
