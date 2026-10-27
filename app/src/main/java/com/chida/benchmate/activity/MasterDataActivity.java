package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.chida.benchmate.R;
import com.chida.benchmate.db.CategoryRepository;
import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.model.Category;
import com.chida.benchmate.model.Location;

import java.util.List;

public class MasterDataActivity extends Activity {

    private CategoryRepository categoryRepo;
    private LocationRepository locationRepo;

    private LinearLayout containerCategories;
    private LinearLayout containerLocations;
    private Button btnAddCategory;
    private Button btnAddLocation;
    private Button btnManagePurchaseSources;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_master_data);

        categoryRepo = new CategoryRepository(this);
        locationRepo = new LocationRepository(this);

        containerCategories = (LinearLayout) findViewById(R.id.containerCategories);
        containerLocations = (LinearLayout) findViewById(R.id.containerLocations);
        btnAddCategory = (Button) findViewById(R.id.btnAddCategory);
        btnAddLocation = (Button) findViewById(R.id.btnAddLocation);
        btnManagePurchaseSources = (Button) findViewById(R.id.btnManagePurchaseSources);

        btnManagePurchaseSources.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MasterDataActivity.this, PurchaseSourceListActivity.class);
                startActivity(intent);
            }
        });

        btnAddCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCategoryDialog();
            }
        });

        btnAddLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MasterDataActivity.this, LocationHierarchyActivity.class);
                startActivity(intent);
            }
        });

        loadCategories();
        loadLocations();
    }

    private void loadCategories() {
        containerCategories.removeAllViews();
        List<Category> categories = categoryRepo.getAll();
        LayoutInflater inflater = LayoutInflater.from(this);
        
        for (final Category cat : categories) {
            TextView txt = (TextView) inflater.inflate(R.layout.item_master_data, containerCategories, false);
            txt.setText(cat.getName());
            txt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showEditCategoryDialog(cat);
                }
            });
            containerCategories.addView(txt);
        }
    }

    private void loadLocations() {
        containerLocations.removeAllViews();
        // Location is now managed via LocationHierarchyActivity
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Category");
        final EditText input = new EditText(this);
        input.setHint("Category name");
        builder.setView(input);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String name = input.getText().toString();
                if (name.trim().isEmpty()) {
                    Toast.makeText(MasterDataActivity.this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                long id = categoryRepo.insert(name);
                if (id == -1) {
                    Toast.makeText(MasterDataActivity.this, "Category already exists or error", Toast.LENGTH_SHORT).show();
                } else {
                    loadCategories();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditCategoryDialog(final Category cat) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Category");
        final EditText input = new EditText(this);
        input.setText(cat.getName());
        builder.setView(input);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String name = input.getText().toString();
                if (name.trim().isEmpty()) {
                    Toast.makeText(MasterDataActivity.this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean success = categoryRepo.update(cat.getId(), name);
                if (success) {
                    loadCategories();
                } else {
                    Toast.makeText(MasterDataActivity.this, "Error or duplicate name", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        builder.setNeutralButton("Delete", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                confirmDeleteCategory(cat);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void confirmDeleteCategory(final Category cat) {
        int usageCount = categoryRepo.getUsageCount(cat.getName());
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Category");
        
        if (usageCount > 0) {
            builder.setMessage("Category is used by " + usageCount + " inventory items. Delete is not allowed until those items are reassigned.");
            builder.setPositiveButton("OK", null);
        } else {
            builder.setMessage("Are you sure you want to delete this category?");
            builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (categoryRepo.delete(cat.getId())) {
                        loadCategories();
                    } else {
                        Toast.makeText(MasterDataActivity.this, "Error deleting category", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            builder.setNegativeButton("Cancel", null);
        }
        builder.show();
    }

    // Old location dialog methods removed.
}
