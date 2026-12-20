# Implementation Plan: Compose Multiplatform (Android + Web WasmJs) & GitHub Pages

Migrate MatchaTracker to a **Compose Multiplatform (CMP)** codebase supporting both **Android** and **Web (WasmJs)**, with automated GitHub Pages deployment for free Safari access on iPhone.

## User Review Required

> [!IMPORTANT]
> - We will adopt **Compose Multiplatform** with Kotlin Multiplatform (`commonMain`, `androidMain`, `wasmJsMain`).
> - The entire UI will be written in **Jetpack / Compose Multiplatform**, sharing 100% of the UI and business logic between Android and Web.
> - A GitHub Actions workflow will be added to automatically build and deploy the Web Wasm app to GitHub Pages.

## Proposed Changes

### 1. Build Configuration (`build.gradle.kts`, `settings.gradle.kts`, `libs.versions.toml`)
- Add Kotlin Multiplatform and JetBrains Compose plugins.
- Configure `androidTarget` and `wasmJs` targets.

### 2. Common Code (`commonMain`)
- **Model**: `Matcha` data class with serialization.
- **Startup Messages**: `StartupMessages` ported to Kotlin.
- **UI Components (Compose)**:
  - `App()`: Root composable managing navigation (Main List vs. Add/Edit form vs. Full Image Viewer).
  - `MainScreen`: Statistics card, search bar, filter/sort dropdown, greeting banner, and matcha journal list with swipe-to-delete / actions.
  - `AddEditScreen`: Form for logging/editing matcha with rating bar, price, notes, location, tags, and favorite toggle.

### 3. GitHub Pages Workflow (`.github/workflows/deploy.yml`)
- Automate WasmJs build and GitHub Pages deployment.

## Verification Plan

### Automated Tests
- Build project using Gradle (`./gradlew wasmJsBrowserDistribution` or assemble).
