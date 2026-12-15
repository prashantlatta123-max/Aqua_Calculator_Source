# SAROTECH Aqua Calculator

A native, offline Android calculator with a custom Canvas-based animated water background and glass-style controls.

## Features
- Animated multi-layer water waves, subtle highlights and accent glow.
- Eight selectable accent palettes, with a Samsung-inspired clean default calculator layout and original Aqua droplet launcher icon.
- Arithmetic: addition, subtraction, multiplication, division, percentage, decimals and sign toggle.
- Live result preview, expression parsing, parentheses support in the calculation engine.
- Recent calculation history (up to 30 entries); tap an entry to reuse its answer, long-press to copy.
- Calculation engine supports nested parentheses internally, unary signs and decimal validation.
- No permissions, network access, analytics or third-party runtime dependencies.

## Requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK Platform 35
- Minimum Android: API 23 (Android 6.0); tested design target includes Android 12.

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync.
3. Select the `app` run configuration and run on a device.
4. To create an APK: **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Package
`com.sarotech.aquacalculator`

## Branding
SAROTECH · Aqua Calculator

## Notes
This is a complete Android Studio source project. Android Studio downloads the Gradle distribution and Android build tools during the first sync. No Gradle wrapper JAR is bundled.
