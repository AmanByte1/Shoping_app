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

public class ShoppingCartActivity extends AppCompatActivity {

    ListView listViewCart;
    TextView tvTotalAmount, tvEmptyCart;
    Button btnCheckout, btnBack, btnClearCart;
    
    DatabaseHelper dbHelper;
    ArrayList<String> cartItems;
    ArrayAdapter<String> adapter;
    String userEmail;
    double totalAmount = 0.0;
    ArrayList<Integer> cartRowIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shopping_cart);

        userEmail = getIntent().getStringExtra("user_email");
        initializeViews();
        setupListeners();
        loadCartItems();
    }

    private void initializeViews() {
        listViewCart = findViewById(R.id.listViewCart);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);
        btnClearCart = findViewById(R.id.btnClearCart);

        dbHelper = new DatabaseHelper(this);
        cartItems = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, cartItems);
        listViewCart.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnCheckout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (cartItems.isEmpty()) {
                    Toast.makeText(ShoppingCartActivity.this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
                    return;
                }
                proceedToCheckout();
            }
        });

        btnClearCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearCart();
            }
        });

        listViewCart.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                removeFromCart(position);
            }
        });
    }

    private void loadCartItems() {
        cartItems.clear();
        cartRowIds.clear();
        totalAmount = 0.0;

        int uid = dbHelper.getUserIdByEmail(userEmail);
        if (uid <= 0) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            listViewCart.setVisibility(View.GONE);
            tvTotalAmount.setText("Total: $0.00");
            return;
        }

        Cursor c = dbHelper.getCartItems(uid);
        if (c != null) {
            while (c.moveToNext()) {
                int rowId = c.getInt(c.getColumnIndexOrThrow("id"));
                String name = c.getString(c.getColumnIndexOrThrow("name"));
                int qty = c.getInt(c.getColumnIndexOrThrow("quantity"));
                double price = c.getDouble(c.getColumnIndexOrThrow("price"));
                double line = qty * price;
                cartRowIds.add(rowId);
                cartItems.add(name + " - $" + String.format("%.2f", price) + " x " + qty + " = $" + String.format("%.2f", line));
                totalAmount += line;
            }
            c.close();
        }

        adapter.notifyDataSetChanged();
        updateTotal();

        if (cartItems.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            listViewCart.setVisibility(View.GONE);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            listViewCart.setVisibility(View.VISIBLE);
        }
    }

    private void updateTotal() {
        tvTotalAmount.setText("Total: $" + String.format("%.2f", totalAmount));
    }

    private void proceedToCheckout() {
        Intent intent = new Intent(ShoppingCartActivity.this, CheckoutActivity.class);
        intent.putExtra("user_email", userEmail);
        intent.putExtra("total_amount", totalAmount);
        startActivity(intent);
    }

    private void clearCart() {
        int uid = dbHelper.getUserIdByEmail(userEmail);
        if (uid > 0) { dbHelper.clearCart(uid); }
        loadCartItems();
        Toast.makeText(this, "Cart cleared!", Toast.LENGTH_SHORT).show();
    }

    private void removeFromCart(int position) {
        if (position < 0 || position >= cartRowIds.size()) return;
        int rowId = cartRowIds.get(position);
        boolean ok = dbHelper.removeCartItem(rowId);
        if (ok) {
            Toast.makeText(this, "Item removed from cart", Toast.LENGTH_SHORT).show();
            loadCartItems();
        } else {
            Toast.makeText(this, "Failed to remove item", Toast.LENGTH_SHORT).show();
        }
    }
}
