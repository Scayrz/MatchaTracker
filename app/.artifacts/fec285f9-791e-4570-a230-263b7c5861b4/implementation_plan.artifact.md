# Implementation Plan: In-App Dark/Light Mode Toggle

Add an in-app theme toggle button (🌙 / ☀️) on the main screen so users can switch between Dark Mode, Light Mode, and System Default independently of their phone's system settings.

## User Review Required

> [!IMPORTANT]
> - A theme toggle button will be added to the header of `MainActivity`.
> - The user's theme preference will be saved persistently using `SharedPreferences` so it persists across app restarts.
> - `AppCompatDelegate.setDefaultNightMode()` will be used to dynamically switch themes across the entire app.

## Open Questions

- None.

## Proposed Changes

### Theme & Preferences Helper (`ThemeHelper.java` or `MatchaStorage`)
- **[NEW] [ThemeHelper.java](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/app/src/main/java/com/schatzi/matchatracker/utils/ThemeHelper.java)**:
  - Utility class to save/load theme mode preference (`MODE_NIGHT_NO`, `MODE_NIGHT_YES`, `MODE_NIGHT_FOLLOW_SYSTEM`) in `SharedPreferences`, and apply it.

### Main Screen UI (`activity_main.xml` & `MainActivity.java`)
- **[MODIFY] [activity_main.xml](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/app/src/main/res/layout/activity_main.xml)**:
  - Add a Theme Toggle Button (`btnThemeToggle`) in the header row next to the title.
- **[MODIFY] [MainActivity.java](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/app/src/main/java/com/schatzi/matchatracker/activities/MainActivity.java)**:
  - Apply saved theme preference on startup (`onCreate`).
  - Wire up `btnThemeToggle` click listener to toggle between Dark and Light mode and recreate activity/apply theme.

## Verification Plan

### Automated Tests
- Build project using Gradle build (`app:assembleDebug`).

### Manual Verification
- Tap the theme toggle button on the main screen and verify the app instantly switches between Dark Mode and Light Mode regardless of system settings.
- Verify preference persists across app restarts.
