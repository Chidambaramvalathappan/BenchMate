<callout icon="🏛️">
	Canonical Master Index for the Home Lab DIY multi-project workspace. Managed via Antigravity with WithOne integration bridge.
</callout>
## **System Responsibilities & Source-of-Truth Rules**
- **Local Source / Git: **Implementation, code history, build/test evidence, and configuration.
- **Notion: **Requirements, architecture, design decisions, and verified implementation documentation.
- **Asana: **Actionable tasks, bugs, priorities, blockers, and milestone progress.
- **Google Drive / OneDrive: **Supporting reference files, backups, manuals, screenshots, and datasheets.
- **Figma: **UI designs, shared design tokens, and application prototypes where applicable.
- **WithOne: **Integration bridge connecting Antigravity to external cloud services.
<callout icon="🛡️">
	Development Rule: Antigravity must preserve existing business logic, uncommitted Git changes, project compatibility requirements (e.g. Android API 19), and existing UI IDs unless explicitly approved.
</callout>
---
# **1. Android Applications**
<page url="https://app.notion.com/p/40a8643627db80d7b7e1d748f7a5dbca">**1. BenchMate**</page>
- **Local Path: **F:\\Android\\WorkSpace\\Running\\BenchMate
- **Technology: **Native Java, Android XML Layouts, Min SDK 16 / Compile SDK 19-33, Gradle
- **Purpose: **Hardware lab inventory and bench management, QR/barcode scanning, Bluetooth thermal label printing, and stock audits.
- **Current Status: **Active Development. 30 uncommitted working files (Phase 2G-20 / 2G-21 box labels and Amazon import validation).
- **Known Dependencies: **SQLite (DATABASE_VERSION=14), ZXing Core 3.3.0, Bluetooth SPP RFCOMM, CommonAPI (planned sync).
- **Documentation: **Local AGENTS.md, skill.md, README.md.
- **Related Asana Board: **[Apps & Software Development (gid: 1219849554825664)](https://app.asana.com/0/1219849554825664/1219849554825664)
- **Supporting Files: **Google Drive (SM-S911B.json).
<page url="https://app.notion.com/p/40a8643627db809b8a41e5b521c50737">**2. Budget_plus_android**</page>
- **Local Path: **F:\\Android\\WorkSpace\\Running\\Budget_plus_android
- **Technology: **Native Java, Android XML Layouts, API 19 / Compile SDK 33, Gradle
- **Purpose: **Personal budget management, expense tracking, recurring transactions, and financial analytics.
- **Current Status: **Stable / Verified. Clean Git master branch.
- **Known Dependencies: **SQLite local database, CommonAPI backend (planned sync).
- **Documentation: **[Local AGENTS.md, README.md, and Notes reference page (Notes -\> C# Android -\> Budget Plus).](https://app.notion.com/p/90f74a645681496587b876a6474c028e)
- **Related Asana Board: **[Budget Plus Android (Archived gid: 1200830185895475)](https://app.asana.com/0/1200830185895475/1200830185895475)
- **Supporting Files: **Google Drive (Budget Plus - Device Backups, AndroMoney_Google_Backup.db).
<page url="https://app.notion.com/p/40a8643627db8004a67dcfc148e800e0">**3. ShoppingCart**</page>
- **Local Path: **F:\\Android\\WorkSpace\\Running\\ShoppingCart
- **Technology: **Native Java, Android XML Layouts, Gradle
- **Purpose: **Shopping list and cart calculation assistant.
- **Current Status: **Stable / Baseline. Clean Git master branch. Documentation gap (needs AGENTS.md).
- **Known Dependencies: **SQLite database.
- **Documentation: **[Notes reference page (Notes -\> C# Android -\> Shopping Cart).](https://app.notion.com/p/90f74a645681496587b876a6474c028e)
- **Related Asana Board: **[Shopping Cart (Archived gid: 1200830276683311)](https://app.asana.com/0/1200830276683311/1200830276683311)
- **Supporting Files: **Not yet audited.
<page url="https://app.notion.com/p/40a8643627db807fa074f3547f0f74e0">**4. MIFID_PocketMonitor**</page>
- **Local Path: **F:\\Android\\WorkSpace\\Running\\MIFID_PocketMonitor
- **Technology: **Native Java, Android XML Layouts, API 19 (KitKat 4.4.4), 128x128 monochrome/color UI
- **Purpose: **Pocket status monitor and diagnostics launcher for 4G MIFID hotspot hardware.
- **Current Status: **Active / Tested on hardware (c313b0ea). Clean Git main branch. Upload counter fix pending.
- **Known Dependencies: **Linux network interfaces (rmnet_data0, bridge1), Qualcomm MSM8916 telephony.
- **Documentation: **Local AGENTS.md (canonical hardware spec and change log), README.md.
- **Related Asana Board: **[Apps & Software Development (gid: 1219849554825664)](https://app.asana.com/0/1219849554825664/1219849554825664)
- **Supporting Files: **Google Drive.
---
# **2. .NET Applications and Shared Services**
<page url="https://app.notion.com/p/40a8643627db8032b536ecd0203cce4a">**5. CommonAPI**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\CommonAPI
- **Technology: **ASP.NET Core Web API, C#, Entity Framework / Dapper
- **Purpose: **Master centralized backend API service providing common data endpoints and synchronization for mobile apps (BenchMate, Budget Plus).
- **Current Status: **Clean Git master branch (source). Published binaries in F:\\DotNet\\Build\\CSharp\\CommonAPI.
- **Known Dependencies: **MyUtility_Core, shared SQL database models.
- **Documentation: **[Local AGENTS.md, Notes reference page.](https://app.notion.com/p/90f74a645681496587b876a6474c028e)
- **Related Asana Board: **[.Net Works (gid: 1205443471322479)](https://app.asana.com/0/1205443471322479/1205443471322479)
- **Supporting Files: **OneDrive.
<page url="https://app.notion.com/p/40a8643627db8057b618e204556eb77d">**6. MyUtility_Core**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\MyUtility_Core
- **Technology: **.NET 8.0 C# Class Library
- **Purpose: **Foundational utility class library providing shared helpers, cryptography, logging, and data structures across all .NET projects.
- **Current Status: **Stable / Baseline. Clean Git master branch.
- **Known Dependencies: **Referenced by CommonAPI, FileSyncWeb, SystemInspector, MyWindowService.
- **Documentation: **[Local AGENTS.md, Notes reference page.](https://app.notion.com/p/90f74a645681496587b876a6474c028e)
- **Related Asana Board: **[My Utility C# (Archived gid: 1200830278353232) / .Net Works](https://app.asana.com/0/1200830278353232/1200830278353232)
- **Supporting Files: **OneDrive.
<page url="https://app.notion.com/p/40a8643627db80e79371cb16c14b48ca">**7. FileSyncWeb**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\FileSyncWeb
- **Technology: **ASP.NET Web / API, C#, Docker support
- **Purpose: **Web-based file synchronization controller and remote transfer endpoints.
- **Current Status: **Clean Git master branch (source). Published binaries in F:\\DotNet\\Build\\CSharp\\FileSyncWeb.
- **Known Dependencies: **MyUtility_Core, FileSyncConsole.
- **Documentation: **Local README.md.
- **Related Asana Board: **[.Net Works (gid: 1205443471322479)](https://app.asana.com/0/1205443471322479/1205443471322479)
- **Supporting Files: **OneDrive.
<page url="https://app.notion.com/p/40a8643627db80db9122f0e5581b4456">**8. FileSyncConsole**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\FileSyncConsole
- **Technology: **.NET Core C# Console Application, Dockerfile
- **Purpose: **Headless console utility for automated file synchronization routines and background sync jobs.
- **Current Status: **Git initialized (master, 0 commits, untracked files). Needs AGENTS.md backfill.
- **Known Dependencies: **MyUtility_Core, FileSyncWeb.
- **Documentation: **Not yet audited.
- **Related Asana Board: **[.Net Works (gid: 1205443471322479)](https://app.asana.com/0/1205443471322479/1205443471322479)
- **Supporting Files: **OneDrive.
<page url="https://app.notion.com/p/40a8643627db80868973f979d81cba92">**9. SystemInspector**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\SystemInspector
- **Technology: **.NET Core C# CLI Utility
- **Purpose: **Hardware, system resources, and OS telemetry inspection tool.
- **Current Status: **Stable / Baseline. Clean Git master branch.
- **Known Dependencies: **MyUtility_Core.
- **Documentation: **Local README.md.
- **Related Asana Board: **[.Net Works (gid: 1205443471322479)](https://app.asana.com/0/1205443471322479/1205443471322479)
- **Supporting Files: **OneDrive.
<page url="https://app.notion.com/p/40a8643627db800e9ecbd1326c27d1f7">**10. MyWindowService**</page>
- **Local Path: **F:\\DotNet\\WorkSpace\\DotNet\\Running\\MyWindowService
- **Technology: **.NET Framework 4.8 C# Windows Service
- **Purpose: **Continuous Windows background worker daemon for monitoring, logging, and system automation.
- **Current Status: **Active / 4 uncommitted files on master (InstallUtil, Repository, Service1).
- **Known Dependencies: **Windows Service Control Manager, MyUtility_Core.
- **Documentation: **[Notes reference page (Notes -\> C# Android -\> Window Service).](https://app.notion.com/p/90f74a645681496587b876a6474c028e)
- **Related Asana Board: **[Window Service (Active gid: 1200830331156793)](https://app.asana.com/0/1200830331156793/1200830331156793)
- **Supporting Files: **OneDrive.
---
# **3. Electronics and ESP32 Firmware**
<page url="https://app.notion.com/p/40a8643627db804a88cec657cc6b7f53">**11. ESP32_SIM868_MIN_VER**</page>
- **Local Path: **F:\\Electric\\Arduino\\ESP32_SIM868_MIN_VER
- **Technology: **ESP32 C++ (Arduino IDE / arduino-cli), SIM868 GSM/GPRS/GPS, BLE UART Manager
- **Purpose: **GPS tracking, cellular telemetry, and BLE serial configuration interface.
- **Current Status: **Active / Non-Git on disk. Preserved uncommitted changes.
- **Known Dependencies: **SIMCom SIM868 module, FreeRTOS BLE stack, HardwareSerial.
- **Documentation: **[Local AGENTS.md, ESP32_SIM868_PROJECT_SPEC.md, Notes reference page (Notes -\> Electric -\> Arduino / SIM800L).](https://app.notion.com/p/9b27a66cc91f4e39a24d107a5d947505)
- **Related Asana Board: **[Arduino (Active gid: 1200830332712359) / Electronics & Home Automation](https://app.asana.com/0/1200830332712359/1200830332712359)
- **Supporting Files: **Google Drive.
<page url="https://app.notion.com/p/40a8643627db8020b4c2cb76cbeaf0ca">**12. ESP32_A7672_SHARVI**</page>
- **Local Path: **F:\\Electric\\Arduino\\ESP32_A7672_SHARVI
- **Technology: **ESP32 C++ (Arduino IDE), SIMCom A7672S 4G LTE, ST7735/TFT Display, GPS, MQTT
- **Purpose: **Advanced 4G LTE telemetry node, cloud telemetry publisher, and remote display terminal.
- **Current Status: **Active / Non-Git on disk. Needs AGENTS.md backfill.
- **Known Dependencies: **SIMCom A7672S LTE Cat-1, UART, TFT LCD, TinyGSM/custom AT parser.
- **Documentation: **[Local hardware_details.md, Notes reference page (Notes -\> Electric -\> SIMA7672S -\> Notes 1: Watchdog & MQTT stability).](https://app.notion.com/p/2d58643627db80c28867e04232a77141)
- **Related Asana Board: **[Arduino (Active gid: 1200830332712359) / Electronics & Home Automation](https://app.asana.com/0/1200830332712359/1200830332712359)
- **Supporting Files: **Google Drive.
<page url="https://app.notion.com/p/40a8643627db807f9d58fab755dda90e">**13. ESP32_A7672_test**</page>
- **Local Path: **F:\\VSCode\\ESP32_A7672_test
- **Technology: **ESP32 C++ (VSCode / PlatformIO), SIMCom A7672S 4G
- **Purpose: **Dedicated testing workbench and diagnostic scratchbed for A7672 modem AT commands, GPS, and HTTP/MQTT routines.
- **Current Status: **Active workbench / Non-Git on disk.
- **Known Dependencies: **Shared hardware testbed with ESP32_A7672_SHARVI.
- **Documentation: **[Notes reference page (Notes -\> Electric -\> SIMA7672S).](https://app.notion.com/p/1358643627db804e8a4af32d51c6b98b)
- **Related Asana Board: **[Arduino (Active gid: 1200830332712359) / Electronics & Home Automation](https://app.asana.com/0/1200830332712359/1200830332712359)
- **Supporting Files: **Google Drive.
---
# 4. Engineering Milestones & Implementation Progress
## Milestone: Engineering Batch 2 Closeout (2026-10-28)
- **MIFID Pocket Monitor Display Bug:**
	- **Status:** Implemented and Build-Verified (Physical verification pending device reconnection).
	- **Root Cause Established:** Data collection via sysfs (`rmnet_data0` rx/tx bytes) was functioning normally. Defect was horizontal text clipping on the 128x128 160dpi display where `DATA` label + `"DL xxxMB  UL xxxMB"` exceeded the \~95px available line width in `activity_main.xml`.
	- **Smallest Safe Fix Applied:**
		1. `activity_main.xml`: Changed `tv_box_data_traffic` to `0dp` with `layout_weight="1"` and trimmed margin.
		2. `MainActivity.java`: Added `formatCompactTraffic()` converting units (`MB` -\> `M`, `KB` -\> `K`, `GB` -\> `G`) and formatting as `D:xxxM U:xxxM` (\~15 chars), fitting comfortably without clipping.
	- **Build Verification:** `gradlew.bat assembleDebug` succeeded cleanly (exit code 0, 30 actionable tasks).
	- **Hardware Verification:** Physical MIFID device (`c313b0ea`) is currently detached (`adb devices -l` = 0 attached devices).
- **Documentation Backfill Completed:**
	- Authored canonical `README.md` and `AGENTS.md` for `ShoppingCart`, `FileSyncConsole`, `MyWindowService`, and `ESP32_A7672_SHARVI`.
- **SDK Level Validation Audit:**
	- Verified `Budget_plus_android` is `minSdkVersion 24 / targetSdkVersion 34` (correcting earlier audit claim that it was API 19).
	- Verified `MIFID_PocketMonitor` is `minSdk 19 / targetSdk 33`.
	- Verified `BenchMate` is `minSdkVersion 16 / targetSdkVersion 33`.
	- Verified `ShoppingCart` is `minSdkVersion 16 / targetSdkVersion 29`.
- **Preservation Check:**
	- All 30 uncommitted working files in `BenchMate` and 4 in `MyWindowService` strictly preserved. No git resets, stashes, or commits performed.
## Milestone: Engineering Batch 3 — CommonAPI Mobile Sync Architecture Proposal (2026-10-28)
- **Status:** Architecture & Requirements Specification Complete (Design Only — Zero Code Mutations).
- **Specification Document:** `F:\DotNet\WorkSpace\DotNet\Running\CommonAPI\MOBILE_SYNC_SPECIFICATION.md`
- **Core Sync Contract Defined:**
	- **Incremental Pull-Push:** Watermarked client cursor (`lastSyncTimestamp`) + batched push with UUID v4 `batchId` idempotency.
	- **Dual-Key Identity:** Preserves local SQLite integer `id` for fast UI joins, paired with globally unique `serverId` (UUID v4) for multi-device synchronization.
	- **Conflict Resolution:** Server-coordinated Last-Write-Wins (LWW) based on UTC timestamps with version increments and soft-deletion precedence.
	- **Authentication:** Reuses CommonAPI's existing `BasicAuthenticationHandler` (`Authorization: Basic base64(username:password)`).
- **Candidate Application Scope Analysis:**
	1. **BenchMate:** High Readiness. Pre-built with `serverId`, `syncStatus`, `updatedAt`, and `sync_queue` table in `DatabaseHelper.java`. Recommended as **Phase 1 pilot**.
	2. **Budget Plus Android:** Moderate Readiness. Existing active Web API client (`HttpHelper`), but local SQLite tables (`note`, `element`) require an additive schema migration (`serverId`, `updatedAt`, `syncStatus`) before two-way sync. Recommended as **Phase 2**.
	3. **ShoppingCart:** Deferred. Ephemeral single-device utility with no current multi-device sync justification.
- **Open Decisions Submitted to User:**
	- Dedicated SQL Server tables vs. mapping to legacy `TblAsset`.
	- Wi-Fi SSID restriction vs. unrestricted cellular sync.
	- Single-user shared home inventory vs. isolated user partitioning.