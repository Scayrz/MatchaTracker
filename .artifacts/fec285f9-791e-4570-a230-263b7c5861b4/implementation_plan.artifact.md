# Implementation Plan: Photo Removal Button & Storage Scaling Analysis

Add a **"🗑️ Remove Photo"** button in the Add/Edit modal so users can easily scrap or retake a picture, and address how the app handles storage scaling for many entries and images.

## User Review Required

> [!IMPORTANT]
> - **Remove Photo Button**: A remove button will appear below the image preview whenever a photo is attached, allowing users to clear or change it instantly.
> - **Storage Scaling**: Explanation of how `localStorage` handles images and how JSON backups (`Export` button) protect against data loss.

## Proposed Changes

### Web App UI (`index.html` & `style.css`)
- **[MODIFY] [index.html](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/docs/index.html)**:
  - Add a "🗑️ Remove Photo" button below `imagePreview`.
- **[MODIFY] [app.js](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/docs/app.js)**:
  - Wire up remove photo button to clear `currentImageData`, hide preview, and reset file input.

## Verification Plan

### Automated Tests
- Build project using Gradle (`app:assembleDebug`) to ensure Android side remains green.

### Manual Verification
- Test adding a photo, tapping "Remove Photo", and verifying it clears successfully.
