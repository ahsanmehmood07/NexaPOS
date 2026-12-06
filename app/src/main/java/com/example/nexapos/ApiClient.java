package com.example.nexapos;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;

public class ApiClient {

    // The Activity gives us a callback; we call it when the server replies
    public interface Callback {
        void onResponse(String response);
    }

    // A Handler on the main thread: the only place where the screen may be updated
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void get(Context context, String endpoint, Callback callback) {
        send(context, endpoint, "GET", null, callback);
    }

    public static void post(Context context, String endpoint,
                            Map<String, String> params, Callback callback) {
        send(context, endpoint, "POST", params, callback);
    }

    private static void send(Context context, String endpoint, String method,
                             Map<String, String> params, Callback callback) {
        Context appContext = context.getApplicationContext();
        String address = appContext.getString(R.string.api_base_url) + endpoint;

        // Network work must never run on the main thread, so we use a new Thread
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(address).openConnection();
                connection.setRequestMethod(method);
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                if (params != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type",
                            "application/x-www-form-urlencoded");
                    OutputStream out = connection.getOutputStream();
                    out.write(buildBody(params).getBytes("UTF-8"));
                    out.close();
                }

                int code = connection.getResponseCode();
                InputStream stream = code >= 400
                        ? connection.getErrorStream() : connection.getInputStream();
                String text = readAll(stream);

                // Back to the main thread with the answer
                mainHandler.post(() -> callback.onResponse(text));
            } catch (Exception e) {
                // Server off, wrong IP, no Wi-Fi: show a message instead of crashing
                mainHandler.post(() -> Toast.makeText(appContext,
                        R.string.msg_no_server, Toast.LENGTH_SHORT).show());
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    // Turns {name=Lays, quantity=5} into "name=Lays&quantity=5"
    private static String buildBody(Map<String, String> params) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), "UTF-8"));
        }
        return sb.toString();
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    // Reads {"success":..,"message":..}, shows the message in a Toast, returns success
    public static boolean showReply(Context context, String response) {
        try {
            JSONObject reply = new JSONObject(response);
            Toast.makeText(context, reply.optString("message"), Toast.LENGTH_SHORT).show();
            return reply.optBoolean("success", false);
        } catch (JSONException e) {
            Toast.makeText(context, R.string.msg_bad_response, Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}