import os

path = r'f:\Android\WorkSpace\Running\BenchMate\app\src\main\java\com\chida\benchmate\db\DatabaseHelper.java'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

parts = content.split('public void onUpgrade')
on_create = parts[0]
on_upgrade = 'public void onUpgrade' + parts[1]

on_create = on_create.replace('DATABASE_VERSION = 8;', 'DATABASE_VERSION = 9;')

on_create = on_create.replace(
    'public DatabaseHelper(Context context) {',
    'private final Context context;\n\n    public DatabaseHelper(Context context) {\n        this.context = context.getApplicationContext();'
)

# inventory
on_create = on_create.replace(
    '"notes TEXT, " +\n                "updatedAt INTEGER, " +\n                "syncStatus INTEGER, "',
    '"notes TEXT, " +\n                "createdAt INTEGER, " +\n                "updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT, " +\n                "syncStatus INTEGER, "'
)

# waypoints, outdoor_notes, stock_history
on_create = on_create.replace(
    '"createdAt INTEGER)");',
    '"createdAt INTEGER, " +\n                "updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT)");'
)

# projects, circuit_notes, inventory_categories, inventory_locations
on_create = on_create.replace(
    '"updatedAt INTEGER)");',
    '"updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT)");'
)

# project_parts
on_create = on_create.replace(
    '"updatedAt INTEGER, " +\n                "UNIQUE(projectId, inventoryId))");',
    '"updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT, " +\n                "UNIQUE(projectId, inventoryId))");'
)


upgrade_script = '''        if (oldVersion < 9) {
            String currentUser = com.chida.benchmate.util.UserSettings.getUsername(context);
            String currentDevice = com.chida.benchmate.util.DeviceInfoHelper.getDeviceModel();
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
    }
}'''

on_upgrade = on_upgrade.replace('        }\n    }\n}', '        }\n' + upgrade_script)

with open(path, 'w', encoding='utf-8') as f:
    f.write(on_create + on_upgrade)
print("Done")
