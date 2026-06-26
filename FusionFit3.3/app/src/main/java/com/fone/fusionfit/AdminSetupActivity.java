package com.fone.fusionfit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminSetupActivity extends AppCompatActivity {

    EditText etFirstName, etLastName, etEmail, etPassword, etRetypePassword;
    Button btnCreateAdmin;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_setup);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etRetypePassword = findViewById(R.id.etRetypePassword);
        btnCreateAdmin = findViewById(R.id.btnCreateAdmin);

        dbHelper = new DatabaseHelper(this);

        btnCreateAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createAdmin();
            }
        });
    }

    private void createAdmin() {
        String first = etFirstName.getText().toString().trim();
        String last = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pwd = etPassword.getText().toString();
        String repwd = etRetypePassword.getText().toString();

        if (TextUtils.isEmpty(first)) { etFirstName.setError("Required"); return; }
        if (TextUtils.isEmpty(last)) { etLastName.setError("Required"); return; }
        if (TextUtils.isEmpty(email)) { etEmail.setError("Required"); return; }
        if (TextUtils.isEmpty(pwd)) { etPassword.setError("Required"); return; }
        if (!pwd.equals(repwd)) { etRetypePassword.setError("Passwords do not match"); return; }
        if (!isStrongPassword(pwd)) { etPassword.setError("Min 8 chars with upper, lower, digit"); return; }

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        boolean ok = dbHelper.insertAdmin(first, last, email, pwd, "", "", "", today);
        if (ok) {
            Toast.makeText(this, "Admin account created", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Failed to create admin", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isStrongPassword(String p) {
        if (p.length() < 8) return false;
        boolean up=false, lo=false, di=false;
        for (char c: p.toCharArray()) {
            if (Character.isUpperCase(c)) up=true;
            else if (Character.isLowerCase(c)) lo=true;
            else if (Character.isDigit(c)) di=true;
        }
        return up && lo && di;
    }
}
