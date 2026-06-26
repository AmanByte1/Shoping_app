package com.fone.fusionfit;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEditModeratorActivity extends AppCompatActivity {

    EditText etFirst, etLast, etEmail, etPassword, etAddress, etContact, etDomain, etPhoto;
    RadioGroup rgGender;
    RadioButton rbMale, rbFemale, rbOther;
    Button btnSave, btnCancel;
    DatabaseHelper db;
    int editingId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_moderator);
        db = new DatabaseHelper(this);

        etFirst = findViewById(R.id.etFirst);
        etLast = findViewById(R.id.etLast);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etAddress = findViewById(R.id.etAddress);
        etContact = findViewById(R.id.etContact);
        etDomain = findViewById(R.id.etDomain);
        etPhoto = findViewById(R.id.etPhoto);
        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        rbOther = findViewById(R.id.rbOther);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        if (getIntent() != null && getIntent().hasExtra("id")) {
            editingId = getIntent().getIntExtra("id", -1);
            etFirst.setText(getIntent().getStringExtra("first"));
            etLast.setText(getIntent().getStringExtra("last"));
            etEmail.setText(getIntent().getStringExtra("email"));
            etDomain.setText(getIntent().getStringExtra("domain"));
            etContact.setText(getIntent().getStringExtra("contact"));
            etPhoto.setText(getIntent().getStringExtra("photo"));
            etPassword.setVisibility(View.GONE); // don't change password on edit in this simple screen
        }

        btnCancel.setOnClickListener(v -> { setResult(RESULT_CANCELED); finish(); });
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String first = etFirst.getText().toString().trim();
        String last = etLast.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String contact = etContact.getText().toString().trim();
        String domain = etDomain.getText().toString().trim();
        String photo = etPhoto.getText().toString().trim();
        String gender = getGender();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (TextUtils.isEmpty(first) || TextUtils.isEmpty(last) || TextUtils.isEmpty(email)) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok;
        if (editingId == -1) {
            long rowId = db.insertModeratorReturningId(first, last, email, password, gender, address, contact, domain, date, photo);
            ok = rowId != -1;
        } else {
            ok = db.updateModeratorProfile(editingId, first, last, gender, address, contact, domain, photo);
        }

        if (ok) {
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Save failed", Toast.LENGTH_SHORT).show();
        }
    }

    private String getGender() {
        int id = rgGender.getCheckedRadioButtonId();
        if (id == R.id.rbMale) return "Male";
        if (id == R.id.rbFemale) return "Female";
        if (id == R.id.rbOther) return "Other";
        return null;
    }
}
