package com.fone.fusionfit;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    EditText etFirstName, etLastName, etEmail, etPassword, etRetypePassword, etAddress, etContactNo, etDomain;
    RadioGroup rgUserType, rgGender;
    RadioButton rbCustomer, rbModerator, rbMale, rbFemale, rbOther;
    TextView tvRegistrationDate, tvLoginLink;
    Button btnSignUp;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize views
        initializeViews();
        setupListeners();
        setCurrentDate();
    }

    private void initializeViews() {
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etRetypePassword = findViewById(R.id.etRetypePassword);
        etAddress = findViewById(R.id.etAddress);
        etContactNo = findViewById(R.id.etContactNo);
        etDomain = findViewById(R.id.etDomain);
        
        rgUserType = findViewById(R.id.rgUserType);
        rgGender = findViewById(R.id.rgGender);
        
        rbCustomer = findViewById(R.id.rbCustomer);
        rbModerator = findViewById(R.id.rbModerator);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        rbOther = findViewById(R.id.rbOther);
        
        tvRegistrationDate = findViewById(R.id.tvRegistrationDate);
        tvLoginLink = findViewById(R.id.tvLoginLink);
        btnSignUp = findViewById(R.id.btnSignUp);

        dbHelper = new DatabaseHelper(this);
    }

    private void setupListeners() {
        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                finish();
            }
        });

        // Show/hide domain field based on user type
        rgUserType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbModerator) {
                    etDomain.setVisibility(View.VISIBLE);
                } else {
                    etDomain.setVisibility(View.GONE);
                }
            }
        });
    }

    private void setCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());
        tvRegistrationDate.setText(currentDate);
    }

    private void registerUser() {
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String retypePassword = etRetypePassword.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String contactNo = etContactNo.getText().toString().trim();
        String domain = etDomain.getText().toString().trim();
        String registrationDate = tvRegistrationDate.getText().toString();

        // Validation
        if (!validateInputs(firstName, lastName, email, password, retypePassword, address, contactNo)) {
            return;
        }

        // Get selected gender
        String gender = getSelectedGender();
        if (gender == null) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if email already exists
        if (dbHelper.isEmailExists(email, "users") || 
            dbHelper.isEmailExists(email, "admins") || 
            dbHelper.isEmailExists(email, "moderators")) {
            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        // Register based on user type
        boolean isModerator = rbModerator.isChecked();
        boolean success = false;

        if (isModerator) {
            if (TextUtils.isEmpty(domain)) {
                Toast.makeText(this, "Please enter domain for moderator", Toast.LENGTH_SHORT).show();
                return;
            }
            success = registerModerator(firstName, lastName, email, password, gender, address, contactNo, domain, registrationDate);
        } else {
            success = registerCustomer(firstName, lastName, email, password, gender, address, contactNo, registrationDate);
        }

        if (success) {
            Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Registration failed, try again", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs(String firstName, String lastName, String email, String password, 
                                 String retypePassword, String address, String contactNo) {
        // Check required fields
        if (TextUtils.isEmpty(firstName)) {
            etFirstName.setError("First name is required");
            return false;
        }
        if (TextUtils.isEmpty(lastName)) {
            etLastName.setError("Last name is required");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return false;
        }
        if (TextUtils.isEmpty(retypePassword)) {
            etRetypePassword.setError("Please confirm password");
            return false;
        }
        if (TextUtils.isEmpty(address)) {
            etAddress.setError("Address is required");
            return false;
        }
        if (TextUtils.isEmpty(contactNo)) {
            etContactNo.setError("Contact number is required");
            return false;
        }

        // Validate email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email format");
            return false;
        }

        // Check password match
        if (!password.equals(retypePassword)) {
            etRetypePassword.setError("Passwords do not match");
            return false;
        }

        // Validate password strength (min 8, upper, lower, digit)
        if (!isStrongPassword(password)) {
            etPassword.setError("Min 8 chars with upper, lower, digit");
            return false;
        }

        // Validate contact number (digits only, length 10–15)
        if (!isValidPhone(contactNo)) {
            etContactNo.setError("Phone must be 10–15 digits");
            return false;
        }

        return true;
    }

    private boolean isStrongPassword(String p) {
        if (p == null || p.length() < 8) return false;
        boolean up = false, lo = false, di = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) up = true;
            else if (Character.isLowerCase(c)) lo = true;
            else if (Character.isDigit(c)) di = true;
        }
        return up && lo && di;
    }

    private boolean isValidPhone(String phone) {
        if (TextUtils.isEmpty(phone)) return false;
        for (char c : phone.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return phone.length() >= 10 && phone.length() <= 15;
    }

    private String getSelectedGender() {
        int selectedId = rgGender.getCheckedRadioButtonId();
        if (selectedId == R.id.rbMale) {
            return "Male";
        } else if (selectedId == R.id.rbFemale) {
            return "Female";
        } else if (selectedId == R.id.rbOther) {
            return "Other";
        }
        return null;
    }

    private boolean registerCustomer(String firstName, String lastName, String email, String password, 
                                   String gender, String address, String contactNo, String registrationDate) {
        return dbHelper.insertUser(firstName, lastName, email, password, gender, address, contactNo, registrationDate);
    }

    private boolean registerModerator(String firstName, String lastName, String email, String password, 
                                    String gender, String address, String contactNo, String domain, String registrationDate) {
        // Insert into moderators table
        return insertModerator(firstName, lastName, email, password, gender, address, contactNo, domain, registrationDate);
    }

    private boolean insertModerator(String firstName, String lastName, String email, String password, 
                                  String gender, String address, String contactNo, String domain, String registrationDate) {
        return dbHelper.insertModerator(firstName, lastName, email, password, gender, address, contactNo, domain, registrationDate);
    }
}
