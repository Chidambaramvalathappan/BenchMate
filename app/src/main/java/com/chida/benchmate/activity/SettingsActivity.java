package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.util.DeviceInfoHelper;
import com.chida.benchmate.util.UserSettings;

public class SettingsActivity extends Activity {

    private EditText editUsername;
    private TextView textDeviceModel;
    private Button btnSaveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        editUsername = (EditText) findViewById(R.id.editUsername);
        textDeviceModel = (TextView) findViewById(R.id.textDeviceModel);
        btnSaveSettings = (Button) findViewById(R.id.btnSaveSettings);

        editUsername.setText(UserSettings.getUsername(this));
        textDeviceModel.setText(DeviceInfoHelper.getDeviceModel());

        btnSaveSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editUsername.getText().toString();
                if (!username.trim().isEmpty()) {
                    UserSettings.setUsername(SettingsActivity.this, username);
                    Toast.makeText(SettingsActivity.this, "Settings Saved", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SettingsActivity.this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
