# AGENTS.md: Nuke Math for Android

Instructions for AI coding agents working in this repo. Update this file when commands, dependencies or structure change.

## Overview

Nuke Math converts microwave cook times between wattages: the box says 4:00 at 1100 W, my microwave is 950 W → 4:38.
It's a small, free app with no ads, accounts, analytics or network access, and it collects no user data.

This is the Android port of the iOS app at `/Users/mrlonis/GitHub/mrlonis/NukeMath-iOS-App`.

- **Keep behavior in parity with the iOS app.** The Swift source is the source of truth for the conversion math, rounding,
  validation, saved settings and their defaults, and all user-facing text. When the iOS app changes, port the change here.
- Treat the iOS repo as read-only reference. Never modify, build or run anything in it.
- "Parity" means the same behavior and text, not the same UI. Use Android patterns (see *Deliberate differences from iOS*).

## Stack

- Kotlin, Jetpack Compose, Material 3. One activity (`MainActivity`), one screen, three bottom sheets.
- minSdk 31, targetSdk 37. Leave compileSdk, the AGP and Kotlin versions, and `applicationId` as they are.
- Architecture: `NukeMathViewModel` exposes `StateFlow<NukeMathUiState>`. Composables are stateless: they take state and
  an `NukeMathActions` callback interface. No DI framework (the ViewModel has a hand-written factory) and no navigation library.
- Saved settings: DataStore Preferences, through `SettingsRepository`.
- Dependencies come from the version catalog, `gradle/libs.versions.toml`. Beyond the template's Compose/AndroidX
  libraries the app adds only DataStore Preferences, `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose`.
  Don't add a dependency without the owner's OK.
- Icons are Material Symbols vector drawables in `app/src/main/res/drawable/ic_*.xml` (Apache 2.0, from
  github.com/google/material-design-icons), not the deprecated `material-icons-extended` library. Add new icons the same way.
- Tests: JUnit 4. JVM unit tests in `app/src/test`, instrumented and Compose UI tests in `app/src/androidTest`.

## Commands

Run from the repo root.

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug   # Build, JVM unit tests, lint. Must pass before any change is done.
./gradlew testDebugUnitTest                            # JVM unit tests only (fast loop)
./gradlew connectedDebugAndroidTest                    # Instrumented + Compose UI tests on a connected device or emulator
```

- Reports: `app/build/reports/lint-results-debug.html`, `app/build/reports/tests/`, and
  `app/build/outputs/androidTest-results/connected/`.
- Instrumented tests need a booted device or emulator with the **screen on and unlocked**. An emulator whose display has
  gone to sleep fails every UI test with a timeout. Wake it first:
  `adb shell input keyevent KEYCODE_WAKEUP && adb shell wm dismiss-keyguard`.
- `connectedDebugAndroidTest` uninstalls the app when it finishes.
- The UI tests clear the app's DataStore before launching `MainActivity`, so each starts like a fresh install.
- Lint currently reports only "newer version available" notices for template-pinned versions. Don't add new warnings.

## Project structure

```
app/src/main/java/com/example/nukemath/
  MainActivity.kt          Single activity: edge-to-edge, holds the splash screen until settings load
  logic/                   Pure Kotlin, no Android imports (see conventions)
    WattageConverter.kt    The conversion formula
    CookTimeFormatter.kt   "4:38", "4 minutes 38 seconds", "0:38 longer than the box" (words via CookTimeWords)
    BoxTimeEntry.kt        The box-time keypad: right-fill digits, limits, display parts
    Wattage.kt             Box wattage chips, defaults, the 500–1500 W stepper
  data/SettingsRepository.kt   DataStore keys and defaults
  ui/
    NukeMathViewModel.kt, NukeMathUiState.kt   State, actions, the transient session state (SavedStateHandle)
    NukeMathScreen.kt      Scaffold, top app bar, single/two-pane layout, footnote, which sheet is open
    ResultCard.kt, BoxWattageChips.kt, BoxTimeKeypad.kt, WattageStepper.kt
    WattageSheets.kt       Shared sheet wrapper, Settings sheet, Other Wattage sheet
    WhyConvertSheet.kt     Food-safety info and disclaimer
    ResourceCookTimeWords.kt   CookTimeWords from strings.xml
    TestTags.kt            Test tags (match the iOS accessibility identifiers)
    theme/Theme.kt         Dynamic color theme
app/src/main/res/values/strings.xml   All user-facing text
app/src/test/.../logic/               JVM unit tests (ported Swift Testing tests + keypad tests)
app/src/androidTest/                  NukeMathUiTest (ported XCUITests), CookTimeStringsTest
```

## Conventions

- **Logic stays in `logic/`, in pure Kotlin.** No `android.*` or `androidx.*` imports, no I/O, same output for the same input,
  so the JVM tests can call it directly. Composables display state and forward input; the ViewModel connects the two.
- **The formula:** `newSeconds = boxSeconds × boxWatts ÷ myWatts`, multiplied before dividing, in `Double`, rounded with
  `roundToInt()`. Never `kotlin.math.round()`: it rounds halves to even, and 15 s at 1000 W → 1200 W must be 13, not 12.
  A zero or negative box time gives 0; a zero or negative wattage returns the box time unchanged.
- **Every change to logic gets a JUnit test in the same change.** Port new iOS test rows with the same inputs and expected
  outputs. Table tests use `ErrorCollector` so every failing row is reported.
- **All user-facing text lives in `strings.xml`, copied verbatim from the iOS app**, including TalkBack descriptions. No
  hard-coded strings in composables. Use `<plurals>` for counts. Mark strings with no iOS equivalent "Android only".
  The spoken-time words reach `logic/` through the `CookTimeWords` interface. If you change those strings, update
  `app/src/test/.../EnglishCookTimeWords.kt` to match; `CookTimeStringsTest` (androidTest) catches drift.
- **Dynamic color only.** `dynamicLightColorScheme`/`dynamicDarkColorScheme`, following the system light/dark setting.
  No static color scheme, no version checks, no hard-coded colors: use color scheme roles. The iOS orange accent maps to
  `primary`/`primaryContainer`.
- **No network.** No INTERNET permission, analytics, ads, crash reporting or any other data collection.
- **Saved settings** use the iOS key names and defaults: `microwaveWatts` (Int, absent until first saved) and `boxWatts`
  (Int, default 1100). The box time is never written to disk.
- **Accessibility:** touch targets of at least 48 dp, content descriptions on icon buttons, layouts that scroll and wrap at
  200% font scale, and times read in words ("1 minute 30 seconds"). Merge composite controls into one TalkBack item with a
  description, as the result card, chips and toolbar wattage button do.
- Edge-to-edge is on; scrolling content pads with the Scaffold's inner padding inside the scroll. Predictive back is on
  (the default at this targetSdk).
- Orientation isn't locked: portrait and landscape on phones, all orientations on tablets, as on iPhone and iPad.

## Deliberate differences from iOS

Don't "fix" these back to the iOS behavior without the owner's OK.

- **Box time is a keypad, like Google Clock's timer, not wheels.** Up to 4 digits fill from the right (MMSS).
  - Any whole second can be entered. iOS wheels use 5-second steps, which a right-fill keypad can't enforce.
  - Seconds of 60 or more are accepted while typing (9:05 is typed through "0m 90s") and count as extra minutes, as in
    Google Clock.
  - The maximum is 59:59. iOS's wheels stop at 59:55 because of their 5-second steps.
  - The keypad starts at 4:00, like iOS, and the first digit typed replaces it.
  - Keys that can't change the entry are disabled.
- Box wattage chips are a wrapping row of `FilterChip`s, three per row, instead of the iOS grid.
- The first-launch Settings sheet can't be dismissed by swipe, scrim tap or back until a wattage is saved (iOS parity).
- The box time survives rotation and process death (`SavedStateHandle`) but resets on a fresh launch.
- On wide windows (landscape phone, tablet) the keypad sits beside the result card.
- The wattage stepper has no press-and-hold repeat.

## Definition of done

1. `./gradlew assembleDebug testDebugUnitTest lintDebug` succeeds with no new compiler or lint warnings.
2. If a device or emulator is connected, `./gradlew connectedDebugAndroidTest` passes.
3. Logic changes include JUnit tests. Behavior and text still match the iOS app, apart from the deliberate differences above.
4. No new dependencies, permissions or data collection without the owner's OK.
5. This file is updated if commands, dependencies or structure changed.
