# Jewelry RFID Inventory (Android)

Offline-first Android Studio project targeting Android 13 / API 33 (compile SDK 34 for current AndroidX dependencies), implemented in Java with XML Material UI, Room, and a repository/ViewModel foundation.

## Nation G2 SDK inspection

The initially supplied `SDK_Release_v202207131954.jar` provides device-management APIs, and `ScanManager_V202105081630.jar` is a barcode decoder; neither provides RFID tag operations. The later `UHFReaderDemo_LC` archive includes the actual RFID `reader.jar`, demo source, and ARM native serial libraries. The app now packages those files and uses the demonstrated `GClient` serial API, EPC/TID inventory callbacks, and trigger key code 619. The sample targets `/dev/ttyS3` and controls UHF power through `/proc/gpiocontrol/set_uhf`; those device paths and permissions are vendor/device specific.

The adapter follows the supplied demo APIs, but physical connection, trigger behavior, power control, and tag reads still require validation on the actual Nation G2 device. No hardware test is claimed.

## Implemented

- [x] Android Studio Gradle project, Java 11 source compatibility, target API 33, and XML Material Components screens.
- [x] First-run administrator setup and local sign-in; passwords stored as salted PBKDF2-HMAC-SHA256 hashes, not plaintext.
- [x] Administrator-managed offline user accounts with administrator/staff roles and authorization checks for sales, stock, reports, and account settings.
- [x] Room database, DAO/repository, and dashboard counts backed by local catalog data.
- [x] Jewelry registration with jewellery ID, category, metal, purity, gross/net/stone weights, location, price, optional EPC/TID, description, photo capture/gallery selection, preview, replacement, and removal. Images are downsampled and stored privately inside the app; the database migration preserves existing catalog data.
- [x] Catalog search across name/SKU/category/EPC/location, category and location filters, detail view, edit, and confirmed delete.
- [x] CSV catalog import preview for Jewellery_ID/Jewellery_Name catalogue fields, row validation, duplicate jewellery ID/SKU/EPC checks, error details, and explicit import confirmation.
- [x] CSV photo filename association with a separately selected ZIP; safe image decoding and copy into private app storage, duplicate filename reporting, and best-effort `Photo_URI` copying when the URI is accessible. Manual photo selection remains available.
- [x] Nation G2 EPC/TID binding and live inventory adapter based on the vendor demo, including RSSI/antenna/read-count capture, serial lifecycle cleanup, and physical trigger-key handling.
- [x] Live inventory sessions with category/location selection, unique EPC/read counts, repeated-read tracking, provisional missing items, found/unexpected classification, and finalized missing-item snapshots. Result rows display matched product details and available photos; previous finalized sessions can be opened from history.
- [x] Inventory result tabs and search by jewellery name, SKU, or EPC, plus clear-current-scan control that preserves the open session.
- [x] Individual-piece stock moves (move out / return) with required reason and atomic movement history, plus sales recording that marks a piece sold.
- [x] Catalog CSV/PDF, sales and stock-movement CSV, session summary CSV, and latest finalized inventory-detail CSV/PDF exports through Android's save-document flow, with sharing for the last exported file. Image files are not embedded in CSV exports.
- [x] Recent movement and sale history, with local status totals in reports.
- [x] Explicit reader capability status; no fake reader data or unsupported SDK calls.

- [ ] Physical-reader verification of serial access, UHF power control, trigger behavior, EPC/TID reads, and live inventory counts. RSSI is signal strength, not a distance measurement.
- [ ] Selection of any historical session for export; previous sessions are viewable in the inventory screen and exports currently target the latest finalized session.
- [ ] Validate application behavior on Android 13 hardware.
- [ ] Quantity-based bulk stock control; current stock workflow tracks each catalog piece as one individual unit.
- [ ] Sales receipts, tax/payment details, and customer account workflows; current sales store SKU, customer label, amount, and time.
- [ ] Cross-device photo export/restore; images stay in this app's private local storage and are not embedded in CSV/PDF.
- [ ] Reader/device power configuration UI, broader audit trail, and production credential/session hardening.

## Build

Open the folder in Android Studio and sync Gradle. The project requires Java 17 or newer, Android SDK Platform 34 to compile (target API 33), Android Gradle Plugin 8.13.2, and Gradle 8.13. Build the `app` debug variant. The actual reader JAR and native serial libraries from the supplied demo archive are packaged under `app/libs` and `app/src/main/jniLibs`.
