package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminPanelActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnManageProducts, btnManageUsers, btnManageModerators, btnManageEmployees;
    Button btnManagePayments, btnManageCouriers, btnManageAnnouncements, btnBack;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_panel);

        initializeViews();
        setupListeners();
        displayStats();
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageModerators = findViewById(R.id.btnManageModerators);
        btnManageEmployees = findViewById(R.id.btnManageEmployees);
        btnManagePayments = findViewById(R.id.btnManagePayments);
        btnManageCouriers = findViewById(R.id.btnManageCouriers);
        btnManageAnnouncements = findViewById(R.id.btnManageAnnouncements);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnManageProducts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminPanelActivity.this, ProductManagementActivity.class);
                startActivity(intent);
            }
        });

        btnManageUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "User Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnManageModerators.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "Moderator Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnManageEmployees.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "Employee Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnManagePayments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "Payment Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnManageCouriers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "Courier Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });

        btnManageAnnouncements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(AdminPanelActivity.this, "Announcement Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayStats() {
        // Display basic statistics
        Cursor userCursor = dbHelper.getAllUsers();
        Cursor productCursor = dbHelper.getAllProducts();
        Cursor moderatorCursor = dbHelper.getAllModerators();
        Cursor employeeCursor = dbHelper.getAllEmployees();

        int userCount = userCursor != null ? userCursor.getCount() : 0;
        int productCount = productCursor != null ? productCursor.getCount() : 0;
        int moderatorCount = moderatorCursor != null ? moderatorCursor.getCount() : 0;
        int employeeCount = employeeCursor != null ? employeeCursor.getCount() : 0;

        if (userCursor != null) userCursor.close();
        if (productCursor != null) productCursor.close();
        if (moderatorCursor != null) moderatorCursor.close();
        if (employeeCursor != null) employeeCursor.close();

        tvWelcome.setText("Admin Dashboard\n\n" +
                "Total Users: " + userCount + "\n" +
                "Total Products: " + productCount + "\n" +
                "Total Moderators: " + moderatorCount + "\n" +
                "Total Employees: " + employeeCount);
    }
}
