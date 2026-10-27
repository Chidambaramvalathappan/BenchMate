package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ProjectsActivity extends Activity {

    private ListView lstProjects;
    private EditText editSearch;
    private TextView txtEmpty;
    private DatabaseHelper dbHelper;
    private ProjectAdapter adapter;
    private List<ProjectItem> allProjects = new ArrayList<>();
    private List<ProjectItem> filteredProjects = new ArrayList<>();

    private class ProjectItem {
        long id;
        String name;
        String description;
        String status;
        int partsCount;
        int fulfilledParts;
        int remainingParts;
        boolean isReady;
        List<String> missingPartsSummary;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);

        lstProjects = (ListView) findViewById(R.id.lstProjects);
        editSearch = (EditText) findViewById(R.id.editSearch);
        txtEmpty = (TextView) findViewById(R.id.txtEmpty);
        Button btnAddProject = (Button) findViewById(R.id.btnAddProject);

        dbHelper = new DatabaseHelper(this);

        if (btnAddProject != null) {
            btnAddProject.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProjectsActivity.this, ProjectEditActivity.class);
                    startActivity(intent);
                }
            });
        }

        adapter = new ProjectAdapter();
        lstProjects.setAdapter(adapter);
        lstProjects.setEmptyView(txtEmpty);

        lstProjects.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                ProjectItem item = filteredProjects.get(position);
                Intent intent = new Intent(ProjectsActivity.this, ProjectEditActivity.class);
                intent.putExtra("PROJECT_ID", item.id);
                startActivity(intent);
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

    @Override
    protected void onResume() {
        super.onResume();
        loadProjects();
        applyFilters();
    }

    private void loadProjects() {
        allProjects.clear();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.query("projects", 
                    new String[]{"id", "name", "description", "status"}, 
                    null, null, null, null, "updatedAt DESC");

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    ProjectItem item = new ProjectItem();
                    item.id = cursor.getLong(cursor.getColumnIndex("id"));
                    item.name = cursor.getString(cursor.getColumnIndex("name"));
                    item.description = cursor.getString(cursor.getColumnIndex("description"));
                    item.status = cursor.getString(cursor.getColumnIndex("status"));
                    
                    // Calculate parts summary
                    Cursor partsCursor = db.query("project_parts",
                            new String[]{"quantityRequired", "quantityUsed", "inventoryId"},
                            "projectId=?", new String[]{String.valueOf(item.id)}, null, null, null);
                            
                    item.partsCount = 0;
                    item.fulfilledParts = 0;
                    item.remainingParts = 0;
                    item.isReady = true;
                    
                    if (partsCursor != null) {
                        while (partsCursor.moveToNext()) {
                            item.partsCount++;
                            int req = partsCursor.getInt(partsCursor.getColumnIndex("quantityRequired"));
                            int used = partsCursor.getInt(partsCursor.getColumnIndex("quantityUsed"));
                            long invId = partsCursor.getLong(partsCursor.getColumnIndex("inventoryId"));
                            
                            int remaining = req - used;
                            if (remaining <= 0) {
                                item.fulfilledParts++;
                            } else {
                                item.remainingParts += remaining;
                                
                                // Check if we have enough stock for this part
                                Cursor invCursor = db.query("inventory", new String[]{"quantity", "name"}, "id=?", new String[]{String.valueOf(invId)}, null, null, null);
                                if (invCursor != null && invCursor.moveToFirst()) {
                                    double stock = invCursor.getDouble(0);
                                    String invName = invCursor.getString(1);
                                    if (stock < remaining) {
                                        item.isReady = false;
                                        if (item.missingPartsSummary == null) {
                                            item.missingPartsSummary = new ArrayList<>();
                                        }
                                        if (item.missingPartsSummary.size() < 3) {
                                            item.missingPartsSummary.add(invName + " — Need " + (remaining - stock) + " more");
                                        }
                                    }
                                    invCursor.close();
                                } else {
                                    item.isReady = false; // Inventory item missing
                                    if (item.missingPartsSummary == null) {
                                        item.missingPartsSummary = new ArrayList<>();
                                    }
                                    if (item.missingPartsSummary.size() < 3) {
                                        item.missingPartsSummary.add("Unknown Item — Need " + remaining + " more");
                                    }
                                    if (invCursor != null) invCursor.close();
                                }
                            }
                        }
                        partsCursor.close();
                    }
                    
                    allProjects.add(item);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to load projects", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private void applyFilters() {
        filteredProjects.clear();
        String query = editSearch.getText().toString().toLowerCase().trim();

        for (ProjectItem item : allProjects) {
            boolean matchesSearch = false;
            if (query.isEmpty()) {
                matchesSearch = true;
            } else {
                if ((item.name != null && item.name.toLowerCase().contains(query)) ||
                    (item.description != null && item.description.toLowerCase().contains(query))) {
                    matchesSearch = true;
                }
            }
            if (matchesSearch) {
                filteredProjects.add(item);
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredProjects.isEmpty()) {
            lstProjects.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            lstProjects.setVisibility(View.VISIBLE);
            txtEmpty.setVisibility(View.GONE);
        }
    }

    private class ProjectAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return filteredProjects.size();
        }

        @Override
        public Object getItem(int position) {
            return filteredProjects.get(position);
        }

        @Override
        public long getItemId(int position) {
            return filteredProjects.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ProjectsActivity.this).inflate(R.layout.item_project, parent, false);
            }

            ProjectItem item = filteredProjects.get(position);

            TextView txtProjectName = (TextView) convertView.findViewById(R.id.txtProjectName);
            TextView txtProjectStatus = (TextView) convertView.findViewById(R.id.txtProjectStatus);
            TextView txtPartsCount = (TextView) convertView.findViewById(R.id.txtPartsCount);
            TextView txtFulfilledParts = (TextView) convertView.findViewById(R.id.txtFulfilledParts);
            TextView txtRemainingParts = (TextView) convertView.findViewById(R.id.txtRemainingParts);
            TextView txtProjectReadiness = (TextView) convertView.findViewById(R.id.txtProjectReadiness);

            txtProjectName.setText(item.name != null ? item.name : "Unnamed Project");
            txtProjectStatus.setText(item.status != null ? item.status : "Planning");
            
            txtPartsCount.setText("Total Parts: " + item.partsCount);
            txtFulfilledParts.setText("Fulfilled: " + item.fulfilledParts);
            
            if (item.remainingParts > 0) {
                txtRemainingParts.setText("Remaining: " + item.remainingParts);
                txtRemainingParts.setTextColor(Color.parseColor("#F57C00")); // Orange
            } else if (item.partsCount > 0) {
                txtRemainingParts.setText("Remaining: 0");
                txtRemainingParts.setTextColor(Color.parseColor("#388E3C")); // Green
            } else {
                txtRemainingParts.setText("No parts assigned");
                txtRemainingParts.setTextColor(Color.parseColor("#757575")); // Grey
            }

            if (item.remainingParts <= 0 && item.partsCount > 0) {
                txtProjectReadiness.setText("✅ COMPLETE");
                txtProjectReadiness.setTextColor(Color.parseColor("#388E3C")); // Green
            } else if (item.isReady && item.partsCount > 0) {
                txtProjectReadiness.setText("READY");
                txtProjectReadiness.setTextColor(Color.parseColor("#388E3C")); // Green
            } else if (!item.isReady && item.partsCount > 0) {
                StringBuilder readinessText = new StringBuilder("⚠️ WAITING FOR PARTS");
                if (item.missingPartsSummary != null && !item.missingPartsSummary.isEmpty()) {
                    for (String missing : item.missingPartsSummary) {
                        readinessText.append("\n• ").append(missing);
                    }
                }
                txtProjectReadiness.setText(readinessText.toString());
                txtProjectReadiness.setTextColor(Color.parseColor("#D32F2F")); // Red
            } else {
                txtProjectReadiness.setText("");
            }

            return convertView;
        }
    }
}
