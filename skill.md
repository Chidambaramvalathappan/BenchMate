# BenchMate Technical Reference & Developer Playbook

> **MANDATORY NOTICE:**
> - `AGENTS.md` is the authoritative policy file governing development workflows, safety constraints, build verification, and completion criteria.
> - `README.md` is the human-readable project overview, architecture guide, and change log.
> - This file (`skill.md`) is the technical knowledge base providing architecture diagrams, feature maps, command recipes, debugging playbooks, and implementation history.
> - **All three files (`AGENTS.md`, `skill.md`, and `README.md`) must be updated whenever any change is made to the codebase.**

---

## 1. Application Technical Profile

- **Package Name:** `com.chida.benchmate`
- **Application Class:** Native Android Application (declared in `app/src/main/AndroidManifest.xml`)
- **Target Platform Profiles:**
  1. **Samsung Galaxy S4 Mini:** Android 4.4.2 / API 19 (GT-I9192, 540 × 960 px, 240 DPI, `armeabi-v7a`, serial `08ebe4e5`)
  2. **Samsung Galaxy S23:** Android 16 / API 36 / One UI 8.5 (SM-S911B, 1080 × 2340 px, 420 DPI, `arm64-v8a`, serial `RFCW31M1H0Y`)
- **SDK Setup:**
  - `minSdkVersion`: 16 (Android 4.1 Jelly Bean)
  - `compileSdkVersion`: 33 (Android 13 Tiramisu)
  - `targetSdkVersion`: 33 (Android 13 Tiramisu)
- **Toolchain:**
  - Gradle Wrapper: Gradle 7.5 (`gradle/wrapper/gradle-wrapper.properties`)
  - Android Gradle Plugin: `7.4.2` (`build.gradle`)
  - Java Language Version: Java 7 (JDK 17 runner compiling with `-source 1.7 -target 1.7`)
- **Key Constraints:**
  - **NO AppCompat / NO Material Components:** All screens use standard Android platform framework controls (`android.widget.*`, `@android:style/Theme.Light`).
  - **NO Modern Java 8 APIs:** No lambdas, no method references, no `java.util.stream.*`, no `java.time.*`.
- **Database:** SQLite (`benchmate.db`), currently `DATABASE_VERSION = 14`.
- **Hardware Integrations:**
  - Consumer IR Emitter (`ConsumerIrManager`)
  - Bluetooth Classic (SPP RFCOMM, UUID `00001101-0000-1000-8000-00805F9B34FB`)
  - Hardware Sensors: Compass, Accelerometer, Orientation, Spirit Level
  - Location: GPS and Network Location Providers

---

## 2. Feature & File Map

| Feature / Domain | Primary Activity | Layout XML | Repositories & Helpers | Key Models | Notes / Verification |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Main Hub** | `MainActivity.java` | `activity_main.xml` | `SyncManager.java` | N/A | Central launcher, quick action buttons, IR detection |
| **Inventory List** | `InventoryActivity.java` | `activity_inventory.xml`, `item_inventory.xml` | `InventoryRepository.java`, `CategoryRepository.java`, `FormatHelper.java` | `InventoryItem.java` | Search, stock filters, sort, long-press label print dialog |
| **Inventory Edit** | `InventoryEditActivity.java` | `activity_inventory_edit.xml` | `InventoryRepository.java`, `LocationRepository.java`, `UnitRepository.java`, `ImageRepository.java` | `InventoryItem.java`, `Unit.java` | Quick stock adjustments, unit selector, purchase source, photo attachments |
| **Label Printing** | `LabelPrintActivity.java` | `activity_label_print.xml` | `PrinterManager.java`, `PrinterProtocolHelper.java`, `LabelLayoutBuilder.java`, `PermissionHelper.java` | `InventoryItem.java` | 50×25mm preview, Bluetooth SPP connection, TSPL/ESC-POS, runtime permissions |
| **Master Data** | `MasterDataActivity.java` | `activity_master_data.xml`, `item_master_data.xml` | N/A | N/A | Master data navigation (Units, Locations, Categories, Suppliers) |
| **Unit Master** | `UnitListActivity.java`, `UnitEditActivity.java` | `activity_unit_list.xml`, `activity_unit_edit.xml`, `item_unit.xml` | `UnitRepository.java` | `Unit.java` | Seeded units (`pcs`, `m`, `cm`, `kg`, etc.), sync-ready |
| **Location Master** | `LocationHierarchyActivity.java` | `activity_location_hierarchy.xml`, `item_location.xml` | `LocationRepository.java` | `Location.java` | Hierarchical tree (Rack > Shelf > Box > Bin) |
| **Purchase Sources** | `PurchaseSourceListActivity.java`, `PurchaseSourceEditActivity.java` | `activity_purchase_source_list.xml`, `activity_purchase_source_edit.xml` | `PurchaseSourceRepository.java` | `PurchaseSource.java` | Suppliers (Amazon, Robu, Laxmi, etc.), URLs, store types |
| **Projects** | `ProjectsActivity.java`, `ProjectEditActivity.java` | `activity_projects.xml`, `activity_project_edit.xml`, `item_project.xml` | `ProjectPartRepository.java`, `ImageRepository.java` | `ProjectPart.java` | 4-tab switcher layout (Details, Parts, Images, Notes) |
| **Purchase Orders**| `PurchaseOrdersActivity.java`, `PurchaseDetailActivity.java` | `activity_purchase_orders.xml`, `activity_purchase_detail.xml` | `PurchaseOrderRepository.java` | `PurchaseOrder.java`, `PurchaseOrderItem.java`| PO generation, order tracking, line items |
| **Operations Dash**| `OperationsDashboardActivity.java` | `activity_operations_dashboard.xml` | `InventoryRepository.java`, `PurchaseOrderRepository.java` | N/A | Stock commitments, pending orders, recent audit history |
| **Reorder Plan** | `ReorderActivity.java` | `activity_reorder.xml`, `item_reorder.xml` | `InventoryRepository.java` | `InventoryItem.java` | Items below minimum stock or below MOQ |
| **Sensors & Tools**| `CompassActivity`, `SpiritLevelActivity`, `MotionIndicatorActivity`, `DiagnosticsActivity`, `IrTestActivity` | `activity_compass.xml`, `activity_spirit_level.xml`, `activity_ir_test.xml` | `CompassHelper.java`, `OrientationHelper.java`, `IrBlasterHelper.java` | N/A | Hardware sensor readouts, IR transmitter testing |
| **Lab Calculators**| `LabCalculatorsActivity.java`, `ResistorCalculatorActivity.java` | `activity_lab_calculators.xml`, `activity_resistor_calculator.xml` | `LabCalculatorHelper.java`, `ElectricalValueFormatter.java` | N/A | SMD/Through-hole resistor color code, Ohm's law |

---

## 3. Architecture & Data Flow

### Offline-First Master Data Pattern
```
+-------------------------------------------------------------+
|                      Android UI Activity                    |
|             (InventoryEditActivity, UnitListActivity)       |
+------------------------------+------------------------------+
                               |
                               v
+-------------------------------------------------------------+
|                     Domain Repository                       |
|         (InventoryRepository, UnitRepository, etc.)         |
+------------------------------+------------------------------+
                               |
                               v
+-------------------------------------------------------------+
|             DatabaseHelper (SQLiteOpenHelper)               |
|      Local SQLite: id (PK), serverId (UUID), syncStatus     |
|      Audit Fields: createdAt, updatedAt, createdBy, etc.    |
+-------------------------------------------------------------+
```

### Thermal Label Printing Pipeline
```
[InventoryItem] ---> [LabelLayoutBuilder] ---> [Bitmap 384x200 203 DPI]
                           |
            +--------------+--------------+
            |                             |
            v                             v
   [TSPL Bit Packing]           [ESC/POS Raster Packing]
  (Bit 0=Black, 1=White)         (Bit 1=Black, 0=White)
  (White row padding = 1)        (White row padding = 0)
            |                             |
            +--------------+--------------+
                           |
                           v
                [PrinterManager printAsync]
                           |
                 (RFCOMM SPP Socket)
                           v
              [SEZNIK Tej 58mm Printer]
```

---

## 4. Reusable Printer Development & Troubleshooting Playbook

### Step-by-Step Workflow for Printer Changes
1. **Inspect Existing Abstractions:** Review `PrinterProtocolHelper.java`, `LabelLayoutBuilder.java`, and `PrinterManager.java`.
2. **Verify Protocol Command Specifications:**
   - **TSPL Mode:** Inspect command header `SIZE 50 mm, 25 mm`, `GAP 2 mm, 0 mm`, `DIRECTION 1`, `CLS`, and `BITMAP x,y,widthBytes,heightDots,mode,data`. Ensure bit 0 = black, bit 1 = white. Unused padding bits must be `1` (white).
   - **ESC/POS Raster Mode:** Inspect `GS v 0 0 xL xH yL yH data`. Ensure bit 1 = black, bit 0 = white.
3. **Execute Byte-Level Serialization Tests:**
   - Use `LabelPrintingUnitTest.java` to test pixel readers producing known synthetic bitmaps (e.g. 8x2 patterns).
   - Test both headers, payload lengths, byte values, and trailing feed/print commands (`PRINT 1,1` or `ESC d 3`).
4. **Validate Printable-Area Dimensions & Roll Specs:**
   - Physical label roll: **50 mm × 25 mm, 1-up, 0.5-inch core, wound Face-Out (Outward)**.
   - Nominal dots at 203 DPI: 400 × 200 dots.
   - Effective printable width on 58 mm head: 48 mm = 384 dots (48 bytes per line).
   - Verify that right and left margins accommodate standard roll mechanics without clipping.
   - Standard TSPL calibration commands: `SIZE 50 mm, 25 mm`, `GAP 2 mm, 0 mm`, `DIRECTION 1`.
5. **Enforce Single Identifier Source:**
   - Verify that `LabelLayoutBuilder.resolveItemIdentifier(item)` is used for both the rendered text `ID: ...` and the ZXing QR code.
   - Ensure the resolution priority strictly adheres to: `serverId` > `barcode` > `qrCode` > `BM-{id}`.
6. **Ensure Strict Threading & Bluetooth Lifecycle Safety:**
   - Sockets and streams must execute asynchronously (`AsyncTask` or background thread).
   - Cancel discovery (`mBluetoothAdapter.cancelDiscovery()`) prior to connecting RFCOMM sockets.
   - Close streams and sockets cleanly in `finally` blocks.
7. **Verify Backward & Modern Android Compatibility:**
   - Ensure native Java 7 bytecode compatibility (`minSdkVersion 16`).
   - Test permission checks on Android 12+ (`PermissionHelper.hasBluetoothConnectPermission()`).
8. **Distinguish Automated Serialization from Physical Hardware Acceptance:**
   - Passing JUnit tests confirms byte correctness and bit packing math.
   - Hardware acceptance (label calibration, paper alignment, barcode readability) requires testing with an actual powered-on SEZNIK Tej printer.
   - Keep hardware acceptance marked as *Pending Physical Attachment* until tested.

### Windows USB Thermal Printer Validation Playbook
When validating the SEZNIK Tej printer directly on the Windows host machine:
1. **PnP Device Enumeration:**
   ```powershell
   Get-PnpDevice | Where-Object { $_.FriendlyName -like "*SEZNIK*" -or $_.InstanceId -like "*5958*" }
   ```
   - Hardware ID: `USB\VID_5958&PID_0150`, Device: `YXWL  Y50-SEZNIK`.
   - Windows USB Print Class exposes port `USB002`.
2. **Setup Raw Queue via Generic / Text Only:**
   ```powershell
   Add-PrinterDriver -Name "Generic / Text Only"
   Add-Printer -Name "SEZNIK_Tej_Raw" -DriverName "Generic / Text Only" -PortName "USB002"
   ```
3. **Dispatch Raw Byte Payload:**
   - Use `winspool.drv` with `pDataType = "RAW"` via P/Invoke (`OpenPrinter`, `StartDocPrinter`, `WritePrinter`, `EndDocPrinter`, `ClosePrinter`).
   - Do NOT send plain text without TSPL/ESC-POS headers.
4. **Distinguish Host Verification:**
   - Record successful print jobs as **Windows USB Hardware Verification**.
   - Mobile Android testing over Bluetooth Classic SPP remains distinct and separately validated.

---

## 5. Build, Test & ADB Cookbook

### Build and Compilation
```powershell
Set-Location "F:\Android\WorkSpace\Running\BenchMate"

# Clean compile debug build
.\gradlew.bat clean assembleDebug

# Run unit tests
.\gradlew.bat testDebugUnitTest

# Combined build and test
.\gradlew.bat clean assembleDebug testDebugUnitTest
```

### Physical Device Deployment via ADB
```powershell
$adb = "F:\Android\SDK\platform-tools\adb.exe"

# List devices
& $adb devices -l

# Deploy to Galaxy S4 Mini (08ebe4e5)
& $adb -s 08ebe4e5 install -r app\build\outputs\apk\debug\app-debug.apk
& $adb -s 08ebe4e5 shell am start -n com.chida.benchmate/.activity.MainActivity

# Deploy to Galaxy S23 (RFCW31M1H0Y)
& $adb -s RFCW31M1H0Y push app\build\outputs\apk\debug\app-debug.apk /data/local/tmp/app-debug.apk
& $adb -s RFCW31M1H0Y shell pm install -r -d /data/local/tmp/app-debug.apk
& $adb -s RFCW31M1H0Y shell am start -n com.chida.benchmate/.activity.MainActivity

# Capture runtime crashes
& $adb logcat -d -s AndroidRuntime:E
```

---

## 6. Debugging Playbook & Historical Pitfalls

### Pitfall 1: Android API 19 Missing Symbols
- **Symptom:** Compilation fails with `cannot find symbol variable LOLLIPOP` or `cannot find symbol variable SUPPORTED_ABIS`.
- **Root Cause:** Compiling against older SDK jars or directly referencing API 21+ symbols.
- **Solution:** Use backward-compatible fallbacks (e.g., `Build.CPU_ABI` for API 19) or upgrade compileSdk with runtime `Build.VERSION.SDK_INT` guards.

### Pitfall 2: `android.graphics.Color` in JVM Unit Tests
- **Symptom:** JUnit test crashes with `Method red in android.graphics.Color not mocked`.
- **Root Cause:** Android framework classes are stubbed on the host JVM.
- **Solution:** Use bitwise extraction directly: `int r = (pixel >> 16) & 0xFF`.

### Pitfall 3: Missing Activity Declarations in `AndroidManifest.xml`
- **Symptom:** `android.content.ActivityNotFoundException: Unable to find explicit activity class`.
- **Solution:** Every Activity must be registered under `<application>` in `AndroidManifest.xml`.

### Pitfall 4: Thermal Printer Byte Polarity & Row Padding
- **Symptom:** Inverted printing (solid black block with white text, or black vertical stripe on right margin).
- **Solution:**
  - **TSPL `BITMAP`**: Bit `0` = black (heated), Bit `1` = white (blank). Row padding bits outside image width must be set to `1` (white).
  - **ESC/POS `GS v 0`**: Bit `1` = black (heated), Bit `0` = white (blank).

### Pitfall 5: Android 12+ Manifest Merger Failures
- **Symptom:** `android:exported needs to be explicitly specified for element <activity>`.
- **Solution:** Explicitly add `android:exported="true"` or `android:exported="false"` to all components with intent filters.

### Pitfall 6: Label Gap Feed in ESC/POS Mode
- **Symptom:** In ESC/POS mode, printer prints content but stops in the middle of a label or feeds arbitrary lines (`ESC d 3`) rather than aligning to the die-cut gap.
- **Root Cause:** Standard line feeds ignore gap marks.
- **Solution:** Use ESC/POS mark/gap feed command `GS FF` (`0x1D 0x0C` - Feed marked paper to print starting position). The optical transmissive sensor will detect the die-cut gap and halt the motor exactly at the tear line.

---

## 7. Change & Verification Log

### [2026-10-27] Phase 2G-18A — Thermal Printer Compatibility & Protocol Audit Reconciliation
- **Protocol Verification:** Confirmed dual-protocol architecture in `PrinterProtocolHelper.java`. Reconciled TSPL bit polarity (bit 0 = black, bit 1 = white with 0xFF padding) and ESC/POS bit polarity (bit 1 = black, bit 0 = white).
- **Layout & Dimension Verification:** Confirmed 384 × 200 dot layout in `LabelLayoutBuilder.java` matching 48 mm printhead width on 50 mm labels at 203 DPI.
- **Identifier Single Source:** Reconciled priority ordering (`serverId` > `barcode` > `qrCode` > `BM-{id}`) matching text and QR payload.
- **Hardware Acceptance Status:** Clarified and permanently documented that physical printing remains pending hardware attachment.

### [2026-10-27] Phase 2G-18B — Dual-Device Compatibility (Galaxy S4 Mini & Galaxy S23)
- Upgraded `compileSdkVersion` to 33, `targetSdkVersion` to 33, preserving `minSdkVersion 16`.
- Declared Android 12+ runtime Bluetooth permissions (`BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN`) and capped legacy permissions at `maxSdkVersion="30"`.
- Verified clean execution and zero crashes on physical S4 Mini (`08ebe4e5`) and physical S23 (`RFCW31M1H0Y`).
- Clean build and 9 unit tests passed with exit code 0.

### [2026-10-27] Phase 2G-18C — Windows USB Hardware Discovery, Protocol Calibration & Deployment
- Connected SEZNIK Tej thermal printer via workstation USB port (`USB002`, PnP `USB\VID_5958&PID_0150`, Device `YXWL  Y50-SEZNIK`).
- Device identity from self-test: Bluetooth name `SEZNIK-TEJ_2330`, Firmware `2.0.9`, Serial `Y5025511730`.
- Discovered printer firmware operates natively in ESC/POS mode and does not parse TSPL or text `GS ( k` QR codes.
- Implemented and validated ESC/POS raster mode (`GS v 0`) with monochrome bit-image rendering.
- Calibrated roll gap positioning via `GS FF` (`0x1D 0x0C`) to reliably stop at each 2 mm die-cut gap across consecutive labels without drifting.
- Switched default printer protocol in `PrinterManager.java` and `LabelPrintActivity.java` to `ESC/POS (Recommended for SEZNIK Tej)`.
- Deployed updated build to connected Samsung Galaxy S4 Mini (`08ebe4e5`), verified zero crash logs. Ready for Bluetooth pairing.

### [2026-10-28] Phase 2G-18D — Tear Alignment & Xiamen Print Future / LuckPrinter Label Positioning Integration
- Deconstructed OEM Windows Inno driver (`Y50PUNI.dll`) and companion OEM protocol binaries (`libapp.so`) from TEJ Driver & Software package.
- Discovered manufacturer vendor commands for label alignment:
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

### [2026-10-28] Phase 2G-19 — Barcode / QR Scanner & Stock Audit Cookbook
- **Optical Decoding Architecture:**
  - Uses native `android.hardware.Camera` SurfaceView in `CameraPreview.java` with continuous preview callback.
  - Passes frame byte buffers to `PlanarYUVLuminanceSource` and `MultiFormatReader` with `HybridBinarizer`.
  - Supports 2D QR Codes as well as 1D barcodes (Code 128, Code 39, EAN-13, EAN-8, UPC-A, UPC-E).
- **Identifier Matching Rules:**
  - Resolved through `BarcodeLookupHelper.findMatchingItems()`:
    1. `serverId` (exact match)
    2. `barcode` (exact match)
    3. `qrCode` (exact match)
    4. `BM-{id}` fallback (extracts local SQLite integer ID)
- **Stock Audit Workflow:**
  - Scanned item is displayed immediately on `ScanAuditActivity`.
  - Current recorded stock and unit are shown.
  - Counted quantity can be entered manually or stepped via +/- buttons.
  - Variance is calculated in real time: `Difference = Counted - Current`.
  - Tapping "Apply Count" shows a confirmation dialog with explicit delta.
  - Persistence uses `InventoryRepository.adjustStock()` which writes a `StockHistory` entry.
  - "Scan Next Item" resets scanner state and enables the next scan without exiting.
- **Testing & Troubleshooting:**
  - Run host unit tests: `.\gradlew.bat testDebugUnitTest` (Includes `BarcodeLookupUnitTest` and `LabelPrintingUnitTest`).
  - For camera permission issues on Android 6+, `PermissionHelper.hasCameraPermission()` prompts for runtime permission.
  - Fallback: "Manual" button allows typing identifiers directly if camera hardware is unavailable.

### [2026-10-28] Phase 2G-20 — Physical Device Testing & ADB Authorization Guide
- **Physical Device Target:** Samsung Galaxy M30 (`SM-M305F`, Android 10 / API 29, serial `3200ecaa4e53761f`) and Samsung Galaxy S23 (`SM-S911B`, Android 16 / API 36, serial `RFCW31M1H0Y`).
- **Verified Steps on Device:**
  - Installed `app-debug.apk` cleanly via ADB on both M30 and S23.
  - Granted `android.permission.CAMERA`, `BLUETOOTH_CONNECT`, and `BLUETOOTH_SCAN`.
  - Validated native optical camera stream on S23 (`ConfigureStreams: cameraId=0, Unihal is bypass mode`).
  - Confirmed physical Bluetooth bonding on S23 with `SEZNIK-TEJ_2330` (`SPP` profile active).
  - Validated manual entry fallback and SQLite database integrity (`DATABASE_VERSION = 14`).
  - Added test item `BM-1002` ("Resistor 10K 0805", Qty: 100 pcs).
- **Physical Acceptance Workflow & User-Verified Results:**
  - Device: Samsung Galaxy S23 (`SM-S911B`, Android 16 / API 36).
  - Bluetooth Printing: **USER-VERIFIED PASS** (Printed 50 mm × 25 mm label on paired `SEZNIK-TEJ_2330`).
  - Optical QR Code Scanning: **USER-VERIFIED PASS** (Viewfinder scanned printed QR and resolved inventory item).
  - Stock-Audit Workflow: **USER-VERIFIED PASS** (Counted quantity input and audit confirmation flow).
  - Scope Note: Multi-copy print batches, full 1D barcode format matrix, and deeper SQLite stock history log audits remain to be exercised in automated integration or extended field use.


### [2026-10-28] Phase 2G-21 — Inventory Completeness Audit & Storage Box Label Cookbook
- **Inventory Completeness Audit Results:**
  - Audited full inventory subsystem; status matrix recorded in `docs/PHASE_2G21_INVENTORY_AUDIT.md`.
  - Item Management, Stock Tracking, Projects/BOM, Purchasing, Dashboard, and Offline sync queue are complete.
  - Storage Box identification was identified as the primary operational requirement prior to building physical racks and cupboards.
  - Fixed `locationId` assignment consistency in `InventoryRepository.java`.
- **Compact Storage Box Label Architecture:**
  - Created `BoxLabelLayoutBuilder.java` specifically targeting 50 mm x 25 mm thermal labels (384 x 152 dots active canvas at 203 DPI).
  - High-visibility Box Identifier header (e.g. `BOX-001`, `BIN-12`).
  - Container title / name with width-bounded truncation.
  - Category, item count banner, and secondary description.
  - Crisp 108 x 108 dot QR code encoding the Box Identifier with quiet zone margins.
  - Bottom horizontal divider with hierarchical location path (e.g. `Loc: Workshop > Shelf 1`).
  - Strict 0-dot bleed guarantees no text or image content spills across the 2 mm inter-label die-cut gap.
- **Workflow & UI Integration:**
  - `LabelPrintActivity.java` accepts box extras (`EXTRA_BOX_ID`, `EXTRA_BOX_TITLE`, `EXTRA_BOX_CATEGORY`, `EXTRA_BOX_LOC_PATH`).
  - `LocationHierarchyActivity.java` includes a dedicated **Print Box Label** action button allowing users to generate physical container labels directly from the location tree.
- **Verification Cookbook:**
  - Run full test suite: `.\gradlew.bat testDebugUnitTest` (Includes `BoxLabelPrintingUnitTest`, `BarcodeLookupUnitTest`, `LabelPrintingUnitTest`).
  - Compile debug APK: `.\gradlew.bat assembleDebug`.

### [2026-10-28] Phase 2G-22 — Amazon Historical Inventory Import & Device Deployment Cookbook
- **Address Filter Criteria:** Shipped to `Chidambaram Valathappan, 3b, 3rd Floor, Blue Leaf Avenue, Kalyanasundharam Street, Molagoundanpalayam, ERODE 638002, India`.
- **Validation & Mapping Artifacts:**
  - `amazon_inventory_validation_report.json`: Validation statistics, discrepancy analysis, refund exclusions, and address audit.
  - `benchmate_amazon_field_mapping.md`: Field-by-field mapping to `inventory`, `purchase_sources`, and `purchase_orders`.
  - `benchmate_amazon_import_report.json`: Database import metrics and inserted records log.
- **Database Import Workflow:**
  - Atomic transaction: inserts `"Amazon.in"` into `purchase_sources` (if not present), inserts 220 items with `serverId = importRecordId`, `barcode = asin`, `quantity = quantityPurchased`, and detailed forensic notes.
  - Idempotency verified: re-running import detects existing `serverId` and skips 100% of duplicates without schema corruption.
- **Physical Device Deployment Commands:**
  - **Samsung Galaxy S23 (`RFCW31M1H0Y`):**
    ```powershell
    adb -s RFCW31M1H0Y push deploy_payload/benchmate.db /data/local/tmp/benchmate.db
    adb -s RFCW31M1H0Y shell "chmod 777 /data/local/tmp/benchmate.db"
    adb -s RFCW31M1H0Y shell "run-as com.chida.benchmate cp /data/local/tmp/benchmate.db databases/benchmate.db"
    adb -s RFCW31M1H0Y shell "am force-stop com.chida.benchmate"
    adb -s RFCW31M1H0Y shell "am start -n com.chida.benchmate/.activity.MainActivity"
    ```
  - **Samsung Galaxy S4 Mini (`08ebe4e5`):**
    ```powershell
    .\deploy_to_s4mini.ps1
    ```

### [2026-10-28] Phase 2G-23 — Inventory Edit Category Dropdown Population
- **Problem:** `InventoryEditActivity` only read from `inventory_categories` table (which can be empty if categories were populated organically via imports/items) and only appended the current item's single category.
- **Fix:** Added `InventoryRepository.getDistinctCategories()` querying `SELECT DISTINCT category FROM inventory WHERE category IS NOT NULL AND TRIM(category) != '' ORDER BY category COLLATE NOCASE ASC`.
- Combined with `CategoryRepository.getAll()` into a sorted `TreeSet(String.CASE_INSENSITIVE_ORDER)`.
- Dropdown now shows `"Select Category"` followed by all distinct sorted categories matching the list filter behavior in `InventoryActivity`.

### Asana Task Synchronization Playbook

- **Dedicated Board GID:** `1220077989069241`
- **Board URL:** https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637
- **Task Search & Duplication Check:** Run `POST /v1/asana/get-project-tasks` with `projectGid: "1220077989069241"` before creating tasks.
- **Task Creation:** Call `POST /tasks` with `data: {"projects": ["1220077989069241"], "name": "<Title>", "notes": "<Technical Details & Acceptance Criteria>"}`.
- **Task State Transitions:** Keep task state updated through `Inbox` -> `Next` -> `In Progress` -> `Waiting` -> `Completed`.
- **Local Reference Logging:** Record all active tasks in `ASANA_TASKS.md` immediately upon creation.

## Central Platform Links
- **Notion Master Page:** https://app.notion.com/p/DIY-Home-Projects-4078643627db800890a8e03ff8e66348
- **Dedicated Project Notion Page:** https://app.notion.com/p/1-BenchMate-40a8643627db80d7b7e1d748f7a5dbca?source=copy_link
- **Dedicated Asana Board:** https://app.asana.com/1/1200830185862869/project/1220077989069241/list/1220078192977637
- **Asana Notes:** https://app.asana.com/1/1200830185862869/project/1220077989069241/note/1220078192977643
- **Asana Files:** https://app.asana.com/1/1200830185862869/project/1220077989069241/files/1220078192985013
- **GitHub Repository:** https://github.com/Chidambaramvalathappan/BenchMate.git
- **OneDrive Technical Documentation:** https://1drv.ms/w/c/e35b2247afc5684f/IQATInOA8kAQRqnHxgpzpF2xAUNu-TyX0YR-MQDEHvT81xo?e=0j3AoA
- **Google Drive Storage:** https://drive.google.com/drive/folders/12huFoyuoc04BQLUG9rcoqoDuY6Wqb7aU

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