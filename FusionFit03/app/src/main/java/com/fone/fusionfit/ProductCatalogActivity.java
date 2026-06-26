package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ProductCatalogActivity extends AppCompatActivity {

    EditText etSearch;
    Spinner spinnerCategory;
    Button btnSearch, btnBack, btnCart, btnOrders;
    ListView listViewProducts;
    TextView tvProductCount;
    
    DatabaseHelper dbHelper;
    ArrayList<String> productList;
    ArrayAdapter<String> adapter;
    String userEmail;
    ArrayList<Integer> productIds = new ArrayList<>();
    ArrayList<Double> productPrices = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_catalog);

        userEmail = getIntent().getStringExtra("user_email");
        initializeViews();
        setupSpinners();
        setupListeners();
        loadProducts();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.etSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);
        btnCart = findViewById(R.id.btnCart);
        btnOrders = findViewById(R.id.btnOrders);
        listViewProducts = findViewById(R.id.listViewProducts);
        tvProductCount = findViewById(R.id.tvProductCount);

        dbHelper = new DatabaseHelper(this);
        productList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);
        listViewProducts.setAdapter(adapter);
    }

    private void setupSpinners() {
        // Load categories
        Cursor categoryCursor = dbHelper.getAllCategories();
        ArrayList<String> categories = new ArrayList<>();
        categories.add("All Categories");
        if (categoryCursor != null) {
            while (categoryCursor.moveToNext()) {
                categories.add(categoryCursor.getString(categoryCursor.getColumnIndexOrThrow("name")));
            }
            categoryCursor.close();
        }
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchProducts();
            }
        });

        btnCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductCatalogActivity.this, ShoppingCartActivity.class);
                intent.putExtra("user_email", userEmail);
                startActivity(intent);
            }
        });

        btnOrders.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductCatalogActivity.this, OrderHistoryActivity.class);
                intent.putExtra("user_email", userEmail);
                startActivity(intent);
            }
        });

        listViewProducts.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                addSelectedToCart(position);
            }
        });
    }

    private void searchProducts() {
        String searchTerm = etSearch.getText().toString().trim();
        String selectedCategory = spinnerCategory.getSelectedItem().toString();
        
        Cursor cursor;
        if (searchTerm.isEmpty() && selectedCategory.equals("All Categories")) {
            cursor = dbHelper.getAllProducts();
        } else if (!searchTerm.isEmpty()) {
            cursor = dbHelper.searchProducts(searchTerm);
        } else {
            // Filter by category
            cursor = dbHelper.getAllProducts(); // This would need category filtering
        }
        
        productList.clear();
        productIds.clear();
        productPrices.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                String stock = cursor.getString(cursor.getColumnIndexOrThrow("stock_quantity"));
                productList.add(name + "\n$" + price + " | " + category + " | Stock: " + stock);
                productIds.add(id);
                try { productPrices.add(Double.parseDouble(price)); } catch (Exception e) { productPrices.add(0.0); }
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        tvProductCount.setText("Products found: " + productList.size());
    }

    private void loadProducts() {
        Cursor cursor = dbHelper.getAllProducts();
        productList.clear();
        productIds.clear();
        productPrices.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                String stock = cursor.getString(cursor.getColumnIndexOrThrow("stock_quantity"));
                productList.add(name + "\n$" + price + " | " + category + " | Stock: " + stock);
                productIds.add(id);
                try { productPrices.add(Double.parseDouble(price)); } catch (Exception e) { productPrices.add(0.0); }
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        tvProductCount.setText("Total Products: " + productList.size());
    }

    private void addSelectedToCart(int position) {
        if (position < 0 || position >= productIds.size()) return;
        int uid = dbHelper.getUserIdByEmail(userEmail);
        if (uid <= 0) {
            Toast.makeText(this, "Please login again to add to cart", Toast.LENGTH_SHORT).show();
            return;
        }
        int productId = productIds.get(position);
        double price = productPrices.get(position);
        long row = dbHelper.addToCart(uid, productId, 1, price);
        if (row != -1) {
            Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
        }
    }
}
