# BenchMate Amazon Historical Inventory Field Mapping

**Document Version:** 1.0  
**Date:** 2026-10-28  
**Target Project:** BenchMate (`com.chida.benchmate`)  
**Database Schema Version:** `DATABASE_VERSION = 14` (`benchmate.db`)  
**Data Sources:**
- `blue_leaf_orders_inventory.json` (221 purchase candidate items)
- `blue_leaf_orders_history.json` (201 orders, 293 line items)

---

## 1. Architecture Principles & Constraints

1. **Strict Offline-First Preservation:** All data must be storable and readable within local SQLite without depending on a remote server.
2. **Schema Stability (`DATABASE_VERSION = 14`):** Existing tables (`inventory`, `purchase_sources`, `purchase_orders`, `purchase_order_items`, `units`, `inventory_categories`) have designated fields for procurement, source URLs, barcodes, and audit tracking.
3. **Identifier Contract:**
   - `inventory.id`: SQLite `INTEGER PRIMARY KEY AUTOINCREMENT`. Internal local foreign-key anchor only.
   - `inventory.serverId`: Independent global identifier string. Mapped directly to Amazon's canonical `importRecordId` (e.g. `AMZ-171-2690899-7125104-B09QSBXK96-1`). This guarantees idempotency upon re-import.
   - `inventory.barcode`: Mapped to Amazon `asin` (e.g. `B09QSBXK96`). Enables optical barcode/camera lookup via ZXing scanner.
   - `inventory.qrCode`: Synthesized canonical QR identifier matching `importRecordId` or `AMZ-{asin}`.
4. **Historical Purchase Candidates Safeguard:**
   - All 221 records are unconfirmed purchase candidates (`inventoryStatus: UNVERIFIED`, `ownershipConfirmed: false`, `condition: UNKNOWN`).
   - Stored in `inventory.notes` and `inventory.description` to ensure physical auditing is required before assuming workshop presence.
5. **No Per-Item Summing of Order Total:**
   - `orderTotal` is an invoice-level figure. It is preserved in the detailed JSON metadata payload and purchase order tracking, never multiplied or summed across individual line items.

---

## 2. Table-by-Table Field Mapping

### Table A: `inventory` (Active / Historical Inventory Candidates)

| Amazon Inventory JSON Field | SQLite Column (`inventory`) | SQLite Type | Transformation / Default Rule | Notes / Justification |
| :--- | :--- | :--- | :--- | :--- |
| `importRecordId` | `serverId` | `TEXT` | Exact string (e.g. `AMZ-171-2690899-7125104-B09QSBXK96-1`) | Primary idempotency anchor. Prevents duplicates on repeated import. |
| `productName` | `name` | `TEXT` | `productName.trim()` (fallback: `productNameNormalized`) | Core inventory item display name. |
| `category` | `category` | `TEXT` | Exact string (e.g. `Cables and Adapters`, `Electronics`, `Storage`, `Tools`, `Unclassified`) | Matches category text or maps to existing category names. |
| `quantityPurchased` | `quantity` | `DOUBLE` | `Math.max(0.0, quantityPurchased)` | Base stock quantity. (Note: 1 record has `quantityPurchased = 0`; excluded or imported with 0 qty). |
| *(implicit)* | `unit` | `TEXT` | Default `"pcs"` | Standard workshop count unit. |
| *(implicit)* | `unitId` | `INTEGER` | ID of `"pcs"` from `units` table (or `NULL` if not seeded) | Foreign key to units table. |
| `storageLocation` | `location` | `TEXT` | If null, `"Unassigned Storage"` | Storage shelf/box location string. |
| *(implicit)* | `locationId` | `INTEGER` | `NULL` | Will be assigned when user allocates item to a physical box or shelf. |
| `asin` | `barcode` | `TEXT` | Exact ASIN string (e.g. `B09QSBXK96`) | Enables optical camera scanning and barcode lookup. |
| `importRecordId` | `qrCode` | `TEXT` | Exact string `importRecordId` | Matches printed container / item QR code. |
| `productNameNormalized` + specs | `description` | `TEXT` | Structured text: `ASIN: {asin} | Dept: {department} | Condition: {purchaseCondition}` | Detailed specifications and Amazon product metadata. |
| `notes` + metadata audit | `notes` | `TEXT` | Structured audit trail: `[AMAZON HISTORICAL CANDIDATE] Status: {inventoryStatus} | OwnershipConfirmed: {false} | Condition: {condition} | Order: {sourceOrderId} | Date: {sourceOrderDate} | UnitPrice: ₹{unitPrice} | ItemTotal: ₹{itemTotal} | Notes: {notes}` | Preserves all forensic audit details without requiring new schema columns. |
| *(lookup)* | `purchaseSourceId` | `INTEGER` | ID of `"Amazon.in"` in `purchase_sources` table | Automatically links to Amazon vendor profile. |
| `productUrl` | `purchaseUrl` | `TEXT` | Exact URL (e.g. `https://www.amazon.in/dp/B09QSBXK96`) | One-click browser access to reorder or view specifications. |
| *(system)* | `moq` | `DOUBLE` | `1.0` | Default Minimum Order Quantity. |
| *(system)* | `minimumStockQuantity` | `DOUBLE` | `0.0` | Reorder alert threshold. |
| `sourceOrderDate` | `createdAt` | `INTEGER` | Epoch milliseconds parsed from `sourceOrderDate` (or import time) | Preserves historical timeline. |
| *(system)* | `updatedAt` | `INTEGER` | Current epoch milliseconds | Audit timestamp. |
| *(system)* | `createdIn` / `updatedIn`| `TEXT` | `"import_amazon_json"` | Device audit identifier. |
| *(system)* | `createdBy` / `updatedBy`| `TEXT` | `"Chidambaram"` | User audit identifier. |
| *(system)* | `syncStatus` | `INTEGER` | `0` | Unsynced local state for future C# API sync engine. |

---

### Table B: `purchase_sources` (Vendor Master)

| JSON Field | SQLite Column (`purchase_sources`) | Value / Transformation |
| :--- | :--- | :--- |
| `purchaseSource` | `name` | `"Amazon.in"` |
| *(source domain)* | `type` | `"Online Retail"` |
| *(source location)* | `location` | `"India"` |
| `website` | `url` | `"https://www.amazon.in"` |
| *(audit notes)* | `notes` | `"Imported from Amazon Order History export. Primary supplier for historical inventory candidates."` |
| *(system)* | `active` | `1` |
| *(system)* | `serverId` | `"PS-AMAZON-IN"` |

---

### Table C: `purchase_orders` & `purchase_order_items` (Order History Tracking)

For full order-level history (from `blue_leaf_orders_history.json`):

| Order JSON Field | Column (`purchase_orders`) | Notes |
| :--- | :--- | :--- |
| `sourceOrderId` | `orderNumber` | Exact Amazon Order ID (e.g. `171-2690899-7125104`) |
| `purchaseSourceId` | `purchaseSourceId` | Foreign key to `purchase_sources` (`Amazon.in`) |
| `orderDate` | `orderDate` | Formatted order date string |
| `orderStatus` | `status` | Mapped to `CLOSED`, `SHIPPED`, `CANCELLED`, `AUTHORIZED` |
| `orderTotal` | `totalAmount` | **Order-level total amount (never summed per item)** |
| `notes` / basis | `notes` | Order total basis and invoice reference |

| Item JSON Field | Column (`purchase_order_items`) | Notes |
| :--- | :--- | :--- |
| `inventoryId` | `inventoryId` | Local inventory ID once created |
| `productName` | `description` | Item description |
| `quantityPurchased` | `quantityOrdered` | Units ordered on this invoice |
| `quantityPurchased` | `quantityReceived` | Units received (if `shipmentStatus == SHIPPED`) |
| `unitPrice` | `unitPrice` | Exact item price per unit |
| `itemTotal` | `totalPrice` | Total price for this line item |

---

## 3. Unsupported Fields & Schema Preservation Decision

The following JSON attributes do not correspond to native 1st-class columns in `inventory` (`DATABASE_VERSION = 14`):
- `billingAddress` & `shippingAddress`
- `shippingAddressGroupId`
- `returnStatus`
- `refundAmount`
- `inventoryStatus`
- `ownershipConfirmed`
- `condition`
- `sourceFile` & `sourceRecordReference`
- `invoices` array

**Architectural Decision:**  
Rather than altering the stable SQLite database schema (`DATABASE_VERSION = 14`) or creating fragile transient tables, all supplementary metadata is serialized into structured, human-readable key-value pairs stored within the existing `inventory.notes` and `inventory.description` text columns. This preserves 100% of the forensic data while keeping BenchMate 100% compatible with existing Android screens, list adapters, and unit tests.

