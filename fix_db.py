import os

path = r'f:\Android\WorkSpace\Running\BenchMate\app\src\main\java\com\chida\benchmate\db\DatabaseHelper.java'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

parts = content.split('public void onUpgrade')
on_upgrade = parts[1]

# waypoints, outdoor_notes, stock_history
on_upgrade = on_upgrade.replace(
    '"createdAt INTEGER, " +\n                "updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT)");',
    '"createdAt INTEGER)");'
)

# projects, circuit_notes, inventory_categories, inventory_locations
on_upgrade = on_upgrade.replace(
    '"updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT)");',
    '"updatedAt INTEGER)");'
)

# project_parts
on_upgrade = on_upgrade.replace(
    '"updatedAt INTEGER, " +\n                "createdIn TEXT, " +\n                "updatedIn TEXT, " +\n                "createdBy TEXT, " +\n                "updatedBy TEXT, " +\n                "UNIQUE(projectId, inventoryId))");',
    '"updatedAt INTEGER, " +\n                "UNIQUE(projectId, inventoryId))");'
)


with open(path, 'w', encoding='utf-8') as f:
    f.write(parts[0] + 'public void onUpgrade' + on_upgrade)
print("Done")
