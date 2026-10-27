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
