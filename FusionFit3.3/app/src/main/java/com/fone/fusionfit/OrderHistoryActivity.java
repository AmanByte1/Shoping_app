package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class OrderHistoryActivity extends AppCompatActivity {

    ListView listViewOrders;
    TextView tvOrderCount, tvEmptyOrders;
    Button btnBack, btnRefresh;
    
    DatabaseHelper dbHelper;
    ArrayList<String> orderList;
    ArrayAdapter<String> adapter;
    String userEmail;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        userEmail = getIntent().getStringExtra("user_email");
        initializeViews();
        setupListeners();
        loadUserData();
        loadOrders();
    }

    private void initializeViews() {
        listViewOrders = findViewById(R.id.listViewOrders);
        tvOrderCount = findViewById(R.id.tvOrderCount);
        tvEmptyOrders = findViewById(R.id.tvEmptyOrders);
        btnBack = findViewById(R.id.btnBack);
        btnRefresh = findViewById(R.id.btnRefresh);

        dbHelper = new DatabaseHelper(this);
        orderList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderList);
        listViewOrders.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadOrders();
            }
        });

        listViewOrders.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                viewOrderDetails(position);
            }
        });
    }

    private void loadUserData() {
        // Get user ID from email - this would need to be implemented properly
        userId = 1; // For demo purposes
    }

    private void loadOrders() {
        // For demo purposes, showing sample orders
        orderList.clear();
        orderList.add("Order #FF20241201001 - $187.96 - Confirmed - Dec 1, 2024");
        orderList.add("Order #FF20241130002 - $89.99 - Delivered - Nov 30, 2024");
        orderList.add("Order #FF20241128003 - $156.50 - Shipped - Nov 28, 2024");
        
        adapter.notifyDataSetChanged();
        tvOrderCount.setText("Total Orders: " + orderList.size());
        
        if (orderList.isEmpty()) {
            tvEmptyOrders.setVisibility(View.VISIBLE);
            listViewOrders.setVisibility(View.GONE);
        } else {
            tvEmptyOrders.setVisibility(View.GONE);
            listViewOrders.setVisibility(View.VISIBLE);
        }
    }

    private void viewOrderDetails(int position) {
        // This would open detailed order view
        Toast.makeText(this, "Order details - Coming soon!", Toast.LENGTH_SHORT).show();
    }
}
