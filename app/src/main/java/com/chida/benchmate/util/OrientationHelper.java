package com.chida.benchmate.util;

public class OrientationHelper {

    public static String getSpiritLevelVisual(float tiltX, float tiltY) {
        StringBuilder sb = new StringBuilder();
        sb.append("       ┌─────────────┐\n");
        sb.append("       │      ");
        
        if (Math.abs(tiltX) < 1.0f && Math.abs(tiltY) < 1.0f) {
            sb.append("●");
        } else if (tiltX < -5.0f) {
            sb.append(" ← ");
        } else if (tiltX > 5.0f) {
            sb.append(" → ");
        } else {
            sb.append("o");
        }

        sb.append("      │\n");
        sb.append("       │─────────────│\n");
        sb.append("       └─────────────┘");
        return sb.toString();
    }

    public static String getTiltStatus(float tiltX, float tiltY) {
        float absX = Math.abs(tiltX);
        float absY = Math.abs(tiltY);

        if (absX < 2.0f && absY < 2.0f) {
            return "LEVEL";
        } else if (absX < 10.0f && absY < 10.0f) {
            return "SLIGHTLY TILTED";
        } else {
            return "TILTED";
        }
    }
    
    public static String getMotionLevel(float magnitude) {
        if (magnitude < 0.3f) return "STATIONARY";
        return "MOVING";
    }
}
