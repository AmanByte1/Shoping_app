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
    ArrayList<Integer> pendingProductIds = new ArrayList<>();
    ArrayList<Integer> orderIds = new ArrayList<>();
    int moderatorId = -1;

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
        if (userEmail != null) {
            moderatorId = dbHelper.getModeratorIdByEmail(userEmail);
        }
        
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
        productList.clear();
        pendingProductIds.clear();
        Cursor c = null;
        if (moderatorId > 0) {
            c = dbHelper.getPendingProductsForModerator(moderatorId);
        }
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String name = c.getString(c.getColumnIndexOrThrow("name"));
                String price = "";
                try { price = c.getString(c.getColumnIndexOrThrow("price")); } catch (Exception ignore) {}
                pendingProductIds.add(id);
                productList.add(name + (price != null ? " - $" + price : "") + " - Pending Approval");
            }
            c.close();
        }
        productAdapter.notifyDataSetChanged();
        tvProductCount.setText("Pending Products: " + productList.size());
        tvPendingApprovals.setText("You have " + productList.size() + " products waiting for approval");
    }

    private void loadOrders() {
        orderList.clear();
        orderIds.clear();
        Cursor c = dbHelper.getOrdersToTrack();
        if (c != null) {
            while (c.moveToNext()) {
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String num = c.getString(c.getColumnIndexOrThrow("order_number"));
                String amt = "";
                try { amt = c.getString(c.getColumnIndexOrThrow("total_amount")); } catch (Exception ignore) {}
                String status = "";
                try { status = c.getString(c.getColumnIndexOrThrow("status")); } catch (Exception ignore) {}
                orderIds.add(id);
                orderList.add("Order #" + (num != null ? num : id) + (amt != null ? " - $" + amt : "") + (status != null ? " - " + status : ""));
            }
            c.close();
        }
        orderAdapter.notifyDataSetChanged();
        tvOrderCount.setText("Orders to Track: " + orderList.size());
    }

    private void approveProduct(int position) {
        if (position < pendingProductIds.size()) {
            int pid = pendingProductIds.get(position);
            boolean ok = dbHelper.approveProduct(pid, moderatorId);
            if (ok) {
                Toast.makeText(this, "Product approved", Toast.LENGTH_SHORT).show();
                loadPendingProducts();
            } else {
                Toast.makeText(this, "Approval failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateOrderStatus(int position) {
        if (position < orderIds.size()) {
            int oid = orderIds.get(position);
            String next = nextStatus(orderList.get(position));
            boolean ok = dbHelper.updateOrderStatus(oid, next);
            if (ok) {
                Toast.makeText(this, "Order status updated to " + next, Toast.LENGTH_SHORT).show();
                loadOrders();
            } else {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String nextStatus(String display) {
        String[] stages = new String[]{"pending","processing","shipped","out_for_delivery","delivered"};
        String current = "pending";
        if (display != null) {
            int idx = display.lastIndexOf(" - ");
            if (idx >= 0 && idx + 3 < display.length()) {
                current = display.substring(idx + 3).trim().toLowerCase();
            }
        }
        int pos = 0;
        for (int i = 0; i < stages.length; i++) if (stages[i].equals(current)) { pos = i; break; }
        return stages[Math.min(pos + 1, stages.length - 1)];
    }
}
