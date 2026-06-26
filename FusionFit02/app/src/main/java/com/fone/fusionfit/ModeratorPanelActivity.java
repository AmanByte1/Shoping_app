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

public class ModeratorPanelActivity extends AppCompatActivity {

    ListView listViewProducts, listViewOrders;
    TextView tvProductCount, tvOrderCount, tvPendingApprovals;
    Button btnApproveProducts, btnTrackOrders, btnBack;
    
    DatabaseHelper dbHelper;
    ArrayList<String> productList, orderList;
    ArrayAdapter<String> productAdapter, orderAdapter;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moderator_panel);

        userEmail = getIntent().getStringExtra("user_email");
        initializeViews();
        setupListeners();
        loadData();
    }

    private void initializeViews() {
        listViewProducts = findViewById(R.id.listViewProducts);
        listViewOrders = findViewById(R.id.listViewOrders);
        tvProductCount = findViewById(R.id.tvProductCount);
        tvOrderCount = findViewById(R.id.tvOrderCount);
        tvPendingApprovals = findViewById(R.id.tvPendingApprovals);
        btnApproveProducts = findViewById(R.id.btnApproveProducts);
        btnTrackOrders = findViewById(R.id.btnTrackOrders);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);
        
        productList = new ArrayList<>();
        orderList = new ArrayList<>();
        
        productAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);
        orderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderList);
        
        listViewProducts.setAdapter(productAdapter);
        listViewOrders.setAdapter(orderAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnApproveProducts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadPendingProducts();
            }
        });

        btnTrackOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadOrders();
            }
        });

        listViewProducts.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                approveProduct(position);
            }
        });

        listViewOrders.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                updateOrderStatus(position);
            }
        });
    }

    private void loadData() {
        loadPendingProducts();
        loadOrders();
    }

    private void loadPendingProducts() {
        // For demo purposes, showing sample pending products
        productList.clear();
        productList.add("Men's Polo Shirt - $29.99 - Pending Approval");
        productList.add("Women's Dress - $59.99 - Pending Approval");
        productList.add("Kids Sneakers - $39.99 - Pending Approval");
        productList.add("Winter Jacket - $89.99 - Pending Approval");
        
        productAdapter.notifyDataSetChanged();
        tvProductCount.setText("Pending Products: " + productList.size());
        tvPendingApprovals.setText("You have " + productList.size() + " products waiting for approval");
    }

    private void loadOrders() {
        // For demo purposes, showing sample orders to track
        orderList.clear();
        orderList.add("Order #FF20241201001 - $187.96 - Processing");
        orderList.add("Order #FF20241130002 - $89.99 - Shipped");
        orderList.add("Order #FF20241128003 - $156.50 - Out for Delivery");
        
        orderAdapter.notifyDataSetChanged();
        tvOrderCount.setText("Orders to Track: " + orderList.size());
    }

    private void approveProduct(int position) {
        if (position < productList.size()) {
            String product = productList.get(position);
            // Update product status to approved
            Toast.makeText(this, "Product approved: " + product.split(" - ")[0], Toast.LENGTH_SHORT).show();
            
            // Remove from pending list
            productList.remove(position);
            productAdapter.notifyDataSetChanged();
            tvProductCount.setText("Pending Products: " + productList.size());
            tvPendingApprovals.setText("You have " + productList.size() + " products waiting for approval");
        }
    }

    private void updateOrderStatus(int position) {
        if (position < orderList.size()) {
            String order = orderList.get(position);
            // Update order status
            Toast.makeText(this, "Order status updated: " + order.split(" - ")[0], Toast.LENGTH_SHORT).show();
        }
    }
}
