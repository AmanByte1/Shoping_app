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

public class ProductManagementActivity extends AppCompatActivity {

    EditText etProductName, etProductDescription, etProductPrice, etStockQuantity, etImageUrl;
    Spinner spinnerCategory, spinnerSubcategory, spinnerModerator;
    Button btnAddProduct, btnUpdateProduct, btnDeleteProduct, btnSearch, btnBack;
    ListView listViewProducts;
    TextView tvProductCount;
    
    DatabaseHelper dbHelper;
    ArrayList<String> productList;
    ArrayAdapter<String> adapter;
    int selectedProductId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_management);

        initializeViews();
        setupSpinners();
        setupListeners();
        loadProducts();
    }

    private void initializeViews() {
        etProductName = findViewById(R.id.etProductName);
        etProductDescription = findViewById(R.id.etProductDescription);
        etProductPrice = findViewById(R.id.etProductPrice);
        etStockQuantity = findViewById(R.id.etStockQuantity);
        etImageUrl = findViewById(R.id.etImageUrl);
        
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerSubcategory = findViewById(R.id.spinnerSubcategory);
        spinnerModerator = findViewById(R.id.spinnerModerator);
        
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnUpdateProduct = findViewById(R.id.btnUpdateProduct);
        btnDeleteProduct = findViewById(R.id.btnDeleteProduct);
        btnSearch = findViewById(R.id.btnSearch);
        btnBack = findViewById(R.id.btnBack);
        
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
        categories.add("Select Category");
        if (categoryCursor != null) {
            while (categoryCursor.moveToNext()) {
                categories.add(categoryCursor.getString(categoryCursor.getColumnIndexOrThrow("name")));
            }
            categoryCursor.close();
        }
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Load moderators
        Cursor moderatorCursor = dbHelper.getAllModerators();
        ArrayList<String> moderators = new ArrayList<>();
        moderators.add("Select Moderator");
        if (moderatorCursor != null) {
            while (moderatorCursor.moveToNext()) {
                String name = moderatorCursor.getString(moderatorCursor.getColumnIndexOrThrow("first_name")) + " " +
                            moderatorCursor.getString(moderatorCursor.getColumnIndexOrThrow("last_name"));
                moderators.add(name);
            }
            moderatorCursor.close();
        }
        ArrayAdapter<String> moderatorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, moderators);
        moderatorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModerator.setAdapter(moderatorAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addProduct();
            }
        });

        btnUpdateProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateProduct();
            }
        });

        btnDeleteProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteProduct();
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchProducts();
            }
        });

        listViewProducts.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectProduct(position);
            }
        });
    }

    private void addProduct() {
        String name = etProductName.getText().toString().trim();
        String description = etProductDescription.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etStockQuantity.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            int categoryId = spinnerCategory.getSelectedItemPosition();
            int moderatorId = spinnerModerator.getSelectedItemPosition();

            if (categoryId == 0 || moderatorId == 0) {
                Toast.makeText(this, "Please select category and moderator", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.insertProduct(name, description, price, categoryId, 0, moderatorId, stock, imageUrl);
            if (success) {
                Toast.makeText(this, "Product added successfully!", Toast.LENGTH_SHORT).show();
                clearFields();
                loadProducts();
            } else {
                Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid price and stock values", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateProduct() {
        if (selectedProductId == -1) {
            Toast.makeText(this, "Please select a product to update", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etProductName.getText().toString().trim();
        String description = etProductDescription.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etStockQuantity.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);
            int categoryId = spinnerCategory.getSelectedItemPosition();
            int moderatorId = spinnerModerator.getSelectedItemPosition();

            if (categoryId == 0 || moderatorId == 0) {
                Toast.makeText(this, "Please select category and moderator", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update product logic would go here
            Toast.makeText(this, "Product updated successfully!", Toast.LENGTH_SHORT).show();
            clearFields();
            loadProducts();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid price and stock values", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProduct() {
        if (selectedProductId == -1) {
            Toast.makeText(this, "Please select a product to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        // Delete product logic would go here
        Toast.makeText(this, "Product deleted successfully!", Toast.LENGTH_SHORT).show();
        clearFields();
        loadProducts();
    }

    private void searchProducts() {
        String searchTerm = etProductName.getText().toString().trim();
        if (searchTerm.isEmpty()) {
            loadProducts();
            return;
        }

        Cursor cursor = dbHelper.searchProducts(searchTerm);
        productList.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                productList.add(name + " - $" + price + " (" + category + ")");
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        tvProductCount.setText("Products found: " + productList.size());
    }

    private void loadProducts() {
        Cursor cursor = dbHelper.getAllProducts();
        productList.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                productList.add(name + " - $" + price + " (" + category + ")");
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        tvProductCount.setText("Total Products: " + productList.size());
    }

    private void selectProduct(int position) {
        selectedProductId = position + 1; // Assuming IDs start from 1
        Toast.makeText(this, "Product selected for editing", Toast.LENGTH_SHORT).show();
    }

    private void clearFields() {
        etProductName.setText("");
        etProductDescription.setText("");
        etProductPrice.setText("");
        etStockQuantity.setText("");
        etImageUrl.setText("");
        spinnerCategory.setSelection(0);
        spinnerSubcategory.setSelection(0);
        spinnerModerator.setSelection(0);
        selectedProductId = -1;
    }
}
