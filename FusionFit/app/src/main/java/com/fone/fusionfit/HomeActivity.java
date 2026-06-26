package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome, tvUserType;
    EditText etSearch;
    Button btnLogout, btnProducts, btnOrders, btnProfile, btnAnnouncements, btnCart;
    Button btnAdminPanel, btnModeratorPanel, btnManageProducts, btnManageUsers;
    Button btnManageModerators, btnManageEmployees, btnManagePayments, btnManageCouriers;
    Button btnSearch, btnViewAll, btnCategoryMen, btnCategoryWomen, btnCategoryAccessories;
    LinearLayout layoutCustomer, layoutModerator, layoutAdmin;
    DatabaseHelper dbHelper;
    String userType, userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupUserInterface();
        setupListeners();
    }

    private void initializeViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserType = findViewById(R.id.tvUserType);
        etSearch = findViewById(R.id.etSearch);
        btnLogout = findViewById(R.id.btnLogout);
        btnProducts = findViewById(R.id.btnProducts);
        btnOrders = findViewById(R.id.btnOrders);
        btnProfile = findViewById(R.id.btnProfile);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnCart = findViewById(R.id.btnCart);
        btnSearch = findViewById(R.id.btnSearch);
        btnViewAll = findViewById(R.id.btnViewAll);
        btnCategoryMen = findViewById(R.id.btnCategoryMen);
        btnCategoryWomen = findViewById(R.id.btnCategoryWomen);
        btnCategoryAccessories = findViewById(R.id.btnCategoryAccessories);
        
        // Admin buttons
        btnAdminPanel = findViewById(R.id.btnAdminPanel);
        btnManageProducts = findViewById(R.id.btnManageProducts);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageModerators = findViewById(R.id.btnManageModerators);
        btnManageEmployees = findViewById(R.id.btnManageEmployees);
        btnManagePayments = findViewById(R.id.btnManagePayments);
        btnManageCouriers = findViewById(R.id.btnManageCouriers);
        
        // Moderator buttons
        btnModeratorPanel = findViewById(R.id.btnModeratorPanel);
        
        // Layouts
        layoutCustomer = findViewById(R.id.layoutCustomer);
        layoutModerator = findViewById(R.id.layoutModerator);
        layoutAdmin = findViewById(R.id.layoutAdmin);

        dbHelper = new DatabaseHelper(this);
        
        userType = getIntent().getStringExtra("user_type");
        userEmail = getIntent().getStringExtra("email");
    }

    private void setupUserInterface() {
        // Check if userType is null
        if (userType == null) {
            userType = "customer"; // Default to customer
        }
        
        // Set user type and welcome message
        tvUserType.setText("User Type: " + userType.toUpperCase());
        
        // Show appropriate layout based on user type
        switch (userType) {
            case "admin":
                if (layoutAdmin != null) {
                    layoutAdmin.setVisibility(View.VISIBLE);
                    layoutCustomer.setVisibility(View.GONE);
                    layoutModerator.setVisibility(View.GONE);
                }
                tvWelcome.setText("Welcome, Admin!");
                break;
            case "moderator":
                if (layoutModerator != null) {
                    layoutModerator.setVisibility(View.VISIBLE);
                    layoutAdmin.setVisibility(View.GONE);
                    layoutCustomer.setVisibility(View.GONE);
                }
                tvWelcome.setText("Welcome, Moderator!");
                break;
            case "customer":
            default:
                if (layoutCustomer != null) {
                    layoutCustomer.setVisibility(View.VISIBLE);
                    layoutAdmin.setVisibility(View.GONE);
                    layoutModerator.setVisibility(View.GONE);
                }
                tvWelcome.setText("Welcome, Customer!");
                break;
        }
    }

    private void setupListeners() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Show logout confirmation dialog
                    new android.app.AlertDialog.Builder(HomeActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes", new android.content.DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(android.content.DialogInterface dialog, int which) {
                                // Clear user session and return to login
                                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
                }
            });
        }

        // Customer buttons
        if (btnProducts != null) {
            btnProducts.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                    intent.putExtra("user_email", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnOrders != null) {
            btnOrders.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, OrderHistoryActivity.class);
                    intent.putExtra("user_email", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnCart != null) {
            btnCart.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ShoppingCartActivity.class);
                    intent.putExtra("user_email", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnSearch != null) {
            btnSearch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String searchTerm = etSearch.getText().toString().trim();
                    if (!searchTerm.isEmpty()) {
                        Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                        intent.putExtra("user_email", userEmail);
                        intent.putExtra("search_term", searchTerm);
                        startActivity(intent);
                    } else {
                        Toast.makeText(HomeActivity.this, "Please enter a search term", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (btnViewAll != null) {
            btnViewAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                    intent.putExtra("user_email", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnCategoryMen != null) {
            btnCategoryMen.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                    intent.putExtra("user_email", userEmail);
                    intent.putExtra("category", "Men's Fashion");
                    startActivity(intent);
                }
            });
        }

        if (btnCategoryWomen != null) {
            btnCategoryWomen.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                    intent.putExtra("user_email", userEmail);
                    intent.putExtra("category", "Women's Fashion");
                    startActivity(intent);
                }
            });
        }

        if (btnCategoryAccessories != null) {
            btnCategoryAccessories.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductCatalogActivity.class);
                    intent.putExtra("user_email", userEmail);
                    intent.putExtra("category", "Accessories");
                    startActivity(intent);
                }
            });
        }

        if (btnProfile != null) {
            btnProfile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to profile activity
                    Toast.makeText(HomeActivity.this, "Profile feature coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnAnnouncements != null) {
            btnAnnouncements.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to announcements activity
                    Toast.makeText(HomeActivity.this, "Announcements feature coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Admin buttons
        if (btnAdminPanel != null) {
            btnAdminPanel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, AdminPanelActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (btnManageProducts != null) {
            btnManageProducts.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ProductManagementActivity.class);
                    startActivity(intent);
                }
            });
        }

        if (btnManageUsers != null) {
            btnManageUsers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to user management
                    Toast.makeText(HomeActivity.this, "User Management coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnManageModerators != null) {
            btnManageModerators.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to moderator management
                    Toast.makeText(HomeActivity.this, "Moderator Management coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnManageEmployees != null) {
            btnManageEmployees.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to employee management
                    Toast.makeText(HomeActivity.this, "Employee Management coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnManagePayments != null) {
            btnManagePayments.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to payment management
                    Toast.makeText(HomeActivity.this, "Payment Management coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnManageCouriers != null) {
            btnManageCouriers.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // TODO: Navigate to courier management
                    Toast.makeText(HomeActivity.this, "Courier Management coming soon!", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Moderator buttons
        if (btnModeratorPanel != null) {
            btnModeratorPanel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, ModeratorPanelActivity.class);
                    intent.putExtra("user_email", userEmail);
                    startActivity(intent);
                }
            });
        }
    }
}
