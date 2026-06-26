package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class CheckoutActivity extends AppCompatActivity {

    TextView tvTotalAmount, tvOrderSummary;
    EditText etDeliveryAddress;
    Spinner spinnerCourier, spinnerPaymentCompany;
    RadioGroup rgPaymentMethod;
    Button btnPlaceOrder, btnBack;
    
    DatabaseHelper dbHelper;
    String userEmail;
    double totalAmount;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        userEmail = getIntent().getStringExtra("user_email");
        totalAmount = getIntent().getDoubleExtra("total_amount", 0.0);
        
        initializeViews();
        setupSpinners();
        setupListeners();
        loadUserData();
    }

    private void initializeViews() {
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvOrderSummary = findViewById(R.id.tvOrderSummary);
        etDeliveryAddress = findViewById(R.id.etDeliveryAddress);
        spinnerCourier = findViewById(R.id.spinnerCourier);
        spinnerPaymentCompany = findViewById(R.id.spinnerPaymentCompany);
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnBack = findViewById(R.id.btnBack);

        dbHelper = new DatabaseHelper(this);
        
        tvTotalAmount.setText("Total Amount: $" + String.format("%.2f", totalAmount));
        tvOrderSummary.setText("Order Summary:\n• Men's T-Shirt x2 - $51.98\n• Women's Jeans x1 - $45.99\n• Sneakers x1 - $89.99\n\nTotal: $" + String.format("%.2f", totalAmount));
    }

    private void setupSpinners() {
        // Load couriers
        Cursor courierCursor = dbHelper.getAllCouriers();
        ArrayList<String> couriers = new ArrayList<>();
        couriers.add("Select Courier");
        if (courierCursor != null) {
            while (courierCursor.moveToNext()) {
                couriers.add(courierCursor.getString(courierCursor.getColumnIndexOrThrow("name")));
            }
            courierCursor.close();
        }
        ArrayAdapter<String> courierAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, couriers);
        courierAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourier.setAdapter(courierAdapter);

        // Load payment companies
        Cursor paymentCursor = dbHelper.getAllPaymentCompanies();
        ArrayList<String> paymentCompanies = new ArrayList<>();
        paymentCompanies.add("Select Payment Company");
        if (paymentCursor != null) {
            while (paymentCursor.moveToNext()) {
                paymentCompanies.add(paymentCursor.getString(paymentCursor.getColumnIndexOrThrow("name")));
            }
            paymentCursor.close();
        }
        ArrayAdapter<String> paymentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, paymentCompanies);
        paymentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPaymentCompany.setAdapter(paymentAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnPlaceOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                placeOrder();
            }
        });
    }

    private void loadUserData() {
        // Get user ID from email
        Cursor userCursor = dbHelper.getUser(userEmail, ""); // We'll need to modify this method
        if (userCursor != null && userCursor.moveToFirst()) {
            userId = userCursor.getInt(userCursor.getColumnIndexOrThrow("id"));
            userCursor.close();
        }
    }

    private void placeOrder() {
        String deliveryAddress = etDeliveryAddress.getText().toString().trim();
        String selectedCourier = spinnerCourier.getSelectedItem().toString();
        String selectedPaymentCompany = spinnerPaymentCompany.getSelectedItem().toString();
        String paymentMethod = getSelectedPaymentMethod();

        // Validation
        if (deliveryAddress.isEmpty()) {
            etDeliveryAddress.setError("Please enter delivery address");
            return;
        }

        if (selectedCourier.equals("Select Courier")) {
            Toast.makeText(this, "Please select a courier", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedPaymentCompany.equals("Select Payment Company")) {
            Toast.makeText(this, "Please select a payment company", Toast.LENGTH_SHORT).show();
            return;
        }

        if (paymentMethod == null) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate order number
        String orderNumber = generateOrderNumber();
        
        // Get courier ID
        int courierId = spinnerCourier.getSelectedItemPosition();
        
        // Create order
        boolean orderSuccess = dbHelper.insertOrder(userId, orderNumber, totalAmount, paymentMethod, courierId, deliveryAddress);
        
        if (orderSuccess) {
            // Create payment record
            // This would typically involve payment gateway integration
            
            // Create transaction record
            dbHelper.insertTransaction(userId, 1, totalAmount, "purchase", "completed");
            
            Toast.makeText(this, "Order placed successfully!\nOrder Number: " + orderNumber, Toast.LENGTH_LONG).show();
            
            // Navigate to order confirmation
            Intent intent = new Intent(CheckoutActivity.this, OrderConfirmationActivity.class);
            intent.putExtra("order_number", orderNumber);
            intent.putExtra("total_amount", totalAmount);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private String getSelectedPaymentMethod() {
        int selectedId = rgPaymentMethod.getCheckedRadioButtonId();
        if (selectedId == R.id.rbCreditCard) {
            return "Credit Card";
        } else if (selectedId == R.id.rbDebitCard) {
            return "Debit Card";
        } else if (selectedId == R.id.rbNetBanking) {
            return "Net Banking";
        } else if (selectedId == R.id.rbUPI) {
            return "UPI";
        }
        return null;
    }

    private String generateOrderNumber() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        String date = sdf.format(new Date());
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000;
        return "FF" + date + randomNum;
    }
}
