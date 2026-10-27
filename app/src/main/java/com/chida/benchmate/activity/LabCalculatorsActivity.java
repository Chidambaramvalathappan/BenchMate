package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;
import com.chida.benchmate.util.ElectricalValueFormatter;
import com.chida.benchmate.util.LabCalculatorHelper;
import com.chida.benchmate.util.LabCalculatorHelper.LedResult;
import com.chida.benchmate.util.LabCalculatorHelper.OhmsLawResult;

import java.util.List;

public class LabCalculatorsActivity extends Activity {

    // Ohm's Law
    private Spinner spinOhmCalculate;
    private EditText editOhmInput1;
    private EditText editOhmInput2;
    private TextView txtOhmResult;

    // LED
    private EditText editLedVsupply;
    private EditText editLedVf;
    private EditText editLedI;
    private TextView txtLedResult;

    // Combination
    private Spinner spinComboMode;
    private EditText editComboInput;
    private TextView txtComboResult;

    // Voltage Divider
    private EditText editDividerVin;
    private EditText editDividerR1;
    private EditText editDividerR2;
    private TextView txtDividerResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_calculators);

        initOhmsLaw();
        initLedResistor();
        initCombination();
        initVoltageDivider();
    }

    private void initOhmsLaw() {
        spinOhmCalculate = (Spinner) findViewById(R.id.spinOhmCalculate);
        editOhmInput1 = (EditText) findViewById(R.id.editOhmInput1);
        editOhmInput2 = (EditText) findViewById(R.id.editOhmInput2);
        txtOhmResult = (TextView) findViewById(R.id.txtOhmResult);

        Button btnOhmClear = (Button) findViewById(R.id.btnOhmClear);
        Button btnOhmCalculate = (Button) findViewById(R.id.btnOhmCalculate);

        String[] ohmOptions = {"Calculate Voltage", "Calculate Current", "Calculate Resistance", "Calculate Power"};
        ArrayAdapter<String> ohmAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, ohmOptions);
        ohmAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinOhmCalculate.setAdapter(ohmAdapter);

        spinOhmCalculate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateOhmHints(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        
        btnOhmClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editOhmInput1.setText("");
                editOhmInput2.setText("");
                txtOhmResult.setText("");
                spinOhmCalculate.setSelection(0);
            }
        });

        btnOhmCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateOhmsLaw();
            }
        });
    }

    private void updateOhmHints(int position) {
        switch (position) {
            case 0: // Voltage
                editOhmInput1.setHint("Current (A)");
                editOhmInput2.setHint("Resistance (Ω)");
                break;
            case 1: // Current
                editOhmInput1.setHint("Voltage (V)");
                editOhmInput2.setHint("Resistance (Ω)");
                break;
            case 2: // Resistance
                editOhmInput1.setHint("Voltage (V)");
                editOhmInput2.setHint("Current (A)");
                break;
            case 3: // Power
                editOhmInput1.setHint("Voltage (V)");
                editOhmInput2.setHint("Current (A)");
                break;
        }
    }

    private void calculateOhmsLaw() {
        String in1 = editOhmInput1.getText().toString().trim();
        String in2 = editOhmInput2.getText().toString().trim();

        if (in1.isEmpty() || in2.isEmpty()) {
            Toast.makeText(this, "Please enter valid values", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double val1 = Double.parseDouble(in1);
            double val2 = Double.parseDouble(in2);
            int pos = spinOhmCalculate.getSelectedItemPosition();

            OhmsLawResult result;
            if (pos == 0) { // Voltage -> got I and R
                result = LabCalculatorHelper.calculateOhmsLaw(null, val1, val2, null);
            } else if (pos == 1) { // Current -> got V and R
                result = LabCalculatorHelper.calculateOhmsLaw(val1, null, val2, null);
            } else if (pos == 2) { // Resistance -> got V and I
                result = LabCalculatorHelper.calculateOhmsLaw(val1, val2, null, null);
            } else { // Power -> got V and I
                result = LabCalculatorHelper.calculateOhmsLaw(val1, val2, null, null);
            }

            StringBuilder sb = new StringBuilder("RESULT\n");
            sb.append("Voltage: ").append(ElectricalValueFormatter.formatVoltage(result.voltage)).append("\n");
            sb.append("Current: ").append(ElectricalValueFormatter.formatCurrent(result.current)).append("\n");
            sb.append("Resistance: ").append(ElectricalValueFormatter.formatResistance(result.resistance)).append("\n");
            sb.append("Power: ").append(ElectricalValueFormatter.formatPower(result.power));
            txtOhmResult.setText(sb.toString());

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void initLedResistor() {
        editLedVsupply = (EditText) findViewById(R.id.editLedVsupply);
        editLedVf = (EditText) findViewById(R.id.editLedVf);
        editLedI = (EditText) findViewById(R.id.editLedI);
        txtLedResult = (TextView) findViewById(R.id.txtLedResult);

        Button btnLedClear = (Button) findViewById(R.id.btnLedClear);
        Button btnLedCalculate = (Button) findViewById(R.id.btnLedCalculate);

        btnLedClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editLedVsupply.setText("");
                editLedVf.setText("");
                editLedI.setText("");
                txtLedResult.setText("");
            }
        });

        btnLedCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inVs = editLedVsupply.getText().toString().trim();
                String inVf = editLedVf.getText().toString().trim();
                String inI = editLedI.getText().toString().trim();

                if (inVs.isEmpty() || inVf.isEmpty() || inI.isEmpty()) {
                    Toast.makeText(LabCalculatorsActivity.this, "Please enter valid values", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    double vs = Double.parseDouble(inVs);
                    double vf = Double.parseDouble(inVf);
                    double i_mA = Double.parseDouble(inI);
                    double i_A = i_mA / 1000.0;

                    LedResult result = LabCalculatorHelper.calculateLedResistor(vs, vf, i_A);

                    StringBuilder sb = new StringBuilder("RESULT\n");
                    sb.append("Required Resistance: ").append(ElectricalValueFormatter.formatResistance(result.requiredResistance)).append("\n");
                    sb.append("Suggested Standard Value: ").append(ElectricalValueFormatter.formatResistance(result.suggestedResistance)).append("\n");
                    sb.append("Resistor Power: ").append(ElectricalValueFormatter.formatPower(result.resistorPower)).append("\n");
                    sb.append("Recommended minimum: ").append(ElectricalValueFormatter.formatPower(result.recommendedWattage));
                    
                    txtLedResult.setText(sb.toString());
                } catch (NumberFormatException e) {
                    Toast.makeText(LabCalculatorsActivity.this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
                } catch (IllegalArgumentException e) {
                    Toast.makeText(LabCalculatorsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initCombination() {
        spinComboMode = (Spinner) findViewById(R.id.spinComboMode);
        editComboInput = (EditText) findViewById(R.id.editComboInput);
        txtComboResult = (TextView) findViewById(R.id.txtComboResult);

        Button btnComboClear = (Button) findViewById(R.id.btnComboClear);
        Button btnComboCalculate = (Button) findViewById(R.id.btnComboCalculate);

        String[] comboOptions = {"Series", "Parallel"};
        ArrayAdapter<String> comboAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, comboOptions);
        comboAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinComboMode.setAdapter(comboAdapter);

        btnComboClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editComboInput.setText("");
                txtComboResult.setText("");
                spinComboMode.setSelection(0);
            }
        });

        btnComboCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    List<Double> resistors = LabCalculatorHelper.parseResistorList(editComboInput.getText().toString());
                    if (resistors.size() < 2) {
                        Toast.makeText(LabCalculatorsActivity.this, "Please enter at least 2 valid resistor values", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    double result;
                    if (spinComboMode.getSelectedItemPosition() == 0) {
                        result = LabCalculatorHelper.calculateSeriesResistance(resistors);
                    } else {
                        result = LabCalculatorHelper.calculateParallelResistance(resistors);
                    }
                    
                    txtComboResult.setText("RESULT\nEquivalent Resistance: " + ElectricalValueFormatter.formatResistance(result));
                } catch (IllegalArgumentException e) {
                    Toast.makeText(LabCalculatorsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initVoltageDivider() {
        editDividerVin = (EditText) findViewById(R.id.editDividerVin);
        editDividerR1 = (EditText) findViewById(R.id.editDividerR1);
        editDividerR2 = (EditText) findViewById(R.id.editDividerR2);
        txtDividerResult = (TextView) findViewById(R.id.txtDividerResult);

        Button btnDividerClear = (Button) findViewById(R.id.btnDividerClear);
        Button btnDividerCalculate = (Button) findViewById(R.id.btnDividerCalculate);

        btnDividerClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editDividerVin.setText("");
                editDividerR1.setText("");
                editDividerR2.setText("");
                txtDividerResult.setText("");
            }
        });

        btnDividerCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String inVin = editDividerVin.getText().toString().trim();
                String inR1 = editDividerR1.getText().toString().trim();
                String inR2 = editDividerR2.getText().toString().trim();

                if (inVin.isEmpty() || inR1.isEmpty() || inR2.isEmpty()) {
                    Toast.makeText(LabCalculatorsActivity.this, "Please enter valid values", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    double vin = Double.parseDouble(inVin);
                    double r1 = Double.parseDouble(inR1);
                    double r2 = Double.parseDouble(inR2);

                    double vout = LabCalculatorHelper.calculateVoltageDivider(vin, r1, r2);

                    txtDividerResult.setText("RESULT\nOutput Voltage: " + ElectricalValueFormatter.formatVoltage(vout));
                } catch (NumberFormatException e) {
                    Toast.makeText(LabCalculatorsActivity.this, "Please enter valid numeric values", Toast.LENGTH_SHORT).show();
                } catch (IllegalArgumentException e) {
                    Toast.makeText(LabCalculatorsActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
