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
    Button btnAddProductQuick;
    Button btnQuickProducts, btnQuickUsers, btnQuickModerators, btnQuickEmployees, btnQuickPayments, btnQuickCouriers, btnQuickAnnouncements;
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
        btnAddProductQuick = findViewById(R.id.btnAddProductQuick);
        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageModerators = findViewById(R.id.btnManageModerators);
        btnManageEmployees = findViewById(R.id.btnManageEmployees);
        btnManagePayments = findViewById(R.id.btnManagePayments);
        btnManageCouriers = findViewById(R.id.btnManageCouriers);
        btnManageAnnouncements = findViewById(R.id.btnManageAnnouncements);
        btnBack = findViewById(R.id.btnBack);
        btnQuickProducts = findViewById(R.id.btnQuickProducts);
        btnQuickUsers = findViewById(R.id.btnQuickUsers);
        btnQuickModerators = findViewById(R.id.btnQuickModerators);
        btnQuickEmployees = findViewById(R.id.btnQuickEmployees);
        btnQuickPayments = findViewById(R.id.btnQuickPayments);
        btnQuickCouriers = findViewById(R.id.btnQuickCouriers);
        btnQuickAnnouncements = findViewById(R.id.btnQuickAnnouncements);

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

        if (btnAddProductQuick != null) {
            btnAddProductQuick.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(AdminPanelActivity.this, ProductManagementActivity.class);
                    intent.putExtra("clear_form", true);
                    startActivity(intent);
                }
            });
        }

        btnManageUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, UsersManagementActivity.class);
                startActivity(i);
            }
        });

        btnManageModerators.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, ModeratorManagementActivity.class);
                startActivity(i);
            }
        });

        btnManageEmployees.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, EmployeesManagementActivity.class);
                startActivity(i);
            }
        });

        btnManagePayments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, PaymentsManagementActivity.class);
                startActivity(i);
            }
        });

        btnManageCouriers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, CouriersManagementActivity.class);
                startActivity(i);
            }
        });

        btnManageAnnouncements.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminPanelActivity.this, AnnouncementsManagementActivity.class);
                startActivity(i);
            }
        });

        if (btnQuickProducts != null) {
            btnQuickProducts.setOnClickListener(v -> startActivity(new Intent(this, ProductManagementActivity.class)));
        }
        if (btnQuickUsers != null) {
            btnQuickUsers.setOnClickListener(v -> startActivity(new Intent(this, UsersManagementActivity.class)));
        }
        if (btnQuickModerators != null) {
            btnQuickModerators.setOnClickListener(v -> startActivity(new Intent(this, ModeratorManagementActivity.class)));
        }
        if (btnQuickEmployees != null) {
            btnQuickEmployees.setOnClickListener(v -> startActivity(new Intent(this, EmployeesManagementActivity.class)));
        }
        if (btnQuickPayments != null) {
            btnQuickPayments.setOnClickListener(v -> startActivity(new Intent(this, PaymentsManagementActivity.class)));
        }
        if (btnQuickCouriers != null) {
            btnQuickCouriers.setOnClickListener(v -> startActivity(new Intent(this, CouriersManagementActivity.class)));
        }
        if (btnQuickAnnouncements != null) {
            btnQuickAnnouncements.setOnClickListener(v -> startActivity(new Intent(this, AnnouncementsManagementActivity.class)));
        }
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
