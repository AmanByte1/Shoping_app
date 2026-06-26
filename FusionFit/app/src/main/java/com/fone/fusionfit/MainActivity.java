package com.fone.fusionfit;


import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword, etCaptcha;
    TextView tvCaptcha, tvSignUp;
    Button btnLogin;
    DatabaseHelper dbHelper;
    String generatedCaptcha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Your login XML

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etCaptcha = findViewById(R.id.etCaptcha);
        tvCaptcha = findViewById(R.id.tvCaptcha); // TextView for showing captcha
        tvSignUp = findViewById(R.id.tvSignUp);   // "Sign Up Now" TextView
        btnLogin = findViewById(R.id.btnLogin);

        dbHelper = new DatabaseHelper(this);

        // Generate captcha on start
        generateCaptcha();

        // Login button click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // Sign Up click → open RegisterActivity
        tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    // Generate a simple random captcha
    private void generateCaptcha() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder captcha = new StringBuilder();
        Random rand = new Random();
        for (int i = 0; i < 5; i++) {
            captcha.append(chars.charAt(rand.nextInt(chars.length())));
        }
        generatedCaptcha = captcha.toString();
        tvCaptcha.setText(generatedCaptcha);
    }

    // Login method
    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String enteredCaptcha = etCaptcha.getText().toString().trim();

        // Captcha check
        if (!enteredCaptcha.equals(generatedCaptcha)) {
            Toast.makeText(this, "Captcha does not match!", Toast.LENGTH_SHORT).show();
            generateCaptcha(); // regenerate captcha
            return;
        }

        // Field validation
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try to login as different user types
        String userType = authenticateUser(email, password);
        
        if (userType != null) {
            Toast.makeText(this, "Login successful as " + userType, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            intent.putExtra("user_type", userType);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials. Please check email and password.", Toast.LENGTH_LONG).show();
        }
    }

    private String authenticateUser(String email, String password) {
        try {
            // For demo purposes, let's use simple hardcoded credentials
            if (email.equals("admin@fusionfit.com") && password.equals("admin123")) {
                return "admin";
            }
            if (email.equals("john@example.com") && password.equals("123456")) {
                return "customer";
            }
            if (email.equals("moderator@fusionfit.com") && password.equals("mod123")) {
                return "moderator";
            }

            // Try database authentication
            Cursor adminCursor = dbHelper.getAdmin(email, password);
            if (adminCursor != null && adminCursor.moveToFirst()) {
                adminCursor.close();
                return "admin";
            }
            if (adminCursor != null) adminCursor.close();

            Cursor moderatorCursor = dbHelper.getModerator(email, password);
            if (moderatorCursor != null && moderatorCursor.moveToFirst()) {
                moderatorCursor.close();
                return "moderator";
            }
            if (moderatorCursor != null) moderatorCursor.close();

            Cursor userCursor = dbHelper.getUser(email, password);
            if (userCursor != null && userCursor.moveToFirst()) {
                userCursor.close();
                return "customer";
            }
            if (userCursor != null) userCursor.close();

            return null;
        } catch (Exception e) {
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}
