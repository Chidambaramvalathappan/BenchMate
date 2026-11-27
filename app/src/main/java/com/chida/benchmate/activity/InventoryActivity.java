package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.CategoryRepository;
import com.chida.benchmate.db.InventoryRepository;
import com.chida.benchmate.model.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InventoryActivity extends Activity {


    private ListView listInventory;
    private EditText editSearch;
    private Button btnScan;
    private Button btnAdd;
    private Spinner spinStockFilter;
    private Spinner spinCategoryFilter;
    private Spinner spinSort;
    private TextView txtEmpty;

    private InventoryRepository repository;
    private CategoryRepository categoryRepo;
    private List<InventoryItem> allItems = new ArrayList<>();
    private List<InventoryItem> filteredItems = new ArrayList<>();
    private InventoryAdapter adapter;

    private List<String> categoriesList = new ArrayList<>();
    private ArrayAdapter<String> categoryAdapter;

    private Spinner spinLocationFilter;
    private List<String> locationsList = new ArrayList<>();
    private ArrayAdapter<String> locationAdapter;
    private com.chida.benchmate.db.LocationRepository locationRepo;

    private boolean isUpdatingSpinners = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        repository = new InventoryRepository(this);
        categoryRepo = new CategoryRepository(this);
        locationRepo = new com.chida.benchmate.db.LocationRepository(this);

        listInventory = (ListView) findViewById(R.id.listInventory);
        editSearch = (EditText) findViewById(R.id.editSearch);
        btnScan = (Button) findViewById(R.id.btnScan);
        btnAdd = (Button) findViewById(R.id.btnAdd);

        if (btnScan != null) {
            btnScan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(InventoryActivity.this, ScanAuditActivity.class);
                    startActivity(intent);
                }
            });
        }
        spinStockFilter = (Spinner) findViewById(R.id.spinStockFilter);
        spinCategoryFilter = (Spinner) findViewById(R.id.spinCategoryFilter);
        spinLocationFilter = (Spinner) findViewById(R.id.spinLocationFilter);
        spinSort = (Spinner) findViewById(R.id.spinSort);
        txtEmpty = (TextView) findViewById(R.id.txtEmpty);

        adapter = new InventoryAdapter();
        listInventory.setAdapter(adapter);
        listInventory.setEmptyView(txtEmpty);

        // Setup Spinners
        setupSpinners();

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(InventoryActivity.this, InventoryEditActivity.class);
                startActivity(intent);
            }
        });

        listInventory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                InventoryItem item = filteredItems.get(position);
                Intent intent = new Intent(InventoryActivity.this, InventoryEditActivity.class);
                intent.putExtra("inventory_id", item.id);
                startActivity(intent);
            }
        });

        listInventory.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < filteredItems.size()) {
                    final InventoryItem item = filteredItems.get(position);
                    CharSequence[] options = new CharSequence[]{"Edit Item", "Print Label"};
                    new android.app.AlertDialog.Builder(InventoryActivity.this)
                            .setTitle(item.name != null ? item.name : "Inventory Item")
                            .setItems(options, new android.content.DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(android.content.DialogInterface dialog, int which) {
                                    if (which == 0) {
                                        Intent intent = new Intent(InventoryActivity.this, InventoryEditActivity.class);
                                        intent.putExtra("inventory_id", item.id);
                                        startActivity(intent);
                                    } else if (which == 1) {
                                        Intent printIntent = new Intent(InventoryActivity.this, LabelPrintActivity.class);
                                        printIntent.putExtra(LabelPrintActivity.EXTRA_ITEM_ID, item.id);
                                        startActivity(printIntent);
                                    }
                                }
                            })
                            .show();
                    return true;
                }
                return false;
            }
        });

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSpinners() {
        isUpdatingSpinners = true;
        
        // Stock Filter
        String[] stockOptions = {"ALL", "IN STOCK", "BELOW MINIMUM", "OUT OF STOCK"};
        ArrayAdapter<String> stockAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, stockOptions);
        stockAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinStockFilter.setAdapter(stockAdapter);

        // Category Filter
        categoriesList.add("All Categories");
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoriesList);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinCategoryFilter.setAdapter(categoryAdapter);

        // Location Filter
        locationsList.add("All Locations");
        locationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locationsList);
        locationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinLocationFilter.setAdapter(locationAdapter);

        // Sort
        String[] sortOptions = {"Name A → Z", "Current Stock High → Low", "Minimum Stock High → Low", "Recently Updated"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinSort.setAdapter(sortAdapter);

        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!isUpdatingSpinners) {
                    applyFilters();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinStockFilter.setOnItemSelectedListener(filterListener);
        spinCategoryFilter.setOnItemSelectedListener(filterListener);
        spinLocationFilter.setOnItemSelectedListener(filterListener);
        spinSort.setOnItemSelectedListener(filterListener);
        
        isUpdatingSpinners = false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInventory();
        updateCategorySpinner();
        updateLocationSpinner();
        applyFilters();
    }

    private void loadInventory() {
        allItems.clear();
        try {
            List<InventoryItem> items = repository.getAllItems();
            if (items != null) {
                allItems.addAll(items);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Unable to load inventory", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateCategorySpinner() {
        isUpdatingSpinners = true;
        String selectedCategory = (String) spinCategoryFilter.getSelectedItem();
        
        // 1. Get all master categories
        List<com.chida.benchmate.model.Category> masterCats = categoryRepo.getAll();
        
        Set<String> uniqueCategories = new HashSet<>();
        for (com.chida.benchmate.model.Category c : masterCats) {
            uniqueCategories.add(c.getName().trim());
        }
        
        // 2. Add any legacy categories from items
        for (InventoryItem item : allItems) {
            if (item.category != null && !item.category.trim().isEmpty()) {
                uniqueCategories.add(item.category.trim());
            }
        }

        categoriesList.clear();
        categoriesList.add("All Categories");
        
        List<String> sortedCategories = new ArrayList<>(uniqueCategories);
        Collections.sort(sortedCategories, new Comparator<String>() {
            @Override
            public int compare(String s1, String s2) {
                return s1.compareToIgnoreCase(s2);
            }
        });
        categoriesList.addAll(sortedCategories);
        
        categoryAdapter.notifyDataSetChanged();
        
        // Restore selection if possible
        if (selectedCategory != null && categoriesList.contains(selectedCategory)) {
            spinCategoryFilter.setSelection(categoriesList.indexOf(selectedCategory));
        } else {
            spinCategoryFilter.setSelection(0);
        }
        isUpdatingSpinners = false;
    }

    private void updateLocationSpinner() {
        isUpdatingSpinners = true;
        String selectedLocation = (String) spinLocationFilter.getSelectedItem();
        
        List<com.chida.benchmate.model.Location> masterLocs = locationRepo.getAll();
        
        Set<String> uniqueLocations = new HashSet<>();
        for (com.chida.benchmate.model.Location loc : masterLocs) {
            if (loc.name != null && !loc.name.trim().isEmpty()) {
                uniqueLocations.add(loc.name.trim());
            }
        }
        
        for (InventoryItem item : allItems) {
            if (item.location != null && !item.location.trim().isEmpty()) {
                uniqueLocations.add(item.location.trim());
            }
        }

        locationsList.clear();
        locationsList.add("All Locations");
        
        List<String> sortedLocations = new ArrayList<>(uniqueLocations);
        Collections.sort(sortedLocations, new Comparator<String>() {
            @Override
            public int compare(String s1, String s2) {
                return s1.compareToIgnoreCase(s2);
            }
        });
        locationsList.addAll(sortedLocations);
        
        locationAdapter.notifyDataSetChanged();
        
        if (selectedLocation != null && locationsList.contains(selectedLocation)) {
            spinLocationFilter.setSelection(locationsList.indexOf(selectedLocation));
        } else {
            spinLocationFilter.setSelection(0);
        }
        isUpdatingSpinners = false;
    }

    private void applyFilters() {
        filteredItems.clear();
        
        String query = editSearch.getText().toString().toLowerCase().trim();
        int stockFilterPos = spinStockFilter.getSelectedItemPosition(); // 0=ALL, 1=IN STOCK, 2=BELOW MINIMUM, 3=OUT OF STOCK
        String selectedCategory = (String) spinCategoryFilter.getSelectedItem();
        if (selectedCategory == null) selectedCategory = "All Categories";
        String selectedLocation = (String) spinLocationFilter.getSelectedItem();
        if (selectedLocation == null) selectedLocation = "All Locations";
        
        for (InventoryItem item : allItems) {
            // 1. Search Filter
            boolean matchesSearch = false;
            if (query.isEmpty()) {
                matchesSearch = true;
            } else {
                if ((item.name != null && item.name.toLowerCase().contains(query)) ||
                    (item.barcode != null && item.barcode.toLowerCase().contains(query)) ||
                    (item.category != null && item.category.toLowerCase().contains(query)) ||
                    (item.location != null && item.location.toLowerCase().contains(query)) ||
                    (item.description != null && item.description.toLowerCase().contains(query)) ||
                    (item.notes != null && item.notes.toLowerCase().contains(query))) {
                    matchesSearch = true;
                }
            }
            if (!matchesSearch) continue;

            // 2. Stock Filter
            boolean matchesStock = false;
            double qty = item.quantity;
            switch (stockFilterPos) {
                case 0: // ALL
                    matchesStock = true;
                    break;
                case 1: // IN STOCK
                    matchesStock = (qty > 0);
                    break;
                case 2: // BELOW MINIMUM
                    matchesStock = (qty > 0 && qty < item.minimumStockQuantity);
                    break;
                case 3: // OUT OF STOCK
                    matchesStock = (qty <= 0);
                    break;
            }
            if (!matchesStock) continue;

            // 3. Category Filter
            boolean matchesCategory = false;
            if ("All Categories".equals(selectedCategory)) {
                matchesCategory = true;
            } else if (item.category != null && item.category.trim().equals(selectedCategory)) {
                matchesCategory = true;
            }
            if (!matchesCategory) continue;

            // 4. Location Filter
            boolean matchesLocation = false;
            if ("All Locations".equals(selectedLocation)) {
                matchesLocation = true;
            } else if (item.location != null && item.location.trim().equals(selectedLocation)) {
                matchesLocation = true;
            }
            if (!matchesLocation) continue;

            filteredItems.add(item);
        }

        // 5. Sort
        int sortPos = spinSort.getSelectedItemPosition();
        Collections.sort(filteredItems, new Comparator<InventoryItem>() {
            @Override
            public int compare(InventoryItem o1, InventoryItem o2) {
                switch (sortPos) {
                    case 0: // Name A -> Z
                        return compareStrings(o1.name, o2.name);
                    case 1: // Stock High -> Low
                        return Double.compare(o2.quantity, o1.quantity);
                    case 2: // Min Stock High -> Low
                        return Double.compare(o2.minimumStockQuantity, o1.minimumStockQuantity);
                    case 3: // Recently Updated
                        return Long.compare(o2.updatedAt, o1.updatedAt);
                    default:
                        return compareStrings(o1.name, o2.name);
                }
            }
            
            private int compareStrings(String s1, String s2) {
                if (s1 == null) s1 = "";
                if (s2 == null) s2 = "";
                return s1.compareToIgnoreCase(s2);
            }
        });

        adapter.notifyDataSetChanged();
        
        if (filteredItems.isEmpty()) {
            listInventory.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            listInventory.setVisibility(View.VISIBLE);
            txtEmpty.setVisibility(View.GONE);
        }
    }

    // Volume button navigation (BenchMate feature)
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            // Quick Add
            Intent intent = new Intent(this, InventoryEditActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    private class InventoryAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return filteredItems.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            return filteredItems.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(InventoryActivity.this).inflate(R.layout.item_inventory, parent, false);
            }

            InventoryItem item = filteredItems.get(position);

            TextView txtName = (TextView) convertView.findViewById(R.id.txtItemName);
            TextView txtCategory = (TextView) convertView.findViewById(R.id.txtItemCategory);
            TextView txtLoc = (TextView) convertView.findViewById(R.id.txtItemLocation);
            TextView txtQty = (TextView) convertView.findViewById(R.id.txtItemQty);
            TextView txtItemMinStock = (TextView) convertView.findViewById(R.id.txtItemMinStock);
            TextView txtStatus = (TextView) convertView.findViewById(R.id.txtItemStatus);
            TextView txtMoq = (TextView) convertView.findViewById(R.id.txtItemMoq);
            TextView txtMoqStatus = (TextView) convertView.findViewById(R.id.txtMoqStatus);

            txtName.setText(item.name != null ? item.name : "");
            
            if (item.category != null && !item.category.isEmpty()) {
                txtCategory.setText(item.category);
                txtCategory.setVisibility(View.VISIBLE);
            } else {
                txtCategory.setVisibility(View.GONE);
            }
            
            txtLoc.setText(item.location != null && !item.location.isEmpty() ? "Loc: " + item.location : "");
            txtQty.setText("Current Stock: " + item.quantity);
            txtItemMinStock.setText("Minimum Stock: " + item.minimumStockQuantity);

            if (item.quantity == 0) {
                txtStatus.setText("OUT OF STOCK");
                txtStatus.setTextColor(Color.parseColor("#D32F2F")); // Red
            } else if (item.minimumStockQuantity > 0 && item.quantity < item.minimumStockQuantity) {
                txtStatus.setText("BELOW MINIMUM");
                txtStatus.setTextColor(Color.parseColor("#F57C00")); // Orange
            } else {
                txtStatus.setText("STOCK OK");
                txtStatus.setTextColor(Color.parseColor("#388E3C")); // Green
            }

            txtMoq.setText("Minimum Order Quantity: " + item.moq);
            if (item.moq == 0) {
                txtMoqStatus.setText("MOQ NOT SET");
                txtMoqStatus.setTextColor(Color.parseColor("#9E9E9E")); // Gray
            } else if (item.quantity > 0 && item.quantity < item.moq) {
                txtMoqStatus.setText("BELOW MOQ");
                txtMoqStatus.setTextColor(Color.parseColor("#FBC02D")); // Yellow
            } else {
                txtMoqStatus.setText("");
            }

            return convertView;
        }
    }
}
