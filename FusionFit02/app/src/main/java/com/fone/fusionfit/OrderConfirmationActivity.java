package com.fone.fusionfit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OrderConfirmationActivity extends AppCompatActivity {

    TextView tvOrderNumber, tvTotalAmount, tvOrderStatus, tvDeliveryInfo;
    Button btnViewOrders, btnContinueShopping, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        String orderNumber = getIntent().getStringExtra("order_number");
        double totalAmount = getIntent().getDoubleExtra("total_amount", 0.0);

        initializeViews();
        setupListeners();
        displayOrderDetails(orderNumber, totalAmount);
    }

    private void initializeViews() {
        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        tvDeliveryInfo = findViewById(R.id.tvDeliveryInfo);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnViewOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OrderConfirmationActivity.this, OrderHistoryActivity.class);
                startActivity(intent);
            }
        });

        btnContinueShopping.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(OrderConfirmationActivity.this, ProductCatalogActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void displayOrderDetails(String orderNumber, double totalAmount) {
        tvOrderNumber.setText("Order Number: " + orderNumber);
        tvTotalAmount.setText("Total Amount: $" + String.format("%.2f", totalAmount));
        tvOrderStatus.setText("Status: Order Confirmed\nYour order has been placed successfully!");
        tvDeliveryInfo.setText("Delivery Information:\n• Estimated delivery: 3-5 business days\n• You will receive tracking details via email\n• Contact support for any queries");
    }
}
