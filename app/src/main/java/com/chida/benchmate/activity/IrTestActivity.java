package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.util.IrBlasterHelper;

public class IrTestActivity extends Activity {

    private TextView txtIrStatus;
    private TextView txtIrFrequencies;
    private EditText editFrequency;
    private Button btnSendTest;
    private TextView txtTestStatus;
    private boolean isIrSupported = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ir_test);

        txtIrStatus = (TextView) findViewById(R.id.txtIrStatus);
        txtIrFrequencies = (TextView) findViewById(R.id.txtIrFrequencies);
        editFrequency = (EditText) findViewById(R.id.editFrequency);
        btnSendTest = (Button) findViewById(R.id.btnSendTest);
        txtTestStatus = (TextView) findViewById(R.id.txtTestStatus);

        checkIrStatus();

        btnSendTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendTestSignal();
            }
        });
    }

    private void checkIrStatus() {
        IrBlasterHelper.IrData irData = IrBlasterHelper.getIrInfo(this);
        isIrSupported = irData.isSupported;
        
        txtIrStatus.setText("IR Blaster:\n" + irData.status);
        txtIrFrequencies.setText("Carrier frequency:\n" + irData.frequencyRanges);
        
        if (!isIrSupported) {
            btnSendTest.setEnabled(false);
            txtTestStatus.setText("Status:\nIR blaster not supported on this device");
        }
    }

    private void sendTestSignal() {
        if (!isIrSupported) {
            txtTestStatus.setText("Status:\nIR blaster not supported on this device");
            return;
        }

        String freqStr = editFrequency.getText().toString().trim();
        int freq = 38000;
        if (!freqStr.isEmpty()) {
            try {
                freq = Integer.parseInt(freqStr);
            } catch (NumberFormatException e) {
                txtTestStatus.setText("Status:\nInvalid frequency");
                return;
            }
        }

        try {
            boolean success = IrBlasterHelper.transmitTestSignal(this, freq);
            if (success) {
                txtTestStatus.setText("Status:\nIR test signal sent at " + freq + " Hz");
            } else {
                txtTestStatus.setText("Status:\nIR test unavailable or failed");
            }
        } catch (Exception e) {
            txtTestStatus.setText("Status:\nUnable to transmit IR signal");
        }
    }
}
