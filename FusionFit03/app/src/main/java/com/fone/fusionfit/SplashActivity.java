package com.fone.fusionfit;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        try {
            SharedPreferences prefs = getSharedPreferences("fusionfit_prefs", MODE_PRIVATE);
            String type = prefs.getString("user_type", null);
            String email = prefs.getString("email", null);

            Intent next;
            if (type != null && email != null) {
                next = new Intent(this, HomeActivity.class);
                next.putExtra("user_type", type);
                next.putExtra("email", email);
            } else {
                next = new Intent(this, MainActivity.class);
            }
            startActivity(next);
            finish();
        } catch (Exception e) {
            Log.e("SplashActivity", "Routing error", e);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }
}
