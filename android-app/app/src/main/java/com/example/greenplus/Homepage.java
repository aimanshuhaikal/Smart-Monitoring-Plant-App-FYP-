package com.example.greenplus;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.example.greenplus.NotificationUtils;

import androidx.appcompat.app.AppCompatActivity;

public class Homepage extends AppCompatActivity {

    // UI declarations
    TextView txtWeather, textGreeting;

    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    LinearLayout layout_weather;

    // For soil moisture notification polling
    private Handler handler = new Handler();
    private BlynkClient blynk;
    private boolean notifiedLowSoil = false;
    private static final String BLYNK_DEVICE_TOKEN = "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T";

    // Polls Blynk for soil moisture every 5 seconds and adds notification if needed
    private final Runnable notificationPollTask = new Runnable() {
        @Override
        public void run() {
            // Query Blynk V2 pin
            blynk.get("V2", v -> {
                String cleaned = v.trim().replaceAll("[\\[\\]\"]", "");
                try {
                    double y = Double.parseDouble(cleaned);
                    if (y < 21 && !notifiedLowSoil) {
                        notifiedLowSoil = true;
                        NotificationStore.notifications.add(
                                new Notification("Soil moisture is below 21%! (" + (int) y + "%)", R.drawable.moisture_logo)
                        );
                        NotificationUtils.showFloatingNotification(Homepage.this,
                                "Soil moisture is below 21%! (" + (int) y + "%)", R.drawable.moisture_logo);
                    } else if (y >= 21) {
                        notifiedLowSoil = false;
                    }
                } catch (NumberFormatException e) {
                    // handle/ignore invalid data
                }
            }, err -> {});
            handler.postDelayed(this, 500); // Repeat every 5 seconds
        }
    };

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        // Link Views
        txtWeather = findViewById(R.id.rvph9pkk5swi);
        textGreeting = findViewById(R.id.rxfroys41kt);
        iconHome = findViewById(R.id.iconHome);
        iconLeaves = findViewById(R.id.iconLeaves);
        iconNoti = findViewById(R.id.iconNoti);
        iconUser = findViewById(R.id.iconUser);
        layout_weather = findViewById(R.id.layout_weather);

        // Sample UI data (replace with real values in production)
        txtWeather.setText("CLOUDY");

        String username = getIntent().getStringExtra("USERNAME");
        textGreeting.setText((username != null && !username.isEmpty()) ? "Hi, " + username : "Hi, User");

        // Instantiate Blynk client
        blynk = new BlynkClient(this, BLYNK_DEVICE_TOKEN);

        // Navigation & info buttons (adjust as needed)
        ImageButton btnTemperature = findViewById(R.id.btnTemperature);
        ImageButton btnSoilMoisture = findViewById(R.id.btnSoilMoisture);
        ImageButton btnHumidity = findViewById(R.id.btnHumidity);

        layout_weather.setOnClickListener(v -> {
            Intent intent = new Intent(Homepage.this, WeatherActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnTemperature.setOnClickListener(v -> {
            Toast.makeText(this, "Temperature clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Homepage.this, Temperature.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnSoilMoisture.setOnClickListener(v -> {
            Toast.makeText(this, "Soil Moisture clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Homepage.this, Soilmoisture.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        btnHumidity.setOnClickListener(v -> {
            Toast.makeText(this, "Humidity clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Homepage.this, ECSensor.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconHome.setOnClickListener(v ->
                Toast.makeText(Homepage.this, "You are on Home Page", Toast.LENGTH_SHORT).show()
        );

        iconLeaves.setOnClickListener(v -> {
            Intent intent = new Intent(Homepage.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconNoti.setOnClickListener(v -> {
            Intent intent = new Intent(Homepage.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconUser.setOnClickListener(v ->
                Toast.makeText(Homepage.this, "Profile feature coming soon!", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(notificationPollTask); // Start checking in background
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(notificationPollTask); // Avoid memory leaks
    }
}
