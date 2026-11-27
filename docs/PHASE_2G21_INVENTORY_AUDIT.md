# BenchMate Phase 2G-21 — Inventory Completeness Audit

**Date:** 2026-10-28  
**Project:** BenchMate (`com.chida.benchmate`)  
**Database Version:** 14  
**Target Hardware:** Samsung Galaxy S23 (Android 16 / API 36), SEZNIK Tej Bluetooth Mini Thermal Label Printer (58 mm, 50 × 25 mm labels)  
**Min / Target SDK:** Min SDK 16 (Android 4.1+), Target SDK 19 (Android 4.4 KitKat compatibility preserved)

---

## 1. Executive Summary

An exhaustive codebase inspection and functional audit of the BenchMate inventory module was conducted prior to expanding label printing. The audit evaluated all sub-modules against offline-first principles, SQLite schema stability (`DATABASE_VERSION = 14`), API 19 lifecycle safety, and real-world physical workshop usability.

### Status Categorization Key
- **COMPLETE**: Fully implemented, verified against database and UI contracts, accessible via navigation, and operational offline.
- **PARTIAL**: Basic framework implemented, but minor gaps or workflow refinements identified.
- **BROKEN / BUG**: Implemented but exhibits functional, lifecycle, or validation defects.
- **MISSING**: Necessary for day-to-day workshop operation but entirely absent from current codebase.
- **FUTURE**: Planned for server synchronization (Phase 3) or advanced rack management once physical infrastructure is built.

---

## 2. Inventory Sub-Module Audit Matrix

| Sub-Module / Area | Feature / Capability | Status | Implementation Details & Evidence | Action / Recommendation |
| :--- | :--- | :--- | :--- | :--- |
| **A. Item Management** | Add / Edit Item | **COMPLETE** | `InventoryEditActivity.java`, `activity_inventory_edit.xml`. Supports name, category, quantity, unit (linked to units table or custom text), location (picker + free text), box, bin, barcode, QR code, MOQ, reorder level, description, purchase source, purchase URL, and photo URI. | Preserved. Validation handles negative stocks and empty strings safely. |
| | Delete Item | **COMPLETE** | `InventoryRepository.deleteItem(id)`. Integrated into `InventoryEditActivity` with alert dialog confirmation. | Preserved. Cleanly cascades or leaves audit records. |
| | Barcode / QR Assignment | **COMPLETE** | Editable fields in `InventoryEditActivity`. Integrated with `BarcodeLookupHelper` and `ScanAuditActivity`. | Preserved. Fallback to `BM-{id}` when empty. |
| | Image Attachment | **COMPLETE** | Stored in `inventory.imageUri`. Loaded safely with downsampling in `InventoryAdapter` and `InventoryEditActivity`. | Preserved. |
| **B. Storage & Box Management** | Hierarchical Tree | **COMPLETE** | `inventory_locations` table (`id`, `name`, `parentId`, `imageUri`, `active`, `serverId`). `LocationRepository` computes recursive `getFullPath()`. | Preserved. Handles circular references with depth checks. |
| | Box Representation | **PARTIAL** | Items support a free-text `box` column in `inventory`, and locations can represent boxes (`Location` nodes). However, no dedicated Box Identification label exists. | **Implement Phase 2G-21 Box Label** (`BoxLabelLayoutBuilder.java`). |
| | Physical Rack / Bin Placement | **FUTURE** | Physical workshop racks and cupboards are not yet built. Advanced multi-tiered shelf mapping deferred until furniture is constructed. | Defer rack-wide topological mapping; prioritize individual box labels now. |
| **C. Stock Tracking & Audit** | Quantity Adjustment | **COMPLETE** | `InventoryRepository.adjustStock(id, delta, reason)` atomically updates quantity and records transaction into `stock_history`. | Preserved. Used by QuickStock, ScanAudit, and ProjectPart workflows. |
| | Quick Stock Adjuster | **COMPLETE** | `QuickStockActivity.java` allows +/- 1, 5, 10 increments and custom decimal adjustments with instant audio/haptic feedback. | Preserved. |
| | Optical Scan & Audit | **COMPLETE** | `ScanAuditActivity.java` with live camera preview, ZXing decode, item resolution via `BarcodeLookupHelper`, delta adjustment, and audit log. | User-verified PASS on physical Samsung Galaxy S23. |
| | Stock History Audit Log | **COMPLETE** | `stock_history` table (`inventoryId`, `quantityChange`, `reason`, `createdAt`). Inspected via `InventoryEditActivity` history dialog. | Preserved. Complete audit trail maintained. |
| **D. Projects & Bill of Materials** | Project Definition | **COMPLETE** | `projects` table (`id`, `name`, `description`, `status`, `targetDate`). `ProjectEditActivity` supports statuses: Planning, In Progress, On Hold, Completed, Cancelled. | Preserved. |
| | BOM / Project Parts | **COMPLETE** | `project_parts` table (`projectId`, `inventoryId`, `quantityRequired`, `quantityUsed`, `notes`). | Preserved. |
| | Part Allocation & Deduction | **COMPLETE** | `ProjectPartRepository.usePart()` automatically decrements `inventory.quantity` and writes reason `Project Part Allocation: [Project Name]` to `stock_history`. | Preserved. Prevents over-deduction beyond stock if restricted. |
| **E. Purchasing & Reordering** | Purchase Sources (Suppliers) | **COMPLETE** | `purchase_sources` table (`id`, `name`, `url`, `notes`). Fully managed via `PurchaseSourceRepository` and `PurchaseSourcesActivity`. | Preserved. |
| | Reorder Warnings (Low Stock) | **COMPLETE** | `InventoryRepository.getLowStockItems()` compares `quantity <= minimumStockQuantity`. Highlighted in `InventoryActivity` and Operations Dashboard. | Preserved. |
| | Purchase Orders & Receiving | **COMPLETE** | `purchase_orders` and `purchase_order_items` tables. `PurchaseDetailActivity` allows marking items received, which increments inventory quantity and logs receipt history. | Preserved. |
| **F. Dashboard & Navigation** | Operations Dashboard | **COMPLETE** | `OperationsDashboardActivity.java` displays Total SKUs, Low Stock alerts, Open Purchase Orders, Active Project parts commitments, and Quick Navigation buttons. | Preserved. Serves as central command center. |
| | Navigation Integrity | **COMPLETE** | `MainActivity.java` and Options Menu provide immediate access to Inventory, Quick Stock, Scanner Audit, Projects, Locations, Suppliers, and Settings. | Preserved. |
| **G. Offline Architecture & Sync** | Local SQLite Schema | **COMPLETE** | `DATABASE_VERSION = 14`. All core tables include `serverId`, `active`, and audit timestamps. | Preserved. No schema modification needed for Phase 2G-21. |
| | Sync Queue Mechanism | **COMPLETE** | `sync_queue` table records entity changes (`operation`, `entityType`, `entityId`, `payload`). | Stored offline. HTTP sync disabled until C# API is finalized. |
| **H. Printing & Identification** | Item Label Printing | **COMPLETE** | `LabelLayoutBuilder.java` and `LabelPrintActivity.java`. Formats 384 × 152 dots ESC/POS raster labels with item name, ID, quantity, unit, location, and 108×108 QR code. | User-verified PASS on physical SEZNIK Tej printer (`SEZNIK-TEJ_2330`). |
| | Box Identification Label | **MISSING** | No dedicated compact container/box label layout exists. Existing layout is designed strictly for single inventory SKUs with quantity and unit. | **ACTION FOR PHASE 2G-21:** Implement `BoxLabelLayoutBuilder.java` and integrate into `LabelPrintActivity` and `LocationHierarchyActivity`. |

---

## 3. Essential Gaps & Required Implementation Plan

### Identified Gap: Container / Storage Box Label Layout
1. **Problem Statement:**  
   The user explicitly requested: *"I will initially use the printer only to identify storage boxes. My new home racks, bins, and cupboards are not built yet. We will revisit rack/bin/cupboard labels and more advanced printing after the physical storage layout is established."*  
   Currently, `LabelLayoutBuilder.java` is specialized for individual parts (rendering "Qty: 100 pcs", "Loc: ..."). When printing a label for a storage box (e.g. `BOX-001: Fasteners & Screws` or Location `Box 12`), the label needs:
   - High-contrast, large header: Box Identifier (e.g. `BOX-042` or location code).
   - Crisp 108 × 108 QR code encoding the container identifier.
   - Box Name / Title (e.g. `M3 & M4 Stainless Hardware`).
   - Summary of Contents or Category (e.g. `Hardware / Fasteners`, `Contents: 12 SKUs`).
   - Clean margin boundaries fitting the exact 384 × 152 dot active raster window with 0 dot bleed over the 2 mm inter-label gap.

2. **Implementation Strategy:**
   - Create `com.chida.benchmate.printer.BoxLabelLayoutBuilder.java` without modifying the verified `LabelLayoutBuilder.java`.
   - Support building a box label from:
     - A `Location` entity (from `inventory_locations`), listing item count and primary category.
     - A custom Box Identifier string and description.
   - Add Box Label support to `LabelPrintActivity.java` via intent extras (`EXTRA_BOX_ID`, `EXTRA_BOX_NAME`, `EXTRA_BOX_DESCRIPTION`, `EXTRA_BOX_CATEGORY`, `EXTRA_BOX_ITEM_COUNT`).
   - Add a "Print Box Label" action in `LocationHierarchyActivity.java` so long-pressing or selecting a location/box lets the user print a physical container label directly.
   - Add automated JVM unit tests in `BoxLabelPrintingUnitTest.java` to guarantee zero raster bleed, proper text wrapping, and valid QR generation.

