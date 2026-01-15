package com.example.greenplus;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    RecyclerView rvNotifications;
    NotificationAdapter notificationAdapter;
    List<Notification> notificationList;
    Button btnClearNotifications, btnReturn;

    ImageView iconHome, iconLeaves, iconNoti, iconUser;
    TextView textGreeting;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        rvNotifications = findViewById(R.id.rvNotifications);
        btnClearNotifications = findViewById(R.id.btnClearNotifications);

        // Initialize notification list
        notificationList = NotificationStore.notifications;
       /* notificationList.add(new Notification("Temperature is 30°C", R.drawable.temperature_logo));
        notificationList.add(new Notification("Soil moisture is 40%", R.drawable.moisture_logo));
        notificationList.add(new Notification("Humidity level is 2%", R.drawable.humidity_logo));
        notificationList.add(new Notification("Cloudy weather ahead", R.drawable.cloud_logo));*/

        btnReturn = findViewById(R.id.btnReturn);
        iconHome  = findViewById(R.id.iconHome);
        iconLeaves = findViewById(R.id.iconLeaves);
        iconNoti  = findViewById(R.id.iconNoti);
        iconUser  = findViewById(R.id.iconUser);

        // Setup RecyclerView
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        notificationAdapter = new NotificationAdapter(notificationList);
        rvNotifications.setAdapter(notificationAdapter);

        // Clear all notifications
        btnClearNotifications.setOnClickListener(v -> {
            if (!notificationList.isEmpty()) {
                notificationList.clear();
                notificationAdapter.notifyDataSetChanged();
                Toast.makeText(this, "All notifications cleared 🌿", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No notifications to clear!", Toast.LENGTH_SHORT).show();
            }
        });

        btnReturn.setOnClickListener(v -> finish());

        String username = getIntent().getStringExtra("USERNAME");
        textGreeting = findViewById(R.id.rxfroys41kt);

        if (username != null && !username.isEmpty()) {
            textGreeting.setText("Hi, " + username);
        } else {
            textGreeting.setText("Hi, User");
        }
        iconHome.setOnClickListener(v ->{
            Intent intent = new Intent(NotificationActivity.this, Homepage.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconLeaves.setOnClickListener(v ->{
            Intent intent = new Intent(NotificationActivity.this, Watering.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconNoti.setOnClickListener(v ->{
            Intent intent = new Intent(NotificationActivity.this, NotificationActivity.class);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
        iconUser.setOnClickListener(v ->
                Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show());


    }
    @Override
    protected void onResume() {
        super.onResume();
        notificationAdapter.notifyDataSetChanged(); // Refresh list on return
    }


}
