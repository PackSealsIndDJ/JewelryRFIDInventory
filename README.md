# Jewelry RFID Inventory (Android)

Offline-first Android Studio project targeting Android 13 / API 33 (compile SDK 34 for current AndroidX dependencies), implemented in Java with XML Material UI, Room, and a repository/ViewModel foundation.

## SDK inspection

The supplied `SDK_Release_v202207131954.jar` contains `android.bld.DeviceManager` and install/uninstall callbacks. Its public methods cover device restrictions, NFC enablement, serial/device identifiers, system time, and package management; it does not expose RFID reader or tag operations.

`ScanManager_V202105081630.jar` contains `android.bld.ScanManager` and barcode scanner configuration. Its public API opens and controls a decoder, configures barcode symbologies, and exposes barcode broadcast settings. The archive has no RFID/EPC/TID/RSSI/reader classes or methods. It is not used as an RFID adapter, and this app does not fabricate scan events.

The supplied files therefore do not support real RFID binding, live RFID inventory, or RSSI-based find/proximity. A vendor RFID SDK/API for the exact reader hardware is required before those hardware workflows can be implemented or tested.

## Implemented

- [x] Android Studio Gradle project, Java 11 source compatibility, target API 33, and XML Material Components screens.
- [x] First-run administrator setup and local sign-in; passwords stored as salted PBKDF2-HMAC-SHA256 hashes, not plaintext.
- [x] Administrator-managed offline user accounts with administrator/staff roles and authorization checks for sales, stock, reports, and account settings.
- [x] Room database, DAO/repository, and dashboard counts backed by local catalog data.
- [x] Jewelry registration with category, purity, storage location, weight, price, optional EPC, and photo picker/preview. Images are downsampled and stored privately inside the app; the database migration preserves existing catalog data.
- [x] Catalog search across name/SKU/category/EPC/location, category filter, edit, and confirmed delete.
- [x] CSV catalog import preview with per-row validation, duplicate SKU/EPC checks against both the file and local catalog, valid/invalid counts, error details, and explicit import confirmation.
- [x] CSV image limitation surfaced in preview: image files are not embedded, external photo URI/path columns are ignored because the selected CSV cannot grant access to referenced images, and photos must be attached after import.
- [x] Manual EPC observation sessions with unique EPC/read counts, repeated-read tracking, provisional not-yet-observed items, found/unexpected classification, and missing-item comparison against in-stock EPCs. Session close persists missing EPC snapshots, with recent history and session CSV export. The UI explicitly identifies observations as manual, not reader scans.
- [x] Individual-piece stock moves (move out / return) with required reason and atomic movement history, plus sales recording that marks a piece sold.
- [x] Catalog CSV/PDF, complete sales CSV, and complete stock-movement CSV exports through Android's save-document flow.
- [x] Recent movement and sale history, with local status totals in reports.
- [x] Explicit reader capability status; no fake reader data or unsupported SDK calls.

## Pending / hardware-test-required

- [ ] Integrate actual RFID SDK support for the selected reader, including connection lifecycle, tag callbacks, EPC/TID capabilities, RSSI availability, and permissions. The supplied Nation G2 SDK JARs have no RFID API; do not treat barcode reads as EPC tags.
- [ ] Physical-reader verification of tag binding and live reads/counts. Current counts and provisional classifications update from manual EPC entries only; RFID callbacks are not implemented. RSSI must not be presented as exact distance.
- [ ] Quantity-based bulk stock control; current stock workflow tracks each catalog piece as one individual unit.
- [ ] Sales receipts, tax/payment details, and customer account workflows; current sales store SKU, customer label, amount, and time.
- [ ] ZIP-based image import, CSV-to-image association, and cross-device photo export/restore; images stay in this app's private local storage and are not embedded in CSV/PDF.
- [ ] Reader/device configuration settings, broader audit trail, and production credential/session hardening.
- [ ] Validate application behavior on Android 13 hardware and a representative supported RFID reader.

## Build

Open the folder in Android Studio and sync Gradle. The project requires Java 17 or newer, Android SDK Platform 34 to compile (target API 33), Android Gradle Plugin 8.13.2, and Gradle 8.13. Build the `app` debug variant. The supplied JARs are intentionally not added as runtime dependencies because they do not provide RFID operations and the barcode API is not an RFID substitute.
