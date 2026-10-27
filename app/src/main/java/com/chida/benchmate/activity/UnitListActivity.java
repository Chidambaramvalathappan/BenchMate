package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.db.UnitRepository;
import com.chida.benchmate.model.Unit;

import java.util.List;

public class UnitListActivity extends Activity {
    private ListView listUnits;
    private Button btnAddUnit;
    private UnitRepository repository;
    private List<Unit> units;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_list);
        setTitle("Units");

        repository = new UnitRepository(this);
        listUnits = (ListView) findViewById(R.id.listUnits);
        btnAddUnit = (Button) findViewById(R.id.btnAddUnit);

        btnAddUnit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(UnitListActivity.this, UnitEditActivity.class));
            }
        });

        listUnits.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                Unit selected = units.get(position);
                Intent intent = new Intent(UnitListActivity.this, UnitEditActivity.class);
                intent.putExtra("UNIT_ID", selected.id);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUnits();
    }

    private void loadUnits() {
        units = repository.getAllUnits();
        UnitAdapter adapter = new UnitAdapter(this, units);
        listUnits.setAdapter(adapter);
    }

    private class UnitAdapter extends ArrayAdapter<Unit> {
        public UnitAdapter(Context context, List<Unit> items) {
            super(context, 0, items);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_unit, parent, false);
            }

            Unit unit = getItem(position);
            TextView textName = (TextView) convertView.findViewById(R.id.textName);
            TextView textStatus = (TextView) convertView.findViewById(R.id.textStatus);

            textName.setText(unit.name);
            if (unit.active == 1) {
                textStatus.setText("Active");
                textStatus.setTextColor(Color.parseColor("#4CAF50")); // Green
                textName.setTextColor(Color.parseColor("#000000"));
            } else {
                textStatus.setText("Inactive");
                textStatus.setTextColor(Color.parseColor("#F44336")); // Red
                textName.setTextColor(Color.parseColor("#9E9E9E")); // Grey
            }

            return convertView;
        }
    }
}
