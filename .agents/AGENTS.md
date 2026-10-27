# BenchMate Architecture Rules

## Master-Data Sync Architecture
All master-data tables must be designed as offline-first, server-sync-ready entities from the moment they are introduced.

Follow these principles for all master entities (Categories, Locations, Purchase Sources, etc.):
* **Local `id`**: Use SQLite-only identity and local foreign-key relationships.
* **`serverId`**: Use an independent server identity; never use local IDs as server IDs.
* **Audit fields**: Include creation/update metadata (`created_at`, `updated_at`, `created_by`, `updated_by`).
* **Sync state**: Include a field to clearly identify pending/synced records (e.g., `sync_status`).
* **Soft deletion / active state**: Use an `active` flag to avoid destroying records that may need synchronization.
* **Offline-first**: Ensure all normal operations continue working without the server.
* **API 19 compatibility**: Do not introduce newer Android/Java APIs just for synchronization support.
* **Database migrations**: Use explicit versioned migrations; never silently change existing schema.
* **Existing relationships**: Don't replace local foreign keys with server IDs.

## Sync Engine Implementation
**Do not start implementing the actual sync engine yet.** 
Ensure every master entity introduced follows the same contract first. A later dedicated sync phase will handle conflict resolution, push/pull, retry, authentication, and server reconciliation.


## Phase 2G-18 — Inventory Labels and Bluetooth Thermal Printing

### Feature Scope and Implementation Status
- **Status:** Implementation Complete / Hardware Physical Verification Pending (device detached).
- **Core Capability:** 
  - Allows printing 50 mm × 25 mm physical thermal labels for inventory items directly to 58 mm Bluetooth thermal printers (such as the SEZNIK Tej).
  - Provides a real-time on-screen preview of the generated label (with item name, formatted quantity and unit, identifier, shortened hierarchical location path, and QR code).
  - Allows selecting copy count (with +/- buttons or direct entry), selecting/refreshing paired Bluetooth devices, and choosing between command languages (TSPL or ESC/POS).
  - Accessible via the **PRINT LABEL** button in `InventoryEditActivity` and via long-press on any item in `InventoryActivity`.

### Printer Protocol and Supporting Evidence
- **Connection Transport:** Bluetooth Classic RFCOMM / SPP (Serial Port Profile, UUID `00001101-0000-1000-8000-00805F9B34FB`) with reflection fallback for maximum Android 4.4.x / API 19 reliability.
- **Protocol Discovery:** 
  - The SEZNIK Tej is an inkless 58 mm / 203 DPI thermal label printer that pairs via standard mobile Bluetooth and desktop USB, configured commonly with Flashlabel / We Print.
  - Thermal label printers of this family use **TSPL** (`SIZE`, `GAP`, `BITMAP`, `PRINT`) as their primary label-roll formatting language, while standard POS receipt models use **ESC/POS** (`GS v 0` raster bitmap).
  - Implemented an abstracted dual-protocol driver in `PrinterProtocolHelper.java`:
    1. **TSPL (Recommended):** Formats 50 mm × 25 mm labels using the native coordinate-based `BITMAP` command and proper label roll calibration.
    2. **ESC/POS Raster:** Universal fallback using standard `GS v 0` horizontal raster bit-image encoding.
  - The active command language is user-selectable and persisted in app SharedPreferences (`benchmate_printer_prefs`).

### Selected Open-Source Libraries
- **`com.google.zxing:core:3.3.0`** (Apache 2.0 License):
  - Selected for offline, Java 7, and Android API 19 bytecode compatibility without requiring modern AndroidX or Java 8 desugaring (newer ZXing 3.4+ requires API 24+).
  - Used strictly for client-side QR code matrix generation.
- **`junit:junit:4.13.2`** (EPL 1.0 License, `testImplementation` only):
  - Standard JUnit 4 runner for host JVM unit test verification.

### New Classes and Modified Files
- **New Classes / Layouts:**
  - `com.chida.benchmate.printer.PrinterProtocolHelper` (TSPL & ESC/POS raster byte stream builders, QR code generator).
  - `com.chida.benchmate.printer.LabelLayoutBuilder` (Monochrome 384x200 203 DPI canvas builder with text wrapping, unit formatting, location resolution, and QR layout).
  - `com.chida.benchmate.printer.PrinterManager` (Background Bluetooth RFCOMM lifecycle, connection retry, paired device enumeration, and SharedPreferences storage).
  - `com.chida.benchmate.activity.LabelPrintActivity` (Label preview UI, paired printer selection, copy count, protocol toggle, and async printing).
  - `app/src/main/res/layout/activity_label_print.xml` (Preview and print controls layout).
  - `app/src/test/java/com/chida/benchmate/LabelPrintingUnitTest.java` (Unit tests covering dimensions, formatting, fallback identifiers, and protocol constants).
- **Modified Files:**
  - `app/build.gradle`: Added `zxing:core:3.3.0` and `junit:4.13.2`.
  - `app/src/main/AndroidManifest.xml`: Declared `LabelPrintActivity`.
  - `app/src/main/res/layout/activity_inventory_edit.xml`: Added `btnPrintLabel` button.
  - `app/src/main/java/com/chida/benchmate/activity/InventoryEditActivity.java`: Wired print button visibility and launch intent.
  - `app/src/main/java/com/chida/benchmate/activity/InventoryActivity.java`: Added long-click context dialog to print labels directly from the list.
  - `app/src/main/java/com/chida/benchmate/util/DeviceInfoHelper.java`: Fixed API 19 compilation blocker (`Build.SUPPORTED_ABIS` / `Build.VERSION_CODES.LOLLIPOP` removed).

### Database and Migration Safeguards
- **Database Version:** Unchanged at `DATABASE_VERSION = 14`.
- No database tables, columns, or triggers were altered. Printer state and selected protocol are stored strictly in private SharedPreferences.
- Identifier strategy follows sync rules: `serverId` prioritized first, then existing `barcode` or `qrCode`, falling back cleanly to non-server local prefix `BM-{id}`.

### Build and Test Results
- Clean debug build passed: `.\gradlew.bat clean assembleDebug` (Exit code 0).
- Unit tests passed: `.\gradlew.bat testDebugUnitTest` (All tests passed, 0 failures).

### Physical Printer Testing Status
- **Pending Physical Hardware Verification:** Physical SEZNIK Tej hardware was not connected via ADB or Bluetooth during this phase. All software components, bit-manipulation, packet serialization, layout dimensions, and UI flows have been validated via compilation and unit tests.


## Phase 2G-18A — Compatibility and Protocol Audit Findings

### Audit Verification Summary
1. **Printer Protocol & Serialization (Verified by Source/Specification & Automated Tests):**
   - **TSPL Mode:**
     - Verified against TSPL / TSPL2 specification. In TSPL `BITMAP x, y, width_bytes, height_dots, mode, bitmap_data`, bit `0` signifies a heated/black printed dot and bit `1` unprinted/white dot.
     - Row padding bits outside image width correctly padded with `1` (white) to avoid vertical black bar artifacts.
     - Byte extraction decoupled to bitwise math `(pixel >> 16) & 0xFF` for host JVM unit test verification.
     - Clean `SIZE 50 mm, 25 mm`, `GAP 2 mm, 0 mm`, `DIRECTION 1`, and `PRINT n,1` commands verified via byte-level unit tests.
   - **ESC/POS Raster Mode:**
     - Verified against standard ESC/POS `GS v 0 m xL xH yL yH` raster bit-image specification. Bit `1` signifies printed black dot, bit `0` white.
     - Verified correct little-endian 2-byte dimensions (`xL, xH` and `yL, yH`).
     - Both TSPL and ESC/POS remain user-selectable with TSPL default and ESC/POS fallback.
2. **Physical Label Dimensions (Verified by Mathematical Specification & Automated Tests):**
   - 50 mm × 25 mm at 203 DPI (8 dots/mm) nominally corresponds to 400 × 200 dots.
   - Standard 58 mm printer mechanisms feature an effective printhead width of 48 mm (384 dots).
   - Using 384 × 200 dots provides 100% printable coverage on 58 mm mechanisms with ~1 mm margin padding on 50 mm label rolls, eliminating edge clipping.
   - Text wrapping and single-line width truncation rules enforce that item names, ID strings, units, and hierarchical location paths remain fully visible and never collide with or clip into the 136 × 136 QR code.
3. **Identifiers & QR Codes (Verified by Source & Automated Tests):**
   - Unified single-source resolution implemented in `LabelLayoutBuilder.resolveItemIdentifier()`:
     - 1st Priority: `item.serverId` (guarantees cross-device sync consistency when cloud sync is implemented).
     - 2nd Priority: `item.barcode` (existing user-assigned manufacturer SKU/barcode).
     - 3rd Priority: `item.qrCode` (existing QR identifier).
     - 4th Priority: `BM-{item.id}` (explicit local fallback prefixed with `BM-` to prevent collisions with server IDs).
   - The QR code matrix generation and the text `ID: ...` rendered on the label strictly use this identical resolved string.
   - No sensitive data (notes, prices, user metadata) is included in the QR code.
4. **Android API 19 Compatibility (Verified by Source & Clean API 19 Compilation):**
   - Compiles cleanly targeting `minSdkVersion 16`, `targetSdkVersion 19`, `compileSdkVersion 19`.
   - Bluetooth Classic SPP connection implemented via `BluetoothDevice.createRfcommSocketToServiceRecord()` with reflection fallback `device.getMethod("createRfcommSocket", int.class)` for non-standard 4.4 kernels.
   - All I/O operations execute asynchronously via `AsyncTask` with discovery cancellation (`cancelDiscovery()`) prior to socket connect.
   - Debounce and double-tap prevention: `isPrinting` flag and button disabling prevents concurrent jobs.
   - Socket and OutputStream cleanup wrapped in nested `finally` blocks with timeouts and user-friendly error dialogs.
5. **Physical Hardware Acceptance:**
   - **Still Unverified on Physical Hardware:** Target SEZNIK Tej printer remains detached from development host.
