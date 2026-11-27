package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.LocationRepository;
import com.chida.benchmate.model.Location;

import java.util.List;
import java.util.Stack;
import com.chida.benchmate.printer.BoxLabelLayoutBuilder;

public class LocationHierarchyActivity extends Activity {
    private TextView textBreadcrumbs;
    private Button btnSelectCurrent;
    private Button btnPrintBoxLabel;
    private Button btnAddChildLocation;
    private ListView listChildren;

    private LocationRepository repository;
    private Stack<Location> hierarchyStack = new Stack<>();
    private List<Location> currentChildren;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_hierarchy);
        setTitle("Select Location");

        repository = new LocationRepository(this);

        textBreadcrumbs = (TextView) findViewById(R.id.textBreadcrumbs);
        btnSelectCurrent = (Button) findViewById(R.id.btnSelectCurrent);
        btnPrintBoxLabel = (Button) findViewById(R.id.btnPrintBoxLabel);
        btnAddChildLocation = (Button) findViewById(R.id.btnAddChildLocation);
        listChildren = (ListView) findViewById(R.id.listChildren);

        btnPrintBoxLabel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hierarchyStack.isEmpty()) {
                    Toast.makeText(LocationHierarchyActivity.this, "Select a location or box first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Location selected = hierarchyStack.peek();
                String boxId = BoxLabelLayoutBuilder.resolveBoxIdentifier(selected, null);
                String fullPath = repository.getFullPath(selected.id);

                Intent printIntent = new Intent(LocationHierarchyActivity.this, LabelPrintActivity.class);
                printIntent.putExtra(LabelPrintActivity.EXTRA_BOX_ID, boxId);
                printIntent.putExtra(LabelPrintActivity.EXTRA_BOX_TITLE, selected.name);
                printIntent.putExtra(LabelPrintActivity.EXTRA_BOX_CATEGORY, "Storage Box");
                printIntent.putExtra(LabelPrintActivity.EXTRA_BOX_LOC_PATH, fullPath);
                startActivity(printIntent);
            }
        });

        btnSelectCurrent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hierarchyStack.isEmpty()) {
                    Toast.makeText(LocationHierarchyActivity.this, "Cannot select root. Select a location first.", Toast.LENGTH_SHORT).show();
                    return;
                }
                Location selected = hierarchyStack.peek();
                Intent result = new Intent();
                result.putExtra("LOCATION_ID", selected.id);
                result.putExtra("LOCATION_PATH", repository.getFullPath(selected.id));
                setResult(RESULT_OK, result);
                finish();
            }
        });

        btnAddChildLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddLocationDialog();
            }
        });

        listChildren.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Location child = currentChildren.get(position);
                hierarchyStack.push(child);
                loadCurrentLevel();
            }
        });

        loadCurrentLevel();
    }

    private void loadCurrentLevel() {
        Long parentId = null;
        if (!hierarchyStack.isEmpty()) {
            parentId = hierarchyStack.peek().id;
            String breadcrumbs = "";
            for (Location loc : hierarchyStack) {
                if (!breadcrumbs.isEmpty()) breadcrumbs += " > ";
                breadcrumbs += loc.name;
            }
            textBreadcrumbs.setText(breadcrumbs);
        } else {
            textBreadcrumbs.setText("Root");
        }

        currentChildren = repository.getChildren(parentId);
        LocationAdapter adapter = new LocationAdapter(this, currentChildren);
        listChildren.setAdapter(adapter);
    }

    private void showAddLocationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Location");
        
        final EditText input = new EditText(this);
        input.setHint("e.g. Rack 3, Shelf 2");
        builder.setView(input);

        builder.setPositiveButton("Add", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    Long parentId = hierarchyStack.isEmpty() ? null : hierarchyStack.peek().id;
                    boolean success = repository.addLocation(name, parentId, null);
                    if (success) {
                        loadCurrentLevel();
                    } else {
                        Toast.makeText(LocationHierarchyActivity.this, "Error adding location", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onBackPressed() {
        if (!hierarchyStack.isEmpty()) {
            hierarchyStack.pop();
            loadCurrentLevel();
        } else {
            super.onBackPressed();
        }
    }

    private class LocationAdapter extends ArrayAdapter<Location> {
        public LocationAdapter(Context context, List<Location> items) {
            super(context, 0, items);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_location, parent, false);
            }
            Location loc = getItem(position);
            TextView textName = (TextView) convertView.findViewById(R.id.textName);
            textName.setText(loc.name);
            return convertView;
        }
    }
}
