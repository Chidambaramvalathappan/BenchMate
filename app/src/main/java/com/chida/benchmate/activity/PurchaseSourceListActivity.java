package com.chida.benchmate.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import com.chida.benchmate.R;
import com.chida.benchmate.db.PurchaseSourceRepository;
import com.chida.benchmate.model.PurchaseSource;

import java.util.ArrayList;
import java.util.List;

public class PurchaseSourceListActivity extends Activity {

    private ListView listPurchaseSources;
    private Button btnAddPurchaseSource;
    private PurchaseSourceRepository repository;
    private List<PurchaseSource> sourceList;
    private List<String> displayList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_source_list);

        repository = new PurchaseSourceRepository(this);
        listPurchaseSources = (ListView) findViewById(R.id.listPurchaseSources);
        btnAddPurchaseSource = (Button) findViewById(R.id.btnAddPurchaseSource);

        displayList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listPurchaseSources.setAdapter(adapter);

        btnAddPurchaseSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PurchaseSourceListActivity.this, PurchaseSourceEditActivity.class);
                startActivity(intent);
            }
        });

        listPurchaseSources.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                PurchaseSource source = sourceList.get(position);
                Intent intent = new Intent(PurchaseSourceListActivity.this, PurchaseSourceEditActivity.class);
                intent.putExtra("purchase_source_id", source.getId());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSources();
    }

private void loadSources() {
        sourceList = repository.getAll();
        displayList.clear();
        for (PurchaseSource source : sourceList) {
            StringBuilder display = new StringBuilder(source.getName());
            
            if (source.getType() != null && !source.getType().isEmpty()) {
                display.append("\\n").append(source.getType());
            }
            
            String extra = "";
            if (source.getUrl() != null && !source.getUrl().isEmpty()) {
                extra = source.getUrl();
            } else if (source.getLocation() != null && !source.getLocation().isEmpty()) {
                extra = source.getLocation();
            }
            
            if (!extra.isEmpty()) {
                display.append("\\n").append(extra);
            }
            
            if (source.getActive() == 0) {
                display.append("\\n(Inactive)");
            }
            displayList.add(display.toString());
        }
        adapter.notifyDataSetChanged();
    }
}
