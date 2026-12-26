# BenchMate Development Rules & Agent Instructions

**Authoritative project rules, architecture contracts, development instructions, and safety constraints for BenchMate.**

> **MANDATORY INSTRUCTION FOR AGENTS:**
> 1. Read this file, `skill.md`, and `README.md` completely before modifying any code, resources, or configurations.
> 2. `AGENTS.md` governs **mandatory development rules, architecture contracts, safety constraints, build/test requirements, and completion criteria**.
> 3. `skill.md` provides **practical step-by-step workflows, technical references, debugging playbooks, and build cookbooks**.
> 4. `README.md` provides **human-readable project architecture, setup, commands, feature status, and change history**.
> 5. Whenever any code, resource, manifest, dependency, database schema, or behavior changes, **you MUST update all three documentation files (`AGENTS.md`, `skill.md`, `README.md`) before concluding the task.**

---

## 1. Project Overview & Architecture Baseline

- **Project:** BenchMate (Offline-first workshop, inventory, sensors, lab tools, and diagnostics assistant)
- **Project Root:** `F:\Android\WorkSpace\Running\BenchMate`
- **Application ID:** `com.chida.benchmate`
- **Language:** Native Java (Java 7 language level, API 19 bytecode target)
- **UI Framework:** Native Android XML layouts (standard Android platform widgets; **NO** Jetpack Compose, **NO** AppCompat, **NO** Material Design components library)
- **Build System:** Gradle 7.5 via Gradle Wrapper (`gradlew.bat`), Android Gradle Plugin `7.4.2`
- **SDK Target:** `minSdkVersion 16`, `compileSdkVersion 33`, `targetSdkVersion 33` (supports modern Android 12–16 runtime permissions and system insets while maintaining 100% backward compatibility with API 19)
- **Target Hardware Profiles:**
  1. **Samsung Galaxy S4 Mini:** GT-I9192, Android 4.4.2, API 19, ARM 32-bit `armeabi-v7a`, 540 × 960 px, 240 DPI, Serial: `08ebe4e5`
  2. **Samsung Galaxy S23:** SM-S911B, Android 16 / One UI 8.5 / API 36, ARM 64-bit `v8a`, 1080 × 2340 px, 420 DPI, Serial: `RFCW31M1H0Y`
- **ADB Tools Path:** `F:\Android\SDK\platform-tools\adb.exe`
- **Database Baseline:** Local SQLite via `DatabaseHelper`, current version `DATABASE_VERSION = 14` (`benchmate.db`)

---

## 2. Core Development Rules

### A. Preserve Existing Functionality
- Never change or delete existing business logic, database data, or workflows unless explicitly requested.
- Make the smallest focused changes necessary to satisfy user requirements.
- Never refactor unrelated classes or rewrite working implementations merely to simplify coding.
- Preserve existing package structures, class names, method signatures, resource IDs, and layouts.
- Reuse existing classes, methods, helpers, models, and repositories. Do not create duplicate implementations.

### B. Respect Existing Technology Constraints
- **Native Java & XML Only:** Do not migrate code to Kotlin or layouts to Jetpack Compose.
- **Strict Backward Compatibility (API 16–19):**
  - Do not introduce Java 8+ features (`java.util.stream.*`, `java.time.*`, lambdas, method references) into application code without verifying desugaring/bytecode compatibility.
  - Do not call newer Android APIs (`Build.VERSION_CODES.LOLLIPOP`+, `android.os.Build.SUPPORTED_ABIS`, runtime permission APIs) without proper runtime version branching (`Build.VERSION.SDK_INT >= ...`) or backward-compatible fallbacks.
- **No Heavyweight UI Libraries:** The project intentionally does not use `appcompat` or `material`. Use standard platform widgets (`android.widget.*`, standard themes like `@android:style/Theme.Light`).

### C. Master-Data & Sync Architecture Rules
- **Offline-First:** All operations must function fully offline without requiring a network server.
- **Local ID vs. Server ID Contract:**
  - Local `id`: Integer primary key (`AUTOINCREMENT`), strictly for local SQLite joins and foreign keys.
  - `serverId`: Independent String identifier (UUID/GUID or server code) used for future remote synchronization. **Never use local IDs as server IDs.**
- **Entity Contract:** All newly introduced master entities (Units, Categories, Locations, Purchase Sources) must include:
  - `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
  - `serverId` (TEXT)
  - `name` (TEXT)
  - `active` (INTEGER DEFAULT 1, for soft deletes)
  - Audit timestamps: `createdAt` (INTEGER), `updatedAt` (INTEGER), `createdBy` (TEXT), `updatedBy` (TEXT)
  - `syncStatus` (INTEGER DEFAULT 0)
- **Sync Engine Restriction:** Do **not** implement the remote network sync engine yet; keep models and tables sync-ready so a dedicated sync phase can handle conflict resolution and replication cleanly.
- **Schema Migrations:** Explicitly version migrations in `DatabaseHelper.java` (`onUpgrade`). Never silently modify SQLite table structures outside versioned migrations.

---

## 3. UI, Themes, Layouts & System Insets

- **Platform Widgets Only:** Use standard `android.widget.TextView`, `EditText`, `Button`, `Spinner`, `ImageView`, `ScrollView`, `LinearLayout`, `RelativeLayout`.
- **Resource ID Stability:**
  - Preserve existing view IDs (`android:id="@+id/..."`).
  - Never rename IDs referenced by Java code, tests, or other layouts.
  - Before modifying a layout, check references in corresponding Activities.
- **Responsive Screen Adaptation:**
  - Support both low-DPI legacy devices (S4 Mini: 240 DPI, 540 × 960) and high-DPI modern devices (S23: 420 DPI, 1080 × 2340).
  - Always use density-independent dimensions (`dp` for layout/margins/padding, `sp` for font sizes).
  - Wrap content in `ScrollView` when vertical heights can exceed smaller screens.
  - Account for modern Android status bar and navigation bar system window insets without clipping action buttons.

---

## 4. Permissions & Device Hardware Access

- **Permission Architecture (Legacy vs. Modern Android):**
  - Legacy Bluetooth permissions (`BLUETOOTH`, `BLUETOOTH_ADMIN`) are capped with `android:maxSdkVersion="30"`.
  - Android 12+ (API 31+) permissions: `BLUETOOTH_SCAN` (`usesPermissionFlags="neverForLocation"`) and `BLUETOOTH_CONNECT`.
  - Always route Bluetooth permission evaluations through `com.chida.benchmate.util.PermissionHelper`.
  - When requesting permissions on Android 12+, provide clear rationale dialogs and handle user denials gracefully.
- **Component Exporting:**
  - Components with `<intent-filter>` must explicitly declare `android:exported="true"` (or `false`) for Android 12+ security compliance.
- **Hardware Peripherals:**
  - **Thermal Printer:** SEZNIK Tej 58mm printer (Hardware ID: `USB\VID_5958&PID_0150`, Device Descriptor: `YXWL  Y50-SEZNIK`, Port: `USB002`). Uses Bluetooth Classic SPP RFCOMM (UUID `00001101-0000-1000-8000-00805F9B34FB`) on mobile, and standard raw USB printing via `USB002` virtual printer port on Windows. Supports TSPL (`BITMAP`, `TEXT`, `QRCODE`) and ESC/POS raster formats.
  - **Consumer IR Blaster:** Requires Samsung IR transmitter hardware via `ConsumerIrManager` and `TRANSMIT_IR` permission.

---

## 5. Thermal Printing & Protocol Verification Rules

- **Protocol Serialization Testing:** Any printer protocol change must include automated byte-level unit test coverage in `LabelPrintingUnitTest.java`.
- **Independent Bit Polarity & Gap Control:**
  - **TSPL Mode:** Bit `0` = printed black dot, Bit `1` = unprinted white dot. Unused row padding bits outside printable width must be set to `1` (white) to avoid vertical black stripe artifacts. Roll feed via `PRINT n,m` / `GAP`.
  - **ESC/POS Mode:** Bit `1` = printed black dot, Bit `0` = unprinted white dot. Trailing gap positioning MUST use `GS FF` (`0x1D 0x0C` Feed marked paper to print starting position / gap) instead of line feeds (`ESC d n`).
  - Both modes must be verified independently with exact byte-level assertions.
- **Printable Width vs. Label Width & Roll Geometry:**
  - Physical roll specification: **50 mm × 25 mm, 1-up (single column across roll), 0.5-inch (12.7 mm) cardboard core, wound Face-Out (Outward)**.
  - Nominal dots at 203 DPI (8 dots/mm): 400 × 200 dots.
  - Active mechanism printable width: 48 mm / 384 dots (48 bytes per line) to match standard 58 mm thermal mechanisms without clipping or unprinted side bars.
  - Roll calibration commands: `SIZE 50 mm, 25 mm`, `GAP 2 mm, 0 mm`, `DIRECTION 1`.
- **Identifier Single Source of Truth:**
  - The rendered text identifier (`ID: ...`) and the QR code payload **must** be identical, resolved through `LabelLayoutBuilder.resolveItemIdentifier()`:
    1. `item.serverId`
    2. `item.barcode`
    3. `item.qrCode`
    4. `BM-{item.id}` fallback
  - Text wrapping and single-line truncation must prevent collision with the 136 × 136 QR code matrix.
- **Asynchronous Execution & Cleanup:**
  - All socket connections, I/O writes, and byte serializations must run off the UI thread via background tasks.
  - Bluetooth discovery must be cancelled prior to socket connection (`cancelDiscovery()`).
  - Sockets and streams must be cleanly closed in `finally` blocks.
- **Physical Verification Distinction:**
  - Automated tests verify protocol byte construction and bit math.
  - Physical hardware compatibility with the SEZNIK Tej (gap calibration, print quality, scanning) **must remain explicitly documented as unverified / pending physical hardware attachment** until confirmed on the physical printer.

---

## 6. Security, Secrets & Repository Safety

- **Zero Credentials in Git:** Never commit passwords, API keys, tokens, or private signing configurations.
- **Safe Modifications:**
  - Do not wipe user data (`pm clear`) or delete the SQLite database `/data/data/com.chida.benchmate/databases/benchmate.db` without explicit permission.
  - Do not weaken permissions, network security configs, or certificate validation to bypass build or testing errors.
  - Preserve unrelated uncommitted workspace files.

---

## 7. Physical Device Testing & ADB Authorization

The owner has authorized routine development operations on connected hardware without repeated prompts.

- **ADB Executable Path:** `F:\Android\SDK\platform-tools\adb.exe`
- **Authorized Target Hardware:**
  1. **Samsung Galaxy S4 Mini (`08ebe4e5`):** Android 4.4.2 (API 19)
  2. **Samsung Galaxy S23 (`RFCW31M1H0Y`):** Android 16 / One UI 8.5 (API 36)
- **Authorized Routine Operations:**
  - Query device status: `& "F:\Android\SDK\platform-tools\adb.exe" devices -l`
  - Push and install debug APKs:
    - S4 Mini: `& "F:\Android\SDK\platform-tools\adb.exe" -s 08ebe4e5 install -r <apk-path>`
    - S23: `& "F:\Android\SDK\platform-tools\adb.exe" -s RFCW31M1H0Y push <apk-path> /data/local/tmp/app-debug.apk` followed by `pm install -r -d /data/local/tmp/app-debug.apk`
  - Launch application activities: `& "F:\Android\SDK\platform-tools\adb.exe" -s <serial> shell am start -n com.chida.benchmate/.activity.MainActivity`
  - Collect crash logs: `& "F:\Android\SDK\platform-tools\adb.exe" -s <serial> logcat -d -s AndroidRuntime:E`
  - Query device properties, display insets, and package states.
- **Unauthorized Destructive Actions (Require Separate Explicit Request):**
  - Do not wipe application data (`pm clear`).
  - Do not uninstall the application if existing inventory or user data will be destroyed.
  - Do not modify device firmware, root partitions, or bootloader settings.

---

## 8. Mandatory Build & Error Verification

Every code change must be followed by automated build and test execution:

1. **Gradle Build Execution:**
   ```powershell
   .\gradlew.bat clean assembleDebug
   ```
2. **Run Automated Unit Tests:**
   ```powershell
   .\gradlew.bat testDebugUnitTest
   ```
3. **Failure Policy:**
   - Never suppress compiler warnings or errors.
   - Never delete failing test assertions or weaken validations merely to obtain a green build.
   - Identify root causes before applying fixes.
   - Update all three documentation files if a build error requires a code change.
   - Re-run build and unit tests until exit code `0` is achieved.

---

## 9. Definition of Done (DoD)

A task or bug fix is officially complete **only** when all of the following are verified:
- [ ] Requested code or layout changes are implemented without breaking existing logic.
- [ ] Backward compatibility (API 16–19) and modern compatibility (API 31–36) are strictly maintained.
- [ ] Clean build passes: `.\gradlew.bat clean assembleDebug` (Exit code 0).
- [ ] Unit tests pass: `.\gradlew.bat testDebugUnitTest` (Exit code 0).
- [ ] When physical hardware is connected, ADB installation and launch verification are performed, and logcat is checked for exceptions.
- [ ] Physical printer behavior is explicitly recorded as pending hardware attachment unless tested on actual SEZNIK hardware.
- [ ] All three documentation files (`AGENTS.md`, `skill.md`, `README.md`) are updated with dated entries, affected files, test results, and hardware acceptance status.

### Phase 2G-18C — Windows USB Printer Hardware Validation & Discovery
- **Hardware Enumeration & Identity:**
  - Identified physical SEZNIK Tej thermal printer connected to development workstation via USB.
  - Windows Device Manager / PnP: `USB\VID_5958&PID_0150\3023F1062A06`, FriendlyName: `YXWL  Y50-SEZNIK`.
  - Windows USB Printing Support: `USBPRINT\YXWL_Y50-SEZNIK\7&1674A65B&0&USB002`, Port: `USB002`.
  - Configured raw print queue `SEZNIK_Tej_Raw` on `USB002` using Microsoft "Generic / Text Only" class driver.
  - Device Descriptor from physical self-test printout: Bluetooth Name `SEZNIK-TEJ_2330`, Firmware `F/W: 2.0.9`, Serial `S/N: Y5025511730`.
- **Protocol Verification over Windows USB:**
  - Validated that firmware 2.0.9 interprets text input as ESC/POS and prints raw TSPL code words as plain ASCII.
  - Established that onboard QR code command `GS ( k` is not supported on this mechanism.
  - Successfully verified native **ESC/POS Raster Mode (`GS v 0`)** with client-rendered monochrome bit-images (384 dots width).
  - Validated **`GS FF` (`0x1D 0x0C`)** gap feed command: cleanly advances the 50 mm × 25 mm die-cut roll and halts squarely at the optical gap sensor.
  - Set default printer protocol in BenchMate app to **ESC/POS** for immediate out-of-the-box compatibility with the SEZNIK Tej.
- **Physical Verification Distinction:**
  - Physical raster rendering, contrast, centering, and gap stopping verified on physical SEZNIK Tej hardware via Windows USB interface.
  - Verified clean compilation, 9/9 automated unit tests passing, and deployed to physical Samsung Galaxy S4 Mini (`08ebe4e5`). Android Bluetooth SPP wireless printing ready for live pairing with `SEZNIK-TEJ_2330`.

---

## 10. Conflict Resolution Hierarchy

When rules from reference projects or general practices appear to conflict, resolve them using this priority:
1. **BenchMate-Specific Architectural Contracts & Preserved Logic:** (e.g., native Java 7, strict API 19 bytecode, offline-first master data, local `id` vs. `serverId`, 50×25mm thermal label layout).
2. **Platform & Security Requirements:** (e.g., Android 12+ runtime permissions, explicit `android:exported`, SDK-aware helpers).
3. **Reference Project Rules:** (e.g., MIFID Pocket Monitor hardware guidelines, Budget Plus lifecycle/resource protections).
4. **General Development Best Practices.**

---

## 11. Change & Phase History

### Phase 2G-16 & 2G-16A — Purchase Sources & Server-Sync-Ready Master Data
- Upgraded SQLite database to `DATABASE_VERSION = 13`.
- Added `purchase_sources` table and inventory purchase source / URL fields.
- Seeded common electronic component suppliers in India (Amazon, Robu, Laxmi Electronic, etc.).
- Fixed Purchase Source Type spinner UI binding in Phase 2G-16A.

### Phase 2G-17 & 2G-17A — Units, Hierarchical Locations, Decimal Quantities & UI Completion
- Upgraded SQLite database to `DATABASE_VERSION = 14`.
- Migrated integer quantities to `DOUBLE` across inventory, stock history, project parts, and purchase orders.
- Created `units` table (`Unit.java`, `UnitRepository.java`, `UnitListActivity.java`, `UnitEditActivity.java`) with seeded units (`pcs`, `m`, `cm`, `mm`, `kg`, `g`, `L`, `mL`, `pack`, `box`, `roll`, `set`, `pair`).
- Added hierarchical location management (`inventory_locations` table, `LocationHierarchyActivity.java`).
- Added camera/gallery image attachment support for inventory items and projects (`ImageHelper.java`, `ImageRepository.java`).
- Added `notes` column to `projects` table; redesigned `ProjectEditActivity.java` with 4-tab switcher layout (Details, Parts, Images, Notes).
- Added missing activities to `AndroidManifest.xml`.

### Phase 2G-18 & 2G-18A — Inventory Labels, Bluetooth Thermal Printing & Protocol Audit
- Implemented physical thermal label printing for 50 mm × 25 mm labels on 58 mm printers (SEZNIK Tej).
- Created `LabelLayoutBuilder.java` (384 × 200 dot 203 DPI canvas, multi-line wrapping, identifier resolution, unit formatting, location path, and QR code).
- Created `PrinterProtocolHelper.java` (Dual TSPL `BITMAP` and ESC/POS `GS v 0` raster serializations, ZXing 3.3.0 QR code generation).
- Created `PrinterManager.java` (Async Bluetooth Classic RFCOMM / SPP lifecycle, reflection fallback, preference persistence).
- Created `LabelPrintActivity.java` and `activity_label_print.xml` (Live label preview, paired device selection, protocol toggle, copy count controls).
- Added automated JUnit test suite `LabelPrintingUnitTest.java` verifying TSPL bit `0` (black) / bit `1` (white), ESC/POS bit `1` (black) / bit `0` (white), dimensions (384×200), and identifier fallback priority.
- Reconciled Phase 2G-18A protocol audit findings against actual codebase and tests; marked physical SEZNIK hardware acceptance as pending device attachment.

### Phase 2G-18B — Dual-Device Compatibility: Galaxy S4 Mini (API 19) + Galaxy S23 (Modern One UI)
- Upgraded `compileSdkVersion` to 33 and `targetSdkVersion` to 33 in `app/build.gradle` (configured module namespace `com.chida.benchmate`), while keeping `minSdkVersion 16`.
- Declared modern Bluetooth permissions in `AndroidManifest.xml` (`BLUETOOTH_SCAN` with `neverForLocation`, `BLUETOOTH_CONNECT`) and capped legacy permissions with `maxSdkVersion="30"`.
- Added `android:exported="true"` on `MainActivity`.
- Created `PermissionHelper.java` and integrated dynamic runtime permission checks into `LabelPrintActivity.java`.
- Verified clean execution and zero crashes on physical S4 Mini (`08ebe4e5`, Android 4.4.2) and physical S23 (`RFCW31M1H0Y`, Android 16 / One UI 8.5).

### Phase 2G-18D — Tear Alignment & Xiamen Print Future / LuckPrinter Label Positioning Integration
- Deconstructed the official Windows Inno Setup driver package (`Driver Tej Y50P Printer Driver Setup v1.1.5 (2).exe` / `Y50PUNI.dll`) and companion OEM protocol binaries (`libapp.so`).
- Discovered vendor-specific control sequences:
  - Wakeup & printer hardware enable sequence: `0x10 0xFF 0xF1 0x03` + 12 null bytes.
  - Label mode pre-print position adjustment: `0x1F 0x11 0x51` (`US DC1 Q`).
  - Label gap feed & post-print position adjustment: `0x1D 0x0C` (`GS FF`) + `0x1F 0x11 0x50` (`US DC1 P`).
  - Removed blind tear feed (`ESC J 80`) which caused double-feeding of trailing labels.
  - Reduced canvas active height to 136 dots (17 mm) and QR size to 100 dots to eliminate content spillover onto the subsequent label.
  - Job completion stop confirmation: `0x10 0xFF 0xF1 0x45`.
- Updated `PrinterProtocolHelper.java` ESC/POS raster generator to emit the calibrated Xiamen Print Future label framing.
- Calibrated canvas active height to 152 dots (19 mm) and QR code to 108 dots, ensuring bottom text ("BenchMate" / "Loc:") sits naturally in the lower third without spilling across the gap.
- Moved `0x10 0xFF 0xF1 0x45` job completion confirmation outside the copy loop, enabling multi-copy batch printing (`Copies >= 2`) without terminating after copy #1.
- Implemented sequential single-label batch execution with inter-label pacing in `LabelPrintActivity.java`, ensuring each label's complete buffer and gap feed cycle concludes cleanly without RFCOMM buffer overruns or printer timeouts regardless of copy count (1, 2, 3, 5+).
- Updated `LabelPrintingUnitTest.java` byte assertions to cover the full protocol frame (all 9 unit tests passing 100%).
- Successfully compiled debug APK and deployed to both Samsung Galaxy S23 (`RFCW31M1H0Y`) and Galaxy S4 Mini (`08ebe4e5`).

### Phase 2G-19 — Barcode / QR Scanner & Quick Stock Auditing
- Implemented camera-based optical barcode/QR scanning and interactive physical stock auditing.
- Preserved native Java/XML and Android API 19 backward compatibility without introducing heavy modern architecture components.
- Added `BarcodeLookupHelper.java` providing decoupled identifier resolution and variance calculations:
  - Strict priority order matching: `serverId` -> `barcode` -> `qrCode` -> `BM-{id}` fallback.
  - Handled single, multi-match, and not-found states gracefully.
- Created `CameraPreview.java` utilizing Android's native `android.hardware.Camera` SurfaceView and `com.google.zxing:core:3.3.0` (`MultiFormatReader` + `PlanarYUVLuminanceSource` + `HybridBinarizer`).
  - Implemented automatic camera release in `surfaceDestroyed` and `onPause` to prevent resource/battery drain.
  - Implemented 2000 ms scan cooldown to prevent continuous repeated triggers.
  - Supported torch toggle and continuous auto-focus.
- Created `ScanAuditActivity.java` and `activity_scan_audit.xml`:
  - Camera viewport with targeting reticle and scan status banner.
  - Live item card showing item thumbnail, name, resolved identifier, location, and formatted current stock.
  - Physical audit controls: counted quantity entry, unit-aware step adjustment buttons (+/-1 or +/-0.1), live variance calculation (`Diff: ...`).
  - Confirmation dialog with explicit delta preview before committing.
  - Reused `InventoryRepository.adjustStock()` to persist changes and record `StockHistory` audit trails without changing `DATABASE_VERSION = 14`.
  - Manual entry fallback dialog when camera is unavailable or denied.
- Updated `MainActivity.java` and `InventoryActivity.java` to launch `ScanAuditActivity`.
- Added automated JUnit tests in `BarcodeLookupUnitTest.java` (8 tests passing 100%; total 17/17 suite tests passing).
- Clean Gradle build succeeded (`assembleDebug`).

### Phase 2G-20 — End-to-End Mobile Thermal Printing, Optical Scanning & Stock Audit Validation
- Connected physical hardware: Samsung Galaxy M30 (`SM-M305F`, Android 10 / API 29, serial `3200ecaa4e53761f`) and Samsung Galaxy S23 (`SM-S911B`, Android 16 / API 36, serial `RFCW31M1H0Y`).
- Deployed latest `app-debug.apk` to Samsung Galaxy S23 (`RFCW31M1H0Y`) cleanly via ADB.
- Verified runtime permissions on S23: `CAMERA`, `BLUETOOTH_CONNECT`, and `BLUETOOTH_SCAN` granted cleanly.
- Verified physical hardware camera integration on S23: Android Camera HAL/Unihal successfully opened camera 0 (`ConfigureStreams: cameraId=0, Unihal is bypass mode`).
- Verified physical Bluetooth pairing on S23: Phone is bonded to the target thermal printer (`SEZNIK-TEJ_2330`, SPP UUID `00001101-0000-1000-8000-00805f9b34fb`).
- **Physical Device Validation on Samsung Galaxy S23 (`SM-S911B`, Android 16 / API 36):**
  1. **Bluetooth Label Printing:** **USER-VERIFIED PASS** — Printed physical label through paired `SEZNIK-TEJ_2330` printer using ESC/POS raster mode.
  2. **Optical QR Scanning & Item Resolution:** **USER-VERIFIED PASS** — Scanned the printed QR code via `ScanAuditActivity` and resolved the inventory item card.
  3. **Stock-Audit Workflow:** **USER-VERIFIED PASS** — Successfully walked through the counted quantity adjustment flow and confirmed the adjustment.
- Database schema and offline operation preserved: `DATABASE_VERSION = 14`.
- All 17 automated unit tests continue to pass 100%. Native Java 7 and API 19 backward compatibility preserved.



### Phase 2G-21 — Inventory Completeness Audit & Compact Box Label Design
- Conducted exhaustive functional and architectural audit of all BenchMate inventory sub-modules (Item management, Box/Location storage, Quantity/Stock history, Projects/BOM, Purchasing/Orders, Operations Dashboard, Offline Sync-Queue, Tests & Quality).
- Documented findings in `docs/PHASE_2G21_INVENTORY_AUDIT.md`.
- Fixed potential `locationId` conditional omission bug in `InventoryRepository.java` (`updateItem()` and `addItem()`).
- Designed and implemented dedicated `BoxLabelLayoutBuilder.java` for 50 mm x 25 mm (384 x 152 dot active raster window at 203 DPI) container/box labels:
  - High-visibility primary Box Identifier header (e.g. `BOX-001`).
  - Container Title / Name (e.g. `Fasteners & Screws`).
  - Category / Item Count banner (e.g. `Hardware | 12 items`).
  - 108 x 108 dot QR code encoding the Box Identifier with quiet zone margins.
  - Bottom location path hierarchy footer (e.g. `Loc: Workshop > Shelf 1`).
  - Zero raster bleed across 2 mm gap.
- Integrated Box Label printing support into `LabelPrintActivity.java` via intent extras (`EXTRA_BOX_ID`, `EXTRA_BOX_TITLE`, `EXTRA_BOX_CATEGORY`, etc.).
- Integrated "Print Box Label" action and button into `LocationHierarchyActivity.java` and `activity_location_hierarchy.xml`.
- Added automated unit test suite `BoxLabelPrintingUnitTest.java` (3 new tests covering dimensions, identifier fallback resolution, and text truncation with ellipsis).
- Full automated test suite passes 100% (20/20 unit tests across 4 test classes).
- Clean Gradle debug build succeeded (`assembleDebug`, APK generated). Database schema preserved at `DATABASE_VERSION = 14`.

### Phase 2G-22 — Amazon Historical Inventory Validation, Field Mapping & Device Import
- Conducted deep forensic validation of Amazon historical purchase data (`blue_leaf_orders_inventory.json` & `blue_leaf_orders_history.json`).
- Verified 100% address integrity against `C:\Users\chida\Downloads\Your Orders`: exactly 201 orders and 221 inventory records match the user's specific address (`Chidambaram Valathappan, 3b, 3rd Floor, Blue Leaf Avenue, Kalyanasundharam Street, Molagoundanpalayam, ERODE 638002`).
- Generated validation report `amazon_inventory_validation_report.json` and documented full SQLite field mapping in `benchmate_amazon_field_mapping.md`.
- Executed atomic SQLite transaction importing 220 purchase candidates into `inventory` under supplier `"Amazon.in"` (`purchase_sources`).
- Preserved strict candidate rules: all records designated `UNVERIFIED`, `ownershipConfirmed: false`, and `condition: UNKNOWN`.
- Excluded cancelled (13), refunded (4), and out-of-period orders (55) from inventory. Excluded 1 zero-quantity record.
- Preserved idempotency: verified 0 duplicate inserts on re-import attempt (`assert reinserted == 0`).
- Generated completion report `benchmate_amazon_import_report.json`.
- Deployed imported database directly to connected physical device **Samsung Galaxy S23** (`SM-S911B`, serial `RFCW31M1H0Y`), verified live table count: 221 items.
- Prepared 1-click deployment script `deploy_to_s4mini.ps1` and payload `deploy_payload/benchmate.db` for Samsung Galaxy S4 Mini (`08ebe4e5`).

### Phase 2G-23 — Unified Category Master & In-Use Dropdown Fix
- Resolved issue where `InventoryEditActivity` category dropdown only displayed "Select Category" and the current item's category.
- Added `repository.getDistinctCategories()` in `InventoryRepository.java` to fetch all distinct non-empty categories currently in use.
- Unified `setupSpinners()` in `InventoryEditActivity.java` using a case-insensitive sorted `TreeSet` combining `inventory_categories` master records and distinct in-use categories from `inventory`.
- Built and verified with 20/20 unit tests passing. Deployed updated APK to Samsung Galaxy S23.


### Permanent Antigravity ↔ Asana Task Synchronization Policy

- **Dedicated Board Binding:** This project (BenchMate) maps strictly to Asana Project GID `1220077989069241` (https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637). Never record tasks on another project's board or a shared hub.
- **Mandatory Trigger Scope:** The synchronization policy applies to all sessions involving:
  1. New feature development
  2. Bug fixing and defect investigations
  3. Refactoring and architectural modifications
  4. Unit, integration, or hardware testing
  5. Hardware peripheral and firmware integration
  6. Documentation backfills and audits
  7. Technical research and spike investigations
  8. Follow-up work items and pending technical debt
- **Autonomous Task Logging:** Antigravity must not wait for the user to explicitly say "create an Asana task". When a genuine new work item is identified, query existing tasks, create the task if absent, and record it in `ASANA_TASKS.md`.
- **Meaningful Granularity:** Group related work into cohesive, meaningful tasks. Do not create noisy tasks for individual file reads, minor command executions, or routine code edits.
- **Task Creation Protocol:**
  1. Read Asana project GID `1220077989069241` from local documentation.
  2. Query existing tasks (`POST /v1/asana/get-project-tasks`) with `projectGid: "1220077989069241"`.
  3. Search for existing task with the same purpose.
  4. If found, update the existing task; if not found, create a new task with clear title, technical context, acceptance criteria, and affected modules.
  5. Record the returned task GID and permalink in `ASANA_TASKS.md`.
- **Lifecycle Synchronization Matrix:**
  - *New actionable work identified:* Create task in `Inbox` (or root project tasks).
  - *Work approved and ready:* Move to `Next`.
  - *Implementation starts:* Move to `In Progress`.
  - *Blocked by dependency or hardware:* Move to `Waiting` with clear blocker rationale.
  - *Work verified:* Mark completed only when actual build/test/device logs confirm success.
  - *Requirement changes:* Update title/notes of existing task.
  - *Work deferred:* Keep open and document reason.

## Mandatory Project Tracking & Platform Coordination
All development and agent tasks must synchronize across platforms according to the Home Lab DIY Project Management standard:
- **Project Index:** #2
- **Notion Master Index:** https://app.notion.com/p/DIY-Home-Projects-4078643627db800890a8e03ff8e66348
- **Dedicated Project Notion Page:** https://app.notion.com/p/1-BenchMate-40a8643627db80d7b7e1d748f7a5dbca?source=copy_link
- **Dedicated Asana Board:** https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637
- **Asana Notes:** https://app.asana.com/1/1200830185862869/project/1220077989069241/note/1220078192977643
- **Asana Files:** https://app.asana.com/1/1200830185862869/project/1220077989069241/files/1220078192985013
- **GitHub Repository:** https://github.com/Chidambaramvalathappan/BenchMate.git
- **OneDrive Technical Documentation:** https://1drv.ms/w/c/e35b2247afc5684f/IQATInOA8kAQRqnHxgpzpF2xAUNu-TyX0YR-MQDEHvT81xo?e=0j3AoA
- **Google Drive Storage:** https://drive.google.com/drive/folders/12huFoyuoc04BQLUG9rcoqoDuY6Wqb7aU

### Workflow Rules for Agents:
1. **Check Asana:** Inspect the dedicated Asana board before beginning work.
2. **Preserve Code & Database:** Never change database schema or business logic without explicit user instruction.
3. **Update Documentation:** Keep README.md, skill.md, and this AGENTS.md in sync whenever architecture or instructions change.
4. **Update Notion:** When meaningful milestones, features, or architecture changes occur, record them on the dedicated Notion page.
5. **Update Asana:** Move tasks across standard sections (Inbox -> Next -> In Progress -> Waiting -> Completed) and link work back to Notion.
### Workflow Rules for Agents:
1. **Check Asana:** Inspect the dedicated Asana board before beginning work.
2. **Preserve Code & Database:** Never change database schema or business logic without explicit user instruction.
3. **Update Documentation:** Keep README.md, skill.md, and this AGENTS.md in sync whenever architecture or instructions change.
4. **Update Notion:** When meaningful milestones, features, or architecture changes occur, record them on the dedicated Notion page.
5. **Update Asana:** Move tasks across standard sections (Inbox -> Next -> In Progress -> Waiting -> Completed) and link work back to Notion.

## Project Documentation & Recovery Policy

Whenever a significant feature, architecture change, integration, deployment, hardware change or project phase is completed:

1. Update `README.md`.
2. Update `AGENTS.md` and `SKILL.md` when workflows or development instructions change.
3. Update relevant Notion documentation.
4. Update relevant Asana tasks.
5. Upload important recovery documentation and reports to the project's Google Drive folder.
6. Keep source code in its original local/Git repository.
7. Maintain accurate recovery instructions and folder links.

Do not upload every routine code change or temporary log. Back up meaningful milestones and recovery-critical information.