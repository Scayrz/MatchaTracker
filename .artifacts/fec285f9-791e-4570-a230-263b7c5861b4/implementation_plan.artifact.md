# Implementation Plan: Upgrade Web Storage from `localStorage` to `IndexedDB` (1,000+ Entries Support)

Upgrade the web PWA storage layer from `localStorage` (which is strictly capped at 5MB) to **IndexedDB**, allowing users to store and display hundreds or thousands of matcha entries with photos (up to hundreds of megabytes/gigabytes) without ever hitting storage limits.

## User Review Required

> [!IMPORTANT]
> - **IndexedDB Storage**: We will replace `localStorage` with `IndexedDB`, removing the 5MB mobile Safari ceiling.
> - **Capacity**: Users can now store 1,000+ entries with photos, and all entries will be loaded, searched, sorted, and displayed seamlessly.
> - **Migration**: Existing entries in `localStorage` will be automatically migrated to IndexedDB on first load.

## Open Questions

- None.

## Proposed Changes

### Web App Logic (`app.js`)
- **[MODIFY] [app.js](file:///C:/Users/Mike/AndroidStudioProjects/MatchaTracker/docs/app.js)**:
  - Implement an asynchronous IndexedDB wrapper (`matchaDB`) handling open database, transactions, get all, put, delete, and migration from `localStorage`.
  - Refactor `render()`, `saveAndRender()`, and delete/edit functions to be asynchronous (`async/await`).

## Verification Plan

### Automated Tests
- Android build (`app:assembleDebug`) verification.

### Manual Verification
- Test adding entries with photos, verifying IndexedDB storage, and confirming smooth rendering of multiple entries.
