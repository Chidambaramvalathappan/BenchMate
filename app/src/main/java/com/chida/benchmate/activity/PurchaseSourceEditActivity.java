package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.PurchaseSourceRepository;
import com.chida.benchmate.model.PurchaseSource;

public class PurchaseSourceEditActivity extends Activity {

    private EditText editSourceName;
    private EditText editSourceLocation;
    private EditText editSourceBaseUrl;
    private Spinner spinSourceType;
    private EditText editSourceNotes;
    private CheckBox chkSourceActive;
    private Button btnSaveSource;
    private Button btnDeleteSource;
    
    private PurchaseSourceRepository repository;
    private long sourceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_source_edit);

        repository = new PurchaseSourceRepository(this);

        editSourceName = (EditText) findViewById(R.id.editSourceName);
        editSourceLocation = (EditText) findViewById(R.id.editSourceLocation);
        editSourceBaseUrl = (EditText) findViewById(R.id.editSourceBaseUrl);
        chkSourceActive = (CheckBox) findViewById(R.id.chkSourceActive);

        spinSourceType = (Spinner) findViewById(R.id.spinSourceType);
        editSourceNotes = (EditText) findViewById(R.id.editSourceNotes);

        String[] types = new String[]{
                "E-commerce Site",
                "Local Store",
                "Manufacturer",
                "Distributor",
                "Online Marketplace",
                "Other"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinSourceType.setAdapter(adapter);

        btnSaveSource = (Button) findViewById(R.id.btnSaveSource);
        btnDeleteSource = (Button) findViewById(R.id.btnDeleteSource);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("purchase_source_id")) {
            sourceId = intent.getLongExtra("purchase_source_id", -1);
        }

        if (sourceId != -1) {
            btnDeleteSource.setVisibility(View.VISIBLE);
            loadSource();
        } else {
            chkSourceActive.setChecked(true); // default to active for new
        }

        btnSaveSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSource();
            }
        });

        btnDeleteSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });
    }

    private void loadSource() {
        PurchaseSource source = repository.getById(sourceId);
        if (source != null) {
            editSourceName.setText(source.getName());
            editSourceLocation.setText(source.getLocation());

            editSourceBaseUrl.setText(source.getUrl());
            editSourceNotes.setText(source.getNotes());
            if (source.getType() != null) {
                for (int i = 0; i < spinSourceType.getCount(); i++) {
                    if (spinSourceType.getItemAtPosition(i).toString().equalsIgnoreCase(source.getType())) {
                        spinSourceType.setSelection(i);
                        break;
                    }
                }
            }

            chkSourceActive.setChecked(source.getActive() == 1);
        } else {
            Toast.makeText(this, "Unable to load purchase source", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveSource() {
        String name = editSourceName.getText().toString().trim();
        String location = editSourceLocation.getText().toString().trim();

        String baseUrl = editSourceBaseUrl.getText().toString().trim();
        String type = spinSourceType.getSelectedItem() != null ? spinSourceType.getSelectedItem().toString() : "";
        String notes = editSourceNotes.getText().toString().trim();

        int active = chkSourceActive.isChecked() ? 1 : 0;

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success;
        PurchaseSource s = new PurchaseSource();
        s.setName(name);
        s.setLocation(location);

        s.setUrl(baseUrl);
        s.setType(type);
        s.setNotes(notes);

        s.setActive(active);
        
        if (sourceId == -1) {
            success = repository.insert(s) != -1;
        } else {
            s.setId(sourceId);
            success = repository.update(s);
        }

        if (success) {
            Toast.makeText(this, "Purchase source saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to save purchase source (possible duplicate name)", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        int usageCount = repository.getUsageCount(sourceId);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete Purchase Source");

        if (usageCount > 0) {
            builder.setMessage("This source is used by " + usageCount + " inventory items. It cannot be deleted until they are reassigned.");
            builder.setPositiveButton("OK", null);
        } else {
            builder.setMessage("Are you sure you want to delete this purchase source?");
            builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (repository.delete(sourceId)) {
                        Toast.makeText(PurchaseSourceEditActivity.this, "Source deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(PurchaseSourceEditActivity.this, "Error deleting source", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            builder.setNegativeButton("Cancel", null);
        }
        builder.show();
    }
}
