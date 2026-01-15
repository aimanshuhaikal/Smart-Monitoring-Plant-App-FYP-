package com.example.greenplus;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import java.text.SimpleDateFormat;
import java.util.Date;


public class Watering extends AppCompatActivity {

    LinearLayout btnWaterPlant, btnStopWater;
    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    TextView textGreeting, txtLastWatered, txtNextWatering;

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a dd/MM/yyyy");
        return sdf.format(new Date());
    }

    private void sendManualWateringToBlynk(boolean on) {
        String token = "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T"; // Your BLYNK_AUTH_TOKEN
        int value = on ? 1 : 0;
        String url = "https://blynk.cloud/external/api/update?token=" + token + "&V4=" + value;

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> { /* success: you can leave this empty or add a Toast */ },
                error -> {
                    String msg = "Error: ";
                    if (error.networkResponse != null) {
                        msg += "Status: " + error.networkResponse.statusCode;
                    }
                    msg += "  " + error.toString();
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watering);

        btnWaterPlant = findViewById(R.id.btnWaterPlant);
        btnStopWater  = findViewById(R.id.btnStopWater);
        iconHome      = findViewById(R.id.iconHome);
        iconLeaves    = findViewById(R.id.iconLeaves);
        iconNoti      = findViewById(R.id.iconNoti);
        iconUser      = findViewById(R.id.iconUser);
        txtLastWatered = findViewById(R.id.txtLastWatered);
        txtNextWatering = findViewById(R.id.txtNextWatering);

        String username = getIntent().getStringExtra("USERNAME");
        textGreeting = findViewById(R.id.rxfroys41kt);

        if (username != null && !username.isEmpty()) {
            textGreeting.setText("Hi, " + username);
        } else {
            textGreeting.setText("Hi, User");
        }

        btnWaterPlant.setOnClickListener(v -> {
            sendManualWateringToBlynk(true); // Set manual mode ON (water now)
            String timeClicked = getCurrentDateTime();
            txtLastWatered.setText(timeClicked);
            Toast.makeText(this, "Manual Watering ON", Toast.LENGTH_SHORT).show();
        });

        btnStopWater.setOnClickListener(v -> {
            sendManualWateringToBlynk(false); // Set manual mode OFF (return to auto)
            String timeClicked = getCurrentDateTime();
            txtNextWatering.setText(timeClicked);
            Toast.makeText(this, "Automated Watering ON", Toast.LENGTH_SHORT).show();
        });

        iconHome.setOnClickListener(v ->{
            Intent intent = new Intent(Watering.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconLeaves.setOnClickListener(v ->{
            Intent intent = new Intent(Watering.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconNoti.setOnClickListener(v ->{
            Intent intent = new Intent(Watering.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconUser.setOnClickListener(v ->
                Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show());
    }
}
