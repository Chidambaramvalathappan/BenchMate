package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.UnitRepository;
import com.chida.benchmate.model.Unit;

public class UnitEditActivity extends Activity {
    private EditText editName;
    private CheckBox checkActive;
    private Button btnSave;
    
    private UnitRepository repository;
    private long unitId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_edit);

        repository = new UnitRepository(this);

        editName = (EditText) findViewById(R.id.editName);
        checkActive = (CheckBox) findViewById(R.id.checkActive);
        btnSave = (Button) findViewById(R.id.btnSave);

        if (getIntent().hasExtra("UNIT_ID")) {
            unitId = getIntent().getLongExtra("UNIT_ID", -1);
            setTitle("Edit Unit");
            loadUnit();
        } else {
            setTitle("Add Unit");
        }

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveUnit();
            }
        });
    }

    private void loadUnit() {
        if (unitId != -1) {
            Unit unit = repository.getUnit(unitId);
            if (unit != null) {
                editName.setText(unit.name);
                checkActive.setChecked(unit.active == 1);
            }
        }
    }

    private void saveUnit() {
        String name = editName.getText().toString().trim();
        int active = checkActive.isChecked() ? 1 : 0;

        if (name.isEmpty()) {
            Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success;
        if (unitId == -1) {
            success = repository.addUnit(name, active);
        } else {
            success = repository.updateUnit(unitId, name, active);
        }

        if (success) {
            Toast.makeText(this, "Unit saved", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving unit", Toast.LENGTH_SHORT).show();
        }
    }
}
