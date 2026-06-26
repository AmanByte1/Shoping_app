package com.fone.fusionfit;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    EditText etFirst, etLast, etGender, etAddress, etContact, etPhoto;
    ImageView iv;
    Button btnSave, btnBack;
    DatabaseHelper db;
    int userId = -1;
    String type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        db = new DatabaseHelper(this);

        etFirst = findViewById(R.id.etFirst);
        etLast = findViewById(R.id.etLast);
        etGender = findViewById(R.id.etGender);
        etAddress = findViewById(R.id.etAddress);
        etContact = findViewById(R.id.etContact);
        etPhoto = findViewById(R.id.etPhoto);
        iv = findViewById(R.id.ivPhoto);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        type = getIntent().getStringExtra("user_type");
        String email = getIntent().getStringExtra("email");
        if ("moderator".equalsIgnoreCase(type)) {
            userId = db.getModeratorIdByEmail(email);
        } else {
            userId = db.getUserIdByEmail(email);
        }

        loadProfile();

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> save());
    }

    private void loadProfile() {
        Cursor c;
        if ("moderator".equalsIgnoreCase(type)) {
            c = db.getAllModerators();
        } else {
            c = db.getAllUsers();
        }
        if (c != null) {
            while (c.moveToNext()) {
                if (c.getInt(c.getColumnIndexOrThrow("id")) == userId) {
                    etFirst.setText(c.getString(c.getColumnIndexOrThrow("first_name")));
                    etLast.setText(c.getString(c.getColumnIndexOrThrow("last_name")));
                    String g = c.getString(c.getColumnIndexOrThrow("gender"));
                    etGender.setText(g);
                    etAddress.setText(c.getString(c.getColumnIndexOrThrow("address")));
                    etContact.setText(c.getString(c.getColumnIndexOrThrow("contact_no")));
                    String photo = null;
                    try { photo = c.getString(c.getColumnIndexOrThrow("profile_photo_uri")); } catch (Exception ignore) {}
                    etPhoto.setText(photo);
                    if (!TextUtils.isEmpty(photo)) {
                        try { iv.setImageURI(Uri.parse(photo)); } catch (Exception ignore) {}
                    }
                    break;
                }
            }
            c.close();
        }
    }

    private void save() {
        String first = etFirst.getText().toString().trim();
        String last = etLast.getText().toString().trim();
        String gender = etGender.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String photo = etPhoto.getText().toString().trim();

        boolean ok;
        if ("moderator".equalsIgnoreCase(type)) {
            ok = db.updateModeratorProfile(userId, first, last, gender, address, contact, null, photo);
        } else {
            ok = db.updateUserProfile(userId, first, last, gender, address, contact, photo);
        }
        if (ok) {
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }
}
