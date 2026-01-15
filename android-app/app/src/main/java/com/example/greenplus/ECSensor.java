package com.example.greenplus;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;


public class ECSensor extends AppCompatActivity {

    Button btnReturn;
    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    private static final String BLYNK_DEVICE_TOKEN = "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T";
    TextView textGreeting;
    TextView tvHumVal;
    private static final String VPIN_HUM  = "V1";
    private GraphView graphView;
    private LineGraphSeries<DataPoint> series;
    private Handler handler = new Handler();
    private double xLast = 0; // time index

    private BlynkClient blynk;
    private final Runnable pollTask = new Runnable() {
        @Override public void run() {
            blynk.get(VPIN_HUM, v -> {
                String cleaned = v.trim().replaceAll("[\\[\\]]", "");
                tvHumVal.setText("Humidity: " + cleaned + "%");
                try {
                    double y = Double.parseDouble(cleaned);
                    series.appendData(new DataPoint(xLast++, y), true, 50);
                    xLast += 0.1;// limit 50 points
                } catch (NumberFormatException e) {
                    // handle bad data gracefully
                }
            }, err -> {});
            handler.postDelayed(this, 500);
        }
    };

    private String fmt(String v, String unit) {
        v = v.trim().replaceAll("[\\[\\]\"]", "");
        if (v.isEmpty() || v.equals("-999")) return "--";
        return v + " " + unit;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ecsensor);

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
        btnReturn = findViewById(R.id.btnReturn);
        iconHome  = findViewById(R.id.iconHome);
        iconLeaves = findViewById(R.id.iconLeaves);
        iconNoti  = findViewById(R.id.iconNoti);
        iconUser  = findViewById(R.id.iconUser);
        tvHumVal  = findViewById(R.id.tvHumVal);
        textGreeting = findViewById(R.id.rxfroys41kt);
        String username = getIntent().getStringExtra("USERNAME");

        if (username != null && !username.isEmpty()) {
            textGreeting.setText("Hi, " + username);
        } else {
            textGreeting.setText("Hi, User");
        }

        btnReturn.setOnClickListener(v -> finish());



        iconHome.setOnClickListener(v -> {
            Intent intent = new Intent(ECSensor.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconLeaves.setOnClickListener(v -> {
            Intent intent = new Intent(ECSensor.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconNoti.setOnClickListener(v ->{
            Toast.makeText(ECSensor.this, "Notifications available!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ECSensor.this, NotificationActivity.class);
            startActivity(intent);

        });
        iconUser.setOnClickListener(v ->
                Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show());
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
