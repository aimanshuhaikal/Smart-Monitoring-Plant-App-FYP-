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

public class Temperature extends AppCompatActivity {

    // === CHANGE THIS to your Blynk Device Token ===
    private static final String BLYNK_DEVICE_TOKEN = "GTsxChKDhFv6Wy0V2pHN-GnoAeKWed5T";

    // Virtual pins you used on ESP8266
    private static final String VPIN_TEMP = "V0";
    private GraphView graphViewTemp;
    private LineGraphSeries<DataPoint> tempSeries;
    private double xLast = 0; // time index for graph

    Button btnReturn;
    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    TextView textGreeting;

    // New views
    TextView tvTempVal, tvHumVal;
    private String fmt(String v, String unit) {
        v = v.trim().replaceAll("[\\[\\]\"]", "");
        if (v.isEmpty() || v.equals("-999")) return "--";
        return v + " " + unit;
    }

    private BlynkClient blynk;
    private final Handler handler = new Handler();
    private final Runnable pollTask = new Runnable() {
        @Override public void run() {
            blynk.get(VPIN_TEMP, v -> {
                String cleaned = v.trim().replaceAll("[\\[\\]]", "");
                tvTempVal.setText("Temp: " + cleaned + "°C");
                try {
                    double y = Double.parseDouble(cleaned);
                    tempSeries.appendData(new DataPoint(xLast++, y), true, 50);
                    xLast += 0.1;// limit 50 points
                } catch (NumberFormatException e) {
                    // handle bad data gracefully
                }
            }, err -> {});
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);

        graphViewTemp = findViewById(R.id.graphViewTemp);
        tempSeries = new LineGraphSeries<>();
        graphViewTemp.addSeries(tempSeries);

        // Configure the axis range for a better UX (optional)
        graphViewTemp.getViewport().setXAxisBoundsManual(true);
        graphViewTemp.getViewport().setMinX(0);
        graphViewTemp.getViewport().setMaxX(50); // Show 50 latest readings
        graphViewTemp.getViewport().setYAxisBoundsManual(true);
        graphViewTemp.getViewport().setMinY(0);
        graphViewTemp.getViewport().setMaxY(50); // Adjust for expected temperature range
        graphViewTemp.getViewport().setScalable(true);
        graphViewTemp.getViewport().setScrollable(true);
        btnReturn = findViewById(R.id.btnReturn);
        iconHome  = findViewById(R.id.iconHome);
        iconLeaves = findViewById(R.id.iconLeaves);
        iconNoti  = findViewById(R.id.iconNoti);
        iconUser  = findViewById(R.id.iconUser);
        tvTempVal = findViewById(R.id.tvTempVal);

        String username = getIntent().getStringExtra("USERNAME");
        textGreeting = findViewById(R.id.rxfroys41kt);
        if (username != null && !username.isEmpty()) {
            textGreeting.setText("Hi, " + username);
        } else {
            textGreeting.setText("Hi, User");
        }

        btnReturn.setOnClickListener(v -> finish());

        iconHome.setOnClickListener(v -> {
            Intent intent = new Intent(Temperature.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconLeaves.setOnClickListener(v -> {
            Intent intent = new Intent(Temperature.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconNoti.setOnClickListener(v -> {
            Intent intent = new Intent(Temperature.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });
        iconUser.setOnClickListener(v ->
                Toast.makeText(this, "User clicked", Toast.LENGTH_SHORT).show());

        blynk = new BlynkClient(this, BLYNK_DEVICE_TOKEN);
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
