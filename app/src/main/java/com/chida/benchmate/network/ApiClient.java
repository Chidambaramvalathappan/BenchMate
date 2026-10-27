package com.chida.benchmate.network;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiClient {

    public static String get(String urlString, String username, String password) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        if (username != null && password != null) {
            String userCredentials = username + ":" + password;
            // Basic base64 encoding (Android Base64 API can be used here)
            String basicAuth = "Basic " + android.util.Base64.encodeToString(userCredentials.getBytes(), android.util.Base64.NO_WRAP);
            conn.setRequestProperty("Authorization", basicAuth);
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == 200) {
            InputStream in = conn.getInputStream();
            // simple read
            java.util.Scanner s = new java.util.Scanner(in).useDelimiter("\\A");
            return s.hasNext() ? s.next() : "";
        } else {
            throw new Exception("HTTP Error: " + responseCode);
        }
    }
}
