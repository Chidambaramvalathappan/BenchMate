package com.chida.benchmate.util;

import java.util.ArrayList;
import java.util.List;

public class LabCalculatorHelper {

    public static class OhmsLawResult {
        public double current; // A
        public double power; // W
        public double voltage; // V
        public double resistance; // Ohms
    }

    public static class LedResult {
        public double requiredResistance;
        public double suggestedResistance;
        public double resistorPower;
        public double recommendedWattage;
    }

    // Ohm's Law
    public static OhmsLawResult calculateOhmsLaw(Double v, Double i, Double r, Double p) {
        OhmsLawResult result = new OhmsLawResult();
        
        // Calculate V, I, R, P based on what's available
        if (v != null && r != null) {
            if (r == 0) throw new IllegalArgumentException("Resistance cannot be zero.");
            result.voltage = v;
            result.resistance = r;
            result.current = v / r;
            result.power = v * result.current;
        } else if (v != null && i != null) {
            result.voltage = v;
            result.current = i;
            if (i == 0) throw new IllegalArgumentException("Current cannot be zero.");
            result.resistance = v / i;
            result.power = v * i;
        } else if (i != null && r != null) {
            result.current = i;
            result.resistance = r;
            result.voltage = i * r;
            result.power = i * i * r;
        } else if (p != null && v != null) {
            if (v == 0) throw new IllegalArgumentException("Voltage cannot be zero.");
            result.power = p;
            result.voltage = v;
            result.current = p / v;
            result.resistance = v * v / p;
        } else if (p != null && i != null) {
            if (i == 0) throw new IllegalArgumentException("Current cannot be zero.");
            result.power = p;
            result.current = i;
            result.voltage = p / i;
            result.resistance = p / (i * i);
        } else if (p != null && r != null) {
            if (r == 0) throw new IllegalArgumentException("Resistance cannot be zero.");
            result.power = p;
            result.resistance = r;
            result.voltage = Math.sqrt(p * r);
            result.current = Math.sqrt(p / r);
        } else {
            throw new IllegalArgumentException("Not enough values provided.");
        }
        
        return result;
    }

    // LED Resistor
    public static LedResult calculateLedResistor(double vSupply, double vForward, double current) {
        if (vSupply <= vForward) {
            throw new IllegalArgumentException("LED forward voltage must be lower than supply voltage");
        }
        if (current <= 0) {
            throw new IllegalArgumentException("Current must be greater than zero");
        }
        
        LedResult result = new LedResult();
        result.requiredResistance = (vSupply - vForward) / current;
        result.resistorPower = current * current * result.requiredResistance;
        
        // Standard E12 value
        result.suggestedResistance = getNearestE12(result.requiredResistance);
        
        // Recommended wattage (give safety margin, minimum standard sizes)
        double[] standardWattages = {0.125, 0.25, 0.5, 1.0, 2.0, 5.0, 10.0};
        result.recommendedWattage = standardWattages[standardWattages.length - 1]; // default to largest
        for (double w : standardWattages) {
            if (w >= result.resistorPower * 1.5) { // 50% safety margin
                result.recommendedWattage = w;
                break;
            }
        }
        
        return result;
    }

    private static double getNearestE12(double targetR) {
        double[] E12_BASE = {10, 12, 15, 18, 22, 27, 33, 39, 47, 56, 68, 82};
        if (targetR <= 0) return 0;
        
        double magnitude = Math.pow(10, Math.floor(Math.log10(targetR)) - 1);
        double normalized = targetR / magnitude; 
        
        double closestE12 = E12_BASE[0];
        double minDiff = Double.MAX_VALUE;
        
        for (double e12 : E12_BASE) {
            double diff = Math.abs(normalized - e12);
            if (diff < minDiff) {
                minDiff = diff;
                closestE12 = e12;
            }
        }
        if (Math.abs(normalized - 100) < minDiff) {
            closestE12 = 10;
            magnitude *= 10;
        }
        return closestE12 * magnitude;
    }

    // Resistor Combination
    public static double calculateSeriesResistance(List<Double> resistors) {
        if (resistors == null || resistors.isEmpty()) {
            throw new IllegalArgumentException("No resistors provided");
        }
        double total = 0;
        for (Double r : resistors) {
            if (r < 0) throw new IllegalArgumentException("Resistance cannot be negative");
            total += r;
        }
        return total;
    }

    public static double calculateParallelResistance(List<Double> resistors) {
        if (resistors == null || resistors.isEmpty()) {
            throw new IllegalArgumentException("No resistors provided");
        }
        double sumReciprocal = 0;
        for (Double r : resistors) {
            if (r <= 0) throw new IllegalArgumentException("Resistance must be greater than zero");
            sumReciprocal += (1.0 / r);
        }
        return 1.0 / sumReciprocal;
    }

    // Voltage Divider
    public static double calculateVoltageDivider(double vIn, double r1, double r2) {
        if (r1 < 0 || r2 < 0) {
            throw new IllegalArgumentException("Resistance cannot be negative");
        }
        if (r1 + r2 == 0) {
            throw new IllegalArgumentException("R1 + R2 cannot be zero");
        }
        return vIn * r2 / (r1 + r2);
    }
    
    public static List<Double> parseResistorList(String input) {
        List<Double> list = new ArrayList<>();
        if (input == null || input.trim().isEmpty()) return list;
        
        String[] parts = input.split("[,\\s\\n]+");
        for (String p : parts) {
            if (p.trim().isEmpty()) continue;
            try {
                list.add(Double.parseDouble(p.trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number format: " + p);
            }
        }
        return list;
    }
}
