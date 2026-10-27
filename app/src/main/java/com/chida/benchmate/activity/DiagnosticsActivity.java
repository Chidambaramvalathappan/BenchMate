package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chida.benchmate.R;
import com.chida.benchmate.util.BatteryInfoHelper;
import com.chida.benchmate.util.BluetoothInfoHelper;
import com.chida.benchmate.util.DeviceInfoHelper;
import com.chida.benchmate.util.IrBlasterHelper;
import com.chida.benchmate.util.NetworkInfoHelper;
import com.chida.benchmate.util.SensorInfoHelper;
import com.chida.benchmate.util.StorageInfoHelper;

public class DiagnosticsActivity extends Activity {

    private TextView txtDevice;
    private TextView txtBattery;
    private TextView txtNetwork;
    private TextView txtStorage;
    private TextView txtBluetooth;
    private TextView txtIrBlaster;
    private TextView txtSensors;
    private Button btnRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagnostics);

        txtDevice = (TextView) findViewById(R.id.txtDevice);
        txtBattery = (TextView) findViewById(R.id.txtBattery);
        txtNetwork = (TextView) findViewById(R.id.txtNetwork);
        txtStorage = (TextView) findViewById(R.id.txtStorage);
        txtBluetooth = (TextView) findViewById(R.id.txtBluetooth);
        txtIrBlaster = (TextView) findViewById(R.id.txtIrBlaster);
        txtSensors = (TextView) findViewById(R.id.txtSensors);
        btnRefresh = (Button) findViewById(R.id.btnRefresh);

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshDiagnostics();
            }
        });

        refreshDiagnostics();
    }

    private void refreshDiagnostics() {
        // DEVICE
        try {
            StringBuilder sbDevice = new StringBuilder();
            sbDevice.append("Manufacturer: ").append(DeviceInfoHelper.getManufacturer()).append("\n");
            sbDevice.append("Model: ").append(DeviceInfoHelper.getModel()).append("\n");
            sbDevice.append("Android: ").append(DeviceInfoHelper.getAndroidVersion()).append("\n");
            sbDevice.append("API Level: ").append(DeviceInfoHelper.getApiLevel()).append("\n");
            sbDevice.append("CPU: ").append(DeviceInfoHelper.getSupportedArch()).append("\n");
            sbDevice.append("RAM: ").append(DeviceInfoHelper.getTotalRAM(this)).append(" (Available: ").append(DeviceInfoHelper.getAvailableRAM(this)).append(")\n");
            sbDevice.append("Screen: ").append(DeviceInfoHelper.getScreenResolution(this)).append("\n");
            sbDevice.append("Density: ").append(DeviceInfoHelper.getScreenDensity(this));
            txtDevice.setText(sbDevice.toString());
        } catch (Exception e) {
            txtDevice.setText("Unable to read device information");
        }

        // BATTERY
        try {
            BatteryInfoHelper.BatteryInfo bInfo = BatteryInfoHelper.getBatteryInfo(this);
            StringBuilder sbBattery = new StringBuilder();
            sbBattery.append("Level: ").append(bInfo.level).append("\n");
            sbBattery.append("Status: ").append(bInfo.status).append("\n");
            sbBattery.append("Source: ").append(bInfo.source).append("\n");
            sbBattery.append("Health: ").append(bInfo.health).append("\n");
            sbBattery.append("Temperature: ").append(bInfo.temperature).append("\n");
            sbBattery.append("Voltage: ").append(bInfo.voltage);
            txtBattery.setText(sbBattery.toString());
        } catch (Exception e) {
            txtBattery.setText("Unable to read battery information");
        }

        // NETWORK
        try {
            NetworkInfoHelper.NetworkData nInfo = NetworkInfoHelper.getNetworkInfo(this);
            StringBuilder sbNetwork = new StringBuilder();
            sbNetwork.append("Connection: ").append(nInfo.connection).append("\n");
            sbNetwork.append("Wi-Fi: ").append(nInfo.wifiConnected).append("\n");
            sbNetwork.append("SSID: ").append(nInfo.ssid).append("\n");
            sbNetwork.append("IPv4: ").append(nInfo.ipv4).append("\n");
            sbNetwork.append("IPv6: ").append(nInfo.ipv6).append("\n");
            sbNetwork.append("Mobile: ").append(nInfo.mobileConnected).append("\n");
            sbNetwork.append("SIM: ").append(nInfo.simState).append("\n");
            sbNetwork.append("Operator: ").append(nInfo.operator);
            txtNetwork.setText(sbNetwork.toString());
        } catch (Exception e) {
            txtNetwork.setText("Unable to read network information");
        }

        // STORAGE
        try {
            StringBuilder sbStorage = new StringBuilder();
            sbStorage.append("Internal: ").append(StorageInfoHelper.getInternalTotalStorage()).append("\n");
            sbStorage.append("Available: ").append(StorageInfoHelper.getInternalAvailableStorage());
            txtStorage.setText(sbStorage.toString());
        } catch (Exception e) {
            txtStorage.setText("Unable to read storage information");
        }

        // BLUETOOTH
        try {
            BluetoothInfoHelper.BluetoothData btInfo = BluetoothInfoHelper.getBluetoothInfo();
            StringBuilder sbBluetooth = new StringBuilder();
            sbBluetooth.append("Supported: ").append(btInfo.supported).append("\n");
            sbBluetooth.append("Enabled: ").append(btInfo.enabled);
            txtBluetooth.setText(sbBluetooth.toString());
        } catch (Exception e) {
            txtBluetooth.setText("Unable to read Bluetooth information");
        }

        // IR BLASTER
        try {
            IrBlasterHelper.IrData irInfo = IrBlasterHelper.getIrInfo(this);
            txtIrBlaster.setText(irInfo.status);
        } catch (Exception e) {
            txtIrBlaster.setText("Unable to read IR information");
        }

        // SENSORS
        try {
            SensorInfoHelper.SensorData sInfo = SensorInfoHelper.getSensorInfo(this);
            StringBuilder sbSensors = new StringBuilder();
            sbSensors.append("Total: ").append(sInfo.total).append("\n");
            sbSensors.append("Accelerometer: ").append(sInfo.accelerometer).append("\n");
            sbSensors.append("Magnetic: ").append(sInfo.magnetic).append("\n");
            sbSensors.append("Gyroscope: ").append(sInfo.gyroscope).append("\n");
            sbSensors.append("Proximity: ").append(sInfo.proximity).append("\n");
            sbSensors.append("Light: ").append(sInfo.light).append("\n");
            sbSensors.append("Pressure: ").append(sInfo.pressure);
            txtSensors.setText(sbSensors.toString());
        } catch (Exception e) {
            txtSensors.setText("Unable to read sensor information");
        }
    }
}
