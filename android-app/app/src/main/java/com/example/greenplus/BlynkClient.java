package com.example.greenplus;

import android.content.Context;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class BlynkClient {
    private static final String TAG  = "BlynkClient";
    private static final String BASE = "http://blynk.cloud/external/api/";
    private final String token;
    private final RequestQueue queue;

    public interface ValueCb { void onValue(String v); }
    public interface ErrorCb { void onError(Exception e); }

    public BlynkClient(Context ctx, String deviceToken) {
        this.token = deviceToken;
        this.queue = Volley.newRequestQueue(ctx.getApplicationContext());
    }

    public void get(String vpin, ValueCb ok, ErrorCb err) {
        String url = BASE + "get?token=" + token + "&" + vpin;
        Log.d(TAG, "GET " + url);
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d(TAG, "RESP " + vpin + ": " + response);
                    String val = response.trim().replaceAll("[\\[\\]\"]", "");
                    ok.onValue(val);
                },
                error -> {
                    Log.e(TAG, "ERR " + vpin + ": " + error.toString());
                    if (err != null) err.onError(new Exception(error.toString()));
                }
        );
        queue.add(req);
    }

    public void set(String vpin, String value, ValueCb ok, ErrorCb err) {
        String url = BASE + "update?token=" + token + "&" + vpin + "=" + value;
        Log.d(TAG, "SET " + url);
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> { Log.d(TAG, "SET RESP: " + response); if (ok != null) ok.onValue(response); },
                error -> { Log.e(TAG, "SET ERR: " + error.toString()); if (err != null) err.onError(new Exception(error.toString())); }
        );
        queue.add(req);
    }

    public void isOnline(ValueCb ok, ErrorCb err) {
        String url = BASE + "isHardwareConnected?token=" + token;
        Log.d(TAG, "PING " + url);
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> { Log.d(TAG, "PING RESP: " + response); ok.onValue(response.trim()); },
                error -> { Log.e(TAG, "PING ERR: " + error.toString()); if (err != null) err.onError(new Exception(error.toString())); }
        );
        queue.add(req);
    }
}
