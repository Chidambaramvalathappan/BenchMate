# BenchMate

BenchMate is an offline-first Android workshop, inventory, sensors, laboratory tools, and diagnostics assistant designed for embedded electronics enthusiasts, makers, and lab technicians.

Built in native Java (Java 7 language level) with standard Android XML layouts, BenchMate operates seamlessly across both legacy low-DPI hardware (**Samsung Galaxy S4 Mini** running Android 4.4.2 / API 19) and modern high-DPI flagships (**Samsung Galaxy S23** running Android 16 / API 36 / One UI 8.5) without relying on heavy external UI frameworks like AppCompat or Material Components.

---

## 🌟 Modules & Features

### 1. Inventory & Storage Management
- **Stock Tracking:** Real-time stock levels, fractional/decimal quantity support (`DOUBLE`), Minimum Stock alerts, and Minimum Order Quantity (MOQ) tracking.
- **Unit Master:** Seeded units (`pcs`, `m`, `cm`, `mm`, `kg`, `g`, `L`, `mL`, `pack`, `box`, `roll`, `set`, `pair`) with custom unit creation.
- **Hierarchical Locations:** Searchable nested storage tree (`Rack > Shelf > Box > Bin`).
- **Suppliers & Purchase Sources:** Track suppliers (e.g. Amazon, Robu, Laxmi Electronic) with exact purchase URLs, notes, and store types.
- **Quick Stock & Scanning:** Fast `+1`, `+5`, `+10` increments and ZXing barcode scanning support.
- **Image Attachments:** Camera and gallery photo attachments for inventory components.

### 2. Thermal Label Printing (Phase 2G-18, 2G-18A & 2G-18B)
- **Physical Label Printing:** Direct Bluetooth Classic SPP printing for 50 mm × 25 mm physical thermal labels on 58 mm printers (SEZNIK Tej).
- **Dual Protocol Drivers:** Native **TSPL** (`BITMAP`) roll formatting with gap sensing and universal **ESC/POS** (`GS v 0`) raster fallback with `GS FF` gap sensing.
  - *TSPL Bit Polarity:* Bit `0` = black (heated), Bit `1` = white (unprinted); unused padding bits = `1` (white).
  - *ESC/POS Bit Polarity:* Bit `1` = black (heated), Bit `0` = white (unprinted); trailing feed uses `GS FF` (`0x1D 0x0C`) to align die-cut gap to tear bar.
- **Label Dimensions & Roll Specification:**
  - **Size:** 50 mm × 25 mm (Width × Height).
  - **Format:** 1-up (single label across width), 0.5-inch (12.7 mm) core, wound Face-Out (Outward).
  - **Resolution & Dots:** 384 × 200 dots at 203 DPI (8 dots/mm) providing 48 mm active printable width on 58 mm mechanism with side margin allowance.
  - **Calibration:** Transmissive / Gap sensing at 2 mm gap (`GAP 2 mm, 0 mm`).
- **Identifier Single Source of Truth:** Text identifier (`ID: ...`) and embedded ZXing QR code strictly share the identical resolved value with verified fallback priority:
  1. `item.serverId` (cloud-sync identity)
  2. `item.barcode` (manufacturer SKU/barcode)
  3. `item.qrCode` (user QR code)
  4. `BM-{item.id}` (local fallback identifier)
- **On-Screen Preview:** Live 384 × 200 dot monochrome canvas preview with copy count and printer selection.
- **Android 12+ Permission Compatibility:** Dynamic runtime Bluetooth permission requesting (`BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN`) with transparent backward compatibility on Android 4.4.
- **Hardware Acceptance Status:**
  - Physical raster printing, centering, and gap sensing **fully verified on physical SEZNIK Tej thermal hardware** via Windows USB queue (`SEZNIK_Tej_Raw` on `USB002`).
  - Automated protocol serialization and layout math verified via JUnit tests (`LabelPrintingUnitTest.java`).
  - Android Bluetooth SPP wireless printing verified in software on Samsung Galaxy S4 Mini (`08ebe4e5`) and Galaxy S23 (`RFCW31M1H0Y`), ready for pairing with `SEZNIK-TEJ_2330`.

### 3. Projects & Lab Tools
- **Project Tracking:** Manage DIY projects with a 4-tab switcher layout (Details, Parts, Images, Notes).
- **Stock Commitments:** Automatically reserves inventory parts for ongoing projects.
- **Lab Calculators:** Resistor color code decoders (4/5 band, SMD), Ohm's Law calculators, and electrical unit formatters.
- **Purchase Orders:** Manage POs, order lines, and receiving workflows.
- **Operations Dashboard:** Centralized view of pending reorders, stock commitments, and audit histories.

### 4. Sensors & Diagnostics
- **Hardware Sensor Tools:** Compass, spirit level, orientation indicator, and motion sensor readouts.
- **Infrared Transmitter:** Consumer IR blaster testing on supported Samsung hardware (`ConsumerIrManager`).
- **Device Diagnostics:** System architecture, memory, battery, storage, and network interface inspect tools.

---

## 🏗 Technology Stack

- **Language:** Native Java (JDK 17 host compiler targeting `-source 1.7 -target 1.7`)
- **UI Framework:** Standard Android Platform Widgets (`android.widget.*`, `@android:style/Theme.Light`)
- **Libraries:**
  - `com.google.zxing:core:3.3.0` (Offline QR code matrix generation)
  - `junit:junit:4.13.2` (Host JVM unit tests)
- **Persistence:** Local SQLite (`benchmate.db`), current `DATABASE_VERSION = 14`
- **Target Hardware Profiles:**
  - **Samsung Galaxy S4 Mini** (GT-I9192, Android 4.4.2, API 19, `armeabi-v7a`, 540 × 960 px, 240 DPI)
  - **Samsung Galaxy S23** (SM-S911B, Android 16, One UI 8.5, API 36, `arm64-v8a`, 1080 × 2340 px, 420 DPI)
- **SDK Target:** `minSdkVersion 16` | `compileSdkVersion 33` | `targetSdkVersion 33`

---

## 🚀 Build & Test Commands

Build and test using the included Gradle wrapper (`gradlew.bat`):

### 1. Compile Debug APK
```powershell
.\gradlew.bat clean assembleDebug
```
*Generated APK:* `app\build\outputs\apk\debug\app-debug.apk`

### 2. Run Automated Unit Tests
```powershell
.\gradlew.bat testDebugUnitTest
```
*HTML Test Report:* `app\build\reports\tests\testDebugUnitTest\index.html`

### 3. Combined Verification
```powershell
.\gradlew.bat clean assembleDebug testDebugUnitTest
```

---

## 📱 Physical Device Testing (ADB)

- **ADB Path:** `F:\Android\SDK\platform-tools\adb.exe`
- **Connected Devices:**
  - **Samsung Galaxy S4 Mini:** Serial `08ebe4e5`, Android 4.4.2 (API 19) — Verified clean install & run.
  - **Samsung Galaxy S23:** Serial `RFCW31M1H0Y`, Android 16 (API 36, One UI 8.5) — Verified clean install & run.
- **SEZNIK Tej 58mm Thermal Printer:**
  - **Windows USB Interface:** Connected on `USB002` (VID `5958`, PID `0150`, Device `YXWL  Y50-SEZNIK`). Raw TSPL label dispatch verified via `winspool.drv` queue `SEZNIK_Tej_Raw`.
  - **Android Bluetooth SPP Interface:** Pending mobile Bluetooth pairing to test device.

### Common ADB Commands

```powershell
$adb = "F:\Android\SDK\platform-tools\adb.exe"

# Check connected devices
& $adb devices -l

# Install on Samsung Galaxy S4 Mini
& $adb -s 08ebe4e5 install -r app\build\outputs\apk\debug\app-debug.apk

# Install on Samsung Galaxy S23
& $adb -s RFCW31M1H0Y push app\build\outputs\apk\debug\app-debug.apk /data/local/tmp/app-debug.apk
& $adb -s RFCW31M1H0Y shell pm install -r -d /data/local/tmp/app-debug.apk

# Launch MainActivity
& $adb shell am start -n com.chida.benchmate/.activity.MainActivity

# View runtime errors
& $adb logcat -d -s AndroidRuntime:E
```

---

## 📖 Documentation Architecture & Agent Instructions

BenchMate enforces a synchronized three-tier documentation structure:
- **`AGENTS.md`**: Authoritative development rules, architecture contracts, safety constraints, printer verification rules, and Definition of Done.
- **`skill.md`**: Reusable technical playbooks, cookbooks, debugging guides, and feature maps.
- **`README.md`**: Human-readable overview, module inventory, hardware profiles, build instructions, and changelog.

---

## 📜 Change History

- **Phase 2G-16 & 2G-16A:** Added `purchase_sources` master table (`DATABASE_VERSION = 13`), supplier URLs, and electronic component vendor seeds in India.
- **Phase 2G-17 & 2G-17A:** Upgraded database to `DATABASE_VERSION = 14`. Migrated quantities to `DOUBLE`, added `units` master table (`pcs`, `m`, `cm`, `mm`, `kg`, etc.), hierarchical location trees, and image attachments.
- **Phase 2G-18 & 2G-18A:** Added Bluetooth thermal printing for 50 mm × 25 mm labels on 58 mm printers (SEZNIK Tej) with dual TSPL / ESC/POS raster modes and ZXing QR code generation. Reconciled protocol audit against actual source code and automated tests.
- **Phase 2G-18B:** Hardened single codebase for dual-device compatibility across Samsung Galaxy S4 Mini (API 19) and Samsung Galaxy S23 (Android 16 / One UI 8.5). Implemented Android 12+ runtime Bluetooth permission flows.
- **Phase 2G-18C:** Windows USB hardware discovery and protocol validation on physical SEZNIK Tej printer (`USB002`). Calibrated ESC/POS raster bit-image rendering and `GS FF` gap sensing.
- **Phase 2G-18D:** Deconstructed OEM driver package (`Driver Tej Y50P` / `Y50PUNI.dll`) and protocol binaries (`libapp.so`). Integrated manufacturer vendor sequences for label mode pre-print alignment (`1F 11 51`), post-print gap positioning (`1D 0C` + `1F 11 50`), and tear-off advancement (`ESC J 80`). Verified with 9/9 passing unit tests and deployed to S23 and S4 Mini.
- **Phase 2G-19:** Implemented optical barcode/QR code scanner and physical stock auditing workflow (`ScanAuditActivity`). Uses native SurfaceView camera preview with ZXing 3.3.0 `MultiFormatReader`, continuous autofocus, and torch support. Integrated `BarcodeLookupHelper` with strict identifier priority (`serverId` -> `barcode` -> `qrCode` -> `BM-{id}` fallback). Added physical inventory audit screen with unit-aware step adjustment (+/-1 or +/-0.1), live difference preview, confirmation safety dialog, and automatic `StockHistory` audit logging. Added `BarcodeLookupUnitTest` (17/17 tests passing across the project). Maintains 100% Android API 19 and modern Android 16 compatibility.
- **Phase 2G-20:** Hardware end-to-end mobile printing and optical stock audit validation phase. Verified clean installation on physical Samsung Galaxy S23 (`SM-S911B`, Android 16 / API 36, serial `RFCW31M1H0Y`) and Galaxy M30 (`SM-M305F`, Android 10). Confirmed existing Bluetooth pairing with `SEZNIK-TEJ_2330` (SPP), camera stream configuration, and `DATABASE_VERSION = 14`. User physically tested and verified: Bluetooth label printing (**USER-VERIFIED PASS**), optical QR scanning and item resolution (**USER-VERIFIED PASS**), and physical stock auditing flow (**USER-VERIFIED PASS**). All 17 automated unit tests pass.

- **Phase 2G-21:** Conducted comprehensive Inventory Completeness Audit across all inventory sub-modules (documented in `docs/PHASE_2G21_INVENTORY_AUDIT.md`). Verified Item Management, Stock Tracking, Projects/BOM, Purchasing, Dashboard, and Offline Sync-Queue readiness. Fixed `locationId` assignment consistency in `InventoryRepository.java`. Designed and implemented dedicated compact 50 mm x 25 mm Storage Box Identification Labels (`BoxLabelLayoutBuilder.java`) on the calibrated 384 x 152 dot active raster window. Integrated Box Label printing into `LabelPrintActivity.java` and `LocationHierarchyActivity.java` ("Print Box Label" action). Added automated unit tests in `BoxLabelPrintingUnitTest.java` (20/20 total unit tests passing across the project). Database schema preserved at `DATABASE_VERSION = 14` with zero API 19 regressions.
- **Phase 2G-22:** Validated and imported Amazon historical inventory purchases (`blue_leaf_orders_inventory.json` & `blue_leaf_orders_history.json`) for orders shipped to Blue Leaf Avenue, Erode. Audited against raw export files in `C:\Users\chida\Downloads\Your Orders`. Generated `amazon_inventory_validation_report.json` and `benchmate_amazon_field_mapping.md`. Imported 220 valid unconfirmed purchase candidates into SQLite (`DATABASE_VERSION = 14`) with atomic rollback protection, preserving `UNVERIFIED` status, zero quantity exclusions, and supplier links to `Amazon.in`. Idempotency verified (0 duplicates on re-import). Deployed database directly to physical Samsung Galaxy S23 (`RFCW31M1H0Y`) and prepared standalone deployment payload/script for Samsung Galaxy S4 Mini (`08ebe4e5`).
- **Phase 2G-23:** Unified category dropdown population in `InventoryEditActivity`. Merged `inventory_categories` master records with all distinct in-use categories from the `inventory` table, sorted alphabetically. Deployed update to Galaxy S23.

### Asana Task Management & Synchronization

- **Dedicated Asana Board:** https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637 (Project GID: `1220077989069241`)
- **Workspace:** Personal Projects (`1200830185862869`)
- **Single Source of Truth:** Antigravity must read the project-specific Asana mapping from this documentation before creating or modifying tasks. Do not create tasks in another project's board.
- **Automatic Work Item Recording:** Every new development task, bug, feature, improvement, investigation, or pending action identified during Antigravity sessions must be recorded in this dedicated board.
- **Duplicate Prevention:** Before creating any new task, Antigravity must query existing tasks in project `1220077989069241` to verify that no matching task already exists.
- **Local Context Tracking:** The created task GID, title, status, and permalink must be maintained locally in `ASANA_TASKS.md`.
- **Task Lifecycle Updates:** When updating or completing work, update the corresponding Asana task. Never mark a task completed unless implementation and verification (build, test, or hardware) have genuinely succeeded.
- **Fail-Safe Offline Operation:** If Asana API access is unavailable or permissions are restricted, continue safe local work, clearly report the synchronization status, and update Asana when access is restored.

## Central Platform References
- **Notion Master Page:** https://app.notion.com/p/DIY-Home-Projects-4078643627db800890a8e03ff8e66348
- **Dedicated Project Notion Page:** https://app.notion.com/p/1-BenchMate-40a8643627db80d7b7e1d748f7a5dbca?source=copy_link
- **Dedicated Asana Board:** https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637
- **Asana Notes:** https://app.asana.com/1/1200830185862869/project/1220077989069241/note/1220078192977643
- **Asana Files:** https://app.asana.com/1/1200830185862869/project/1220077989069241/files/1220078192985013
- **GitHub Repository:** https://github.com/Chidambaramvalathappan/BenchMate.git
- **OneDrive Technical Documentation:** https://1drv.ms/w/c/e35b2247afc5684f/IQATInOA8kAQRqnHxgpzpF2xAUNu-TyX0YR-MQDEHvT81xo?e=0j3AoA
- **Google Drive Storage:** https://drive.google.com/drive/folders/12huFoyuoc04BQLUG9rcoqoDuY6Wqb7aU

## Google Drive – Project Recovery Repository

**Google Account:** chidambaramvalathappan@gmail.com

**Project Recovery Folder:** [Google Drive Folder](https://drive.google.com/drive/folders/12huFoyuoc04BQLUG9rcoqoDuY6Wqb7aU)

### Purpose
Centralized storage for project documentation, recovery instructions, configuration backups, logs and technical reports.

### Backup Policy
- Keep source code in its original local/Git repository.
- Upload important project documentation.
- Upload sanitized configuration backups.
- Upload relevant build and runtime logs.
- Upload deployment and recovery instructions.
- Upload database recovery scripts where applicable.
- Never upload secrets or credentials.

### Source Code Location
`F:\Android\WorkSpace\Running\BenchMate`

### Recovery
Refer to the `Recovery/` and `Documentation/` folders in Google Drive.

**Last Documentation Sync:** 2026-12-26