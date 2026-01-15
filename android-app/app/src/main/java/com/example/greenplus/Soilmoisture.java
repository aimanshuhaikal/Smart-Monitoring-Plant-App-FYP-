package com.example.greenplus;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;




public class Soilmoisture extends AppCompatActivity {

    // === CHANGE THIS to your Blynk Device Token ===
    private static final String BLYNK_DEVICE_TOKEN = "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T";
    private static final String VPIN_SOIL = "V2";

    Button btnReturn;
    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    TextView textGreeting;
    private GraphView graphView;
    private LineGraphSeries<DataPoint> series;
    private Handler handler = new Handler();
    private double xLast = 0; // time index


    // New
    TextView tvSoilVal;
    private BlynkClient blynk;
    private boolean notifiedLowSoil = false;

    private String fmt(String v, String unit) {
        v = v.trim().replaceAll("[\\[\\]\"]", "");
        if (v.isEmpty() || v.equals("-999")) return "--";
        return v + " " + unit;
    }
    private final Runnable pollTask = new Runnable() {
        @Override
        public void run() {
            blynk.get("V2", v -> {
                String cleaned = v.trim().replaceAll("[\\[\\]\"]", "");
                tvSoilVal.setText("Soil: " + cleaned + "%");
                try {
                    double y = Double.parseDouble(cleaned);
                    series.appendData(new DataPoint(xLast++, y), true, 50);

                    // Notification trigger
                    if (y < 21 && !notifiedLowSoil) {
                        notifiedLowSoil = true;
                        NotificationStore.notifications.add(
                                new Notification("Soil moisture is below 21%! (" + (int) y + "%)", R.drawable.moisture_logo)
                        );
                    } else if (y >= 21) {
                        notifiedLowSoil = false;
                    }
                } catch (NumberFormatException e) {
                    // handle or ignore bad data
                }
            }, err -> {});
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_soilmoisture);

        btnReturn = findViewById(R.id.btnReturn);
        iconHome  = findViewById(R.id.iconHome);
        iconLeaves = findViewById(R.id.iconLeaves);
        iconNoti  = findViewById(R.id.iconNoti);
        iconUser  = findViewById(R.id.iconUser);
        tvSoilVal = findViewById(R.id.tvSoilVal);

        String username = getIntent().getStringExtra("USERNAME");
        textGreeting = findViewById(R.id.rxfroys41kt);
        textGreeting.setText((username != null && !username.isEmpty()) ? "Hi, " + username : "Hi, User");

        btnReturn.setOnClickListener(v -> finish());

        iconHome.setOnClickListener(v -> {
            Intent intent = new Intent(Soilmoisture.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconLeaves.setOnClickListener(v -> {
            Intent intent = new Intent(Soilmoisture.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconNoti.setOnClickListener(v -> {
            Intent intent = new Intent(Soilmoisture.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconUser.setOnClickListener(v ->
                Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show());

        blynk = new BlynkClient(this, BLYNK_DEVICE_TOKEN);

        graphView = findViewById(R.id.graphView);
        series = new LineGraphSeries<>();
        graphView.addSeries(series);

        // Optional viewport config for scrolling/zooming
        graphView.getViewport().setXAxisBoundsManual(true);
        graphView.getViewport().setMinX(0);
        graphView.getViewport().setMaxX(50); // Show last 50 points
        graphView.getViewport().setYAxisBoundsManual(true);
        graphView.getViewport().setMinY(0);
        graphView.getViewport().setMaxY(100); // For 0-100% soil
        graphView.getViewport().setScalable(true);
        graphView.getViewport().setScrollable(true);

        // Start real-time update loop




    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(pollTask);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(pollTask);
    }

}
