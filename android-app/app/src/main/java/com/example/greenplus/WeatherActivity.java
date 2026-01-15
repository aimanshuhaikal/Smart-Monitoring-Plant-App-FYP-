package com.example.greenplus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.squareup.picasso.Picasso;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WeatherActivity extends AppCompatActivity {

    private TextView tvDate, tvWeatherMain, tvTemperature, tvHighLow, tvRain, tvWind, tvHumidity;
    private ImageView imgWeatherIcon,iconHome, iconLeaves, iconNoti, iconUser;;
    private RecyclerView rvHourly;
    private HourlyAdapter adapter;
    TextView textGreeting;

    private List<HourlyWeather> hourlyList = new ArrayList<>();

    private final String API_KEY = "63a11e87a42eb8655dcb5d63dd601834"; // 🔑 Replace with your OpenWeatherMap key
    private final String CITY = "Kuala Lumpur"; // 🌎 You can make this dynamic later

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        tvDate = findViewById(R.id.tvDate);
        tvWeatherMain = findViewById(R.id.tvWeatherMain);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHighLow = findViewById(R.id.tvHighLow);
        tvRain = findViewById(R.id.tvRain);
        tvWind = findViewById(R.id.tvWind);
        tvHumidity = findViewById(R.id.tvHumidity);
        imgWeatherIcon = findViewById(R.id.imgWeatherIcon);
        rvHourly = findViewById(R.id.rvHourly);
        iconHome      = findViewById(R.id.iconHome);
        iconLeaves    = findViewById(R.id.iconLeaves);
        iconNoti      = findViewById(R.id.iconNoti);
        iconUser      = findViewById(R.id.iconUser);


        String username = getIntent().getStringExtra("USERNAME");

        textGreeting = findViewById(R.id.rxfroys41kt);

        if (username != null && !username.isEmpty()) {
            textGreeting.setText("Hi, " + username);
        } else {
            textGreeting.setText("Hi, User");
        }

        rvHourly.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapter = new HourlyAdapter(hourlyList);
        rvHourly.setAdapter(adapter);

        iconHome.setOnClickListener(v ->{
            Intent intent = new Intent(WeatherActivity.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });

        iconLeaves.setOnClickListener(v -> {
            Intent intent = new Intent(WeatherActivity.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
        });

        iconNoti.setOnClickListener(v ->{
            Intent intent = new Intent(WeatherActivity.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });

        iconUser.setOnClickListener(v ->
                Toast.makeText(WeatherActivity.this, "Profile feature coming soon!", Toast.LENGTH_SHORT).show()
        );

        fetchWeatherData();
    }

    private void fetchWeatherData() {
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + CITY + "&appid=" + API_KEY + "&units=metric";

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                JSONArray list = response.getJSONArray("list");
                JSONObject first = list.getJSONObject(0);
                JSONObject main = first.getJSONObject("main");
                JSONObject weather = first.getJSONArray("weather").getJSONObject(0);
                JSONObject wind = first.getJSONObject("wind");

                String temp = main.getString("temp") + "°C";
                String humidity = main.getString("humidity") + "%";
                String windSpeed = wind.getString("speed") + " km/h";
                String condition = weather.getString("description");
                String iconCode = weather.getString("icon");
                String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";

                tvWeatherMain.setText(capitalize(condition));
                tvTemperature.setText(temp);
                tvHumidity.setText(humidity);
                tvWind.setText(windSpeed);
                tvRain.setText(weather.getString("main"));
                Picasso.get().load(iconUrl).into(imgWeatherIcon);

                // Show date
                tvDate.setText(new SimpleDateFormat("EEE, d MMMM", Locale.getDefault()).format(new Date()));

                // Hourly forecast
                hourlyList.clear();
                for (int i = 0; i < 6; i++) {
                    JSONObject obj = list.getJSONObject(i);
                    JSONObject mainObj = obj.getJSONObject("main");
                    JSONObject weatherObj = obj.getJSONArray("weather").getJSONObject(0);

                    double tempHour = mainObj.getDouble("temp");
                    String time = obj.getString("dt_txt").split(" ")[1].substring(0, 5);
                    String icon = weatherObj.getString("icon");

                    hourlyList.add(new HourlyWeather(time, (int) tempHour + "°C", icon));
                }
                adapter.notifyDataSetChanged();

            } catch (Exception e) {
                e.printStackTrace();
            }

        }, Throwable::printStackTrace);

        queue.add(request);
    }

    private String capitalize(String input) {
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }
}
