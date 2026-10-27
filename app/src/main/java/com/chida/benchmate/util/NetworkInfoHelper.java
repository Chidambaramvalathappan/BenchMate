package com.chida.benchmate.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.telephony.TelephonyManager;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NetworkInfoHelper {

    public static class NetworkData {
        public String connection = "Not available";
        public String wifiConnected = "Not available";
        public String ssid = "Not available";
        public String ipv4 = "Not available";
        public String ipv6 = "Not available";
        public String mobileConnected = "Not available";
        public String simState = "Not available";
        public String operator = "Not available";
    }

    public static NetworkData getNetworkInfo(Context context) {
        NetworkData data = new NetworkData();

        // Basic Connectivity
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                if (activeNetwork != null && activeNetwork.isConnected()) {
                    data.connection = "Connected (" + activeNetwork.getTypeName() + ")";
                } else {
                    data.connection = "Disconnected";
                }

                // Wi-Fi Check
                NetworkInfo wifiInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
                if (wifiInfo != null) {
                    data.wifiConnected = wifiInfo.isConnected() ? "Yes" : "No";
                }

                // Mobile Check
                NetworkInfo mobileInfo = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
                if (mobileInfo != null) {
                    data.mobileConnected = mobileInfo.isConnected() ? "Yes" : "No";
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // Wi-Fi Details
        try {
            WifiManager wm = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                if ("Not available".equals(data.wifiConnected)) {
                    data.wifiConnected = wm.isWifiEnabled() ? "Enabled, disconnected" : "Disabled";
                }
                WifiInfo wInfo = wm.getConnectionInfo();
                if (wInfo != null && wInfo.getNetworkId() != -1) {
                    String ssid = wInfo.getSSID();
                    if (ssid != null && !ssid.isEmpty() && !ssid.equals("<unknown ssid>")) {
                        data.ssid = ssid.replace("\"", ""); // Remove quotes
                    }
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // Telephony / SIM Details
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (tm != null) {
                int simState = tm.getSimState();
                switch (simState) {
                    case TelephonyManager.SIM_STATE_READY:
                        data.simState = "Ready";
                        break;
                    case TelephonyManager.SIM_STATE_ABSENT:
                        data.simState = "Absent";
                        break;
                    case TelephonyManager.SIM_STATE_NETWORK_LOCKED:
                        data.simState = "Network Locked";
                        break;
                    case TelephonyManager.SIM_STATE_PIN_REQUIRED:
                        data.simState = "PIN Required";
                        break;
                    case TelephonyManager.SIM_STATE_PUK_REQUIRED:
                        data.simState = "PUK Required";
                        break;
                    case TelephonyManager.SIM_STATE_UNKNOWN:
                    default:
                        data.simState = "Unknown";
                        break;
                }

                String opName = tm.getNetworkOperatorName();
                if (opName != null && !opName.trim().isEmpty()) {
                    data.operator = opName;
                } else if (simState == TelephonyManager.SIM_STATE_READY) {
                    data.operator = tm.getSimOperatorName();
                }
            }
        } catch (Exception e) {
            // Ignore
        }

        // IPs
        try {
            List<String> ipv4s = new ArrayList<>();
            List<String> ipv6s = new ArrayList<>();
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        String sAddr = addr.getHostAddress();
                        if (addr instanceof Inet4Address) {
                            ipv4s.add(sAddr);
                        } else if (addr instanceof Inet6Address) {
                            // Trim zone id if present
                            int delim = sAddr.indexOf('%');
                            ipv6s.add(delim < 0 ? sAddr : sAddr.substring(0, delim));
                        }
                    }
                }
            }

            if (!ipv4s.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (String ip : ipv4s) {
                    sb.append(ip).append(", ");
                }
                data.ipv4 = sb.toString().substring(0, sb.length() - 2);
            }

            if (!ipv6s.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (String ip : ipv6s) {
                    sb.append(ip).append("\n");
                }
                data.ipv6 = sb.toString().trim();
            }

        } catch (Exception e) {
            // Ignore
        }

        return data;
    }
}
