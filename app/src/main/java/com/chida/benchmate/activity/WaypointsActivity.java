package com.chida.benchmate.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.db.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WaypointsActivity extends Activity {

    private ListView listWaypoints;
    private TextView txtEmpty;
    private DatabaseHelper dbHelper;
    private List<Waypoint> waypointsList;
    private ArrayAdapter<Waypoint> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waypoints);

        listWaypoints = (ListView) findViewById(R.id.listWaypoints);
        txtEmpty = (TextView) findViewById(R.id.txtEmpty);
        
        dbHelper = new DatabaseHelper(this);
        waypointsList = new ArrayList<>();
        
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, waypointsList);
        listWaypoints.setAdapter(adapter);
        
        listWaypoints.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showWaypointOptions(waypointsList.get(position));
            }
        });

        loadWaypoints();
    }
    
    private void loadWaypoints() {
        waypointsList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("waypoints", null, null, null, null, null, "createdAt DESC");
        
        if (cursor.moveToFirst()) {
            do {
                Waypoint wp = new Waypoint();
                wp.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                wp.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                wp.lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
                wp.lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
                waypointsList.add(wp);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        
        adapter.notifyDataSetChanged();
        
        if (waypointsList.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            listWaypoints.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            listWaypoints.setVisibility(View.VISIBLE);
        }
    }
    
    private void showWaypointOptions(final Waypoint wp) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(wp.name);
        
        String[] options = {"Open in Maps", "Copy Coordinates", "Delete"};
        builder.setItems(options, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    openInMaps(wp);
                } else if (which == 1) {
                    copyCoordinates(wp);
                } else if (which == 2) {
                    confirmDelete(wp);
                }
            }
        });
        builder.show();
    }
    
    private void openInMaps(Waypoint wp) {
        String uri = String.format(Locale.US, "geo:%f,%f", wp.lat, wp.lng);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No map application available", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void copyCoordinates(Waypoint wp) {
        String coords = String.format(Locale.US, "%f, %f", wp.lat, wp.lng);
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Coordinates", coords);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Coordinates copied", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void confirmDelete(final Waypoint wp) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Delete \"" + wp.name + "\"?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteWaypoint(wp.id);
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.show();
    }
    
    private void deleteWaypoint(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("waypoints", "id=?", new String[]{String.valueOf(id)});
        db.close();
        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
        loadWaypoints();
    }

    private class Waypoint {
        long id;
        String name;
        double lat;
        double lng;
        
        @Override
        public String toString() {
            return name + "\n" + String.format(Locale.US, "%.5f, %.5f", lat, lng);
        }
    }
}
