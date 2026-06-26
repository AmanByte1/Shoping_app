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
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.net.Uri;
import java.util.ArrayList;

public class ProductManagementActivity extends AppCompatActivity {

    EditText etProductName, etProductDescription, etProductPrice, etStockQuantity, etImageUrl;
    Spinner spinnerCategory, spinnerSubcategory, spinnerModerator;
    Button btnAddProduct, btnUpdateProduct, btnDeleteProduct, btnSearch, btnBack, btnHome;
    ListView listViewProducts;
    TextView tvProductCount;
    
    DatabaseHelper dbHelper;
    ArrayList<String> productList;
    ArrayList<Integer> productIds = new ArrayList<>();
    ArrayAdapter<String> adapter;
    int selectedProductId = -1;
    ArrayList<Integer> categoryIds = new ArrayList<>();
    ArrayList<String> categoryNames = new ArrayList<>();
    ArrayList<Integer> subcategoryIds = new ArrayList<>();
    ArrayList<String> subcategoryNames = new ArrayList<>();
    ArrayList<Integer> moderatorIds = new ArrayList<>();
    ArrayList<String> moderatorNames = new ArrayList<>();
    ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_management);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Product Management");
        }

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        etImageUrl.setText(uri.toString());
                        Toast.makeText(this, "Image selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        initializeViews();
        setupSpinners();
        setupListeners();
        loadProducts();

        if (getIntent() != null && getIntent().getBooleanExtra("clear_form", false)) {
            clearFields();
        }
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
        btnHome = findViewById(R.id.btnHome);
        
        listViewProducts = findViewById(R.id.listViewProducts);
        tvProductCount = findViewById(R.id.tvProductCount);

        dbHelper = new DatabaseHelper(this);
        productList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productList);
        listViewProducts.setAdapter(adapter);
    }

    private void setupSpinners() {
        // Load categories with IDs
        categoryIds.clear();
        categoryNames.clear();
        categoryNames.add("Select Category");
        categoryIds.add(-1);
        Cursor categoryCursor = dbHelper.getAllCategories();
        if (categoryCursor != null) {
            while (categoryCursor.moveToNext()) {
                categoryIds.add(categoryCursor.getInt(categoryCursor.getColumnIndexOrThrow("id")));
                categoryNames.add(categoryCursor.getString(categoryCursor.getColumnIndexOrThrow("name")));
            }
            categoryCursor.close();
        }
        // Seed defaults if no categories exist
        if (categoryIds.size() <= 1) {
            dbHelper.insertCategory("Men", "Men's Fashion");
            dbHelper.insertCategory("Women", "Women's Fashion");
            dbHelper.insertCategory("Accessories", "Accessories");
            // Reload categories
            categoryIds.clear();
            categoryNames.clear();
            categoryNames.add("Select Category");
            categoryIds.add(-1);
            Cursor c2 = dbHelper.getAllCategories();
            if (c2 != null) {
                while (c2.moveToNext()) {
                    int id = c2.getInt(c2.getColumnIndexOrThrow("id"));
                    String n = c2.getString(c2.getColumnIndexOrThrow("name"));
                    categoryIds.add(id);
                    categoryNames.add(n);
                }
                c2.close();
            }
            // Seed common subcategories for Men/Women
            for (int i = 0; i < categoryNames.size(); i++) {
                if (i <= 0) continue;
                String n = categoryNames.get(i);
                int id = categoryIds.get(i);
                if ("Men".equalsIgnoreCase(n)) {
                    dbHelper.insertSubcategory(id, "Jeans", "");
                    dbHelper.insertSubcategory(id, "Shirts", "");
                } else if ("Women".equalsIgnoreCase(n)) {
                    dbHelper.insertSubcategory(id, "Saree", "");
                    dbHelper.insertSubcategory(id, "Tops", "");
                }
            }
        }
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // On category selected, load subcategories
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int catId = position >= 0 && position < categoryIds.size() ? categoryIds.get(position) : -1;
                loadSubcategories(catId);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Load moderators with IDs
        moderatorIds.clear();
        moderatorNames.clear();
        moderatorNames.add("Select Moderator");
        moderatorIds.add(-1);
        Cursor moderatorCursor = dbHelper.getAllModerators();
        if (moderatorCursor != null) {
            while (moderatorCursor.moveToNext()) {
                int id = moderatorCursor.getInt(moderatorCursor.getColumnIndexOrThrow("id"));
                String name = moderatorCursor.getString(moderatorCursor.getColumnIndexOrThrow("first_name")) + " " +
                            moderatorCursor.getString(moderatorCursor.getColumnIndexOrThrow("last_name"));
                moderatorIds.add(id);
                moderatorNames.add(name);
            }
            moderatorCursor.close();
        }
        ArrayAdapter<String> moderatorAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, moderatorNames);
        moderatorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerModerator.setAdapter(moderatorAdapter);
    }

    private void loadSubcategories(int categoryId) {
        subcategoryIds.clear();
        subcategoryNames.clear();
        subcategoryNames.add("Select Subcategory");
        subcategoryIds.add(-1);
        if (categoryId > 0) {
            Cursor c = dbHelper.getSubcategoriesByCategory(categoryId);
            if (c != null) {
                while (c.moveToNext()) {
                    subcategoryIds.add(c.getInt(c.getColumnIndexOrThrow("id")));
                    subcategoryNames.add(c.getString(c.getColumnIndexOrThrow("name")));
                }
                c.close();
            }
        }
        ArrayAdapter<String> subAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subcategoryNames);
        subAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubcategory.setAdapter(subAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etImageUrl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pickImageLauncher != null) {
                    pickImageLauncher.launch("image/*");
                }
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

        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Go to HomeActivity, preserving session
                android.content.SharedPreferences prefs = getSharedPreferences("fusionfit_prefs", MODE_PRIVATE);
                String type = prefs.getString("user_type", null);
                String email = prefs.getString("email", null);
                Intent i = new Intent(ProductManagementActivity.this, HomeActivity.class);
                if (type != null) i.putExtra("user_type", type);
                if (email != null) i.putExtra("email", email);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
                finish();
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
            int catPos = spinnerCategory.getSelectedItemPosition();
            int subPos = spinnerSubcategory.getSelectedItemPosition();
            int modPos = spinnerModerator.getSelectedItemPosition();
            int categoryId = (catPos >= 0 && catPos < categoryIds.size()) ? categoryIds.get(catPos) : -1;
            int subcategoryId = (subPos >= 0 && subPos < subcategoryIds.size()) ? subcategoryIds.get(subPos) : -1;
            int moderatorId = (modPos >= 0 && modPos < moderatorIds.size()) ? moderatorIds.get(modPos) : -1;

            if (categoryId <= 0 || moderatorId <= 0) {
                Toast.makeText(this, "Please select category and moderator", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!imageUrl.isEmpty() && !(imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("content://") || imageUrl.startsWith("file://"))) {
                Toast.makeText(this, "Please select a valid image (URL or gallery)", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.insertProduct(name, description, price, categoryId, subcategoryId > 0 ? subcategoryId : 0, moderatorId, stock, imageUrl);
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
            int catPos = spinnerCategory.getSelectedItemPosition();
            int subPos = spinnerSubcategory.getSelectedItemPosition();
            int modPos = spinnerModerator.getSelectedItemPosition();
            int categoryId = (catPos >= 0 && catPos < categoryIds.size()) ? categoryIds.get(catPos) : -1;
            Integer subcategoryId = (subPos >= 0 && subPos < subcategoryIds.size()) ? subcategoryIds.get(subPos) : null;
            if (subcategoryId != null && subcategoryId <= 0) subcategoryId = null;
            int moderatorId = (modPos >= 0 && modPos < moderatorIds.size()) ? moderatorIds.get(modPos) : -1;

            if (categoryId <= 0 || moderatorId <= 0) {
                Toast.makeText(this, "Please select category and moderator", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = dbHelper.updateProduct(selectedProductId, name, description, price, categoryId, subcategoryId, moderatorId, stock, imageUrl);
            if (ok) {
                Toast.makeText(this, "Product updated successfully!", Toast.LENGTH_SHORT).show();
                clearFields();
                loadProducts();
            } else {
                Toast.makeText(this, "Failed to update product", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid price and stock values", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteProduct() {
        if (selectedProductId == -1) {
            Toast.makeText(this, "Please select a product to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = dbHelper.deleteProduct(selectedProductId);
        if (ok) {
            Toast.makeText(this, "Product deleted successfully!", Toast.LENGTH_SHORT).show();
            clearFields();
            loadProducts();
        } else {
            Toast.makeText(this, "Failed to delete product", Toast.LENGTH_SHORT).show();
        }
    }

    private void searchProducts() {
        String searchTerm = etProductName.getText().toString().trim();
        if (searchTerm.isEmpty()) {
            loadProducts();
            return;
        }

        Cursor cursor = dbHelper.searchProducts(searchTerm);
        productList.clear();
        productIds.clear();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                int approved = 0; try { approved = cursor.getInt(cursor.getColumnIndexOrThrow("is_approved")); } catch (Exception ignore) {}
                productIds.add(id);
                productList.add(name + " - $" + price + " (" + category + ")" + "\n" + (approved==1?"Approved":"Pending"));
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
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String price = cursor.getString(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
                int approved = 0; try { approved = cursor.getInt(cursor.getColumnIndexOrThrow("is_approved")); } catch (Exception ignore) {}
                productIds.add(id);
                productList.add(name + " - $" + price + " (" + category + ")" + "\n" + (approved==1?"Approved":"Pending"));
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
        tvProductCount.setText("Total Products: " + productList.size());
    }

    private void selectProduct(int position) {
        if (position >= 0 && position < productIds.size()) {
            selectedProductId = productIds.get(position);
            Toast.makeText(this, "Product selected for editing", Toast.LENGTH_SHORT).show();
        }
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

    @Override public boolean onCreateOptionsMenu(android.view.Menu menu) {
        menu.add("Add");
        menu.add("Filters");
        return true;
    }

    @Override public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        CharSequence t = item.getTitle();
        if ("Add".contentEquals(t)) { clearFields(); return true; }
        if ("Filters".contentEquals(t)) {
            // Placeholder for future: filter by Approved/Pending, Category, Moderator
            android.widget.Toast.makeText(this, "Filters coming soon", android.widget.Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
