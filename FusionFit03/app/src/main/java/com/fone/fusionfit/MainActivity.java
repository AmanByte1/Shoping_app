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

    EditText etEmail, etPassword;
    TextView tvSignUp;
    Button btnLogin;
    DatabaseHelper dbHelper;
    android.content.SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Your login XML

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvSignUp = findViewById(R.id.tvSignUp);   // "Sign Up Now" TextView
        btnLogin = findViewById(R.id.btnLogin);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("fusionfit_prefs", MODE_PRIVATE);

        // If no admin exists, force admin setup
        try {
            if (!dbHelper.hasAnyAdmin()) {
                Intent setup = new Intent(MainActivity.this, AdminSetupActivity.class);
                startActivity(setup);
                finish();
                return;
            }
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error checking admin", e);
        }

        // Auto login if session exists
        String savedType = prefs.getString("user_type", null);
        String savedEmail = prefs.getString("email", null);
        if (savedType != null && savedEmail != null) {
            Intent next = new Intent(MainActivity.this, HomeActivity.class);
            next.putExtra("user_type", savedType);
            next.putExtra("email", savedEmail);
            startActivity(next);
            finish();
            return;
        }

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

    // Login method
    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Field validation
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try to login as different user types
        String userType = authenticateUser(email, password);
        
        if (userType != null) {
            Intent next = new Intent(MainActivity.this, HomeActivity.class);
            next.putExtra("user_type", userType);
            next.putExtra("email", email);
            // persist session
            prefs.edit().putString("user_type", userType).putString("email", email).apply();
            startActivity(next);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
        }
    }

    private String authenticateUser(String email, String password) {
        // Try Admin login
        Cursor adminCursor = dbHelper.getAdmin(email, password);
        if (adminCursor != null && adminCursor.moveToFirst()) {
            adminCursor.close();
            return "admin";
        }
        if (adminCursor != null) adminCursor.close();

        // Try Moderator login
        Cursor moderatorCursor = dbHelper.getModerator(email, password);
        if (moderatorCursor != null && moderatorCursor.moveToFirst()) {
            moderatorCursor.close();
            return "moderator";
        }
        if (moderatorCursor != null) moderatorCursor.close();

        // Try Customer login
        Cursor userCursor = dbHelper.getUser(email, password);
        if (userCursor != null && userCursor.moveToFirst()) {
            userCursor.close();
            return "customer";
        }
        if (userCursor != null) userCursor.close();

        return null;
    }

    // No role-based routing: everyone goes to HomeActivity
}
