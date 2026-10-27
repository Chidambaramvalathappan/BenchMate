package com.chida.benchmate.util;

public class CompassHelper {

    public static String getHeadingString(float azimuthDegrees) {
        if (azimuthDegrees < 0) {
            azimuthDegrees += 360;
        }

        if (azimuthDegrees >= 337.5 || azimuthDegrees < 22.5) {
            return "N";
        } else if (azimuthDegrees >= 22.5 && azimuthDegrees < 67.5) {
            return "NE";
        } else if (azimuthDegrees >= 67.5 && azimuthDegrees < 112.5) {
            return "E";
        } else if (azimuthDegrees >= 112.5 && azimuthDegrees < 157.5) {
            return "SE";
        } else if (azimuthDegrees >= 157.5 && azimuthDegrees < 202.5) {
            return "S";
        } else if (azimuthDegrees >= 202.5 && azimuthDegrees < 247.5) {
            return "SW";
        } else if (azimuthDegrees >= 247.5 && azimuthDegrees < 292.5) {
            return "W";
        } else if (azimuthDegrees >= 292.5 && azimuthDegrees < 337.5) {
            return "NW";
        }
        return "Unknown";
    }

    public static String generateCompassVisual(float azimuthDegrees) {
        String dir = getHeadingString(azimuthDegrees);
        StringBuilder sb = new StringBuilder();

        // Fixed dial with a needle that always points NORTH
        if (dir.equals("N")) {
            sb.append("      N      \n      ↑      \nW     ●     E\n      ↓      \n      S      ");
        } else if (dir.equals("NE")) {
            sb.append("      N      \n      ↖      \nW     ●     E\n      ↘      \n      S      ");
        } else if (dir.equals("E")) {
            sb.append("      N      \n             \nW ←   ●     E\n             \n      S      ");
        } else if (dir.equals("SE")) {
            sb.append("      N      \n      ↙      \nW     ●     E\n      ↗      \n      S      ");
        } else if (dir.equals("S")) {
            sb.append("      N      \n      ↓      \nW     ●     E\n      ↑      \n      S      ");
        } else if (dir.equals("SW")) {
            sb.append("      N      \n      ↘      \nW     ●     E\n      ↖      \n      S      ");
        } else if (dir.equals("W")) {
            sb.append("      N      \n             \nW     ●   → E\n             \n      S      ");
        } else if (dir.equals("NW")) {
            sb.append("      N      \n      ↗      \nW     ●     E\n      ↙      \n      S      ");
        } else {
            sb.append("      N      \n             \nW     ●     E\n             \n      S      ");
        }

        return sb.toString();
    }
}
