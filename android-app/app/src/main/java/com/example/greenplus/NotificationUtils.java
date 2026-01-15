package com.example.greenplus;

import android.view.LayoutInflater;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.os.Handler;
import android.app.Activity;
import android.view.WindowManager;
import android.graphics.PixelFormat;

public class NotificationUtils {

    public static void showFloatingNotification(Activity activity, String message, int iconResId) {
        LayoutInflater inflater = activity.getLayoutInflater();
        final View floatView = inflater.inflate(R.layout.layout_floating_notification, null);

        TextView msgView = floatView.findViewById(R.id.notificationMessage);
        ImageView iconView = floatView.findViewById(R.id.notificationIcon);
        ImageView btnDismiss = floatView.findViewById(R.id.btnDismiss);
        msgView.setText(message);
        iconView.setImageResource(iconResId);

        // Dismiss button logic
        btnDismiss.setOnClickListener(v -> removeFromWindow(activity, floatView));

        // Add to Window
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_PANEL, // No SYSTEM_ALERT_WINDOW permission needed
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 100; // distance from top in px

        WindowManager wm = activity.getWindowManager();
        wm.addView(floatView, params);

        // Auto-dismiss after 3 seconds
        new Handler().postDelayed(() -> {
            removeFromWindow(activity, floatView);
        }, 3000);
    }

    private static void removeFromWindow(Activity activity, View view) {
        try {
            WindowManager wm = activity.getWindowManager();
            wm.removeView(view);
        } catch (Exception ignored) {}
    }
}
