package com.example.greenplus;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.DialogInterface;
import android.view.LayoutInflater;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import javax.security.auth.login.LoginException;

public class LoginActivity extends AppCompatActivity {

    EditText editUsername, editPassword;
    CheckBox checkRemember;
    Button btnLogin, btnSignup;
    DatabaseHelper db;
    TextView forgotPassword, textGreeting;;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        db = new DatabaseHelper(this);
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        checkRemember = findViewById(R.id.checkRemember);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);
        forgotPassword = findViewById(R.id.forgotPassword);
        textGreeting = findViewById(R.id.rxfroys41kt);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editUsername.getText().toString().trim();
                String password = editPassword.getText().toString().trim();

                if (db.checkUser(username, password)) {
                    Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, Homepage.class);
                    intent.putExtra("USERNAME", username);
                    startActivity(intent);// go to home
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // SIGN UP popup
        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Inflate a custom layout for the popup
                LayoutInflater inflater = getLayoutInflater();
                View signupView = inflater.inflate(R.layout.dialog_signup, null);

                EditText etNewUsername = signupView.findViewById(R.id.etNewUsername);
                EditText etNewPassword = signupView.findViewById(R.id.etNewPassword);

                // Build the popup dialog
                AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(LoginActivity.this);
                dialogBuilder.setView(signupView);
                dialogBuilder.setTitle("Create New Account");

                dialogBuilder.setPositiveButton("Sign Up", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String newUsername = etNewUsername.getText().toString().trim();
                        String newPassword = etNewPassword.getText().toString().trim();

                        if (newUsername.isEmpty() || newPassword.isEmpty()) {
                            Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (db.checkUsernameExists(newUsername)) {
                            Toast.makeText(LoginActivity.this, "Username already exists", Toast.LENGTH_SHORT).show();
                        } else {
                            boolean inserted = db.insertUser(newUsername, newPassword);
                            if (inserted) {
                                Toast.makeText(LoginActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(LoginActivity.this, "Error creating account", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                });

                dialogBuilder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

                // Show the popup
                AlertDialog dialog = dialogBuilder.create();
                dialog.show();

                // Customize dialog button colors
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.parseColor("#1F6638"));
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.parseColor("#B00020"));
            }
        });

        forgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Forgot Password clicked", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
