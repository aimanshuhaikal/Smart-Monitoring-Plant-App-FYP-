package com.example.greenplus;

public class Notification {
    private String message;
    private int iconResId;

    public Notification(String message, int iconResId) {
        this.message = message;
        this.iconResId = iconResId;
    }

    public String getMessage() {
        return message;
    }

    public int getIconResId() {
        return iconResId;
    }
}
