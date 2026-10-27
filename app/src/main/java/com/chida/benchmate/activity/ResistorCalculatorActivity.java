package com.chida.benchmate.activity;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.chida.benchmate.R;

import java.util.Locale;

public class ResistorCalculatorActivity extends Activity {

    private RadioGroup radioGroupBands;
    private RadioButton radio4Band;
    private RadioButton radio5Band;
    
    private Spinner spinBand1, spinBand2, spinBand3, spinMultiplier, spinTolerance;
    private LinearLayout containerBand3;
    private TextView txtForwardOutput;

    private EditText editResistance;
    private Spinner spinReverseUnit, spinReverseTolerance;
    private Button btnCalculateReverse, btnClear;
    private TextView txtReverseOutput;

    private boolean is5Band = false;

    // Resistor Color Codes
    private final String[] DIGIT_COLORS = {"Black", "Brown", "Red", "Orange", "Yellow", "Green", "Blue", "Violet", "Grey", "White"};
    private final String[] MULTIPLIER_COLORS = {"Black (x1)", "Brown (x10)", "Red (x100)", "Orange (x1k)", "Yellow (x10k)", "Green (x100k)", "Blue (x1M)", "Violet (x10M)", "Grey (x100M)", "White (x1G)", "Gold (x0.1)", "Silver (x0.01)"};
    private final double[] MULTIPLIER_VALUES = {1, 10, 100, 1000, 10000, 100000, 1000000, 10000000, 100000000, 1000000000, 0.1, 0.01};
    private final String[] MULTIPLIER_PLAIN_COLORS = {"Black", "Brown", "Red", "Orange", "Yellow", "Green", "Blue", "Violet", "Grey", "White", "Gold", "Silver"};
    
    private final String[] TOLERANCE_COLORS = {"Brown (±1%)", "Red (±2%)", "Green (±0.5%)", "Blue (±0.25%)", "Violet (±0.1%)", "Grey (±0.05%)", "Gold (±5%)", "Silver (±10%)"};
    private final double[] TOLERANCE_VALUES = {1.0, 2.0, 0.5, 0.25, 0.1, 0.05, 5.0, 10.0};
    private final String[] TOLERANCE_PLAIN_COLORS = {"Brown", "Red", "Green", "Blue", "Violet", "Grey", "Gold", "Silver"};

    private final String[] UNITS = {"Ω", "kΩ", "MΩ", "GΩ"};

    // E12 Series Base Values
    private final double[] E12_BASE = {10, 12, 15, 18, 22, 27, 33, 39, 47, 56, 68, 82};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resistor_calculator);

        bindViews();
        setupAdapters();
        setupListeners();
        updateForwardCalculation();
    }

    private void bindViews() {
        radioGroupBands = (RadioGroup) findViewById(R.id.radioGroupBands);
        radio4Band = (RadioButton) findViewById(R.id.radio4Band);
        radio5Band = (RadioButton) findViewById(R.id.radio5Band);
        
        spinBand1 = (Spinner) findViewById(R.id.spinBand1);
        spinBand2 = (Spinner) findViewById(R.id.spinBand2);
        spinBand3 = (Spinner) findViewById(R.id.spinBand3);
        spinMultiplier = (Spinner) findViewById(R.id.spinMultiplier);
        spinTolerance = (Spinner) findViewById(R.id.spinTolerance);
        
        containerBand3 = (LinearLayout) findViewById(R.id.containerBand3);
        txtForwardOutput = (TextView) findViewById(R.id.txtForwardOutput);

        editResistance = (EditText) findViewById(R.id.editResistance);
        spinReverseUnit = (Spinner) findViewById(R.id.spinReverseUnit);
        spinReverseTolerance = (Spinner) findViewById(R.id.spinReverseTolerance);
        
        btnCalculateReverse = (Button) findViewById(R.id.btnCalculateReverse);
        btnClear = (Button) findViewById(R.id.btnClear);
        txtReverseOutput = (TextView) findViewById(R.id.txtReverseOutput);
    }

    private void setupAdapters() {
        ArrayAdapter<String> digitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, DIGIT_COLORS);
        spinBand1.setAdapter(digitAdapter);
        spinBand2.setAdapter(digitAdapter);
        spinBand3.setAdapter(digitAdapter);

        ArrayAdapter<String> multiAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MULTIPLIER_COLORS);
        spinMultiplier.setAdapter(multiAdapter);

        ArrayAdapter<String> tolAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TOLERANCE_COLORS);
        spinTolerance.setAdapter(tolAdapter);
        spinReverseTolerance.setAdapter(tolAdapter);

        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, UNITS);
        spinReverseUnit.setAdapter(unitAdapter);
        
        // Defaults
        spinBand1.setSelection(1); // Brown
        spinBand2.setSelection(0); // Black
        spinBand3.setSelection(0); // Black
        spinMultiplier.setSelection(2); // Red (x100) -> 1k for 4-band
        spinTolerance.setSelection(6); // Gold 5%
        spinReverseTolerance.setSelection(6); // Gold 5%
    }

    private void setupListeners() {
        radioGroupBands.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                is5Band = (checkedId == R.id.radio5Band);
                if (is5Band) {
                    containerBand3.setVisibility(View.VISIBLE);
                } else {
                    containerBand3.setVisibility(View.GONE);
                }
                updateForwardCalculation();
            }
        });

        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateForwardCalculation();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spinBand1.setOnItemSelectedListener(listener);
        spinBand2.setOnItemSelectedListener(listener);
        spinBand3.setOnItemSelectedListener(listener);
        spinMultiplier.setOnItemSelectedListener(listener);
        spinTolerance.setOnItemSelectedListener(listener);

        btnCalculateReverse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateReverse();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                radio4Band.setChecked(true);
                spinBand1.setSelection(1);
                spinBand2.setSelection(0);
                spinBand3.setSelection(0);
                spinMultiplier.setSelection(2);
                spinTolerance.setSelection(6);
                
                editResistance.setText("");
                spinReverseUnit.setSelection(0);
                spinReverseTolerance.setSelection(6);
                txtReverseOutput.setText("Output will appear here");
                
                updateForwardCalculation();
            }
        });
    }

    private void updateForwardCalculation() {
        try {
            long baseValue = 0;
            if (is5Band) {
                baseValue = (spinBand1.getSelectedItemPosition() * 100) +
                            (spinBand2.getSelectedItemPosition() * 10) +
                            spinBand3.getSelectedItemPosition();
            } else {
                baseValue = (spinBand1.getSelectedItemPosition() * 10) +
                            spinBand2.getSelectedItemPosition();
            }
            
            double multiplier = MULTIPLIER_VALUES[spinMultiplier.getSelectedItemPosition()];
            double resistance = baseValue * multiplier;
            double tolerancePct = TOLERANCE_VALUES[spinTolerance.getSelectedItemPosition()];
            
            double variance = resistance * (tolerancePct / 100.0);
            double min = resistance - variance;
            double max = resistance + variance;
            
            StringBuilder sb = new StringBuilder();
            sb.append("Resistance:\n").append(formatResistance(resistance)).append("\n\n");
            sb.append("Tolerance:\n±").append(tolerancePct).append("%\n\n");
            sb.append("Range:\n").append(formatResistance(min)).append(" - ").append(formatResistance(max)).append("\n\n");
            
            sb.append("Bands: ");
            sb.append(DIGIT_COLORS[spinBand1.getSelectedItemPosition()]).append(" | ");
            sb.append(DIGIT_COLORS[spinBand2.getSelectedItemPosition()]).append(" | ");
            if (is5Band) {
                sb.append(DIGIT_COLORS[spinBand3.getSelectedItemPosition()]).append(" | ");
            }
            sb.append(MULTIPLIER_PLAIN_COLORS[spinMultiplier.getSelectedItemPosition()]).append(" | ");
            sb.append(TOLERANCE_PLAIN_COLORS[spinTolerance.getSelectedItemPosition()]);
            
            txtForwardOutput.setText(sb.toString());
            
        } catch (Exception e) {
            txtForwardOutput.setText("Calculation error");
        }
    }

    private String formatResistance(double r) {
        if (r < 0) r = 0;
        
        if (r >= 1000000000.0) {
            return String.format(Locale.US, "%.2f GΩ", r / 1000000000.0).replace(".00", "");
        } else if (r >= 1000000.0) {
            return String.format(Locale.US, "%.2f MΩ", r / 1000000.0).replace(".00", "");
        } else if (r >= 1000.0) {
            return String.format(Locale.US, "%.2f kΩ", r / 1000.0).replace(".00", "");
        } else {
            return String.format(Locale.US, "%.1f Ω", r).replace(".0", "");
        }
    }

    private void calculateReverse() {
        String inputStr = editResistance.getText().toString().trim();
        if (inputStr.isEmpty()) {
            Toast.makeText(this, "Enter a resistance value", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            double inputVal = Double.parseDouble(inputStr);
            int unitPos = spinReverseUnit.getSelectedItemPosition();
            double multiplier = 1.0;
            if (unitPos == 1) multiplier = 1000.0;
            else if (unitPos == 2) multiplier = 1000000.0;
            else if (unitPos == 3) multiplier = 1000000000.0;
            
            double targetR = inputVal * multiplier;
            if (targetR <= 0) {
                txtReverseOutput.setText("Resistance must be greater than 0");
                return;
            }
            
            // Find nearest E12 value
            double magnitude = Math.pow(10, Math.floor(Math.log10(targetR)) - 1);
            double normalized = targetR / magnitude; // scale down to 10-99 range
            
            double closestE12 = E12_BASE[0];
            double minDiff = Double.MAX_VALUE;
            
            for (double e12 : E12_BASE) {
                double diff = Math.abs(normalized - e12);
                if (diff < minDiff) {
                    minDiff = diff;
                    closestE12 = e12;
                }
            }
            // Edge case for next decade boundary
            if (Math.abs(normalized - 100) < minDiff) {
                closestE12 = 10;
                magnitude *= 10;
            }
            
            double nearestStandard = closestE12 * magnitude;
            boolean isExact = (Math.abs(targetR - nearestStandard) < 0.001);
            
            // Determine bands for nearest Standard
            int digit1 = (int) (closestE12 / 10);
            int digit2 = (int) (closestE12 % 10);
            
            int power = (int) Math.round(Math.log10(magnitude));
            int multiColorIdx = -1;
            if (power >= 0 && power <= 9) {
                multiColorIdx = power;
            } else if (power == -1) {
                multiColorIdx = 10; // Gold
            } else if (power == -2) {
                multiColorIdx = 11; // Silver
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("Requested: ").append(formatResistance(targetR)).append("\n");
            
            if (isExact) {
                sb.append("Exact Match found!\n\n");
            } else {
                sb.append("Nearest E12 Standard:\n").append(formatResistance(nearestStandard)).append("\n");
                sb.append("Difference: ").append(formatResistance(Math.abs(targetR - nearestStandard))).append("\n\n");
            }
            
            if (multiColorIdx != -1 && digit1 >= 0 && digit1 <= 9 && digit2 >= 0 && digit2 <= 9) {
                sb.append("Suggested 4-Band Colors:\n");
                sb.append(DIGIT_COLORS[digit1]).append(" | ");
                sb.append(DIGIT_COLORS[digit2]).append(" | ");
                sb.append(MULTIPLIER_PLAIN_COLORS[multiColorIdx]).append(" | ");
                sb.append(TOLERANCE_PLAIN_COLORS[spinReverseTolerance.getSelectedItemPosition()]);
            } else {
                sb.append("Value out of color band range.");
            }
            
            txtReverseOutput.setText(sb.toString());
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }
}
