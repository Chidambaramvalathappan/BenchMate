package com.chida.benchmate.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "benchmate.db";
    private static final int DATABASE_VERSION = 14;

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    protected DatabaseHelper(Context context, String dbName) {
        super(context, dbName, null, DATABASE_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Inventory Table
        db.execSQL("CREATE TABLE inventory (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "quantity INTEGER, " +
                "unit TEXT, " +
                "unitId INTEGER, " +
                "locationId INTEGER, " +
                "location TEXT, " +
                "box TEXT, " +
                "bin TEXT, " +
                "barcode TEXT, " +
                "qrCode TEXT, " +
                "description TEXT, " +
                "notes TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER, " +
                "serverId TEXT, " +
                "moq INTEGER DEFAULT 0, " +
                "minimumStockQuantity INTEGER DEFAULT 0, " +
                "purchaseSourceId INTEGER, " +
                "purchaseUrl TEXT)");

        // Sync Queue Table
        db.execSQL("CREATE TABLE sync_queue (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "operation TEXT, " +
                "entity TEXT, " +
                "entityId TEXT, " +
                "payload TEXT, " +
                "createdAt INTEGER, " +
                "retryCount INTEGER, " +
                "status INTEGER, " +
                "lastError TEXT)");

        // Waypoints Table
        db.execSQL("CREATE TABLE waypoints (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "altitude REAL, " +
                "accuracy REAL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT)");

        // Outdoor Notes Table
        db.execSQL("CREATE TABLE outdoor_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "note TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT)");

        // Projects Table
        db.execSQL("CREATE TABLE projects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "description TEXT, " +
                "status TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT)");

        // Circuit Notes Table
        db.execSQL("CREATE TABLE circuit_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "note TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT)");

        // Project Parts Table
        db.execSQL("CREATE TABLE project_parts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "inventoryId INTEGER NOT NULL, " +
                "quantityRequired INTEGER DEFAULT 1, " +
                "quantityUsed INTEGER DEFAULT 0, " +
                "notes TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "UNIQUE(projectId, inventoryId))");
                
        db.execSQL("CREATE INDEX idx_project_parts_project ON project_parts(projectId)");
        db.execSQL("CREATE INDEX idx_project_parts_inventory ON project_parts(inventoryId)");

        // Stock History Table
        db.execSQL("CREATE TABLE stock_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "inventoryId INTEGER NOT NULL, " +
                "quantityChange INTEGER NOT NULL, " +
                "reason TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT)");
                
        db.execSQL("CREATE INDEX idx_stock_history_inventory ON stock_history(inventoryId)");

        // Inventory Categories Table
        db.execSQL("CREATE TABLE inventory_categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "active INTEGER DEFAULT 1, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

        // Inventory Locations Table
        db.execSQL("CREATE TABLE inventory_locations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "active INTEGER DEFAULT 1, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");


        // Purchase Sources Table
        db.execSQL("CREATE TABLE purchase_sources (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                "type TEXT, " +
                "location TEXT, " +
                "url TEXT, " +
                "notes TEXT, " +
                "active INTEGER DEFAULT 1, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

        // Purchase Orders Table
        db.execSQL("CREATE TABLE purchase_orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "status TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

        // Purchase Order Items Table
        db.execSQL("CREATE TABLE purchase_order_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "purchaseOrderId INTEGER NOT NULL, " +
                "inventoryId INTEGER NOT NULL, " +
                "quantitySuggested INTEGER NOT NULL DEFAULT 0, " +
                "quantityOrdered INTEGER NOT NULL DEFAULT 0, " +
                "quantityReceived INTEGER NOT NULL DEFAULT 0, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT, " +
                "UNIQUE(purchaseOrderId, inventoryId))");

        db.execSQL("CREATE INDEX idx_purchase_order_items_order ON purchase_order_items(purchaseOrderId)");
        db.execSQL("CREATE INDEX idx_purchase_order_items_inventory ON purchase_order_items(inventoryId)");

        // Units Table
        db.execSQL("CREATE TABLE units (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                "active INTEGER DEFAULT 1, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

        // Inventory Images Table
        db.execSQL("CREATE TABLE inventory_images (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "inventoryId INTEGER NOT NULL, " +
                "imageUri TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT, " +
                "FOREIGN KEY(inventoryId) REFERENCES inventory(id) ON DELETE CASCADE)");
                
        // Project Images Table
        db.execSQL("CREATE TABLE project_images (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "imageUri TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT, " +
                "FOREIGN KEY(projectId) REFERENCES projects(id) ON DELETE CASCADE)");

        // Project Notes Table
        db.execSQL("CREATE TABLE project_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "note TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT, " +
                "FOREIGN KEY(projectId) REFERENCES projects(id) ON DELETE CASCADE)");

        // Project Todos Table
        db.execSQL("CREATE TABLE project_todos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "task TEXT NOT NULL, " +
                "completed INTEGER DEFAULT 0, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT, " +
                "FOREIGN KEY(projectId) REFERENCES projects(id) ON DELETE CASCADE)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE sync_queue ADD COLUMN lastError TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE waypoints (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "altitude REAL, " +
                "accuracy REAL, " +
                "createdAt INTEGER)");
        }
        if (oldVersion < 4) {
            db.execSQL("CREATE TABLE outdoor_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "note TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "createdAt INTEGER)");
        }
        if (oldVersion < 5) {
            db.execSQL("CREATE TABLE projects (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "description TEXT, " +
                "status TEXT, " +
                "createdAt INTEGER)");

            db.execSQL("CREATE TABLE circuit_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "note TEXT, " +
                "createdAt INTEGER)");
        }
        if (oldVersion < 6) {
            db.execSQL("CREATE TABLE project_parts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "inventoryId INTEGER NOT NULL, " +
                "quantityRequired INTEGER DEFAULT 1, " +
                "quantityUsed INTEGER DEFAULT 0, " +
                "notes TEXT, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "UNIQUE(projectId, inventoryId))");
                
            db.execSQL("CREATE INDEX idx_project_parts_project ON project_parts(projectId)");
            db.execSQL("CREATE INDEX idx_project_parts_inventory ON project_parts(inventoryId)");
        }
        if (oldVersion < 7) {
            db.execSQL("CREATE TABLE stock_history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "inventoryId INTEGER NOT NULL, " +
                "quantityChange INTEGER NOT NULL, " +
                "reason TEXT, " +
                "createdAt INTEGER)");
                
            db.execSQL("CREATE INDEX idx_stock_history_inventory ON stock_history(inventoryId)");
        }
        if (oldVersion < 8) {
            db.execSQL("CREATE TABLE inventory_categories (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                    "createdAt INTEGER, " +
                    "updatedAt INTEGER)");

            db.execSQL("CREATE TABLE inventory_locations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                    "createdAt INTEGER, " +
                    "updatedAt INTEGER)");

            long now = System.currentTimeMillis();
            
            // Migrate existing distinct categories
            db.execSQL("INSERT OR IGNORE INTO inventory_categories (name, createdAt, updatedAt) " +
                       "SELECT DISTINCT category, " + now + ", " + now + " FROM inventory " +
                       "WHERE category IS NOT NULL AND trim(category) != ''");
                       
            // Migrate existing distinct locations
            db.execSQL("INSERT OR IGNORE INTO inventory_locations (name, createdAt, updatedAt) " +
                       "SELECT DISTINCT location, " + now + ", " + now + " FROM inventory " +
                       "WHERE location IS NOT NULL AND trim(location) != ''");
        }
        if (oldVersion < 9) {
            String currentUser = com.chida.benchmate.util.UserSettings.getUsername(context).replace("'", "''");
            String currentDevice = com.chida.benchmate.util.DeviceInfoHelper.getDeviceModel().replace("'", "''");
            long now = System.currentTimeMillis();

            String[] tablesAddAll = {"projects", "circuit_notes", "project_parts", "inventory_categories", "inventory_locations"};
            for (String table : tablesAddAll) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN createdIn TEXT DEFAULT '" + currentDevice + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN updatedIn TEXT DEFAULT '" + currentDevice + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN createdBy TEXT DEFAULT '" + currentUser + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN updatedBy TEXT DEFAULT '" + currentUser + "'");
            }

            String[] tablesAddUpdated = {"waypoints", "outdoor_notes", "stock_history"};
            for (String table : tablesAddUpdated) {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN updatedAt INTEGER");
                db.execSQL("UPDATE " + table + " SET updatedAt = createdAt");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN createdIn TEXT DEFAULT '" + currentDevice + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN updatedIn TEXT DEFAULT '" + currentDevice + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN createdBy TEXT DEFAULT '" + currentUser + "'");
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN updatedBy TEXT DEFAULT '" + currentUser + "'");
            }
            
            db.execSQL("ALTER TABLE inventory ADD COLUMN createdAt INTEGER");
            db.execSQL("UPDATE inventory SET createdAt = updatedAt WHERE updatedAt IS NOT NULL");
            db.execSQL("UPDATE inventory SET createdAt = " + now + " WHERE createdAt IS NULL");
            db.execSQL("ALTER TABLE inventory ADD COLUMN createdIn TEXT DEFAULT '" + currentDevice + "'");
            db.execSQL("ALTER TABLE inventory ADD COLUMN updatedIn TEXT DEFAULT '" + currentDevice + "'");
            db.execSQL("ALTER TABLE inventory ADD COLUMN createdBy TEXT DEFAULT '" + currentUser + "'");
            db.execSQL("ALTER TABLE inventory ADD COLUMN updatedBy TEXT DEFAULT '" + currentUser + "'");
        }
        if (oldVersion < 10) {
            db.execSQL("ALTER TABLE inventory ADD COLUMN moq INTEGER DEFAULT 0");
        }
        if (oldVersion < 11) {
            db.execSQL("ALTER TABLE inventory ADD COLUMN minimumStockQuantity INTEGER DEFAULT 0");
        }
        if (oldVersion < 12) {
            db.execSQL("CREATE TABLE purchase_orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "status TEXT NOT NULL, " +
                    "createdAt INTEGER, " +
                    "updatedAt INTEGER, " +
                    "createdBy TEXT, " +
                    "updatedBy TEXT, " +
                    "createdIn TEXT, " +
                    "updatedIn TEXT, " +
                    "syncStatus INTEGER DEFAULT 0, " +
                    "serverId TEXT)");

            db.execSQL("CREATE TABLE purchase_order_items (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "purchaseOrderId INTEGER NOT NULL, " +
                    "inventoryId INTEGER NOT NULL, " +
                    "quantitySuggested INTEGER NOT NULL DEFAULT 0, " +
                    "quantityOrdered INTEGER NOT NULL DEFAULT 0, " +
                    "quantityReceived INTEGER NOT NULL DEFAULT 0, " +
                    "createdAt INTEGER, " +
                    "updatedAt INTEGER, " +
                    "createdBy TEXT, " +
                    "updatedBy TEXT, " +
                    "createdIn TEXT, " +
                    "updatedIn TEXT, " +
                    "syncStatus INTEGER DEFAULT 0, " +
                    "serverId TEXT, " +
                    "UNIQUE(purchaseOrderId, inventoryId))");

            db.execSQL("CREATE INDEX idx_purchase_order_items_order ON purchase_order_items(purchaseOrderId)");
            db.execSQL("CREATE INDEX idx_purchase_order_items_inventory ON purchase_order_items(inventoryId)");
        }
        if (oldVersion < 13) {
            db.execSQL("ALTER TABLE inventory ADD COLUMN purchaseSourceId INTEGER");
            db.execSQL("ALTER TABLE inventory ADD COLUMN purchaseUrl TEXT");
            
            db.execSQL("CREATE TABLE purchase_sources (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "parentId INTEGER, " +
                "imageUri TEXT, " +
                    "type TEXT, " +
                    "location TEXT, " +
                    "url TEXT, " +
                    "notes TEXT, " +
                    "active INTEGER DEFAULT 1, " +
                    "createdAt INTEGER, " +
                    "updatedAt INTEGER, " +
                    "createdIn TEXT, " +
                    "updatedIn TEXT, " +
                    "createdBy TEXT, " +
                    "updatedBy TEXT, " +
                    "syncStatus INTEGER DEFAULT 0, " +
                    "serverId TEXT)");

            db.execSQL("ALTER TABLE inventory_categories ADD COLUMN active INTEGER DEFAULT 1");
            db.execSQL("ALTER TABLE inventory_categories ADD COLUMN syncStatus INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE inventory_categories ADD COLUMN serverId TEXT");
            
            db.execSQL("ALTER TABLE inventory_locations ADD COLUMN active INTEGER DEFAULT 1");
            db.execSQL("ALTER TABLE inventory_locations ADD COLUMN syncStatus INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE inventory_locations ADD COLUMN serverId TEXT");

            // Seed Categories
            String[] categories = {
                "Resistors", "Capacitors", "Inductors", "Diodes", "LEDs", "Transistors", 
                "MOSFETs", "ICs", "Voltage Regulators", "Sensors", "Modules", "Relays", 
                "Connectors", "Switches", "Potentiometers", "PCBs", "Development Boards",
                "USB Cables", "HDMI / Display Cables", "Ethernet Cables", "Jumper Wires", 
                "Wires", "Power Cables", "Adapters", "Chargers", "Batteries", "Power Supplies",
                "Hand Tools", "Soldering", "Measurement Tools", "Cleaning Supplies", "Fasteners", 
                "Storage / Organization", "Laptop Parts", "Computer Parts", "Server Parts", 
                "Networking", "Storage", "Cables & Accessories", "ESP32 / ESP8266", "Arduino", 
                "Raspberry Pi", "IoT", "GPS / GSM", "Displays", "Plant", "Fish / Aquarium", 
                "Household", "Miscellaneous"
            };
            long now = System.currentTimeMillis();
            for (String cat : categories) {
                db.execSQL("INSERT OR IGNORE INTO inventory_categories (name, createdAt, updatedAt) VALUES (?, ?, ?)", new Object[]{cat, now, now});
            }

            // Seed Purchase Sources
            String[][] sources = {
                {"Amazon", "E-commerce Site", "https://www.amazon.in"},
                {"Robu.in", "E-commerce Site", "https://robu.in"},
                {"ElectronicsComp", "E-commerce Site", ""},
                {"Mouser India", "E-commerce Site", ""},
                {"DigiKey India", "E-commerce Site", ""},
                {"Element14 / Farnell India", "E-commerce Site", ""},
                {"RS India", "E-commerce Site", ""},
                {"IndiaMART", "Online Marketplace", ""},
                {"Flipkart", "E-commerce Site", ""}
            };
            for (String[] source : sources) {
                db.execSQL("INSERT OR IGNORE INTO purchase_sources (name, type, url, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?)", new Object[]{source[0], source[1], source[2], now, now});
            }
        }

        if (oldVersion < 14) {
            // Modify existing tables
            db.execSQL("ALTER TABLE inventory ADD COLUMN unitId INTEGER");
            db.execSQL("ALTER TABLE inventory ADD COLUMN locationId INTEGER");
            db.execSQL("ALTER TABLE inventory_locations ADD COLUMN parentId INTEGER");
            db.execSQL("ALTER TABLE inventory_locations ADD COLUMN imageUri TEXT");

            // Create new tables
            db.execSQL("CREATE TABLE units (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE COLLATE NOCASE, " +
                "active INTEGER DEFAULT 1, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

            db.execSQL("CREATE TABLE inventory_images (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "inventoryId INTEGER NOT NULL, " +
                "imageUri TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");
                
            db.execSQL("CREATE TABLE project_images (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "imageUri TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

            db.execSQL("CREATE TABLE project_notes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "note TEXT NOT NULL, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

            db.execSQL("CREATE TABLE project_todos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "projectId INTEGER NOT NULL, " +
                "task TEXT NOT NULL, " +
                "completed INTEGER DEFAULT 0, " +
                "createdAt INTEGER, " +
                "updatedAt INTEGER, " +
                "createdIn TEXT, " +
                "updatedIn TEXT, " +
                "createdBy TEXT, " +
                "updatedBy TEXT, " +
                "syncStatus INTEGER DEFAULT 0, " +
                "serverId TEXT)");

            // Seed units
            String[] defaultUnits = {
                "pcs", "m", "cm", "mm", "kg", "g", "L", "mL", "pack", "box", "roll", "set", "pair"
            };
            long now14 = System.currentTimeMillis();
            for (String u : defaultUnits) {
                db.execSQL("INSERT OR IGNORE INTO units (name, createdAt, updatedAt) VALUES (?, ?, ?)", new Object[]{u, now14, now14});
            }
        }

    }
}
